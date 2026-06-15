package ma.emsi.entities.modules.dossierMedical;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.enums.StatutConsultation;
import ma.emsi.entities.modules.users.Medecin;

/**
 * Entité représentant une consultation médicale.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Consultation extends BaseEntity {

    private LocalDate dateConsultation;
    private StatutConsultation statut;
    private String observationMedecin;

    private DossierMedical dossierMedical;
    private Medecin medecin;

    private List<InterventionMedecin> interventions = new ArrayList<>();

    @Override
    public String toString() {
        return """
            Consultation {
                id = %d,
                date = %s,
                statut = %s,
                interventionsCount = %d
            }
            """.formatted(id, dateConsultation, statut,
                interventions == null ? 0 : interventions.size());
    }
}
