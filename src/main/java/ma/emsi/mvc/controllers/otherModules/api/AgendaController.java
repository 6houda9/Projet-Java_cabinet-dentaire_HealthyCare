package ma.emsi.mvc.controllers.otherModules.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.JPanel;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.agendaDtos.CreateRDVRequest;
import ma.emsi.mvc.dto.agendaDtos.RDVDTO;
import ma.emsi.entities.modules.agenda.AgendaMensuel;
import ma.emsi.entities.modules.agenda.RDV;
import ma.emsi.entities.modules.enums.Mois;
import ma.emsi.entities.modules.enums.StatutRDV;

public interface AgendaController {
    JPanel getView(UserPrincipal principal);
    
    /**
     * Crée ou récupère l'agenda d'un médecin pour un mois et une année
     */
    AgendaMensuel getOrCreateAgenda(Long medecinId, Mois mois, Integer annee);
    
    /**
     * Charge un agenda avec tous ses RDV
     */
    AgendaMensuel loadAgendaWithRDV(Long agendaId);
    
    /**
     * Planifie un nouveau RDV
     */
    RDVDTO planifierRDV(CreateRDVRequest request);
    
    /**
     * Met à jour le statut d'un RDV
     */
    RDVDTO updateStatutRDV(Long rdvId, StatutRDV nouveauStatut);
    
    /**
     * Annule un RDV
     */
    void annulerRDV(Long rdvId, String raison);
    
    /**
     * Trouve les RDV d'un médecin pour une date
     */
    List<RDVDTO> getRDVByMedecinAndDate(Long medecinId, LocalDate date);
    
    /**
     * Trouve les RDV d'un patient
     */
    List<RDVDTO> getRDVByPatient(Long patientId);
    
    /**
     * Vérifie si un créneau est disponible
     */
    boolean isCreneauDisponible(Long medecinId, LocalDate date, LocalTime heure);
    
    /**
     * Trouve les RDV à venir d'un médecin
     */
    List<RDVDTO> getRDVAVenir(Long medecinId);
}

