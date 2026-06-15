package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.repository.api.CabinetMedicalRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CabinetMedicalRepoImpl implements CabinetMedicalRepo {

    private Connection connection;

    @Override
    public List<CabinetMedical> findAll() {
        String sql = "SELECT * FROM CabinetsMedicaux ORDER BY nom";
        List<CabinetMedical> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapCabinetMedical(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les cabinets", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CABINET REPO SQL] " + sql);
        return out;
    }

    @Override
    public CabinetMedical findById(Long id) {
        CabinetMedical cabinet = null;
        String sql = "SELECT * FROM CabinetsMedicaux WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cabinet = RowMappers.mapCabinetMedical(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de cabinet par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CABINET REPO SQL] " + sql + " avec id=" + id);
        return cabinet;
    }

    @Override
    public void create(CabinetMedical cabinet) {
        String sql = """
            INSERT INTO CabinetsMedicaux (nom, email, logo, adresse, cin, tel1, tel2, siteWeb, instagram, facebook, description, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cabinet.getNom());
            ps.setString(2, cabinet.getEmail());
            ps.setString(3, cabinet.getLogo());
            ps.setString(4, cabinet.getAdresse());
            ps.setString(5, cabinet.getCin());
            ps.setString(6, cabinet.getTel1());
            ps.setString(7, cabinet.getTel2());
            ps.setString(8, cabinet.getSiteWeb());
            ps.setString(9, cabinet.getInstagram());
            ps.setString(10, cabinet.getFacebook());
            ps.setString(11, cabinet.getDescription());
            
            if (cabinet.getDateCreation() != null) {
                ps.setDate(12, Date.valueOf(cabinet.getDateCreation()));
            } else {
                ps.setNull(12, Types.DATE);
            }
            
            ps.setString(13, cabinet.getCreePar());
            ps.setString(14, cabinet.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cabinet.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un cabinet", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CABINET REPO SQL] " + sql);
    }

    @Override
    public void update(CabinetMedical cabinet) {
        String sql = """
            UPDATE CabinetsMedicaux
            SET nom = ?, email = ?, logo = ?, adresse = ?, cin = ?, tel1 = ?, tel2 = ?,
                siteWeb = ?, instagram = ?, facebook = ?, description = ?,
                dateDerniereModification = CURRENT_TIMESTAMP, modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cabinet.getNom());
            ps.setString(2, cabinet.getEmail());
            ps.setString(3, cabinet.getLogo());
            ps.setString(4, cabinet.getAdresse());
            ps.setString(5, cabinet.getCin());
            ps.setString(6, cabinet.getTel1());
            ps.setString(7, cabinet.getTel2());
            ps.setString(8, cabinet.getSiteWeb());
            ps.setString(9, cabinet.getInstagram());
            ps.setString(10, cabinet.getFacebook());
            ps.setString(11, cabinet.getDescription());
            ps.setString(12, cabinet.getModifiePar());
            ps.setLong(13, cabinet.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un cabinet", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CABINET REPO SQL] " + sql);
    }

    @Override
    public void delete(CabinetMedical cabinet) {
        if (cabinet != null) {
            deleteById(cabinet.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM CabinetsMedicaux WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un cabinet", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CABINET REPO SQL] " + sql);
    }

    @Override
    public CabinetMedical findByEmail(String email) {
        CabinetMedical cabinet = null;
        String sql = "SELECT * FROM CabinetsMedicaux WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cabinet = RowMappers.mapCabinetMedical(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de cabinet par email", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CABINET REPO SQL] " + sql + " avec email=" + email);
        return cabinet;
    }

    @Override
    public CabinetMedical findByCin(String cin) {
        CabinetMedical cabinet = null;
        String sql = "SELECT * FROM CabinetsMedicaux WHERE cin = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cabinet = RowMappers.mapCabinetMedical(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de cabinet par CIN", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CABINET REPO SQL] " + sql + " avec cin=" + cin);
        return cabinet;
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM CabinetsMedicaux WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence de cabinet par email", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean existsByCin(String cin) {
        String sql = "SELECT 1 FROM CabinetsMedicaux WHERE cin = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence de cabinet par CIN", e);
            throw new RuntimeException(e);
        }
    }
}

