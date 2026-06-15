package ma.emsi.mvc.dto.dossierMedicalDtos;

import java.time.LocalDate;
import java.util.List;
import ma.emsi.entities.modules.enums.StatutConsultation;

/**
 * DTO pour l'affichage d'une consultation
 */
public record ConsultationDTO(
        Long id,
        Long dossierId,
        Long medecinId,
        String medecinNom,
        LocalDate dateConsultation,
        StatutConsultation statut,
        String observationMedecin,
        Integer interventionsCount,
        Double totalInterventions
) {
}

