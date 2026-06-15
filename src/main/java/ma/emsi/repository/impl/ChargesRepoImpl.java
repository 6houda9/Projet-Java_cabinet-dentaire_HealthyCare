package ma.emsi.repository.impl;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.cabinet.Charges;
import ma.emsi.repository.api.ChargesRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChargesRepoImpl implements ChargesRepo {

    private Connection connection;

    @Override
    public List<Charges> findAll() {
        String sql = "SELECT * FROM Charges ORDER BY date DESC";
        List<Charges> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapCharges(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les charges", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql);
        return out;
    }

    @Override
    public Charges findById(Long id) {
        Charges charges = null;
        String sql = "SELECT * FROM Charges WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    charges = RowMappers.mapCharges(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de charge par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql + " avec id=" + id);
        return charges;
    }

    @Override
    public void create(Charges charges) {
        String sql = """
            INSERT INTO Charges (cabinet_id, titre, description, montant, date, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, charges.getCabinet().getId());
            ps.setString(2, charges.getTitre());
            ps.setString(3, charges.getDescription());
            ps.setDouble(4, charges.getMontant());
            ps.setTimestamp(5, Timestamp.valueOf(charges.getDate()));
            
            if (charges.getDateCreation() != null) {
                ps.setDate(6, Date.valueOf(charges.getDateCreation()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            ps.setString(7, charges.getCreePar());
            ps.setString(8, charges.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    charges.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une charge", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql);
    }

    @Override
    public void update(Charges charges) {
        String sql = """
            UPDATE Charges
            SET cabinet_id = ?, titre = ?, description = ?, montant = ?, date = ?,
                dateDerniereModification = CURRENT_TIMESTAMP, modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, charges.getCabinet().getId());
            ps.setString(2, charges.getTitre());
            ps.setString(3, charges.getDescription());
            ps.setDouble(4, charges.getMontant());
            ps.setTimestamp(5, Timestamp.valueOf(charges.getDate()));
            ps.setString(6, charges.getModifiePar());
            ps.setLong(7, charges.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une charge", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql);
    }

    @Override
    public void delete(Charges charges) {
        if (charges != null) {
            deleteById(charges.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Charges WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une charge", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql);
    }

    @Override
    public List<Charges> findByCabinetId(Long cabinetId) {
        String sql = "SELECT * FROM Charges WHERE cabinet_id = ? ORDER BY date DESC";
        List<Charges> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapCharges(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de charges par cabinetId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql + " avec cabinetId=" + cabinetId);
        return out;
    }

    @Override
    public List<Charges> findByCabinetIdAndDateBetween(Long cabinetId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT * FROM Charges WHERE cabinet_id = ? AND date BETWEEN ? AND ? ORDER BY date DESC";
        List<Charges> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            ps.setTimestamp(2, Timestamp.valueOf(start));
            ps.setTimestamp(3, Timestamp.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapCharges(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de charges par période", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql);
        return out;
    }

    @Override
    public Double sumByCabinetId(Long cabinetId) {
        String sql = "SELECT SUM(montant) as total FROM Charges WHERE cabinet_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Double total = rs.getDouble("total");
                    return rs.wasNull() ? 0.0 : total;
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors du calcul du total des charges", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CHARGES REPO SQL] " + sql);
        return 0.0;
    }
}

