package ma.emsi.service.dossierMedicalService.api;

import ma.emsi.entities.modules.dossierMedical.SituationFinanciere;

public interface SituationFinanciereService {
    
    /**
     * Calcule et met à jour le total des actes d'un dossier médical
     */
    void calculateTotal(Long dossierId);
    
    /**
     * Met à jour le paiement d'une situation financière
     */
    void updatePayment(Long dossierId, Double montant);
    
    /**
     * Charge la situation financière d'un dossier médical
     */
    SituationFinanciere findByDossierId(Long dossierId);
    
    /**
     * Crée une situation financière pour un dossier médical
     */
    SituationFinanciere createForDossier(Long dossierId);
}

