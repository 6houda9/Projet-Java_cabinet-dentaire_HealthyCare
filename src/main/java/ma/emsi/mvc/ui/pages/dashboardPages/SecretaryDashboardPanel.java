package ma.emsi.mvc.ui.pages.dashboardPages;

import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.enums.StatutFacture;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.components.StatCard;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.repository.api.FactureRepo;
import ma.emsi.repository.api.RDVRepo;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class SecretaryDashboardPanel extends JPanel {

    private final UserPrincipal principal;
    private StatCard cardRDV;
    private StatCard cardRDVAujourdhui;
    private StatCard cardFacturesAttente;
    private StatCard cardFacturesPayees;

    public SecretaryDashboardPanel(UserPrincipal principal) {
        this.principal = principal;
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        
        loadStatistics();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("Tableau de Bord");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Bienvenue, " + principal.nom());
        subtitle.setFont(DesignSystem.FONT_SUBTITLE);
        subtitle.setForeground(DesignSystem.TEXT_SECONDARY);

        JPanel leftPanel = new JPanel(new GridLayout(0, 1, DesignSystem.SPACING_XS, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(title);
        leftPanel.add(subtitle);

        header.add(leftPanel, BorderLayout.WEST);
        return header;
    }

    private JComponent buildContent() {
        JPanel content = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        content.setOpaque(false);
        
        // Cartes de statistiques
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        statsPanel.setOpaque(false);
        
        cardRDV = new StatCard("Total Rendez-vous", "0", "Nombre total de rendez-vous programmés");
        cardRDVAujourdhui = new StatCard("RDV Aujourd'hui", "0", "Rendez-vous prévus aujourd'hui");
        cardFacturesAttente = new StatCard("Factures En Attente", "0", "Factures en attente de paiement");
        cardFacturesPayees = new StatCard("Factures Payées", "0", "Factures déjà payées");
        
        statsPanel.add(cardRDV);
        statsPanel.add(cardRDVAujourdhui);
        statsPanel.add(cardFacturesAttente);
        statsPanel.add(cardFacturesPayees);
        
        content.add(statsPanel, BorderLayout.CENTER);
        return content;
    }
    
    private void loadStatistics() {
        try {
            Transaction.initTransaction(cnx -> {
                // Total RDV
                RDVRepo rdvRepo = ApplicationContext.getRepoFactory(RDVRepo.class).create(cnx);
                int totalRDV = rdvRepo.findAll().size();
                SwingUtilities.invokeLater(() -> cardRDV.setValue(String.valueOf(totalRDV)));
                
                // RDV aujourd'hui (tous les médecins)
                LocalDate aujourdhui = LocalDate.now();
                int rdvAujourdhui = 0;
                List<ma.emsi.entities.modules.agenda.RDV> allRDV = rdvRepo.findAll();
                for (ma.emsi.entities.modules.agenda.RDV rdv : allRDV) {
                    if (rdv.getDate() != null && rdv.getDate().equals(aujourdhui)) {
                        rdvAujourdhui++;
                    }
                }
                final int finalRdvAujourdhui = rdvAujourdhui;
                SwingUtilities.invokeLater(() -> cardRDVAujourdhui.setValue(String.valueOf(finalRdvAujourdhui)));
                
                // Factures en attente
                FactureRepo factureRepo = ApplicationContext.getRepoFactory(FactureRepo.class).create(cnx);
                int facturesAttente = factureRepo.findByStatut(StatutFacture.EN_ATTENTE).size();
                SwingUtilities.invokeLater(() -> cardFacturesAttente.setValue(String.valueOf(facturesAttente)));
                
                // Factures payées
                int facturesPayees = factureRepo.findByStatut(StatutFacture.PAYEE).size();
                SwingUtilities.invokeLater(() -> cardFacturesPayees.setValue(String.valueOf(facturesPayees)));
                
                return null;
            });
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors du chargement des statistiques", e);
        }
    }
}
