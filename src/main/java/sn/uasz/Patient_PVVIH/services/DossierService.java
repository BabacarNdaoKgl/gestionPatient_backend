package sn.uasz.Patient_PVVIH.services;

import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import sn.uasz.Patient_PVVIH.dtos.DossierDTO;
import sn.uasz.Patient_PVVIH.dtos.DossierViewDto;
import sn.uasz.Patient_PVVIH.dtos.PageDTO;
import sn.uasz.Patient_PVVIH.entities.*;
import sn.uasz.Patient_PVVIH.mappers.PatientPvvihMapper;
import sn.uasz.Patient_PVVIH.repositories.DoctorRepository;
import sn.uasz.Patient_PVVIH.repositories.DossierRepository;
import sn.uasz.Patient_PVVIH.repositories.PatientRepository;
import sn.uasz.Patient_PVVIH.repositories.UserRepository;

import java.util.ArrayList;
import java.util.UUID;

@Service
public class DossierService {

    private final PatientPvvihMapper mapper;
    private final PatientRepository patientRepo;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepo;
    private final DossierRepository dossierRepository;

    // ✅ Injection par constructeur
    public DossierService(PatientPvvihMapper mapper,
                          PatientRepository patientRepo,
                          UserRepository userRepository,
                          DoctorRepository doctorRepo,
                          DossierRepository dossierRepository) {
        this.mapper = mapper;
        this.patientRepo = patientRepo;
        this.userRepository = userRepository;
        this.doctorRepo = doctorRepo;
        this.dossierRepository = dossierRepository;
    }
    @Transactional
    public Dossier createDossierPatient(DossierDTO dto) {
        // 🔹 Mapper le DTO vers l’entité Dossier
        Dossier dossier = mapper.toDossier(dto);

        // --- Initialiser la collection des pages ---
        if (dossier.getPages() == null) {
            dossier.setPages(new ArrayList<>());
        } else {
            dossier.getPages().clear(); // ⚠️ éviter de mélanger les anciennes pages du mapper
        }

        // --- Utilisateur connecté ---
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().toString();
        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur connecté introuvable"));

        // --- Patient ---
        Patient patient = patientRepo.findByCodePatient(dto.getCodePatient())
                .orElseThrow(() -> new RuntimeException("Patient introuvable avec ce code"));
        dossier.setPatient(patient);
        patient.setDossier(dossier);

        // --- Vérification du rôle : seul un DOCTOR peut créer un dossier ---
        if (!role.contains("DOCTOR")) {
            throw new RuntimeException("Seul un médecin peut créer un dossier patient");
        }

        Doctor medecinAuteur = doctorRepo.findByUtilisateur(user)
                .orElseThrow(() -> new RuntimeException("Médecin connecté introuvable"));

        dossier.setDoctorCreate(medecinAuteur);

        // --- Génération code dossier ---
        if (dossier.getCodeDossier() == null || dossier.getCodeDossier().isBlank()) {
            String code = "DOSS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            dossier.setCodeDossier(code);
        }

        if (dto.getIdentificationBiom() != null && !dto.getIdentificationBiom().isBlank()) {
            dossier.setIdentificationBiom(dto.getIdentificationBiom());
            dossier.setBiometricStatus("CAPTURED");
        } else {
            dossier.setBiometricStatus("PENDING");
        }
        // --- Gestion des pages et sous-entités ---
        if (dto.getPages() != null) {
            dto.getPages().forEach(pageDto -> {
                Page page = mapper.toPage(pageDto);
                page.setDossier(dossier); // 🔑 relier la page au dossier

                // 🔹 Bilans
                if (pageDto.getBilans() != null) {
                    page.setBilans(pageDto.getBilans().stream()
                            .map(bDto -> {
                                Bilan bilan = mapper.toBilan(bDto);
                                bilan.setPage(page);
                                return bilan;
                            }).toList());
                }

                // 🔹 Dépistage familiale
                if (pageDto.getDepistageFamiliales() != null) {
                    page.setDepistageFamiliales(pageDto.getDepistageFamiliales().stream()
                            .map(dfDto -> {
                                DepistageFamiliale df = mapper.toDepistageFamiliale(dfDto);
                                df.setPage(page);
                                return df;
                            }).toList());
                }

                // 🔹 Index tests
                if (pageDto.getIndexTests() != null) {
                    page.setIndexTests(pageDto.getIndexTests().stream()
                            .map(itDto -> {
                                IndexTest it = mapper.toIndexTest(itDto);
                                it.setPage(page);
                                return it;
                            }).toList());
                }

                // 🔹 PTME
                if (pageDto.getPtmes() != null) {
                    page.setPtmes(pageDto.getPtmes().stream()
                            .map(ptmeDto -> {
                                PTME ptme = mapper.toPtme(ptmeDto);
                                ptme.setPage(page);
                                return ptme;
                            }).toList());
                }

                // 🔹 Suivis immunovirologiques
                if (pageDto.getSuiviImmunovirologiques() != null) {
                    page.setSuiviImmunovirologiques(pageDto.getSuiviImmunovirologiques().stream()
                            .map(siDto -> {
                                Suivi_Immunovirologique si = mapper.toSuiviImmunovirologique(siDto);
                                si.setPage(page);
                                return si;
                            }).toList());
                }

                // 🔹 Suivis pathologiques
                if (pageDto.getSuiviPathologiques() != null) {
                    page.setSuiviPathologiques(pageDto.getSuiviPathologiques().stream()
                            .map(spDto -> {
                                SuiviPathologique sp = mapper.toSuiviPathologique(spDto);
                                sp.setPage(page);
                                return sp;
                            }).toList());
                }

                // 🔹 Suivis ARV
                if (pageDto.getSuiviARVs() != null) {
                    page.setSuiviARVs(pageDto.getSuiviARVs().stream()
                            .map(saDto -> {
                                SuiviARV sa = mapper.toSuiviARV(saDto);
                                sa.setPage(page);
                                return sa;
                            }).toList());
                }

                // 🔹 PEC TB
                if (pageDto.getPriseEnChargeTbs() != null) {
                    page.setPriseEnChargeTbs(pageDto.getPriseEnChargeTbs().stream()
                            .map(tbDto -> {
                                PriseEnChargeTb tb = mapper.toPriseEnChargeTb(tbDto);
                                tb.setPage(page);
                                return tb;
                            }).toList());
                }
                System.out.println("➡️ Avant save, identificationBiom = " +
                        (dossier.getIdentificationBiom() != null
                                ? dossier.getIdentificationBiom().substring(0, 50)
                                : "null"));

                // 🔑 Ajouter la page au dossier
                dossier.getPages().add(page);
            });
        }

        // --- Sauvegarde ---
        return dossierRepository.save(dossier);
    }


