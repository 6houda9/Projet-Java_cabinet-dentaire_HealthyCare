package ma.emsi.mvc.dto.dossierMedicalDtos;

import java.time.LocalDate;
import ma.emsi.entities.modules.enums.StatutConsultation;

/**
 * DTO pour la création d'une consultation
 */
public record CreateConsultationRequest(
        Long dossierId,
        Long medecinId,
        LocalDate dateConsultation,
        StatutConsultation statut,
        String observationMedecin
) {
}

