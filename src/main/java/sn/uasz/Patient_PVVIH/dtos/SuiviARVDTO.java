package sn.uasz.Patient_PVVIH.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuiviARVDTO {
    private Long id;
    private Long pageId;

    private LocalDate dateVisite;
    private String situationArv;
    private String changementLignePreciser;
    private String protocole;
    private String substitutionMotif;
    private String substitutionPrecision;
    private String stadeCliniqueOms;
    private Boolean observanceCorrecte;
    private String evaluationNutritionnelle;
    private String classification;
    private String modeleSoinsNumero;
    private LocalDate prochainRdv;
}
