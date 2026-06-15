package ma.emsi.service.caisseService.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;
import ma.emsi.mvc.dto.dossierMedicalDtos.SituationFinanciereDTO;

public interface CaisseService {
    
    /**
     * Enregistre un paiement pour une facture
     */
    FactureDTO enregistrerPaiement(Long factureId, BigDecimal montant, String modePaiement, String creePar);
    
    /**
     * Trouve toutes les factures en attente de paiement
     */
    List<FactureDTO> getFacturesEnAttente();
    
    /**
     * Trouve les factures d'un patient
     */
    List<FactureDTO> getFacturesByPatient(Long patientId);
    
    /**
     * Trouve les factures dans une période
     */
    List<FactureDTO> getFacturesByPeriod(LocalDateTime start, LocalDateTime end);
    
    /**
     * Calcule le total des encaissements d'une journée
     */
    BigDecimal getTotalEncaissementsJour(LocalDateTime date);
    
    /**
     * Calcule le total des encaissements d'un mois
     */
    BigDecimal getTotalEncaissementsMois(int mois, int annee);
    
    /**
     * Trouve les situations financières en retard
     */
    List<SituationFinanciereDTO> getSituationsEnRetard();
    
    /**
     * Génère un reçu de paiement
     */
    String genererRecu(Long factureId);
}

