package ma.emsi.mvc.controllers.otherModules.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.mvc.controllers.otherModules.api.AgendaController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.agendaDtos.CreateRDVRequest;
import ma.emsi.mvc.dto.agendaDtos.RDVDTO;
import ma.emsi.mvc.ui.pages.otherPages.AgendaPanel;
import ma.emsi.service.agendaService.api.AgendaService;
import ma.emsi.entities.modules.agenda.AgendaMensuel;
import ma.emsi.entities.modules.agenda.RDV;
import ma.emsi.entities.modules.enums.Mois;
import ma.emsi.entities.modules.enums.StatutRDV;

@RequiredArgsConstructor
public class AgendaControllerImpl implements AgendaController {

    private final AgendaService agendaService;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) {
            cached = new AgendaPanel(principal);
        }
        return cached;
    }

    @Override
    public AgendaMensuel getOrCreateAgenda(Long medecinId, Mois mois, Integer annee) {
        ConsoleLogger.info("Création/récupération de l'agenda pour médecin " + medecinId + " - " + mois + " " + annee);
        return agendaService.getOrCreateAgenda(medecinId, mois, annee);
    }

    @Override
    public AgendaMensuel loadAgendaWithRDV(Long agendaId) {
        ConsoleLogger.info("Chargement de l'agenda avec RDV pour agendaId=" + agendaId);
        return agendaService.loadAgendaWithRDV(agendaId);
    }

    @Override
    public RDVDTO planifierRDV(CreateRDVRequest request) {
        ConsoleLogger.info("Planification d'un nouveau RDV pour patient " + request.patientId() + " avec médecin " + request.medecinId());
        
        RDV rdv = new RDV();
        rdv.setDate(request.date());
        rdv.setHeure(request.heure());
        rdv.setMotif(request.motif());
        rdv.setStatut(StatutRDV.PLANIFIE);
        rdv.setCreePar(request.creePar());
        
        // Créer les objets Patient et Medecin avec juste les IDs
        ma.emsi.entities.modules.patient.Patient patient = new ma.emsi.entities.modules.patient.Patient();
        patient.setId(request.patientId());
        rdv.setPatient(patient);
        
        ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
        medecin.setId(request.medecinId());
        rdv.setMedecin(medecin);
        
        // Récupérer l'agenda pour le mois/année
        Mois mois = Mois.fromLocalDate(request.date());
        Integer annee = request.date().getYear();
        AgendaMensuel agenda = agendaService.getOrCreateAgenda(request.medecinId(), mois, annee);
        rdv.setAgendaMensuelId(agenda.getId());
        
        // Optionnel : dossier médical
        if (request.dossierMedicalId() != null) {
            ma.emsi.entities.modules.dossierMedical.DossierMedical dossier = new ma.emsi.entities.modules.dossierMedical.DossierMedical();
            dossier.setId(request.dossierMedicalId());
            rdv.setDossierMedical(dossier);
        }
        
        RDV created = agendaService.planifierRDV(rdv);
        return toDTO(created);
    }

    @Override
    public RDVDTO updateStatutRDV(Long rdvId, StatutRDV nouveauStatut) {
        ConsoleLogger.info("Mise à jour du statut du RDV " + rdvId + " vers " + nouveauStatut);
        RDV updated = agendaService.updateStatutRDV(rdvId, nouveauStatut);
        return toDTO(updated);
    }

    @Override
    public void annulerRDV(Long rdvId, String raison) {
        ConsoleLogger.info("Annulation du RDV " + rdvId + " - Raison: " + raison);
        agendaService.annulerRDV(rdvId, raison);
    }

    @Override
    public List<RDVDTO> getRDVByMedecinAndDate(Long medecinId, LocalDate date) {
        ConsoleLogger.info("Récupération des RDV pour médecin " + medecinId + " à la date " + date);
        List<RDV> rdvs = agendaService.getRDVByMedecinAndDate(medecinId, date);
        return rdvs.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<RDVDTO> getRDVByPatient(Long patientId) {
        ConsoleLogger.info("Récupération des RDV pour patient " + patientId);
        List<RDV> rdvs = agendaService.getRDVByPatient(patientId);
        return rdvs.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public boolean isCreneauDisponible(Long medecinId, LocalDate date, LocalTime heure) {
        return agendaService.isCreneauDisponible(medecinId, date, heure);
    }

    @Override
    public List<RDVDTO> getRDVAVenir(Long medecinId) {
        ConsoleLogger.info("Récupération des RDV à venir pour médecin " + medecinId);
        List<RDV> rdvs = agendaService.getRDVAVenir(medecinId);
        return rdvs.stream().map(this::toDTO).collect(Collectors.toList());
    }

    private RDVDTO toDTO(RDV rdv) {
        RDVDTO.RDVDTOBuilder builder = RDVDTO.builder()
            .id(rdv.getId())
            .agendaMensuelId(rdv.getAgendaMensuelId())
            .date(rdv.getDate())
            .heure(rdv.getHeure())
            .motif(rdv.getMotif())
            .statut(rdv.getStatut())
            .noteMedecin(rdv.getNoteMedecin());
        
        if (rdv.getPatient() != null) {
            builder.patientId(rdv.getPatient().getId())
                   .patientNom(rdv.getPatient().getNom())
                   .patientPrenom(rdv.getPatient().getPrenom());
        }
        
        if (rdv.getMedecin() != null) {
            builder.medecinId(rdv.getMedecin().getId())
                   .medecinNom(rdv.getMedecin().getNom());
        }
        
        if (rdv.getDossierMedical() != null) {
            builder.dossierMedicalId(rdv.getDossierMedical().getId());
        }
        
        return builder.build();
    }
}

