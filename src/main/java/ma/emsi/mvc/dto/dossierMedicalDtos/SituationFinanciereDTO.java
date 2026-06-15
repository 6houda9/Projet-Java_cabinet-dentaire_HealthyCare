package ma.emsi.mvc.dto.dossierMedicalDtos;

import ma.emsi.entities.modules.enums.StatutSituationFinanciere;

/**
 * DTO pour l'affichage de la situation financière
 */
public record SituationFinanciereDTO(
        Long id,
        Long dossierId,
        Double totaleDesActes,
        Double totalePaye,
        Double reste,
        Double credit,
        StatutSituationFinanciere statut,
        boolean enPromo,
        Integer facturesCount
) {
}

