package ma.emsi.entities.modules.agenda;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import ma.emsi.entities.modules.enums.Mois;

/**
 * Entité représentant l'agenda mensuel d'un médecin.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AgendaMensuel {

    private Long id;
    private Mois mois;
    private Integer annee;
    private List<LocalDate> joursNonDisponibles = new ArrayList<>();
    private Long medecinId;
    private List<RDV> rendezVous = new ArrayList<>();

    public boolean isJourDisponible(LocalDate date) {
        return joursNonDisponibles == null || !joursNonDisponibles.contains(date);
    }

    @Override
    public String toString() {
        return """
            AgendaMensuel {
                id = %d,
                mois = %s,
                annee = %d,
                joursNonDisponiblesCount = %d,
                rdvCount = %d
            }
            """.formatted(id, mois, annee,
                joursNonDisponibles == null ? 0 : joursNonDisponibles.size(),
                rendezVous == null ? 0 : rendezVous.size());
    }
}
