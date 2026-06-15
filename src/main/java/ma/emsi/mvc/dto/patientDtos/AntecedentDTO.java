package ma.emsi.mvc.dto.patientDtos;

import lombok.Builder;
import lombok.Data;
import ma.emsi.entities.modules.enums.CategorieAntecedent;
import ma.emsi.entities.modules.enums.NiveauRisque;

@Data
@Builder
public class AntecedentDTO {
    private Long id;
    private String nom;
    private CategorieAntecedent categorie;
    private NiveauRisque niveauRisque;
}

