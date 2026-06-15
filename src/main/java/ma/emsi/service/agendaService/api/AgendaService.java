package ma.emsi.service.agendaService.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import ma.emsi.entities.modules.agenda.AgendaMensuel;
import ma.emsi.entities.modules.agenda.RDV;
import ma.emsi.entities.modules.enums.Mois;
import ma.emsi.entities.modules.enums.StatutRDV;

public interface AgendaService {
    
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
    RDV planifierRDV(RDV rdv);
    
    /**
     * Met à jour le statut d'un RDV
     */
    RDV updateStatutRDV(Long rdvId, StatutRDV nouveauStatut);
    
    /**
     * Annule un RDV
     */
    void annulerRDV(Long rdvId, String raison);
    
    /**
     * Trouve les RDV d'un médecin pour une date
     */
    List<RDV> getRDVByMedecinAndDate(Long medecinId, LocalDate date);
    
    /**
     * Trouve les RDV d'un patient
     */
    List<RDV> getRDVByPatient(Long patientId);
    
    /**
     * Vérifie si un créneau est disponible
     */
    boolean isCreneauDisponible(Long medecinId, LocalDate date, LocalTime heure);
    
    /**
     * Trouve les RDV à venir d'un médecin
     */
    List<RDV> getRDVAVenir(Long medecinId);
}

