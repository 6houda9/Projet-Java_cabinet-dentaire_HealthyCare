package ma.emsi.entities.modules.patient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.enums.Assurance;
import ma.emsi.entities.modules.enums.Sexe;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Patient extends BaseEntity {

    private String nom;
    private String prenom;
    private String adresse;
    private String telephone;
    private String email;
    private LocalDate dateNaissance;
    private Sexe sexe;
    private Assurance assurance;

    private List<Antecedent> antecedents = new ArrayList<>();

    @Override
    public String toString() {
        return """
            Patient {
                id = %d,
                nom = '%s',
                prenom = '%s',
                adresse = '%s',
                telephone = '%s',
                email = '%s',
                dateNaissance = %s,
                sexe = %s,
                assurance = %s,
                antecedentsCount = %d
            }
            """.formatted(
                id,
                nom,
                prenom,
                adresse,
                telephone,
                email,
                dateNaissance,
                sexe,
                assurance,
                antecedents == null ? 0 : antecedents.size()
            );
    }
}
