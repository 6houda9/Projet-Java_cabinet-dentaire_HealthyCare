package ma.emsi.mvc.controllers.otherModules.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.JPanel;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.agendaDtos.CreateRDVRequest;
import ma.emsi.mvc.dto.agendaDtos.RDVDTO;
import ma.emsi.entities.modules.enums.StatutRDV;

/**
 * Contrôleur pour la gestion des rendez-vous (vue liste pour secrétaire).
 * Différent de AgendaController qui gère l'agenda mensuel du médecin.
 */
public interface RendezVousController {
    JPanel getView(UserPrincipal principal);
    
    /**
     * Récupère tous les rendez-vous (tous médecins)
     */
    List<RDVDTO> getAllRDV();
    
    /**
     * Récupère les rendez-vous d'un patient
     */
    List<RDVDTO> getRDVByPatient(Long patientId);
    
    /**
     * Planifie un nouveau RDV
     */
    RDVDTO planifierRDV(CreateRDVRequest request);
    
    /**
     * Annule un RDV
     */
    void annulerRDV(Long rdvId, String raison);
    
    /**
     * Met à jour le statut d'un RDV
     */
    RDVDTO updateStatutRDV(Long rdvId, StatutRDV nouveauStatut);
}

