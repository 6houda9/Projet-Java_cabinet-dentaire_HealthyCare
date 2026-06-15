package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Facture;
import ma.emsi.entities.modules.enums.StatutFacture;
import ma.emsi.repository.api.common.CrudRepo;

public interface FactureRepo extends CrudRepo<Facture, Long> {
    
    /**
     * Trouve toutes les factures d'une situation financière
     */
    List<Facture> findBySituationId(Long situationId);
    
    /**
     * Met à jour le paiement d'une facture
     */
    void updatePayment(Long factureId, Double montant);
    
    /**
     * Trouve les factures par statut
     */
    List<Facture> findByStatut(StatutFacture statut);
}

