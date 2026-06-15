package ma.emsi.mvc.controllers.otherModules.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.mvc.controllers.otherModules.api.CaisseController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;
import ma.emsi.mvc.dto.dossierMedicalDtos.SituationFinanciereDTO;
import ma.emsi.mvc.ui.pages.otherPages.CaissePanel;
import ma.emsi.service.caisseService.api.CaisseService;

@RequiredArgsConstructor
public class CaisseControllerImpl implements CaisseController {

    private final CaisseService caisseService;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) cached = new CaissePanel(principal);
        return cached;
    }

    @Override
    public FactureDTO enregistrerPaiement(Long factureId, BigDecimal montant, String modePaiement, String creePar) {
        ConsoleLogger.info("Enregistrement d'un paiement pour la facture " + factureId);
        return caisseService.enregistrerPaiement(factureId, montant, modePaiement, creePar);
    }

    @Override
    public List<FactureDTO> getFacturesEnAttente() {
        ConsoleLogger.info("Récupération des factures en attente");
        return caisseService.getFacturesEnAttente();
    }

    @Override
    public List<FactureDTO> getFacturesByPeriod(LocalDateTime start, LocalDateTime end) {
        ConsoleLogger.info("Récupération des factures pour la période " + start + " - " + end);
        return caisseService.getFacturesByPeriod(start, end);
    }

    @Override
    public BigDecimal getTotalEncaissementsJour(LocalDateTime date) {
        ConsoleLogger.info("Calcul du total des encaissements pour " + date);
        return caisseService.getTotalEncaissementsJour(date);
    }

    @Override
    public List<SituationFinanciereDTO> getSituationsEnRetard() {
        ConsoleLogger.info("Récupération des situations financières en retard");
        return caisseService.getSituationsEnRetard();
    }
}
