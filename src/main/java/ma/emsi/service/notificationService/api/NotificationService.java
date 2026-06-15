package ma.emsi.service.notificationService.api;

import java.util.List;
import ma.emsi.entities.modules.users.Notification;

public interface NotificationService {
    
    /**
     * Crée une nouvelle notification
     */
    Notification createNotification(Notification notification);
    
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
    
    /**
     * Supprime une notification
     */
    void deleteNotification(Long notificationId);
    
    /**
     * Trouve une notification par son ID
     */
    Notification findById(Long notificationId);
}

