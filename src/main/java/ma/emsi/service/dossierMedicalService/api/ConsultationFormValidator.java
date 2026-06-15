package ma.emsi.service.dossierMedicalService.api;

import java.util.Map;
import ma.emsi.mvc.dto.dossierMedicalDtos.CreateConsultationRequest;

public interface ConsultationFormValidator {
    
    /**
     * Valide une requête de création de consultation
     * Retourne une map d'erreurs (clé = champ, valeur = message d'erreur)
     * Map vide = pas d'erreurs
     */
    Map<String, String> validate(CreateConsultationRequest request);
}

