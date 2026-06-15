package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.Prescription;
import ma.emsi.repository.api.PrescriptionRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionRepoImpl implements PrescriptionRepo {

    private Connection connection;

    @Override
    public List<Prescription> findAll() {
        String sql = "SELECT * FROM Prescriptions ORDER BY id";
        List<Prescription> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapPrescription(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les prescriptions", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PRESCRIPTION REPO SQL] " + sql);
        return out;
    }

    @Override
    public Prescription findById(Long id) {
        Prescription prescription = null;
        String sql = "SELECT * FROM Prescriptions WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    prescription = RowMappers.mapPrescription(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de prescription par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PRESCRIPTION REPO SQL] " + sql + " avec id=" + id);
        return prescription;
    }

    @Override
    public List<Prescription> findByOrdonnanceId(Long ordonnanceId) {
        String sql = "SELECT * FROM Prescriptions WHERE ordonnance_id = ? ORDER BY id";
        List<Prescription> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, ordonnanceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapPrescription(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de prescriptions par ordonnanceId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PRESCRIPTION REPO SQL] " + sql + " avec ordonnanceId=" + ordonnanceId);
        return out;
    }

    @Override
    public List<Prescription> findByMedicamentId(Long medicamentId) {
        String sql = "SELECT * FROM Prescriptions WHERE medicament_id = ? ORDER BY id";
        List<Prescription> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medicamentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapPrescription(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de prescriptions par medicamentId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PRESCRIPTION REPO SQL] " + sql + " avec medicamentId=" + medicamentId);
        return out;
    }

    @Override
    public void create(Prescription prescription) {
        String sql = """
            INSERT INTO Prescriptions (ordonnance_id, medicament_id, quantite, frequence, dureeEnJours, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (prescription.getOrdonnance() != null && prescription.getOrdonnance().getId() != null) {
                ps.setLong(1, prescription.getOrdonnance().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (prescription.getMedicament() != null && prescription.getMedicament().getId() != null) {
                ps.setLong(2, prescription.getMedicament().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (prescription.getQuantite() != null) {
                ps.setInt(3, prescription.getQuantite());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            
            ps.setString(4, prescription.getFrequence());
            
            if (prescription.getDureeEnJours() != null) {
                ps.setInt(5, prescription.getDureeEnJours());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            if (prescription.getDateCreation() != null) {
                ps.setDate(6, Date.valueOf(prescription.getDateCreation()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            ps.setString(7, prescription.getCreePar());
            ps.setString(8, prescription.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    prescription.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une prescription", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PRESCRIPTION REPO SQL] " + sql);
    }

    @Override
    public void update(Prescription prescription) {
        String sql = """
            UPDATE Prescriptions
            SET ordonnance_id = ?,
                medicament_id = ?,
                quantite = ?,
                frequence = ?,
                dureeEnJours = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (prescription.getOrdonnance() != null && prescription.getOrdonnance().getId() != null) {
                ps.setLong(1, prescription.getOrdonnance().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (prescription.getMedicament() != null && prescription.getMedicament().getId() != null) {
                ps.setLong(2, prescription.getMedicament().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (prescription.getQuantite() != null) {
                ps.setInt(3, prescription.getQuantite());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            
            ps.setString(4, prescription.getFrequence());
            
            if (prescription.getDureeEnJours() != null) {
                ps.setInt(5, prescription.getDureeEnJours());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            ps.setString(6, prescription.getModifiePar());
            ps.setLong(7, prescription.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une prescription", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PRESCRIPTION REPO SQL] " + sql);
    }

    @Override
    public void delete(Prescription prescription) {
        if (prescription != null) {
            deleteById(prescription.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Prescriptions WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une prescription", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PRESCRIPTION REPO SQL] " + sql);
    }
}

