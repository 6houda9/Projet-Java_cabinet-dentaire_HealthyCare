package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.patient.Antecedent;
import ma.emsi.entities.modules.enums.CategorieAntecedent;
import ma.emsi.entities.modules.enums.NiveauRisque;
import ma.emsi.repository.api.AntecedentRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AntecedentRepoImpl implements AntecedentRepo {

    private Connection connection;

    @Override
    public List<Antecedent> findAll() {
        String sql = "SELECT * FROM Antecedents ORDER BY nom";
        List<Antecedent> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapAntecedent(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les antécédents", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql);
        return out;
    }

    @Override
    public Antecedent findById(Long id) {
        Antecedent antecedent = null;
        String sql = "SELECT * FROM Antecedents WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    antecedent = RowMappers.mapAntecedent(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'antécédent par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql + " avec id=" + id);
        return antecedent;
    }

    @Override
    public void create(Antecedent antecedent) {
        String sql = """
            INSERT INTO Antecedents (nom, categorie, niveauRisque, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, antecedent.getNom());
            
            if (antecedent.getCategorie() != null) {
                ps.setString(2, antecedent.getCategorie().name());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            
            if (antecedent.getNiveauRisque() != null) {
                ps.setString(3, antecedent.getNiveauRisque().name());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            
            if (antecedent.getDateCreation() != null) {
                ps.setDate(4, Date.valueOf(antecedent.getDateCreation()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            
            ps.setString(5, antecedent.getCreePar());
            ps.setString(6, antecedent.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    antecedent.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un antécédent", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql);
    }

    @Override
    public void update(Antecedent antecedent) {
        String sql = """
            UPDATE Antecedents
            SET nom = ?,
                categorie = ?,
                niveauRisque = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, antecedent.getNom());
            
            if (antecedent.getCategorie() != null) {
                ps.setString(2, antecedent.getCategorie().name());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            
            if (antecedent.getNiveauRisque() != null) {
                ps.setString(3, antecedent.getNiveauRisque().name());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            
            ps.setString(4, antecedent.getModifiePar());
            ps.setLong(5, antecedent.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un antécédent", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql);
    }

    @Override
    public void delete(Antecedent antecedent) {
        if (antecedent != null) {
            deleteById(antecedent.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Antecedents WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un antécédent", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql);
    }

    @Override
    public List<Antecedent> findByPatientId(Long patientId) {
        String sql = """
            SELECT a.* FROM Antecedents a
            INNER JOIN Patient_Antecedents pa ON a.id = pa.antecedent_id
            WHERE pa.patient_id = ?
            ORDER BY a.nom
            """;
        List<Antecedent> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapAntecedent(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'antécédents par patientId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql + " avec patientId=" + patientId);
        return out;
    }

    @Override
    public List<Antecedent> findByCategorie(CategorieAntecedent categorie) {
        String sql = "SELECT * FROM Antecedents WHERE categorie = ? ORDER BY nom";
        List<Antecedent> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, categorie.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapAntecedent(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'antécédents par catégorie", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql + " avec categorie=" + categorie);
        return out;
    }

    @Override
    public List<Antecedent> findByNiveauRisque(NiveauRisque niveauRisque) {
        String sql = "SELECT * FROM Antecedents WHERE niveauRisque = ? ORDER BY nom";
        List<Antecedent> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, niveauRisque.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapAntecedent(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'antécédents par niveau de risque", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql + " avec niveauRisque=" + niveauRisque);
        return out;
    }

    @Override
    public List<Antecedent> searchByNom(String keyword) {
        String sql = "SELECT * FROM Antecedents WHERE nom LIKE ? ORDER BY nom";
        List<Antecedent> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapAntecedent(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'antécédents par nom", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql + " avec keyword=" + keyword);
        return out;
    }

    @Override
    public void addAntecedentToPatient(Long patientId, Long antecedentId) {
        String sql = "INSERT IGNORE INTO Patient_Antecedents (patient_id, antecedent_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ps.setLong(2, antecedentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de l'ajout d'antécédent à un patient", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql);
    }

    @Override
    public void removeAntecedentFromPatient(Long patientId, Long antecedentId) {
        String sql = "DELETE FROM Patient_Antecedents WHERE patient_id = ? AND antecedent_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ps.setLong(2, antecedentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'antécédent d'un patient", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC ANTECEDENT REPO SQL] " + sql);
    }

    @Override
    public boolean existsByNom(String nom) {
        String sql = "SELECT 1 FROM Antecedents WHERE nom = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence d'antécédent", e);
            throw new RuntimeException(e);
        }
    }
}

