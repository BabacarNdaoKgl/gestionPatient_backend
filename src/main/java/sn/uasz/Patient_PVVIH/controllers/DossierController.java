package sn.uasz.Patient_PVVIH.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.uasz.Patient_PVVIH.dtos.DossierDTO;
import sn.uasz.Patient_PVVIH.dtos.DossierViewDto;
import sn.uasz.Patient_PVVIH.entities.Dossier;
import sn.uasz.Patient_PVVIH.mappers.PatientPvvihMapper;
import sn.uasz.Patient_PVVIH.repositories.PatientRepository;
import sn.uasz.Patient_PVVIH.services.DossierService;

@RestController
@RequestMapping("/api/dossiers")
@RequiredArgsConstructor
public class DossierController {
    private final PatientPvvihMapper mapper;
    private final DossierService dossierService;
    private  final PatientRepository patientRepository;

    /**
     * ✅ Endpoint pour créer un dossier patient
     */
    @PostMapping
    public ResponseEntity<DossierViewDto> createDossier(@RequestBody DossierDTO dossierDTO) {
        System.out.println("📥 identificationBiom reçu = " +
                (dossierDTO.getIdentificationBiom() != null
                        ? dossierDTO.getIdentificationBiom().substring(0, 50)
                        : "null"));

        Dossier dossier = dossierService.createDossierPatient(dossierDTO);
        return ResponseEntity.ok(mapper.toDossierViewDto(dossier));
    }


    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/{codePatient}")
    public DossierViewDto getDossierView(@PathVariable String codePatient) {
        return dossierService.dossierView(codePatient);
    }
    @GetMapping("/{codePatient}/has-dossier")
    public boolean patientHasDossier(@PathVariable String codePatient) {
        return patientRepository.existsDossierByPatientCode(codePatient);
        // ou: return dossierRepository.existsByPatientCodePatient(codePatient);
    }


}
