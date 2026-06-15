package ma.emsi.repository.impl;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.entities.modules.agenda.AgendaMensuel;
import ma.emsi.entities.modules.enums.Mois;
import ma.emsi.repository.api.AgendaMensuelRepo;
import ma.emsi.repository.common.RowMappers;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AgendaMensuelRepoImpl implements AgendaMensuelRepo {

    private Connection connection;

    @Override
    public List<AgendaMensuel> findAll() {
        String sql = "SELECT * FROM AgendaMensuel ORDER BY annee DESC, mois";
        List<AgendaMensuel> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(RowMappers.mapAgendaMensuel(rs));
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la récupération de tous les agendas", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql);
        return out;
    }

    @Override
    public AgendaMensuel findById(Long id) {
        AgendaMensuel agenda = null;
        String sql = "SELECT * FROM AgendaMensuel WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    agenda = RowMappers.mapAgendaMensuel(rs);
                    // Charger les jours non disponibles
                    if (agenda != null) {
                        agenda.setJoursNonDisponibles(loadJoursNonDisponibles(id));
                    }
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'agenda par id", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql + " avec id=" + id);
        return agenda;
    }

    @Override
    public void create(AgendaMensuel agenda) {
        String sql = """
            INSERT INTO AgendaMensuel (medecin_id, mois, annee)
            VALUES (?, ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, agenda.getMedecinId());
            ps.setString(2, agenda.getMois().name());
            ps.setInt(3, agenda.getAnnee());
            
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    agenda.setId(keys.getLong(1));
                }
            }
            
            // Insérer les jours non disponibles
            if (agenda.getJoursNonDisponibles() != null && !agenda.getJoursNonDisponibles().isEmpty()) {
                insertJoursNonDisponibles(agenda.getId(), agenda.getJoursNonDisponibles());
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la création d'un agenda", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql);
    }

    @Override
    public void update(AgendaMensuel agenda) {
        String sql = """
            UPDATE AgendaMensuel
            SET medecin_id = ?, mois = ?, annee = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, agenda.getMedecinId());
            ps.setString(2, agenda.getMois().name());
            ps.setInt(3, agenda.getAnnee());
            ps.setLong(4, agenda.getId());
            
            ps.executeUpdate();
            
            // Mettre à jour les jours non disponibles
            deleteJoursNonDisponibles(agenda.getId());
            if (agenda.getJoursNonDisponibles() != null && !agenda.getJoursNonDisponibles().isEmpty()) {
                insertJoursNonDisponibles(agenda.getId(), agenda.getJoursNonDisponibles());
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la mise à jour d'un agenda", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql);
    }

    @Override
    public void delete(AgendaMensuel agenda) {
        if (agenda != null) {
            deleteById(agenda.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM AgendaMensuel WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression d'un agenda", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql);
    }

    @Override
    public AgendaMensuel findByMedecinIdAndMoisAndAnnee(Long medecinId, Mois mois, Integer annee) {
        AgendaMensuel agenda = null;
        String sql = "SELECT * FROM AgendaMensuel WHERE medecin_id = ? AND mois = ? AND annee = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ps.setString(2, mois.name());
            ps.setInt(3, annee);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    agenda = RowMappers.mapAgendaMensuel(rs);
                    if (agenda != null) {
                        agenda.setJoursNonDisponibles(loadJoursNonDisponibles(agenda.getId()));
                    }
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'agenda par médecin/mois/année", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql);
        return agenda;
    }

    @Override
    public List<AgendaMensuel> findByMedecinId(Long medecinId) {
        String sql = "SELECT * FROM AgendaMensuel WHERE medecin_id = ? ORDER BY annee DESC, mois";
        List<AgendaMensuel> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AgendaMensuel agenda = RowMappers.mapAgendaMensuel(rs);
                    if (agenda != null) {
                        agenda.setJoursNonDisponibles(loadJoursNonDisponibles(agenda.getId()));
                    }
                    out.add(agenda);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'agendas par médecin", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql);
        return out;
    }

    @Override
    public List<AgendaMensuel> findByMedecinIdAndAnnee(Long medecinId, Integer annee) {
        String sql = "SELECT * FROM AgendaMensuel WHERE medecin_id = ? AND annee = ? ORDER BY mois";
        List<AgendaMensuel> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ps.setInt(2, annee);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AgendaMensuel agenda = RowMappers.mapAgendaMensuel(rs);
                    if (agenda != null) {
                        agenda.setJoursNonDisponibles(loadJoursNonDisponibles(agenda.getId()));
                    }
                    out.add(agenda);
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la recherche d'agendas par médecin/année", e);
            throw new RuntimeException(e);
        }
        ConsoleLogger.info("[JDBC AGENDA REPO SQL] " + sql);
        return out;
    }

    @Override
    public boolean existsByMedecinIdAndMoisAndAnnee(Long medecinId, Mois mois, Integer annee) {
        String sql = "SELECT 1 FROM AgendaMensuel WHERE medecin_id = ? AND mois = ? AND annee = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ps.setString(2, mois.name());
            ps.setInt(3, annee);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la vérification d'existence d'agenda", e);
            throw new RuntimeException(e);
        }
    }

    private List<LocalDate> loadJoursNonDisponibles(Long agendaId) {
        String sql = "SELECT jour FROM JoursNonDisponibles WHERE agenda_mensuel_id = ? ORDER BY jour";
        List<LocalDate> jours = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, agendaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date jour = rs.getDate("jour");
                    if (jour != null) {
                        jours.add(jour.toLocalDate());
                    }
                }
            }
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors du chargement des jours non disponibles", e);
            throw new RuntimeException(e);
        }
        return jours;
    }

    private void insertJoursNonDisponibles(Long agendaId, List<LocalDate> jours) {
        String sql = "INSERT INTO JoursNonDisponibles (agenda_mensuel_id, jour) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (LocalDate jour : jours) {
                ps.setLong(1, agendaId);
                ps.setDate(2, Date.valueOf(jour));
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de l'insertion des jours non disponibles", e);
            throw new RuntimeException(e);
        }
    }

    private void deleteJoursNonDisponibles(Long agendaId) {
        String sql = "DELETE FROM JoursNonDisponibles WHERE agenda_mensuel_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, agendaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            ConsoleLogger.error("Erreur lors de la suppression des jours non disponibles", e);
            throw new RuntimeException(e);
        }
    }
}

