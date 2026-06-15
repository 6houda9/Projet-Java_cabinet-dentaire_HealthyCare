package ma.emsi.mvc.controllers.otherModules.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.mvc.controllers.otherModules.api.FacturesController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;
import ma.emsi.mvc.ui.pages.otherPages.FacturesPanel;
import ma.emsi.service.dossierMedicalService.api.FactureService;
import ma.emsi.entities.modules.dossierMedical.Facture;

@RequiredArgsConstructor
public class FacturesControllerImpl implements FacturesController {

    private final FactureService factureService;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) {
            cached = new FacturesPanel(principal);
        }
        return cached;
    }

    @Override
    public List<FactureDTO> getAllFactures() {
        ConsoleLogger.info("Récupération de toutes les factures");
        List<Facture> factures = factureService.findAll();
        return factures.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<FactureDTO> getFacturesByPatient(Long patientId) {
        ConsoleLogger.info("Récupération des factures pour patient " + patientId);
        List<Facture> factures = factureService.findByPatientId(patientId);
        return factures.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<FactureDTO> getFacturesByPeriod(LocalDateTime start, LocalDateTime end) {
        ConsoleLogger.info("Récupération des factures pour la période " + start + " - " + end);
        List<Facture> factures = factureService.findByPeriod(start.toLocalDate(), end.toLocalDate());
        return factures.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public FactureDTO getFactureById(Long factureId) {
        ConsoleLogger.info("Récupération de la facture " + factureId);
        Facture facture = factureService.findById(factureId);
        return facture != null ? toDTO(facture) : null;
    }

    private FactureDTO toDTO(Facture facture) {
        String patientNom = null;
        if (facture.getSituationFinanciere() != null && 
            facture.getSituationFinanciere().getDossierMedical() != null &&
            facture.getSituationFinanciere().getDossierMedical().getPatient() != null) {
            patientNom = facture.getSituationFinanciere().getDossierMedical().getPatient().getNom();
        }
        
        return new FactureDTO(
            facture.getId(),
            facture.getSituationFinanciere() != null ? facture.getSituationFinanciere().getId() : null,
            facture.getTotaleFacture() != null ? facture.getTotaleFacture() : 0.0,
            facture.getTotalePaye() != null ? facture.getTotalePaye() : 0.0,
            facture.getReste() != null ? facture.getReste() : 0.0,
            facture.getStatut(),
            facture.getDateFacture(),
            patientNom
        );
    }
}

