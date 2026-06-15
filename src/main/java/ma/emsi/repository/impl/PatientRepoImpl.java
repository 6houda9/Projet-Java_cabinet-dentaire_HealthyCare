package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.patient.Patient;
import ma.emsi.repository.api.PatientRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientRepoImpl implements PatientRepo {

    private Connection connection;

    @Override
    public List<Patient> findAll() {
        String sql = "SELECT * FROM Patients ORDER BY nom, prenom";
        List<Patient> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapPatient(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les patients", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql);
        return out;
    }

    @Override
    public Patient findById(Long id) {
        Patient patient = null;
        String sql = "SELECT * FROM Patients WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    patient = RowMappers.mapPatient(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de patient par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql + " avec id=" + id);
        return patient;
    }

    @Override
    public void create(Patient patient) {
        String sql = """
            INSERT INTO Patients (nom, prenom, adresse, telephone, email, dateNaissance, sexe, assurance, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, patient.getNom());
            ps.setString(2, patient.getPrenom());
            ps.setString(3, patient.getAdresse());
            ps.setString(4, patient.getTelephone());
            ps.setString(5, patient.getEmail());
            
            if (patient.getDateNaissance() != null) {
                ps.setDate(6, Date.valueOf(patient.getDateNaissance()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            if (patient.getSexe() != null) {
                ps.setString(7, patient.getSexe().name());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            
            if (patient.getAssurance() != null) {
                ps.setString(8, patient.getAssurance().name());
            } else {
                ps.setNull(8, Types.VARCHAR);
            }
            
            if (patient.getDateCreation() != null) {
                ps.setDate(9, Date.valueOf(patient.getDateCreation()));
            } else {
                ps.setNull(9, Types.DATE);
            }
            
            ps.setString(10, patient.getCreePar());
            ps.setString(11, patient.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    patient.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un patient", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql);
    }

    @Override
    public void update(Patient patient) {
        String sql = """
            UPDATE Patients
            SET nom = ?,
                prenom = ?,
                adresse = ?,
                telephone = ?,
                email = ?,
                dateNaissance = ?,
                sexe = ?,
                assurance = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, patient.getNom());
            ps.setString(2, patient.getPrenom());
            ps.setString(3, patient.getAdresse());
            ps.setString(4, patient.getTelephone());
            ps.setString(5, patient.getEmail());
            
            if (patient.getDateNaissance() != null) {
                ps.setDate(6, Date.valueOf(patient.getDateNaissance()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            
            if (patient.getSexe() != null) {
                ps.setString(7, patient.getSexe().name());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            
            if (patient.getAssurance() != null) {
                ps.setString(8, patient.getAssurance().name());
            } else {
                ps.setNull(8, Types.VARCHAR);
            }
            
            ps.setString(9, patient.getModifiePar());
            ps.setLong(10, patient.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un patient", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql);
    }

    @Override
    public void delete(Patient patient) {
        if (patient != null) {
            deleteById(patient.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Patients WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un patient", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql);
    }

    @Override
    public List<Patient> searchByNom(String keyword) {
        String sql = "SELECT * FROM Patients WHERE nom LIKE ? ORDER BY nom, prenom";
        List<Patient> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapPatient(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de patients par nom", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql + " avec keyword=" + keyword);
        return out;
    }

    @Override
    public List<Patient> searchByPrenom(String keyword) {
        String sql = "SELECT * FROM Patients WHERE prenom LIKE ? ORDER BY nom, prenom";
        List<Patient> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapPatient(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de patients par prénom", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql + " avec keyword=" + keyword);
        return out;
    }

    @Override
    public List<Patient> searchByNomAndPrenom(String nom, String prenom) {
        String sql = "SELECT * FROM Patients WHERE nom LIKE ? AND prenom LIKE ? ORDER BY nom, prenom";
        List<Patient> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + nom + "%");
            ps.setString(2, "%" + prenom + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapPatient(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de patients par nom et prénom", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql);
        return out;
    }

    @Override
    public Patient findByEmail(String email) {
        Patient patient = null;
        String sql = "SELECT * FROM Patients WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    patient = RowMappers.mapPatient(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de patient par email", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql + " avec email=" + email);
        return patient;
    }

    @Override
    public Patient findByTelephone(String telephone) {
        Patient patient = null;
        String sql = "SELECT * FROM Patients WHERE telephone = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, telephone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    patient = RowMappers.mapPatient(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de patient par téléphone", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql + " avec telephone=" + telephone);
        return patient;
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM Patients WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence de patient par email", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean existsByTelephone(String telephone) {
        String sql = "SELECT 1 FROM Patients WHERE telephone = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, telephone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence de patient par téléphone", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Patient> findByAssurance(ma.emsi.entities.modules.enums.Assurance assurance) {
        String sql = "SELECT * FROM Patients WHERE assurance = ? ORDER BY nom, prenom";
        List<Patient> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, assurance.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapPatient(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de patients par assurance", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql + " avec assurance=" + assurance);
        return out;
    }

    @Override
    public List<Patient> findPage(int limit, int offset) {
        String sql = "SELECT * FROM Patients ORDER BY nom, prenom LIMIT ? OFFSET ?";
        List<Patient> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapPatient(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la pagination des patients", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC PATIENT REPO SQL] " + sql);
        return out;
    }
}

