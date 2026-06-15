package ma.emsi.mvc.dto.dossierMedicalDtos;

import java.time.LocalDateTime;
import ma.emsi.entities.modules.enums.StatutFacture;

/**
 * DTO pour l'affichage d'une facture
 */
public record FactureDTO(
        Long id,
        Long situationId,
        Double totaleFacture,
        Double totalePaye,
        Double reste,
        StatutFacture statut,
        LocalDateTime dateFacture,
        String patientNom
) {
}

