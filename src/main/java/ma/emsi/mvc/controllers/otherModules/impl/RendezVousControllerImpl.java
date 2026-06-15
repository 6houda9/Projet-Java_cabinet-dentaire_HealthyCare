package ma.emsi.mvc.controllers.otherModules.impl;

import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.mvc.controllers.otherModules.api.RendezVousController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.agendaDtos.CreateRDVRequest;
import ma.emsi.mvc.dto.agendaDtos.RDVDTO;
import ma.emsi.mvc.ui.pages.otherPages.RendezVousPanel;
import ma.emsi.service.agendaService.api.AgendaService;
import ma.emsi.service.common.Transaction;
import ma.emsi.repository.api.RDVRepo;
import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.agenda.RDV;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.entities.modules.enums.Mois;

@RequiredArgsConstructor
public class RendezVousControllerImpl implements RendezVousController {

    private final AgendaService agendaService;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) {
            cached = new RendezVousPanel(principal);
        }
        return cached;
    }

    @Override
    public List<RDVDTO> getAllRDV() {
        ConsoleLogger.info("Récupération de tous les rendez-vous");
        return Transaction.initTransaction((c) -> {
            RDVRepo repo = ApplicationContext.getRepoFactory(RDVRepo.class).create(c);
            return repo.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        });
    }

    @Override
    public List<RDVDTO> getRDVByPatient(Long patientId) {
        ConsoleLogger.info("Récupération des RDV pour patient " + patientId);
        List<RDV> rdvs = agendaService.getRDVByPatient(patientId);
        return rdvs.stream().map(this::toDTO).collect(Collectors.toList());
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
        var agenda = agendaService.getOrCreateAgenda(request.medecinId(), mois, annee);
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
    public void annulerRDV(Long rdvId, String raison) {
        ConsoleLogger.info("Annulation du RDV " + rdvId + " - Raison: " + raison);
        agendaService.annulerRDV(rdvId, raison);
    }

    @Override
    public RDVDTO updateStatutRDV(Long rdvId, StatutRDV nouveauStatut) {
        ConsoleLogger.info("Mise à jour du statut du RDV " + rdvId + " vers " + nouveauStatut);
        RDV updated = agendaService.updateStatutRDV(rdvId, nouveauStatut);
        return toDTO(updated);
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

