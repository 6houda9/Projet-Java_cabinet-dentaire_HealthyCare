package ma.emsi.entities.modules.dossierMedical;

import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.enums.FormeMedicament;

/**
 * Entité représentant un médicament.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Medicament extends BaseEntity {

    private String nom;
    private String laboratoire;
    private String type;
    private FormeMedicament forme;
    private boolean remboursable;
    private Double prixUnitaire;
    private String description;

    private List<Prescription> prescriptions = new ArrayList<>();

    @Override
    public String toString() {
        return """
            Medicament {
                id = %d,
                nom = '%s',
                laboratoire = '%s',
                forme = %s,
                prixUnitaire = %.2f,
                prescriptionCount = %d
            }
            """.formatted(id, nom, laboratoire, forme,
                prixUnitaire != null ? prixUnitaire : 0.0, prescriptions == null ? 0 : prescriptions.size());
    }
}
