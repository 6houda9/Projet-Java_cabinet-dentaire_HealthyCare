package ma.emsi.mvc.dto.dossierMedicalDtos;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour l'affichage d'un dossier médical
 */
public record DossierMedicalDTO(
        Long id,
        Long patientId,
        String patientNom,
        String patientPrenom,
        LocalDate dateCreation,
        Integer consultationsCount,
        Integer ordonnancesCount,
        Integer certificatsCount,
        Double totaleDesActes,
        Double totalePaye,
        Double reste
) {
}

