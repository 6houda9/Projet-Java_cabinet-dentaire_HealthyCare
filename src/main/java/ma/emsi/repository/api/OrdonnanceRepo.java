package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Ordonnance;
import ma.emsi.repository.api.common.CrudRepo;

public interface OrdonnanceRepo extends CrudRepo<Ordonnance, Long> {
    
    /**
     * Trouve toutes les ordonnances d'un dossier médical
     */
    List<Ordonnance> findByDossierId(Long dossierId);
    
    /**
     * Trouve toutes les ordonnances d'un médecin
     */
    List<Ordonnance> findByMedecinId(Long medecinId);
}

