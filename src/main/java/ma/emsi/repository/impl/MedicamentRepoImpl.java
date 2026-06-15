package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.Medicament;
import ma.emsi.entities.modules.enums.FormeMedicament;
import ma.emsi.repository.api.MedicamentRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicamentRepoImpl implements MedicamentRepo {

    private Connection connection;

    @Override
    public List<Medicament> findAll() {
        String sql = "SELECT * FROM Medicaments ORDER BY nom";
        List<Medicament> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapMedicament(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les médicaments", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql);
        return out;
    }

    @Override
    public Medicament findById(Long id) {
        Medicament medicament = null;
        String sql = "SELECT * FROM Medicaments WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    medicament = RowMappers.mapMedicament(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de médicament par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql + " avec id=" + id);
        return medicament;
    }

    @Override
    public void create(Medicament medicament) {
        String sql = """
            INSERT INTO Medicaments (nom, laboratoire, type, forme, remboursable, prixUnitaire, description, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, medicament.getNom());
            ps.setString(2, medicament.getLaboratoire());
            ps.setString(3, medicament.getType());
            
            if (medicament.getForme() != null) {
                ps.setString(4, medicament.getForme().name());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            
            ps.setBoolean(5, medicament.isRemboursable());
            
            if (medicament.getPrixUnitaire() != null) {
                ps.setDouble(6, medicament.getPrixUnitaire());
            } else {
                ps.setNull(6, Types.DOUBLE);
            }
            
            ps.setString(7, medicament.getDescription());
            
            if (medicament.getDateCreation() != null) {
                ps.setDate(8, Date.valueOf(medicament.getDateCreation()));
            } else {
                ps.setNull(8, Types.DATE);
            }
            
            ps.setString(9, medicament.getCreePar());
            ps.setString(10, medicament.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    medicament.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un médicament", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql);
    }

    @Override
    public void update(Medicament medicament) {
        String sql = """
            UPDATE Medicaments
            SET nom = ?,
                laboratoire = ?,
                type = ?,
                forme = ?,
                remboursable = ?,
                prixUnitaire = ?,
                description = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, medicament.getNom());
            ps.setString(2, medicament.getLaboratoire());
            ps.setString(3, medicament.getType());
            
            if (medicament.getForme() != null) {
                ps.setString(4, medicament.getForme().name());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            
            ps.setBoolean(5, medicament.isRemboursable());
            
            if (medicament.getPrixUnitaire() != null) {
                ps.setDouble(6, medicament.getPrixUnitaire());
            } else {
                ps.setNull(6, Types.DOUBLE);
            }
            
            ps.setString(7, medicament.getDescription());
            ps.setString(8, medicament.getModifiePar());
            ps.setLong(9, medicament.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un médicament", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql);
    }

    @Override
    public void delete(Medicament medicament) {
        if (medicament != null) {
            deleteById(medicament.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Medicaments WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un médicament", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql);
    }

    @Override
    public List<Medicament> searchByNom(String keyword) {
        String sql = "SELECT * FROM Medicaments WHERE nom LIKE ? ORDER BY nom";
        List<Medicament> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapMedicament(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de médicaments par nom", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql + " avec keyword=" + keyword);
        return out;
    }

    @Override
    public List<Medicament> findByForme(FormeMedicament forme) {
        String sql = "SELECT * FROM Medicaments WHERE forme = ? ORDER BY nom";
        List<Medicament> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, forme.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapMedicament(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de médicaments par forme", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql + " avec forme=" + forme);
        return out;
    }

    @Override
    public List<Medicament> findRemboursables() {
        String sql = "SELECT * FROM Medicaments WHERE remboursable = true ORDER BY nom";
        List<Medicament> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapMedicament(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de médicaments remboursables", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC MEDICAMENT REPO SQL] " + sql);
        return out;
    }

    @Override
    public boolean existsByNom(String nom) {
        String sql = "SELECT 1 FROM Medicaments WHERE nom = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence de médicament", e);
            throw new RuntimeException(e);
        }
    }
}

