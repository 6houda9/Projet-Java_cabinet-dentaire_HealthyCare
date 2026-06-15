package ma.emsi.entities.modules.dossierMedical;

import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.enums.StatutSituationFinanciere;

/**
 * Entité représentant la situation financière d'un patient.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SituationFinanciere extends BaseEntity {

    private Double totaleDesActes;
    private Double totalePaye;
    private Double credit;
    private StatutSituationFinanciere statut;
    private boolean enPromo;

    private DossierMedical dossierMedical;

    private List<Facture> factures = new ArrayList<>();

    public Double getReste() {
        if (totaleDesActes == null || totalePaye == null) return 0.0;
        return totaleDesActes - totalePaye;
    }

    @Override
    public String toString() {
        return """
            SituationFinanciere {
                id = %d,
                totaleDesActes = %.2f,
                totalePaye = %.2f,
                reste = %.2f,
                statut = %s
            }
            """.formatted(id,
                totaleDesActes != null ? totaleDesActes : 0.0,
                totalePaye != null ? totalePaye : 0.0,
                getReste(),
                statut);
    }
}
