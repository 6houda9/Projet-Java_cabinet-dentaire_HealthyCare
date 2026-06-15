package ma.emsi.entities.modules.cabinet;

import java.time.LocalDateTime;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;

/**
 * Entité représentant les charges du cabinet.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Charges extends BaseEntity {

    private String titre;
    private String description;
    private Double montant;
    private LocalDateTime date;

    private CabinetMedical cabinet;

    @Override
    public String toString() {
        return """
            Charges {
                id = %d,
                titre = '%s',
                montant = %.2f,
                date = %s
            }
            """.formatted(id, titre, montant, date);
    }
}
