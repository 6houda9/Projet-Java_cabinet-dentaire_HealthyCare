package ma.emsi.repository.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.dossierMedical.Certificat;
import ma.emsi.repository.api.CertificatRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CertificatRepoImpl implements CertificatRepo {

    private Connection connection;

    @Override
    public List<Certificat> findAll() {
        String sql = "SELECT * FROM Certificats ORDER BY dateDebut DESC";
        List<Certificat> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapCertificat(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les certificats", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CERTIFICAT REPO SQL] " + sql);
        return out;
    }

    @Override
    public Certificat findById(Long id) {
        Certificat certificat = null;
        String sql = "SELECT * FROM Certificats WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    certificat = RowMappers.mapCertificat(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de certificat par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CERTIFICAT REPO SQL] " + sql + " avec id=" + id);
        return certificat;
    }

    @Override
    public List<Certificat> findByDossierId(Long dossierId) {
        String sql = """
            SELECT c.id, c.dossier_medical_id, c.medecin_id, c.dateDebut, c.dateFin, c.duree, c.noteMedecin,
                   c.dateCreation, c.dateDerniereModification, c.creePar, c.modifiePar,
                   u.nom AS medecin_nom, 
                   u.prenom AS medecin_prenom
            FROM Certificats c
            LEFT JOIN Medecins m ON c.medecin_id = m.id
            LEFT JOIN Staffs s ON m.id = s.id
            LEFT JOIN Utilisateurs u ON s.id = u.id
            WHERE c.dossier_medical_id = ? 
            ORDER BY c.dateDebut DESC
            """;
        List<Certificat> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, dossierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapCertificatWithMedecin(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de certificats par dossierId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CERTIFICAT REPO SQL] " + sql + " avec dossierId=" + dossierId);
        return out;
    }

    @Override
    public List<Certificat> findByMedecinId(Long medecinId) {
        String sql = "SELECT * FROM Certificats WHERE medecin_id = ? ORDER BY dateDebut DESC";
        List<Certificat> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapCertificat(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de certificats par medecinId", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CERTIFICAT REPO SQL] " + sql + " avec medecinId=" + medecinId);
        return out;
    }

    @Override
    public void create(Certificat certificat) {
        String sql = """
            INSERT INTO Certificats (dossier_medical_id, medecin_id, dateDebut, dateFin, duree, noteMedecin, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (certificat.getDossierMedical() != null && certificat.getDossierMedical().getId() != null) {
                ps.setLong(1, certificat.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (certificat.getMedecin() != null && certificat.getMedecin().getId() != null) {
                ps.setLong(2, certificat.getMedecin().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (certificat.getDateDebut() != null) {
                ps.setDate(3, Date.valueOf(certificat.getDateDebut()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            if (certificat.getDateFin() != null) {
                ps.setDate(4, Date.valueOf(certificat.getDateFin()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            
            if (certificat.getDuree() != null) {
                ps.setInt(5, certificat.getDuree());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            ps.setString(6, certificat.getNoteMedecin());
            
            if (certificat.getDateCreation() != null) {
                ps.setDate(7, Date.valueOf(certificat.getDateCreation()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            
            ps.setString(8, certificat.getCreePar());
            ps.setString(9, certificat.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    certificat.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un certificat", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CERTIFICAT REPO SQL] " + sql);
    }

    @Override
    public void update(Certificat certificat) {
        String sql = """
            UPDATE Certificats
            SET dossier_medical_id = ?,
                medecin_id = ?,
                dateDebut = ?,
                dateFin = ?,
                duree = ?,
                noteMedecin = ?,
                dateDerniereModification = CURRENT_TIMESTAMP,
                modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (certificat.getDossierMedical() != null && certificat.getDossierMedical().getId() != null) {
                ps.setLong(1, certificat.getDossierMedical().getId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (certificat.getMedecin() != null && certificat.getMedecin().getId() != null) {
                ps.setLong(2, certificat.getMedecin().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (certificat.getDateDebut() != null) {
                ps.setDate(3, Date.valueOf(certificat.getDateDebut()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            
            if (certificat.getDateFin() != null) {
                ps.setDate(4, Date.valueOf(certificat.getDateFin()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            
            if (certificat.getDuree() != null) {
                ps.setInt(5, certificat.getDuree());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            ps.setString(6, certificat.getNoteMedecin());
            ps.setString(7, certificat.getModifiePar());
            ps.setLong(8, certificat.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un certificat", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CERTIFICAT REPO SQL] " + sql);
    }

    @Override
    public void delete(Certificat certificat) {
        if (certificat != null) {
            deleteById(certificat.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Certificats WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un certificat", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC CERTIFICAT REPO SQL] " + sql);
    }
}

