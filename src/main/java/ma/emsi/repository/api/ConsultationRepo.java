package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.enums.StatutConsultation;
import ma.emsi.repository.api.common.CrudRepo;

public interface ConsultationRepo extends CrudRepo<Consultation, Long> {
    
    /**
     * Trouve toutes les consultations d'un dossier médical
     */
    List<Consultation> findByDossierId(Long dossierId);
    
    /**
     * Trouve toutes les consultations d'un médecin
     */
    List<Consultation> findByMedecinId(Long medecinId);
    
    /**
     * Met à jour le statut d'une consultation
     */
    void updateStatut(Long consultationId, StatutConsultation statut);
    
    /**
     * Trouve les consultations par statut
     */
    List<Consultation> findByStatut(StatutConsultation statut);
}

