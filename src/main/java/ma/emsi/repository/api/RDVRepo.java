package ma.emsi.repository.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import ma.emsi.entities.modules.agenda.RDV;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.repository.api.common.CrudRepo;

public interface RDVRepo extends CrudRepo<RDV, Long> {
    
    /**
     * Trouve tous les RDV d'un agenda mensuel
     */
    List<RDV> findByAgendaMensuelId(Long agendaMensuelId);
    
    /**
     * Trouve les RDV d'un patient
     */
    List<RDV> findByPatientId(Long patientId);
    
    /**
     * Trouve les RDV d'un médecin
     */
    List<RDV> findByMedecinId(Long medecinId);
    
    /**
     * Trouve les RDV d'un médecin pour une date donnée
     */
    List<RDV> findByMedecinIdAndDate(Long medecinId, LocalDate date);
    
    /**
     * Trouve les RDV par statut
     */
    List<RDV> findByStatut(StatutRDV statut);
    
    /**
     * Trouve les RDV d'un médecin par statut
     */
    List<RDV> findByMedecinIdAndStatut(Long medecinId, StatutRDV statut);
    
    /**
     * Vérifie si un créneau est disponible (pas de conflit)
     */
    boolean isCreneauDisponible(Long medecinId, LocalDate date, LocalTime heure);
    
    /**
     * Trouve les RDV dans une période
     */
    List<RDV> findByMedecinIdAndDateBetween(Long medecinId, LocalDate start, LocalDate end);
}

