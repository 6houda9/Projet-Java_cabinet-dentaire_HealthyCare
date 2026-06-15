package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.Ordonnance;
import ma.emsi.repository.api.OrdonnanceRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdonnanceRepoImpl implements OrdonnanceRepo {

    private Connection connection;

    @Override
    public List<Ordonnance> findAll() {
        String sql = "SELECT * FROM Ordonnances ORDER BY date DESC";
        List<Ordonnance> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapOrdonnance(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les ordonnances", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ORDONNANCE REPO SQL] " + sql);
        return out;
    }

    @Override
    public Ordonnance findById(Long id) {
        Ordonnance ordonnance = null;
        String sql = "SELECT * FROM Ordonnances WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ordonnance = RowMappers.mapOrdonnance(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'ordonnance par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ORDONNANCE REPO SQL] " + sql + " avec id=" + id);
        return ordonnance;
    }

    @Override
    public List<Ordonnance> findByDossierId(Long dossierId) {
        String sql = """
            SELECT o.id, o.dossier_medical_id, o.medecin_id, o.date, 
                   o.dateCreation, o.dateDerniereModification, o.creePar, o.modifiePar,
                   u.nom AS medecin_nom, 
                   u.prenom AS medecin_prenom
            FROM Ordonnances o
            LEFT JOIN Medecins m ON o.medecin_id = m.id
            LEFT JOIN Staffs s ON m.id = s.id
            LEFT JOIN Utilisateurs u ON s.id = u.id
            WHERE o.dossier_medical_id = ? 
            ORDER BY o.date DESC
            """;
        List<Ordonnance> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, dossierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapOrdonnanceWithMedecin(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'ordonnances par dossierId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ORDONNANCE REPO SQL] " + sql + " avec dossierId=" + dossierId);
        return out;
    }

    @Override
    public List<Ordonnance> findByMedecinId(Long medecinId) {
        String sql = "SELECT * FROM Ordonnances WHERE medecin_id = ? ORDER BY date DESC";
        List<Ordonnance> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapOrdonnance(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'ordonnances par medecinId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ORDONNANCE REPO SQL] " + sql + " avec medecinId=" + medecinId);
        return out;
    }

    @Override
    public void create(Ordonnance ordonnance) {
        String sql = """
            INSERT INTO Ordonnances (dossier_medical_id, medecin_id, date, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (ordonnance.getDossierMedical() != null && ordonnance.getDossierMedical().getId() != null) {
                ps.setLong(1, ordonnance.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (ordonnance.getMedecin() != null && ordonnance.getMedecin().getId() != null) {
                ps.setLong(2, ordonnance.getMedecin().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (ordonnance.getDate() != null) {
                ps.setDate(3, Date.valueOf(ordonnance.getDate()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            if (ordonnance.getDateCreation() != null) {
                ps.setDate(4, Date.valueOf(ordonnance.getDateCreation()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            
            ps.setString(5, ordonnance.getCreePar());
            ps.setString(6, ordonnance.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ordonnance.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une ordonnance", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ORDONNANCE REPO SQL] " + sql);
    }

    @Override
    public void update(Ordonnance ordonnance) {
        String sql = """
            UPDATE Ordonnances
            SET dossier_medical_id = ?,
                medecin_id = ?,
                date = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (ordonnance.getDossierMedical() != null && ordonnance.getDossierMedical().getId() != null) {
                ps.setLong(1, ordonnance.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (ordonnance.getMedecin() != null && ordonnance.getMedecin().getId() != null) {
                ps.setLong(2, ordonnance.getMedecin().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (ordonnance.getDate() != null) {
                ps.setDate(3, Date.valueOf(ordonnance.getDate()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            ps.setString(4, ordonnance.getModifiePar());
            ps.setLong(5, ordonnance.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une ordonnance", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ORDONNANCE REPO SQL] " + sql);
    }

    @Override
    public void delete(Ordonnance ordonnance) {
        if (ordonnance != null) {
            deleteById(ordonnance.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Ordonnances WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une ordonnance", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ORDONNANCE REPO SQL] " + sql);
    }
}

