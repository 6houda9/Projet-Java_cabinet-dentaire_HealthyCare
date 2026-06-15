package ma.emsi.service.dossierMedicalService.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.dossierMedical.Facture;
import ma.emsi.entities.modules.enums.StatutFacture;

public interface FactureService {
    
    /**
     * Génère une facture à partir d'une consultation terminée
     */
    Facture generateFromConsultation(Long consultationId);
    
    /**
     * Génère une facture à partir de plusieurs consultations
     */
    Facture generateFromConsultations(List<Long> consultationIds);
    
    /**
     * Met à jour le paiement d'une facture
     */
    void updatePayment(Long factureId, Double montant);
    
    /**
     * Trouve toutes les factures d'une situation financière
     */
    List<Facture> findBySituationId(Long situationId);
    
    /**
     * Trouve une facture par son ID
     */
    Facture findById(Long factureId);
    
    /**
     * Trouve toutes les factures
     */
    List<Facture> findAll();
    
    /**
     * Trouve les factures d'un patient (via dossier médical)
     */
    List<Facture> findByPatientId(Long patientId);
    
    /**
     * Trouve les factures dans une période
     */
    List<Facture> findByPeriod(java.time.LocalDate start, java.time.LocalDate end);
}

