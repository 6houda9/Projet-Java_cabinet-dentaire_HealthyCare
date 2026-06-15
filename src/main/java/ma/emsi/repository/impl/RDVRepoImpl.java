package ma.emsi.repository.impl;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.agenda.RDV;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.repository.api.RDVRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RDVRepoImpl implements RDVRepo {

    private Connection connection;

    @Override
    public List<RDV> findAll() {
        String sql = """
            SELECT r.*, 
                   p.nom as patient_nom, p.prenom as patient_prenom,
                   u.nom as medecin_nom, u.prenom as medecin_prenom
            FROM RDV r
            LEFT JOIN Patients p ON r.patient_id = p.id
            LEFT JOIN Utilisateurs u ON r.medecin_id = u.id
            ORDER BY r.date DESC, r.heure DESC
            """;
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapRDVWithPatientAndMedecin(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les RDV", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }

    @Override
    public RDV findById(Long id) {
        RDV rdv = null;
        String sql = "SELECT * FROM RDV WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    rdv = RowMappers.mapRDV(rs);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql + " avec id=" + id);
        return rdv;
    }

    @Override
    public void create(RDV rdv) {
        // Vérifier que le patient et le médecin sont présents
        if (rdv.getPatient() == null || rdv.getPatient().getId() == null) {
            throw new IllegalArgumentException("Le patient est obligatoire pour créer un RDV");
        }
        if (rdv.getMedecin() == null || rdv.getMedecin().getId() == null) {
            throw new IllegalArgumentException("Le médecin est obligatoire pour créer un RDV");
        }
        
        String sql = """
            INSERT INTO RDV (agenda_mensuel_id, patient_id, medecin_id, dossier_medical_id, date, heure, motif, statut, noteMedecin, dateCreation, creePar, modifiePar)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE), ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, rdv.getAgendaMensuelId());
            ps.setLong(2, rdv.getPatient().getId());
            ps.setLong(3, rdv.getMedecin().getId());
            
            if (rdv.getDossierMedical() != null) {
                ps.setLong(4, rdv.getDossierMedical().getId());
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            
            ps.setDate(5, Date.valueOf(rdv.getDate()));
            ps.setTime(6, Time.valueOf(rdv.getHeure()));
            ps.setString(7, rdv.getMotif());
            ps.setString(8, rdv.getStatut().name());
            ps.setString(9, rdv.getNoteMedecin());
            
            if (rdv.getDateCreation() != null) {
                ps.setDate(10, Date.valueOf(rdv.getDateCreation()));
            } else {
                ps.setNull(10, Types.DATE);
            }
            
            ps.setString(11, rdv.getCreePar());
            ps.setString(12, rdv.getModifiePar());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    rdv.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un RDV", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
    }

    @Override
    public void update(RDV rdv) {
        // Récupérer medecin_id depuis la base de données si getMedecin() est null
        Long medecinId = null;
        if (rdv.getMedecin() != null && rdv.getMedecin().getId() != null) {
            medecinId = rdv.getMedecin().getId();
        } else {
            // Charger medecin_id depuis la base de données
            String selectSql = "SELECT medecin_id FROM RDV WHERE id = ?";
            try (PreparedStatement selectPs = connection.prepareStatement(selectSql)) {
                selectPs.setLong(1, rdv.getId());
                try (ResultSet rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        medecinId = rs.getLong("medecin_id");
                        if (rs.wasNull()) {
                            throw new IllegalStateException("RDV " + rdv.getId() + " n'a pas de medecin_id");
                        }
                    }
                }
            } catch (SQLException e) {
                ConsoleLogger.error("Erreur lors de la récupération de medecin_id pour RDV " + rdv.getId(), e);
                throw new RuntimeException(e);
            }
        }
        
        // Récupérer patient_id depuis la base de données si getPatient() est null
        Long patientId = null;
        if (rdv.getPatient() != null && rdv.getPatient().getId() != null) {
            patientId = rdv.getPatient().getId();
        } else {
            // Charger patient_id depuis la base de données
            String selectSql = "SELECT patient_id FROM RDV WHERE id = ?";
            try (PreparedStatement selectPs = connection.prepareStatement(selectSql)) {
                selectPs.setLong(1, rdv.getId());
                try (ResultSet rs = selectPs.executeQuery()) {
                    if (rs.next()) {
                        patientId = rs.getLong("patient_id");
                        if (rs.wasNull()) {
                            throw new IllegalStateException("RDV " + rdv.getId() + " n'a pas de patient_id");
                        }
                    }
                }
            } catch (SQLException e) {
                ConsoleLogger.error("Erreur lors de la récupération de patient_id pour RDV " + rdv.getId(), e);
                throw new RuntimeException(e);
            }
        }
        
        String sql = """
            UPDATE RDV
            SET agenda_mensuel_id = ?, patient_id = ?, medecin_id = ?, dossier_medical_id = ?,
                date = ?, heure = ?, motif = ?, statut = ?, noteMedecin = ?,
                dateDerniereModification = CURRENT_TIMESTAMP, modifiePar = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, rdv.getAgendaMensuelId());
            ps.setLong(2, patientId);
            ps.setLong(3, medecinId);
            
            if (rdv.getDossierMedical() != null && rdv.getDossierMedical().getId() != null) {
                ps.setLong(4, rdv.getDossierMedical().getId());
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            
            ps.setDate(5, Date.valueOf(rdv.getDate()));
            ps.setTime(6, Time.valueOf(rdv.getHeure()));
            ps.setString(7, rdv.getMotif());
            ps.setString(8, rdv.getStatut().name());
            ps.setString(9, rdv.getNoteMedecin());
            ps.setString(10, rdv.getModifiePar());
            ps.setLong(11, rdv.getId());
            
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un RDV", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
    }

    @Override
    public void delete(RDV rdv) {
        if (rdv != null) {
            deleteById(rdv.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM RDV WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un RDV", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
    }

    @Override
    public List<RDV> findByAgendaMensuelId(Long agendaMensuelId) {
        String sql = "SELECT * FROM RDV WHERE agenda_mensuel_id = ? ORDER BY date, heure";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, agendaMensuelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRDV(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par agenda", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }

    @Override
    public List<RDV> findByPatientId(Long patientId) {
        String sql = "SELECT * FROM RDV WHERE patient_id = ? ORDER BY date DESC, heure DESC";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRDV(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par patient", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }

    @Override
    public List<RDV> findByMedecinId(Long medecinId) {
        String sql = """
            SELECT r.*, p.nom as patient_nom, p.prenom as patient_prenom
            FROM RDV r
            LEFT JOIN Patients p ON r.patient_id = p.id
            WHERE r.medecin_id = ? AND r.date >= CURDATE()
            ORDER BY r.date ASC, r.heure ASC
            """;
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRDVWithPatient(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par médecin", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }

    @Override
    public List<RDV> findByMedecinIdAndDate(Long medecinId, LocalDate date) {
        String sql = "SELECT * FROM RDV WHERE medecin_id = ? AND date = ? ORDER BY heure";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRDV(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par médecin/date", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }

    @Override
    public List<RDV> findByStatut(StatutRDV statut) {
        String sql = "SELECT * FROM RDV WHERE statut = ? ORDER BY date DESC, heure DESC";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRDV(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par statut", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }

    @Override
    public List<RDV> findByMedecinIdAndStatut(Long medecinId, StatutRDV statut) {
        String sql = "SELECT * FROM RDV WHERE medecin_id = ? AND statut = ? ORDER BY date DESC, heure DESC";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ps.setString(2, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRDV(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par médecin/statut", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }

    @Override
    public boolean isCreneauDisponible(Long medecinId, LocalDate date, LocalTime heure) {
        String sql = """
            SELECT 1 FROM RDV 
            WHERE medecin_id = ? AND date = ? AND heure = ? 
            AND statut NOT IN ('ANNULE', 'ABSENT')
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(heure));
            try (ResultSet rs = ps.executeQuery()) {
                return !rs.next(); // Disponible si aucun RDV trouvé
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification de disponibilité", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<RDV> findByMedecinIdAndDateBetween(Long medecinId, LocalDate start, LocalDate end) {
        String sql = """
            SELECT r.*, p.nom as patient_nom, p.prenom as patient_prenom
            FROM RDV r
            LEFT JOIN Patients p ON r.patient_id = p.id
            WHERE r.medecin_id = ? AND r.date BETWEEN ? AND ?
            ORDER BY r.date ASC, r.heure ASC
            """;
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ps.setDate(2, Date.valueOf(start));
            ps.setDate(3, Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(RowMappers.mapRDVWithPatient(rs));
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche de RDV par période", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC RDV REPO SQL] " + sql);
        return out;
    }
}

