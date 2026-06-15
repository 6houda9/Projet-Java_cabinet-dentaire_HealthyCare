package ma.emsi.mvc.controllers.otherModules.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.*;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;
import ma.emsi.mvc.dto.dossierMedicalDtos.SituationFinanciereDTO;

public interface CaisseController {
    JPanel getView(UserPrincipal principal);
    
    /**
     * Enregistre un paiement
     */
    FactureDTO enregistrerPaiement(Long factureId, BigDecimal montant, String modePaiement, String creePar);
    
    /**
     * Trouve les factures en attente
     */
    List<FactureDTO> getFacturesEnAttente();
    
    /**
     * Trouve les factures dans une période
     */
    List<FactureDTO> getFacturesByPeriod(LocalDateTime start, LocalDateTime end);
    
    /**
     * Calcule le total des encaissements d'une journée
     */
    BigDecimal getTotalEncaissementsJour(LocalDateTime date);
    
    /**
     * Trouve les situations financières en retard
     */
    List<SituationFinanciereDTO> getSituationsEnRetard();
}
