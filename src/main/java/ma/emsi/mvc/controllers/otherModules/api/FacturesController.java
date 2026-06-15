package ma.emsi.mvc.controllers.otherModules.api;

import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JPanel;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;

/**
 * Contrôleur pour la gestion des factures (vue liste pour secrétaire).
 * Différent de CaisseController qui gère les encaissements et paiements.
 */
public interface FacturesController {
    JPanel getView(UserPrincipal principal);
    
    /**
     * Récupère toutes les factures
     */
    List<FactureDTO> getAllFactures();
    
    /**
     * Récupère les factures d'un patient
     */
    List<FactureDTO> getFacturesByPatient(Long patientId);
    
    /**
     * Récupère les factures dans une période
     */
    List<FactureDTO> getFacturesByPeriod(LocalDateTime start, LocalDateTime end);
    
    /**
     * Récupère une facture par ID
     */
    FactureDTO getFactureById(Long factureId);
}

