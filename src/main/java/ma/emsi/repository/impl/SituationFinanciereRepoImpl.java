package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.SituationFinanciere;
import ma.emsi.repository.api.SituationFinanciereRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SituationFinanciereRepoImpl implements SituationFinanciereRepo {

    private Connection connection;

    @Override
    public List<SituationFinanciere> findAll() {
        String sql = "SELECT * FROM SituationsFinancieres ORDER BY id";
        List<SituationFinanciere> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapSituationFinanciere(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les situations financières", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC SITUATION FINANCIERE REPO SQL] " + sql);
        return out;
    }

    @Override
    public SituationFinanciere findById(Long id) {
        SituationFinanciere situation = null;
        String sql = "SELECT * FROM SituationsFinancieres WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    situation = RowMappers.mapSituationFinanciere(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de situation financière par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC SITUATION FINANCIERE REPO SQL] " + sql + " avec id=" + id);
        return situation;
    }

    @Override
    public SituationFinanciere findByDossierId(Long dossierId) {
        SituationFinanciere situation = null;
        String sql = "SELECT * FROM SituationsFinancieres WHERE dossier_medical_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, dossierId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    situation = RowMappers.mapSituationFinanciere(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de situation financière par dossierId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC SITUATION FINANCIERE REPO SQL] " + sql + " avec dossierId=" + dossierId);
        return situation;
    }

    @Override
    public void updateTotals(Long situationId, Double totaleDesActes, Double totalePaye) {
        // Calculer le reste et déterminer le statut automatiquement
        double totalActes = totaleDesActes != null ? totaleDesActes : 0.0;
        double totalPaye = totalePaye != null ? totalePaye : 0.0;
        double reste = totalActes - totalPaye;
        
        // Déterminer le statut automatiquement
        ma.emsi.entities.modules.enums.StatutSituationFinanciere statut;
        if (reste <= 0) {
            statut = ma.emsi.entities.modules.enums.StatutSituationFinanciere.SOLDE;
        } else if (totalPaye == 0) {
            statut = ma.emsi.entities.modules.enums.StatutSituationFinanciere.IMPAYE;
        } else if (totalPaye > 0 && reste > 0) {
            statut = ma.emsi.entities.modules.enums.StatutSituationFinanciere.PARTIELLEMENT_PAYE;
        } else {
            statut = ma.emsi.entities.modules.enums.StatutSituationFinanciere.EN_ATTENTE;
        }
        
        String sql = """
            UPDATE SituationsFinancieres
            SET totaleDesActes = ?,
                totalePaye = ?,
                statut = ?,
                dateDerniereModification = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (totaleDesActes != null) {
                ps.setDouble(1, totaleDesActes);
            } else {
                ps.setNull(1, Types.DOUBLE);
            }
            
            if (totalePaye != null) {
                ps.setDouble(2, totalePaye);
            } else {
                ps.setDouble(2, 0.0);
            }
            
            ps.setString(3, statut.name());
            ps.setLong(4, situationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour des totaux de situation financière", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC SITUATION FINANCIERE REPO SQL] " + sql + " avec situationId=" + situationId + ", statut=" + statut);
    }

    @Override
    public void create(SituationFinanciere situation) {
        String sql = """
            INSERT INTO SituationsFinancieres (dossier_medical_id, totaleDesActes, totalePaye, credit, statut, enPromo, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (situation.getDossierMedical() != null && situation.getDossierMedical().getId() != null) {
                ps.setLong(1, situation.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (situation.getTotaleDesActes() != null) {
                ps.setDouble(2, situation.getTotaleDesActes());
            } else {
                ps.setDouble(2, 0.0);
            }
            
            if (situation.getTotalePaye() != null) {
                ps.setDouble(3, situation.getTotalePaye());
            } else {
                ps.setDouble(3, 0.0);
            }
            
            if (situation.getCredit() != null) {
                ps.setDouble(4, situation.getCredit());
            } else {
                ps.setDouble(4, 0.0);
            }
            
            // Le statut ne peut pas être NULL dans la base de données
            if (situation.getStatut() != null) {
                ps.setString(5, situation.getStatut().name());
            } else {
                // Valeur par défaut si statut est null (colonne NOT NULL)
                ps.setString(5, ma.emsi.entities.modules.enums.StatutSituationFinanciere.EN_ATTENTE.name());
            }
            
            ps.setBoolean(6, situation.isEnPromo());
            
            if (situation.getDateCreation() != null) {
                ps.setDate(7, Date.valueOf(situation.getDateCreation()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            
            ps.setString(8, situation.getCreePar());
            ps.setString(9, situation.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    situation.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une situation financière", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC SITUATION FINANCIERE REPO SQL] " + sql);
    }

    @Override
    public void update(SituationFinanciere situation) {
        String sql = """
            UPDATE SituationsFinancieres
            SET dossier_medical_id = ?,
                totaleDesActes = ?,
                totalePaye = ?,
                credit = ?,
                statut = ?,
                enPromo = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (situation.getDossierMedical() != null && situation.getDossierMedical().getId() != null) {
                ps.setLong(1, situation.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (situation.getTotaleDesActes() != null) {
                ps.setDouble(2, situation.getTotaleDesActes());
            } else {
                ps.setNull(2, Types.DOUBLE);
            }
            
            if (situation.getTotalePaye() != null) {
                ps.setDouble(3, situation.getTotalePaye());
            } else {
                ps.setDouble(3, 0.0);
            }
            
            if (situation.getCredit() != null) {
                ps.setDouble(4, situation.getCredit());
            } else {
                ps.setDouble(4, 0.0);
            }
            
            if (situation.getStatut() != null) {
                ps.setString(5, situation.getStatut().name());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            
            ps.setBoolean(6, situation.isEnPromo());
            ps.setString(7, situation.getModifiePar());
            ps.setLong(8, situation.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une situation financière", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC SITUATION FINANCIERE REPO SQL] " + sql);
    }

    @Override
    public void delete(SituationFinanciere situation) {
        if (situation != null) {
            deleteById(situation.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM SituationsFinancieres WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une situation financière", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC SITUATION FINANCIERE REPO SQL] " + sql);
    }
}

