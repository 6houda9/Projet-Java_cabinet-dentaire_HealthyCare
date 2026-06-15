package ma.emsi.mvc.dto.agendaDtos;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Builder;
import lombok.Data;
import ma.emsi.entities.modules.enums.StatutRDV;

@Data
@Builder
public class RDVDTO {
    private Long id;
    private Long agendaMensuelId;
    private Long patientId;
    private String patientNom;
    private String patientPrenom;
    private Long medecinId;
    private String medecinNom;
    private Long dossierMedicalId;
    private LocalDate date;
    private LocalTime heure;
    private String motif;
    private StatutRDV statut;
    private String noteMedecin;
}

