package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.Acte;
import ma.emsi.repository.api.ActeRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActeRepoImpl implements ActeRepo {

    private Connection connection;

    @Override
    public List<Acte> findAll() {
        String sql = "SELECT * FROM Actes ORDER BY libelle";
        List<Acte> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapActe(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les actes", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ACTE REPO SQL] " + sql);
        return out;
    }

    @Override
    public Acte findById(Long id) {
        Acte acte = null;
        String sql = "SELECT * FROM Actes WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    acte = RowMappers.mapActe(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'acte par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ACTE REPO SQL] " + sql + " avec id=" + id);
        return acte;
    }

    @Override
    public void create(Acte acte) {
        String sql = """
            INSERT INTO Actes (libelle, categorie, prixBase, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, acte.getLibelle());
            ps.setString(2, acte.getCategorie());
            
            if (acte.getPrixBase() != null) {
                ps.setDouble(3, acte.getPrixBase());
            } else {
                ps.setNull(3, Types.DOUBLE);
            }
            
            if (acte.getDateCreation() != null) {
                ps.setDate(4, Date.valueOf(acte.getDateCreation()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            
            ps.setString(5, acte.getCreePar());
            ps.setString(6, acte.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    acte.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un acte", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ACTE REPO SQL] " + sql);
    }

    @Override
    public void update(Acte acte) {
        String sql = """
            UPDATE Actes
            SET libelle = ?,
                categorie = ?,
                prixBase = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, acte.getLibelle());
            ps.setString(2, acte.getCategorie());
            
            if (acte.getPrixBase() != null) {
                ps.setDouble(3, acte.getPrixBase());
            } else {
                ps.setNull(3, Types.DOUBLE);
            }
            
            ps.setString(4, acte.getModifiePar());
            ps.setLong(5, acte.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un acte", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ACTE REPO SQL] " + sql);
    }

    @Override
    public void delete(Acte acte) {
        if (acte != null) {
            deleteById(acte.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Actes WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un acte", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ACTE REPO SQL] " + sql);
    }

    @Override
    public List<Acte> findByCategorie(String categorie) {
        String sql = "SELECT * FROM Actes WHERE categorie = ? ORDER BY libelle";
        List<Acte> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, categorie);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapActe(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'actes par catégorie", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ACTE REPO SQL] " + sql + " avec categorie=" + categorie);
        return out;
    }

    @Override
    public List<Acte> searchByLibelle(String keyword) {
        String sql = "SELECT * FROM Actes WHERE libelle LIKE ? ORDER BY libelle";
        List<Acte> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapActe(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'actes par libellé", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ACTE REPO SQL] " + sql + " avec keyword=" + keyword);
        return out;
    }

    @Override
    public boolean existsByLibelle(String libelle) {
        String sql = "SELECT 1 FROM Actes WHERE libelle = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, libelle);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence d'acte", e);
            throw new RuntimeException(e);
        }
    }
}

