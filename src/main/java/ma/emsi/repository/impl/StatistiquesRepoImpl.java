package ma.emsi.repository.impl;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.cabinet.Statistiques;
import ma.emsi.entities.modules.enums.CategorieStatistique;
import ma.emsi.repository.api.StatistiquesRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatistiquesRepoImpl implements StatistiquesRepo {

    private Connection connection;

    @Override
    public List<Statistiques> findAll() {
        String sql = "SELECT * FROM Statistiques ORDER BY dateCalcul DESC";
        List<Statistiques> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapStatistiques(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de toutes les statistiques", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql);
        return out;
    }

    @Override
    public Statistiques findById(Long id) {
        Statistiques statistiques = null;
        String sql = "SELECT * FROM Statistiques WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    statistiques = RowMappers.mapStatistiques(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de statistique par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql + " avec id=" + id);
        return statistiques;
    }

    @Override
    public void create(Statistiques statistiques) {
        String sql = """
            INSERT INTO Statistiques (cabinet_id, nom, categorie, chiffre, dateCalcul, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, statistiques.getCabinet().getId());
            ps.setString(2, statistiques.getNom());
            ps.setString(3, statistiques.getCategorie().name());
            ps.setDouble(4, statistiques.getChiffre());
            ps.setDate(5, Date.valueOf(statistiques.getDateCalcul()));
            
            if (statistiques.getDateCreation() != null) {
                ps.setDate(6, Date.valueOf(statistiques.getDateCreation()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            ps.setString(7, statistiques.getCreePar());
            ps.setString(8, statistiques.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    statistiques.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'une statistique", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql);
    }

    @Override
    public void update(Statistiques statistiques) {
        String sql = """
            UPDATE Statistiques
            SET cabinet_id = ?, nom = ?, categorie = ?, chiffre = ?, dateCalcul = ?,
                dateDerniereModification = CURRENT_TIMESTAMP, modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, statistiques.getCabinet().getId());
            ps.setString(2, statistiques.getNom());
            ps.setString(3, statistiques.getCategorie().name());
            ps.setDouble(4, statistiques.getChiffre());
            ps.setDate(5, Date.valueOf(statistiques.getDateCalcul()));
            ps.setString(6, statistiques.getModifiePar());
            ps.setLong(7, statistiques.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'une statistique", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql);
    }

    @Override
    public void delete(Statistiques statistiques) {
        if (statistiques != null) {
            deleteById(statistiques.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Statistiques WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'une statistique", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql);
    }

    @Override
    public List<Statistiques> findByCabinetId(Long cabinetId) {
        String sql = "SELECT * FROM Statistiques WHERE cabinet_id = ? ORDER BY dateCalcul DESC";
        List<Statistiques> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapStatistiques(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de statistiques par cabinetId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql + " avec cabinetId=" + cabinetId);
        return out;
    }

    @Override
    public List<Statistiques> findByCabinetIdAndCategorie(Long cabinetId, CategorieStatistique categorie) {
        String sql = "SELECT * FROM Statistiques WHERE cabinet_id = ? AND categorie = ? ORDER BY dateCalcul DESC";
        List<Statistiques> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            ps.setString(2, categorie.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapStatistiques(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de statistiques par catégorie", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql);
        return out;
    }

    @Override
    public List<Statistiques> findByCabinetIdAndDateBetween(Long cabinetId, LocalDate start, LocalDate end) {
        String sql = "SELECT * FROM Statistiques WHERE cabinet_id = ? AND dateCalcul BETWEEN ? AND ? ORDER BY dateCalcul DESC";
        List<Statistiques> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            ps.setDate(2, Date.valueOf(start));
            ps.setDate(3, Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapStatistiques(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de statistiques par période", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql);
        return out;
    }

    @Override
    public Statistiques findLatestByCabinetIdAndCategorie(Long cabinetId, CategorieStatistique categorie) {
        String sql = "SELECT * FROM Statistiques WHERE cabinet_id = ? AND categorie = ? ORDER BY dateCalcul DESC LIMIT 1";
        Statistiques statistiques = null;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cabinetId);
            ps.setString(2, categorie.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    statistiques = RowMappers.mapStatistiques(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de la dernière statistique", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC STATISTIQUES REPO SQL] " + sql);
        return statistiques;
    }
}

