package ma.emsi.entities.modules.cabinet;

import java.time.LocalDate;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.enums.CategorieStatistique;

/**
 * Entité représentant les statistiques du cabinet.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Statistiques extends BaseEntity {

    private String nom;
    private CategorieStatistique categorie;
    private Double chiffre;
    private LocalDate dateCalcul;

    private CabinetMedical cabinet;

    @Override
    public String toString() {
        return """
            Statistiques {
                id = %d,
                nom = '%s',
                categorie = %s,
                chiffre = %.2f,
                dateCalcul = %s
            }
            """.formatted(id, nom, categorie, chiffre, dateCalcul);
    }
}
