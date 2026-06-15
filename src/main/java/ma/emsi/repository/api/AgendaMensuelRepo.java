package ma.emsi.repository.api;

import java.time.LocalDate;
import java.util.List;
import ma.emsi.entities.modules.agenda.AgendaMensuel;
import ma.emsi.entities.modules.enums.Mois;
import ma.emsi.repository.api.common.CrudRepo;

public interface AgendaMensuelRepo extends CrudRepo<AgendaMensuel, Long> {
    
    /**
     * Trouve l'agenda d'un médecin pour un mois et une année donnés
     */
    AgendaMensuel findByMedecinIdAndMoisAndAnnee(Long medecinId, Mois mois, Integer annee);
    
    /**
     * Trouve tous les agendas d'un médecin
     */
    List<AgendaMensuel> findByMedecinId(Long medecinId);
    
    /**
     * Trouve l'agenda d'un médecin pour une année donnée
     */
    List<AgendaMensuel> findByMedecinIdAndAnnee(Long medecinId, Integer annee);
    
    /**
     * Vérifie si un agenda existe pour un médecin, mois et année
     */
    boolean existsByMedecinIdAndMoisAndAnnee(Long medecinId, Mois mois, Integer annee);
}

