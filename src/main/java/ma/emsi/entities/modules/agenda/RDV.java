package ma.emsi.entities.modules.agenda;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.entities.modules.patient.Patient;
import ma.emsi.entities.modules.users.Medecin;

/**
 * Entité représentant un rendez-vous.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RDV extends BaseEntity {

    private LocalDate date;
    private LocalTime heure;
    private String motif;
    private StatutRDV statut;
    private String noteMedecin;

    private Long agendaMensuelId;

    private Patient patient;
    private Medecin medecin;
    private DossierMedical dossierMedical;

    @Override
    public String toString() {
        return """
            RDV {
                id = %d,
                date = %s,
                heure = %s,
                motif = '%s',
                statut = %s
            }
            """.formatted(id, date, heure, motif, statut);
    }
}
