package ma.emsi.mvc.dto.patientDtos;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import ma.emsi.entities.modules.enums.Assurance;
import ma.emsi.entities.modules.enums.Sexe;

@Builder
public record UpdatePatientRequest(
    Long id,
    String nom,
    String prenom,
    String adresse,
    String telephone,
    String email,
    LocalDate dateNaissance,
    Sexe sexe,
    Assurance assurance,
    List<Long> antecedentIds,
    String modifiePar
) {}