    @Transactional()
    public DossierViewDto dossierView(String codePatient) {
        Dossier dossier = dossierRepository.findByPatient_CodePatient(codePatient)
                .orElseThrow(() -> new RuntimeException(
                        "Aucun dossier trouvé pour le patient : " + codePatient));

        Patient patient = dossier.getPatient();

        // --- Construction du DTO dossier ---
        DossierViewDto dto = new DossierViewDto();
        dto.setCodeDossier(dossier.getCodeDossier());
        dto.setCodePatient(patient.getCodePatient());
        dto.setIdentificationBiom(dossier.getIdentificationBiom());

        // ⚡️ Exposer des infos lisibles
        dto.setNomComplet(patient.getPseudo() != null
                ? patient.getPseudo()
                : patient.getUtilisateur().getNom() + " " + patient.getUtilisateur().getPrenom());

        dto.setDoctorCreateNom(
                dossier.getDoctorCreate() != null && dossier.getDoctorCreate().getUtilisateur() != null
                        ? dossier.getDoctorCreate().getUtilisateur().getNom() + " " +
                        dossier.getDoctorCreate().getUtilisateur().getPrenom()
                        : null
        );


        // --- Mapper les pages ---
        dto.setPages(
                dossier.getPages().stream()
                        .map(page -> {
                            PageDTO pageDto = new PageDTO();
                            pageDto.setId(page.getId());

                            // ⚡️ Mapper les champs simples
                            pageDto.setPereNomPrenoms(page.getPereNomPrenoms());
                            pageDto.setMereNomPrenoms(page.getMereNomPrenoms());
                            pageDto.setNaissanceStructure(page.getNaissanceStructure());
                            pageDto.setPoidsNaissance(page.getPoidsNaissance());
                            // 👉 ajoute d’autres setters selon ton besoin

                            // ⚡️ Mapper les sous-entités
                            page.getBilans().stream()
                                    .map(mapper::toBilanDTO)   // ✅ correspond à l’interface
                                    .toList();


                            pageDto.setIndexTests(
                                    page.getIndexTests().stream()
                                            .map(mapper::toIndexTestDTO)
                                            .toList()
                            );

                            pageDto.setPtmes(
                                    page.getPtmes().stream()
                                            .map(mapper::toPtmeDTO)
                                            .toList()
                            );

                            pageDto.setSuiviARVs(
                                    page.getSuiviARVs().stream()
                                            .map(mapper::toSuiviARVDTO)
                                            .toList()
                            );

                            pageDto.setSuiviPathologiques(
                                    page.getSuiviPathologiques().stream()
                                            .map(mapper::toSuiviPathologiqueDTO)
                                            .toList()
                            );

                            pageDto.setSuiviImmunovirologiques(
                                    page.getSuiviImmunovirologiques().stream()
                                            .map(mapper::toSuiviImmunovirologiqueDTO)
                                            .toList()
                            );

                            pageDto.setPriseEnChargeTbs(
                                    page.getPriseEnChargeTbs().stream()
                                            .map(mapper::toPriseEnChargeTbDTO)
                                            .toList()
                            );

                            pageDto.setDepistageFamiliales(
                                    page.getDepistageFamiliales().stream()
                                            .map(mapper::toDepistageFamilialeDTO)
                                            .toList()
                            );

                            return pageDto;
                        })
                        .toList()
        );

        return dto;
    }
    public Patient getPatientWithDossier(String codePatient) {
        return patientRepo.findByCodePatientWithDossier(codePatient)
                .orElseThrow(() -> new RuntimeException("Patient non trouvé"));
    }

}
