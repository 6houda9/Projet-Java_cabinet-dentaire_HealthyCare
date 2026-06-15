package ma.emsi.entities.modules.patient;

import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.enums.CategorieAntecedent;
import ma.emsi.entities.modules.enums.NiveauRisque;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Antecedent extends BaseEntity {

    private String nom;
    private CategorieAntecedent categorie;
    private NiveauRisque niveauRisque;

    private List<Patient> patients = new ArrayList<>();

    @Override
    public String toString() {
        return """
            Antecedent {
                id = %d,
                nom = '%s',
                categorie = %s,
                niveauRisque = %s,
                patientsCount = %d
            }
            """.formatted(
                id,
                nom,
                categorie,
                niveauRisque,
                patients == null ? 0 : patients.size()
            );
    }
}
