package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.users.Notification;
import ma.emsi.repository.api.common.CrudRepo;

public interface NotificationRepo extends CrudRepo<Notification, Long> {
    
    /**
     * Trouve toutes les notifications d'un utilisateur
     */
    List<Notification> findByUtilisateurId(Long utilisateurId);
    
    /**
     * Trouve les notifications non lues d'un utilisateur
     */
    List<Notification> findNonLuesByUtilisateurId(Long utilisateurId);
    
    /**
     * Marque une notification comme lue
     */
    void marquerCommeLue(Long notificationId);
    
    /**
     * Marque toutes les notifications d'un utilisateur comme lues
     */
    void marquerToutesCommeLues(Long utilisateurId);
    
    /**
     * Compte les notifications non lues d'un utilisateur
     */
    int countNonLuesByUtilisateurId(Long utilisateurId);
}

