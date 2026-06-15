package ma.emsi.entities.modules.dossierMedical;

import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;

/**
 * Entité représentant un acte médical dentaire.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Acte extends BaseEntity {

    private String libelle;
    private String categorie;
    private Double prixBase;

    private List<InterventionMedecin> interventions = new ArrayList<>();

    @Override
    public String toString() {
        return """
            Acte {
                id = %d,
                libelle = '%s',
                categorie = '%s',
                prixBase = %.2f,
                interventionsCount = %d
            }
            """.formatted(id, libelle, categorie, prixBase != null ? prixBase : 0.0, interventions == null ? 0 : interventions.size());
    }
}
