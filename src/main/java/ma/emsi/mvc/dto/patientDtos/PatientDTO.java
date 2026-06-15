package ma.emsi.mvc.dto.patientDtos;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Data;
import ma.emsi.entities.modules.enums.Assurance;
import ma.emsi.entities.modules.enums.Sexe;

@Data
@Builder
public class PatientDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String adresse;
    private String telephone;
    private String email;
    private LocalDate dateNaissance;
    private Sexe sexe;
    private Assurance assurance;
    private LocalDate dateCreation;
    private List<AntecedentDTO> antecedents;
}

