package ma.emsi.entities.modules.dossierMedical;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.patient.Patient;

/**
 * Entité représentant le dossier médical d'un patient.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DossierMedical extends BaseEntity {

    private LocalDate dateCreation;
    private Patient patient;

    private List<Consultation> consultations = new ArrayList<>();
    private List<Ordonnance> ordonnances = new ArrayList<>();
    private List<Certificat> certificats = new ArrayList<>();
    private SituationFinanciere situationFinanciere;

    @Override
    public String toString() {
        return """
            DossierMedical {
                id = %d,
                patientId = %s,
                dateCreation = %s,
                consultationsCount = %d
            }
            """.formatted(id, patient != null ? patient.getId() : "null", dateCreation,
                consultations == null ? 0 : consultations.size());
    }
}
