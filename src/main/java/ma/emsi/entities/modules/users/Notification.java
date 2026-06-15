package ma.emsi.entities.modules.users;

import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.base.BaseEntity;

/**
 * Entité représentant une notification pour un utilisateur.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Notification extends BaseEntity {

    private Utilisateur utilisateur;
    private String type; // INFO, RAPPEL, SYSTÈME, ALERTE
    private String titre;
    private String message;
    private Boolean lu;

    @Override
    public String toString() {
        return """
            Notification {
                id = %d,
                utilisateurId = %s,
                type = '%s',
                titre = '%s',
                lu = %s
            }
            """.formatted(
                id,
                utilisateur != null ? utilisateur.getId() : "null",
                type,
                titre,
                lu != null ? lu : false
            );
    }
}

