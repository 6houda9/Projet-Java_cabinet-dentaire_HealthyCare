package ma.emsi.service.dossierMedicalService.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.dossierMedical.InterventionMedecin;
import ma.emsi.entities.modules.enums.StatutConsultation;

public interface ConsultationService {
    
    /**
     * Crée une nouvelle consultation
     */
    Consultation createConsultation(Long dossierId, Long medecinId, Consultation consultation);
    
    /**
     * Ajoute une intervention à une consultation
     */
    InterventionMedecin addIntervention(Long consultationId, Long acteId, InterventionMedecin intervention);
    
    /**
     * Met à jour le statut d'une consultation
     */
    void updateStatut(Long consultationId, StatutConsultation statut);
    
    /**
     * Trouve toutes les consultations d'un dossier médical
     */
    List<Consultation> findByDossierId(Long dossierId);
    
    /**
     * Trouve une consultation par son ID
     */
    Consultation findById(Long consultationId);
    
    /**
     * Trouve toutes les consultations d'un médecin
     */
    List<Consultation> findByMedecinId(Long medecinId);
}

