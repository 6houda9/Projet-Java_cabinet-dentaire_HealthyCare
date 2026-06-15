package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.enums.StatutConsultation;
import ma.emsi.repository.api.ConsultationRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConsultationRepoImpl implements ConsultationRepo {

    private Connection connection;

    @Override
    public List<Consultation> findAll() {
        String sql = "SELECT * FROM Consultations ORDER BY dateConsultation DESC";
        List<Consultation> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapConsultation(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les consultations", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql);
        return out;
    }

    @Override
    public Consultation findById(Long id) {
        Consultation consultation = null;
        String sql = "SELECT * FROM Consultations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    consultation = RowMappers.mapConsultation(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de consultation par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql + " avec id=" + id);
        return consultation;
    }

    @Override
    public List<Consultation> findByDossierId(Long dossierId) {
        String sql = """
            SELECT c.*, 
                   u.nom AS medecin_nom, 
                   u.prenom AS medecin_prenom
            FROM Consultations c
            LEFT JOIN Medecins m ON c.medecin_id = m.id
            LEFT JOIN Staffs s ON m.id = s.id
            LEFT JOIN Utilisateurs u ON s.id = u.id
            WHERE c.dossier_medical_id = ? 
            ORDER BY c.dateConsultation DESC
            """;
        List<Consultation> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, dossierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapConsultationWithMedecin(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de consultations par dossierId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql + " avec dossierId=" + dossierId);
        return out;
    }

    @Override
    public List<Consultation> findByMedecinId(Long medecinId) {
        String sql = "SELECT * FROM Consultations WHERE medecin_id = ? ORDER BY dateConsultation DESC";
        List<Consultation> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapConsultation(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de consultations par medecinId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql + " avec medecinId=" + medecinId);
        return out;
    }

    @Override
    public void updateStatut(Long consultationId, StatutConsultation statut) {
        String sql = """
            UPDATE Consultations
            SET statut = ?,
                dateDerniereModification = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setLong(2, consultationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour du statut de consultation", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql + " avec consultationId=" + consultationId);
    }

    @Override
    public List<Consultation> findByStatut(StatutConsultation statut) {
        String sql = "SELECT * FROM Consultations WHERE statut = ? ORDER BY dateConsultation DESC";
        List<Consultation> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapConsultation(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de consultations par statut", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql + " avec statut=" + statut);
        return out;
    }

    @Override
    public void create(Consultation consultation) {
        String sql = """
            INSERT INTO Consultations (dossier_medical_id, medecin_id, dateConsultation, statut, observationMedecin, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (consultation.getDossierMedical() != null && consultation.getDossierMedical().getId() != null) {
                ps.setLong(1, consultation.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (consultation.getMedecin() != null && consultation.getMedecin().getId() != null) {
                ps.setLong(2, consultation.getMedecin().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (consultation.getDateConsultation() != null) {
                ps.setDate(3, Date.valueOf(consultation.getDateConsultation()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            if (consultation.getStatut() != null) {
                ps.setString(4, consultation.getStatut().name());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            
            ps.setString(5, consultation.getObservationMedecin());
            
            if (consultation.getDateCreation() != null) {
                ps.setDate(6, Date.valueOf(consultation.getDateCreation()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            ps.setString(7, consultation.getCreePar());
            ps.setString(8, consultation.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    consultation.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une consultation", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql);
    }

    @Override
    public void update(Consultation consultation) {
        String sql = """
            UPDATE Consultations
            SET dossier_medical_id = ?,
                medecin_id = ?,
                dateConsultation = ?,
                statut = ?,
                observationMedecin = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (consultation.getDossierMedical() != null && consultation.getDossierMedical().getId() != null) {
                ps.setLong(1, consultation.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (consultation.getMedecin() != null && consultation.getMedecin().getId() != null) {
                ps.setLong(2, consultation.getMedecin().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (consultation.getDateConsultation() != null) {
                ps.setDate(3, Date.valueOf(consultation.getDateConsultation()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            if (consultation.getStatut() != null) {
                ps.setString(4, consultation.getStatut().name());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            
            ps.setString(5, consultation.getObservationMedecin());
            ps.setString(6, consultation.getModifiePar());
            ps.setLong(7, consultation.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une consultation", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql);
    }

    @Override
    public void delete(Consultation consultation) {
        if (consultation != null) {
            deleteById(consultation.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Consultations WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une consultation", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CONSULTATION REPO SQL] " + sql);
    }
}

