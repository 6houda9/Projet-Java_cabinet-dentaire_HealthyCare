package ma.emsi.entities.modules.dossierMedical;

import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;

/**
 * Entité représentant une intervention médicale lors d'une consultation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class InterventionMedecin extends BaseEntity {

    private Double prixPatient;
    private Integer numDent;

    private Long consultationId;
    private Long acteId;

    private Acte acte;

    @Override
    public String toString() {
        return """
            InterventionMedecin {
                id = %d,
                prixPatient = %.2f,
                numDent = %d,
                acteId = %d
            }
            """.formatted(id, prixPatient != null ? prixPatient : 0.0,
                numDent != null ? numDent : 0, acteId);
    }
}
