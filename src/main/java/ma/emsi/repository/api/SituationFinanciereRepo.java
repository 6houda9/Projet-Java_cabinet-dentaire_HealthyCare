package ma.emsi.repository.api;

import ma.emsi.entities.modules.dossierMedical.SituationFinanciere;
import ma.emsi.repository.api.common.CrudRepo;

public interface SituationFinanciereRepo extends CrudRepo<SituationFinanciere, Long> {
    
    /**
     * Trouve la situation financière d'un dossier médical
     */
    SituationFinanciere findByDossierId(Long dossierId);
    
    /**
     * Met à jour les totaux d'une situation financière
     */
    void updateTotals(Long situationId, Double totaleDesActes, Double totalePaye);
}

