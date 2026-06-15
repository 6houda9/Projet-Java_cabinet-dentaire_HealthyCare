package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.InterventionMedecin;
import ma.emsi.repository.api.InterventionMedecinRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InterventionMedecinRepoImpl implements InterventionMedecinRepo {

    private Connection connection;

    @Override
    public List<InterventionMedecin> findAll() {
        String sql = "SELECT * FROM InterventionsMedecin ORDER BY id";
        List<InterventionMedecin> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapInterventionMedecin(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les interventions", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC INTERVENTION REPO SQL] " + sql);
        return out;
    }

    @Override
    public InterventionMedecin findById(Long id) {
        InterventionMedecin intervention = null;
        String sql = "SELECT * FROM InterventionsMedecin WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    intervention = RowMappers.mapInterventionMedecin(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'intervention par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC INTERVENTION REPO SQL] " + sql + " avec id=" + id);
        return intervention;
    }

    @Override
    public List<InterventionMedecin> findByConsultationId(Long consultationId) {
        String sql = "SELECT * FROM InterventionsMedecin WHERE consultation_id = ? ORDER BY id";
        List<InterventionMedecin> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapInterventionMedecin(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'interventions par consultationId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC INTERVENTION REPO SQL] " + sql + " avec consultationId=" + consultationId);
        return out;
    }

    @Override
    public List<InterventionMedecin> findByActeId(Long acteId) {
        String sql = "SELECT * FROM InterventionsMedecin WHERE acte_id = ? ORDER BY id";
        List<InterventionMedecin> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, acteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapInterventionMedecin(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'interventions par acteId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC INTERVENTION REPO SQL] " + sql + " avec acteId=" + acteId);
        return out;
    }

    @Override
    public void create(InterventionMedecin intervention) {
        String sql = """
            INSERT INTO InterventionsMedecin (consultation_id, acte_id, prixPatient, numDent, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (intervention.getConsultationId() != null) {
                ps.setLong(1, intervention.getConsultationId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (intervention.getActeId() != null) {
                ps.setLong(2, intervention.getActeId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (intervention.getPrixPatient() != null) {
                ps.setDouble(3, intervention.getPrixPatient());
            } else {
                ps.setNull(3, Types.DOUBLE);
            }
            
            if (intervention.getNumDent() != null) {
                ps.setInt(4, intervention.getNumDent());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            
            if (intervention.getDateCreation() != null) {
                ps.setDate(5, Date.valueOf(intervention.getDateCreation()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            
            ps.setString(6, intervention.getCreePar());
            ps.setString(7, intervention.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    intervention.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une intervention", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC INTERVENTION REPO SQL] " + sql);
    }

    @Override
    public void update(InterventionMedecin intervention) {
        String sql = """
            UPDATE InterventionsMedecin
            SET consultation_id = ?,
                acte_id = ?,
                prixPatient = ?,
                numDent = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (intervention.getConsultationId() != null) {
                ps.setLong(1, intervention.getConsultationId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (intervention.getActeId() != null) {
                ps.setLong(2, intervention.getActeId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (intervention.getPrixPatient() != null) {
                ps.setDouble(3, intervention.getPrixPatient());
            } else {
                ps.setNull(3, Types.DOUBLE);
            }
            
            if (intervention.getNumDent() != null) {
                ps.setInt(4, intervention.getNumDent());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            
            ps.setString(5, intervention.getModifiePar());
            ps.setLong(6, intervention.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une intervention", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC INTERVENTION REPO SQL] " + sql);
    }

    @Override
    public void delete(InterventionMedecin intervention) {
        if (intervention != null) {
            deleteById(intervention.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM InterventionsMedecin WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une intervention", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC INTERVENTION REPO SQL] " + sql);
    }
}

