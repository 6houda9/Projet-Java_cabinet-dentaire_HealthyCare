package ma.emsi.service.notificationService.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.users.Notification;
import ma.emsi.repository.api.NotificationRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.notificationService.api.NotificationService;

@Data
@AllArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final RepoFactory<NotificationRepo> notificationRepoFactory;

    @Override
    public Notification createNotification(Notification notification) {
        return Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            
            if (notification.getCreePar() == null || notification.getCreePar().isBlank()) {
                notification.setCreePar("SYSTEM");
            }
            if (notification.getModifiePar() == null || notification.getModifiePar().isBlank()) {
                notification.setModifiePar("SYSTEM");
            }
            if (notification.getLu() == null) {
                notification.setLu(false);
            }
            
            notificationRepo.create(notification);
            ConsoleLogger.info("Notification créée avec succès: id=" + notification.getId());
            
            return notification;
        });
    }

    @Override
    public List<Notification> findByUtilisateurId(Long utilisateurId) {
        return Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            return notificationRepo.findByUtilisateurId(utilisateurId);
        });
    }

    @Override
    public List<Notification> findNonLuesByUtilisateurId(Long utilisateurId) {
        return Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            return notificationRepo.findNonLuesByUtilisateurId(utilisateurId);
        });
    }

    @Override
    public void marquerCommeLue(Long notificationId) {
        Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            notificationRepo.marquerCommeLue(notificationId);
            ConsoleLogger.info("Notification marquée comme lue: id=" + notificationId);
            return null;
        });
    }

    @Override
    public void marquerToutesCommeLues(Long utilisateurId) {
        Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            notificationRepo.marquerToutesCommeLues(utilisateurId);
            ConsoleLogger.info("Toutes les notifications marquées comme lues pour utilisateur: id=" + utilisateurId);
            return null;
        });
    }

    @Override
    public int countNonLuesByUtilisateurId(Long utilisateurId) {
        return Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            return notificationRepo.countNonLuesByUtilisateurId(utilisateurId);
        });
    }

    @Override
    public void deleteNotification(Long notificationId) {
        Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            notificationRepo.deleteById(notificationId);
            ConsoleLogger.info("Notification supprimée: id=" + notificationId);
            return null;
        });
    }

    @Override
    public Notification findById(Long notificationId) {
        return Transaction.initTransaction(cnx -> {
            NotificationRepo notificationRepo = notificationRepoFactory.create(cnx);
            return notificationRepo.findById(notificationId);
        });
    }
}

