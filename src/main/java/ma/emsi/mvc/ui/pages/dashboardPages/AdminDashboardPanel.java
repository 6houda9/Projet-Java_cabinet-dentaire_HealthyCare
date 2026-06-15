package ma.emsi.mvc.ui.pages.dashboardPages;

import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.config.ApplicationContext;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.components.StatCard;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.repository.api.*;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminDashboardPanel extends JPanel {

    private final UserPrincipal principal;
    private StatCard cardPatients;
    private StatCard cardUsers;
    private StatCard cardConsultations;
    private StatCard cardFactures;

    public AdminDashboardPanel(UserPrincipal principal) {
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
        
        cardPatients = new StatCard("Total Patients", "0", "Nombre total de patients enregistrés");
        cardUsers = new StatCard("Total Utilisateurs", "0", "Nombre total d'utilisateurs du système");
        cardConsultations = new StatCard("Total Consultations", "0", "Nombre total de consultations effectuées");
        cardFactures = new StatCard("Total Factures", "0", "Nombre total de factures générées");
        
        statsPanel.add(cardPatients);
        statsPanel.add(cardUsers);
        statsPanel.add(cardConsultations);
        statsPanel.add(cardFactures);
        
        content.add(statsPanel, BorderLayout.CENTER);
        return content;
    }
    
    private void loadStatistics() {
        try {
            Transaction.initTransaction(cnx -> {
                // Patients
                PatientRepo patientRepo = ApplicationContext.getRepoFactory(PatientRepo.class).create(cnx);
                int totalPatients = patientRepo.findAll().size();
                SwingUtilities.invokeLater(() -> cardPatients.setValue(String.valueOf(totalPatients)));
                
                // Utilisateurs
                UserRepo userRepo = ApplicationContext.getRepoFactory(UserRepo.class).create(cnx);
                int totalUsers = userRepo.findAll().size();
                SwingUtilities.invokeLater(() -> cardUsers.setValue(String.valueOf(totalUsers)));
                
                // Consultations
                ConsultationRepo consultationRepo = ApplicationContext.getRepoFactory(ConsultationRepo.class).create(cnx);
                int totalConsultations = consultationRepo.findAll().size();
                SwingUtilities.invokeLater(() -> cardConsultations.setValue(String.valueOf(totalConsultations)));
                
                // Factures
                FactureRepo factureRepo = ApplicationContext.getRepoFactory(FactureRepo.class).create(cnx);
                int totalFactures = factureRepo.findAll().size();
                SwingUtilities.invokeLater(() -> cardFactures.setValue(String.valueOf(totalFactures)));
                
                return null;
            });
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors du chargement des statistiques", e);
        }
    }
}
