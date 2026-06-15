package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;
import ma.emsi.repository.api.DossierMedicalRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DossierMedicalRepoImpl implements DossierMedicalRepo {

    private Connection connection;

    @Override
    public List<DossierMedical> findAll() {
        String sql = "SELECT * FROM DossiersMedicaux ORDER BY id";
        List<DossierMedical> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapDossierMedical(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les dossiers médicaux", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC DOSSIER MEDICAL REPO SQL] " + sql);
        return out;
    }

    @Override
    public DossierMedical findById(Long id) {
        DossierMedical dossier = null;
        String sql = "SELECT * FROM DossiersMedicaux WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dossier = RowMappers.mapDossierMedical(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de dossier médical par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC DOSSIER MEDICAL REPO SQL] " + sql + " avec id=" + id);
        return dossier;
    }

    @Override
    public DossierMedical findByPatientId(Long patientId) {
        DossierMedical dossier = null;
        String sql = "SELECT * FROM DossiersMedicaux WHERE patient_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dossier = RowMappers.mapDossierMedical(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de dossier médical par patientId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC DOSSIER MEDICAL REPO SQL] " + sql + " avec patientId=" + patientId);
        return dossier;
    }

    @Override
    public DossierMedical loadComplete(Long dossierId) {
        // Charge le dossier avec toutes ses relations
        DossierMedical dossier = findById(dossierId);
        if (dossier == null) return null;
        
        // Les relations seront chargées par les services ou par des méthodes spécifiques
        // Pour l'instant, on retourne juste le dossier de base
        // TODO: Charger consultations, ordonnances, certificats, situation financière
        return dossier;
    }

    @Override
    public boolean existsByPatientId(Long patientId) {
        String sql = "SELECT 1 FROM DossiersMedicaux WHERE patient_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence de dossier médical", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void create(DossierMedical dossier) {
        String sql = """
            INSERT INTO DossiersMedicaux (patient_id, dateCreation, creePar, modifiePar)
            VALUES (?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (dossier.getPatient() != null && dossier.getPatient().getId() != null) {
                ps.setLong(1, dossier.getPatient().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (dossier.getDateCreation() != null) {
                ps.setDate(2, Date.valueOf(dossier.getDateCreation()));
            } else {
                ps.setNull(2, Types.DATE);
            }
            
            ps.setString(3, dossier.getCreePar());
            ps.setString(4, dossier.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    dossier.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un dossier médical", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC DOSSIER MEDICAL REPO SQL] " + sql);
    }

    @Override
    public void update(DossierMedical dossier) {
        String sql = """
            UPDATE DossiersMedicaux
            SET patient_id = ?,
                dateCreation = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (dossier.getPatient() != null && dossier.getPatient().getId() != null) {
                ps.setLong(1, dossier.getPatient().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (dossier.getDateCreation() != null) {
                ps.setDate(2, Date.valueOf(dossier.getDateCreation()));
            } else {
                ps.setNull(2, Types.DATE);
            }
            
            ps.setString(3, dossier.getModifiePar());
            ps.setLong(4, dossier.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un dossier médical", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC DOSSIER MEDICAL REPO SQL] " + sql);
    }

    @Override
    public void delete(DossierMedical dossier) {
        if (dossier != null) {
            deleteById(dossier.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM DossiersMedicaux WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un dossier médical", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC DOSSIER MEDICAL REPO SQL] " + sql);
    }
}

