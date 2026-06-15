package ma.emsi.entities.modules.dossierMedical;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.users.Medecin;

/**
 * Entité représentant une ordonnance médicale.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Ordonnance extends BaseEntity {

    private LocalDate date;
    private DossierMedical dossierMedical;
    private Medecin medecin;

    private List<Prescription> prescriptions = new ArrayList<>();

    @Override
    public String toString() {
        return """
            Ordonnance {
                id = %d,
                date = %s,
                prescriptionsCount = %d
            }
            """.formatted(id, date,
                prescriptions == null ? 0 : prescriptions.size());
    }
}
