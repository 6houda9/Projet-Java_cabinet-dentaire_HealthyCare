package ma.emsi.service.dossierMedicalService.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.service.dossierMedicalService.api.ConsultationFormValidator;
import ma.emsi.mvc.dto.dossierMedicalDtos.CreateConsultationRequest;

@Data
@AllArgsConstructor
public class ConsultationFormValidatorImpl implements ConsultationFormValidator {

    @Override
    public Map<String, String> validate(CreateConsultationRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        
        if (request == null) {
            errors.put("request", "La requête ne peut pas être null");
            return errors;
        }
        
        if (request.dossierId() == null) {
            errors.put("dossierId", "L'ID du dossier médical est requis");
        }
        
        if (request.medecinId() == null) {
            errors.put("medecinId", "L'ID du médecin est requis");
        }
        
        if (request.dateConsultation() == null) {
            errors.put("dateConsultation", "La date de consultation est requise");
        } else if (request.dateConsultation().isAfter(java.time.LocalDate.now().plusDays(365))) {
            errors.put("dateConsultation", "La date de consultation ne peut pas être dans plus d'un an");
        }
        
        // L'observation médicale est optionnelle, pas de validation
        
        return errors;
    }
}

