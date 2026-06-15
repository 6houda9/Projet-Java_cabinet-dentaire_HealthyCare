package ma.emsi.mvc.dto.agendaDtos;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Builder;

@Builder
public record CreateRDVRequest(
    Long patientId,
    Long medecinId,
    Long dossierMedicalId,
    LocalDate date,
    LocalTime heure,
    String motif,
    String creePar
) {}

