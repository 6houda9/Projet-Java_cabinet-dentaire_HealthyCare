package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.users.Notification;
import ma.emsi.repository.api.NotificationRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationRepoImpl implements NotificationRepo {

    private Connection connection;

    @Override
    public List<Notification> findAll() {
        String sql = "SELECT * FROM Notifications ORDER BY dateCreation DESC, id DESC";
        List<Notification> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapNotification(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les notifications", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql);
        return out;
    }

    @Override
    public Notification findById(Long id) {
        Notification notification = null;
        String sql = "SELECT * FROM Notifications WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    notification = RowMappers.mapNotification(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de notification par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql + " avec id=" + id);
        return notification;
    }

    @Override
    public void create(Notification notification) {
        String sql = """
            INSERT INTO Notifications (utilisateur_id, type, titre, message, lu, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (notification.getUtilisateur() != null && notification.getUtilisateur().getId() != null) {
                ps.setLong(1, notification.getUtilisateur().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            ps.setString(2, notification.getType());
            ps.setString(3, notification.getTitre());
            ps.setString(4, notification.getMessage());
            ps.setBoolean(5, notification.getLu() != null ? notification.getLu() : false);
            
            if (notification.getDateCreation() != null) {
                ps.setDate(6, Date.valueOf(notification.getDateCreation()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            ps.setString(7, notification.getCreePar());
            ps.setString(8, notification.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    notification.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une notification", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql);
    }

    @Override
    public void update(Notification notification) {
        String sql = """
            UPDATE Notifications
            SET utilisateur_id = ?,
                type = ?,
                titre = ?,
                message = ?,
                lu = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (notification.getUtilisateur() != null && notification.getUtilisateur().getId() != null) {
                ps.setLong(1, notification.getUtilisateur().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            ps.setString(2, notification.getType());
            ps.setString(3, notification.getTitre());
            ps.setString(4, notification.getMessage());
            ps.setBoolean(5, notification.getLu() != null ? notification.getLu() : false);
            ps.setString(6, notification.getModifiePar());
            ps.setLong(7, notification.getId());
            
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new IllegalStateException("Aucune notification trouvée avec id=" + notification.getId());
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une notification", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql);
    }

    @Override
    public void delete(Notification notification) {
        if (notification != null) {
            deleteById(notification.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Notifications WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            int deleted = ps.executeUpdate();
            if (deleted == 0) {
                throw new IllegalStateException("Aucune notification trouvée avec id=" + id);
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une notification", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql + " avec id=" + id);
    }

    @Override
    public List<Notification> findByUtilisateurId(Long utilisateurId) {
        String sql = "SELECT * FROM Notifications WHERE utilisateur_id = ? ORDER BY dateCreation DESC, id DESC";
        List<Notification> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapNotification(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de notifications par utilisateur", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql + " avec utilisateurId=" + utilisateurId);
        return out;
    }

    @Override
    public List<Notification> findNonLuesByUtilisateurId(Long utilisateurId) {
        String sql = "SELECT * FROM Notifications WHERE utilisateur_id = ? AND (lu = FALSE OR lu IS NULL) ORDER BY dateCreation DESC, id DESC";
        List<Notification> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapNotification(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de notifications non lues", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql + " avec utilisateurId=" + utilisateurId);
        return out;
    }

    @Override
    public void marquerCommeLue(Long notificationId) {
        String sql = "UPDATE Notifications SET lu = TRUE, dateDerniereModification = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, notificationId);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new IllegalStateException("Aucune notification trouvée avec id=" + notificationId);
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors du marquage de notification comme lue", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql + " avec id=" + notificationId);
    }

    @Override
    public void marquerToutesCommeLues(Long utilisateurId) {
        String sql = "UPDATE Notifications SET lu = TRUE, dateDerniereModification = CURRENT_TIMESTAMP WHERE utilisateur_id = ? AND (lu = FALSE OR lu IS NULL)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors du marquage de toutes les notifications comme lues", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql + " avec utilisateurId=" + utilisateurId);
    }

    @Override
    public int countNonLuesByUtilisateurId(Long utilisateurId) {
        String sql = "SELECT COUNT(*) FROM Notifications WHERE utilisateur_id = ? AND (lu = FALSE OR lu IS NULL)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors du comptage des notifications non lues", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC NOTIFICATION REPO SQL] " + sql + " avec utilisateurId=" + utilisateurId);
        return 0;
    }
}

