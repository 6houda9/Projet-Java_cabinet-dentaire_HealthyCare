package ma.emsi.mvc.dto.dossierMedicalDtos;

/**
 * DTO pour l'ajout d'une intervention à une consultation
 */
public record AddInterventionRequest(
        Long consultationId,
        Long acteId,
        Double prixPatient,
        Integer numDent
) {
}

