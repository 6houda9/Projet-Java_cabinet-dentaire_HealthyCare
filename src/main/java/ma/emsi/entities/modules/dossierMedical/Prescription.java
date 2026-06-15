package ma.emsi.entities.modules.dossierMedical;

import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;

/**
 * Entité représentant une prescription de médicament dans une ordonnance.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Prescription extends BaseEntity {

    private Integer quantite;
    private String frequence;
    private Integer dureeEnJours;

    private Ordonnance ordonnance;
    private Medicament medicament;

    @Override
    public String toString() {
        return """
            Prescription {
                id = %d,
                medicamentId = %s,
                quantite = %d,
                frequence = '%s',
                dureeEnJours = %d
            }
            """.formatted(id, medicament != null ? medicament.getId() : "null", quantite, frequence, dureeEnJours);
    }
}
