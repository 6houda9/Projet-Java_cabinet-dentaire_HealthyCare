package ma.emsi.entities.modules.dossierMedical;

import java.time.LocalDateTime;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.enums.StatutFacture;

/**
 * Entité représentant une facture.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Facture extends BaseEntity {

    private Double totaleFacture;
    private Double totalePaye;
    private Double reste;
    private StatutFacture statut;
    private LocalDateTime dateFacture;

    private SituationFinanciere situationFinanciere;

    public void calculerReste() {
        if (totaleFacture != null && totalePaye != null) {
            this.reste = totaleFacture - totalePaye;
        }
    }

    @Override
    public String toString() {
        return """
            Facture {
                id = %d,
                totaleFacture = %.2f,
                totalePaye = %.2f,
                reste = %.2f,
                statut = %s,
                dateFacture = %s
            }
            """.formatted(id,
                totaleFacture != null ? totaleFacture : 0.0,
                totalePaye != null ? totalePaye : 0.0,
                reste != null ? reste : 0.0,
                statut, dateFacture);
    }
}
