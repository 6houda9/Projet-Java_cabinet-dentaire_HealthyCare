package ma.emsi.entities.modules.dossierMedical;

import java.time.LocalDate;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;
import ma.emsi.entities.modules.users.Medecin;

/**
 * Entité représentant un certificat médical.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Certificat extends BaseEntity {

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer duree;
    private String noteMedecin;

    private DossierMedical dossierMedical;
    private Medecin medecin;

    @Override
    public String toString() {
        return """
            Certificat {
                id = %d,
                dateDebut = %s,
                dateFin = %s,
                duree = %d jours
            }
            """.formatted(id, dateDebut, dateFin, duree);
    }
}
