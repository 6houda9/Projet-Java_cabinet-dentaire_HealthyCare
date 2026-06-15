package ma.emsi.repository.impl;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.cabinet.Revenues;
import ma.emsi.repository.api.RevenuesRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RevenuesRepoImpl implements RevenuesRepo {

    private Connection connection;

    @Override
    public List<Revenues> findAll() {
        String sql = "SELECT * FROM Revenues ORDER BY date DESC";
        List<Revenues> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapRevenues(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les revenus", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql);
        return out;
    }

    @Override
    public Revenues findById(Long id) {
        Revenues revenues = null;
        String sql = "SELECT * FROM Revenues WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    revenues = RowMappers.mapRevenues(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de revenu par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql + " avec id=" + id);
        return revenues;
    }

    @Override
    public void create(Revenues revenues) {
        String sql = """
            INSERT INTO Revenues (cabinet_id, titre, description, montant, date, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, revenues.getCabinet().getId());
            ps.setString(2, revenues.getTitre());
            ps.setString(3, revenues.getDescription());
            ps.setDouble(4, revenues.getMontant());
            ps.setTimestamp(5, Timestamp.valueOf(revenues.getDate()));
            
            if (revenues.getDateCreation() != null) {
                ps.setDate(6, Date.valueOf(revenues.getDateCreation()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            ps.setString(7, revenues.getCreePar());
            ps.setString(8, revenues.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    revenues.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un revenu", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql);
    }

    @Override
    public void update(Revenues revenues) {
        String sql = """
            UPDATE Revenues
            SET cabinet_id = ?, titre = ?, description = ?, montant = ?, date = ?,
                dateDerniereModification = CURRENT_TIMESTAMP, modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, revenues.getCabinet().getId());
            ps.setString(2, revenues.getTitre());
            ps.setString(3, revenues.getDescription());
            ps.setDouble(4, revenues.getMontant());
            ps.setTimestamp(5, Timestamp.valueOf(revenues.getDate()));
            ps.setString(6, revenues.getModifiePar());
            ps.setLong(7, revenues.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un revenu", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql);
    }

    @Override
    public void delete(Revenues revenues) {
        if (revenues != null) {
            deleteById(revenues.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Revenues WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un revenu", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql);
    }

    @Override
    public List<Revenues> findByCabinetId(Long cabinetId) {
        String sql = "SELECT * FROM Revenues WHERE cabinet_id = ? ORDER BY date DESC";
        List<Revenues> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRevenues(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de revenus par cabinetId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql + " avec cabinetId=" + cabinetId);
        return out;
    }

    @Override
    public List<Revenues> findByCabinetIdAndDateBetween(Long cabinetId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT * FROM Revenues WHERE cabinet_id = ? AND date BETWEEN ? AND ? ORDER BY date DESC";
        List<Revenues> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            ps.setTimestamp(2, Timestamp.valueOf(start));
            ps.setTimestamp(3, Timestamp.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRevenues(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de revenus par période", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql);
        return out;
    }

    @Override
    public Double sumByCabinetId(Long cabinetId) {
        String sql = "SELECT SUM(montant) as total FROM Revenues WHERE cabinet_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Double total = rs.getDouble("total");
                    return rs.wasNull() ? 0.0 : total;
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors du calcul du total des revenus", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC REVENUES REPO SQL] " + sql);
        return 0.0;
    }
}

