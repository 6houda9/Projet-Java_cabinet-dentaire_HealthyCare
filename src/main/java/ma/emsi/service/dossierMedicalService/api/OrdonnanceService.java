package ma.emsi.service.dossierMedicalService.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Ordonnance;
import ma.emsi.entities.modules.dossierMedical.Prescription;

public interface OrdonnanceService {
    
    /**
     * Crée une nouvelle ordonnance
     */
    Ordonnance createOrdonnance(Long dossierId, Long medecinId, Ordonnance ordonnance);
    
    /**
     * Ajoute une prescription à une ordonnance
     */
    Prescription addPrescription(Long ordonnanceId, Long medicamentId, Prescription prescription);
    
    /**
     * Trouve toutes les ordonnances d'un dossier médical
     */
    List<Ordonnance> findByDossierId(Long dossierId);
    
    /**
     * Trouve une ordonnance par son ID
     */
    Ordonnance findById(Long ordonnanceId);
}

