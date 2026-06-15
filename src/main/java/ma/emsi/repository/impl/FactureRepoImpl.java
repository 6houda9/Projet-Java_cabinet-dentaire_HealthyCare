package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.Facture;
import ma.emsi.entities.modules.enums.StatutFacture;
import ma.emsi.repository.api.FactureRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FactureRepoImpl implements FactureRepo {

    private Connection connection;

    @Override
    public List<Facture> findAll() {
        String sql = """
            SELECT f.*, 
                   CONCAT(p.nom, ' ', p.prenom) as patient_nom
            FROM Factures f
            LEFT JOIN SituationsFinancieres sf ON f.situation_financiere_id = sf.id
            LEFT JOIN DossiersMedicaux dm ON sf.dossier_medical_id = dm.id
            LEFT JOIN Patients p ON dm.patient_id = p.id
            ORDER BY f.dateFacture DESC
            """;
        List<Facture> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapFactureWithPatient(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les factures", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql);
        return out;
    }

    @Override
    public Facture findById(Long id) {
        Facture facture = null;
        String sql = "SELECT * FROM Factures WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    facture = RowMappers.mapFacture(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de facture par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql + " avec id=" + id);
        return facture;
    }

    @Override
    public List<Facture> findBySituationId(Long situationId) {
        String sql = "SELECT * FROM Factures WHERE situation_financiere_id = ? ORDER BY dateFacture DESC";
        List<Facture> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, situationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapFacture(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de factures par situationId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql + " avec situationId=" + situationId);
        return out;
    }

    @Override
    public void updatePayment(Long factureId, Double montant) {
        String sql = """
            UPDATE Factures
            SET totalePaye = ?,
                reste = totaleFacture - ?,
                dateDerniereModification = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, montant);
            ps.setDouble(2, montant);
            ps.setLong(3, factureId);
            ps.executeUpdate();
            
            // Mettre à jour le statut automatiquement
            String updateStatutSql = """
                UPDATE Factures
                SET statut = CASE
                    WHEN totalePaye >= totaleFacture THEN 'PAYEE'
                    WHEN totalePaye > 0 THEN 'PARTIELLEMENT_PAYEE'
                    ELSE 'EN_ATTENTE'
                END
                WHERE id = ?
                """;
            try (PreparedStatement psStatut = connection.prepareStatement(updateStatutSql)) {
                psStatut.setLong(1, factureId);
                psStatut.executeUpdate();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour du paiement de facture", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql + " avec factureId=" + factureId);
    }

    @Override
    public List<Facture> findByStatut(StatutFacture statut) {
        String sql = "SELECT * FROM Factures WHERE statut = ? ORDER BY dateFacture DESC";
        List<Facture> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapFacture(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de factures par statut", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql + " avec statut=" + statut);
        return out;
    }

    @Override
    public void create(Facture facture) {
        // Calculer le reste avant insertion
        if (facture.getTotaleFacture() != null && facture.getTotalePaye() != null) {
            facture.calculerReste();
        }
        
        String sql = """
            INSERT INTO Factures (situation_financiere_id, totaleFacture, totalePaye, reste, statut, dateFacture, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (facture.getSituationFinanciere() != null && facture.getSituationFinanciere().getId() != null) {
                ps.setLong(1, facture.getSituationFinanciere().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (facture.getTotaleFacture() != null) {
                ps.setDouble(2, facture.getTotaleFacture());
            } else {
                ps.setNull(2, Types.DOUBLE);
            }
            
            if (facture.getTotalePaye() != null) {
                ps.setDouble(3, facture.getTotalePaye());
            } else {
                ps.setDouble(3, 0.0);
            }
            
            if (facture.getReste() != null) {
                ps.setDouble(4, facture.getReste());
            } else if (facture.getTotaleFacture() != null) {
                ps.setDouble(4, facture.getTotaleFacture());
            } else {
                ps.setNull(4, Types.DOUBLE);
            }
            
            if (facture.getStatut() != null) {
                ps.setString(5, facture.getStatut().name());
            } else {
                ps.setString(5, StatutFacture.EN_ATTENTE.name());
            }
            
            if (facture.getDateFacture() != null) {
                ps.setTimestamp(6, Timestamp.valueOf(facture.getDateFacture()));
            } else {
                ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
            }
            
            if (facture.getDateCreation() != null) {
                ps.setDate(7, Date.valueOf(facture.getDateCreation()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            
            ps.setString(8, facture.getCreePar());
            ps.setString(9, facture.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    facture.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une facture", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql);
    }

    @Override
    public void update(Facture facture) {
        // Recalculer le reste
        facture.calculerReste();
        
        // Mettre à jour automatiquement le statut selon totalePaye vs totaleFacture
        if (facture.getTotalePaye() != null && facture.getTotaleFacture() != null) {
            if (facture.getTotalePaye() >= facture.getTotaleFacture()) {
                facture.setStatut(StatutFacture.PAYEE);
            } else if (facture.getTotalePaye() > 0) {
                facture.setStatut(StatutFacture.PARTIELLEMENT_PAYEE);
            } else {
                facture.setStatut(StatutFacture.EN_ATTENTE);
            }
        } else if (facture.getStatut() == null) {
            facture.setStatut(StatutFacture.EN_ATTENTE);
        }
        
        String sql = """
            UPDATE Factures
            SET situation_financiere_id = ?,
                totaleFacture = ?,
                totalePaye = ?,
                reste = ?,
                statut = ?,
                dateFacture = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (facture.getSituationFinanciere() != null && facture.getSituationFinanciere().getId() != null) {
                ps.setLong(1, facture.getSituationFinanciere().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (facture.getTotaleFacture() != null) {
                ps.setDouble(2, facture.getTotaleFacture());
            } else {
                ps.setNull(2, Types.DOUBLE);
            }
            
            if (facture.getTotalePaye() != null) {
                ps.setDouble(3, facture.getTotalePaye());
            } else {
                ps.setDouble(3, 0.0);
            }
            
            if (facture.getReste() != null) {
                ps.setDouble(4, facture.getReste());
            } else {
                ps.setNull(4, Types.DOUBLE);
            }
            
            if (facture.getStatut() != null) {
                ps.setString(5, facture.getStatut().name());
            } else {
                ps.setString(5, StatutFacture.EN_ATTENTE.name());
            }
            
            if (facture.getDateFacture() != null) {
                ps.setTimestamp(6, Timestamp.valueOf(facture.getDateFacture()));
            } else {
                ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
            }
            
            ps.setString(7, facture.getModifiePar());
            ps.setLong(8, facture.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une facture", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql);
    }

    @Override
    public void delete(Facture facture) {
        if (facture != null) {
            deleteById(facture.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Factures WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une facture", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC FACTURE REPO SQL] " + sql);
    }
}

