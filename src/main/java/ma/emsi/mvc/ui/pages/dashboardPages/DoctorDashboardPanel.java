package ma.emsi.mvc.ui.pages.dashboardPages;

import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.config.ApplicationContext;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.components.StatCard;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.repository.api.ConsultationRepo;
import ma.emsi.repository.api.RDVRepo;
import ma.emsi.repository.api.PatientRepo;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class DoctorDashboardPanel extends JPanel {

    private final UserPrincipal principal;
    private StatCard cardMesConsultations;
    private StatCard cardMesRDV;
    private StatCard cardRDVAujourdhui;
    private StatCard cardPatients;

    public DoctorDashboardPanel(UserPrincipal principal) {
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
        
        cardMesConsultations = new StatCard("Mes Consultations", "0", "Consultations que vous avez effectuées");
        cardMesRDV = new StatCard("Mes Rendez-vous", "0", "Rendez-vous programmés pour vous");
        cardRDVAujourdhui = new StatCard("RDV Aujourd'hui", "0", "Rendez-vous prévus aujourd'hui");
        cardPatients = new StatCard("Total Patients", "0", "Nombre total de patients enregistrés");
        
        statsPanel.add(cardMesConsultations);
        statsPanel.add(cardMesRDV);
        statsPanel.add(cardRDVAujourdhui);
        statsPanel.add(cardPatients);
        
        content.add(statsPanel, BorderLayout.CENTER);
        return content;
    }
    
    private void loadStatistics() {
        try {
            Long medecinId = principal.id();
            Transaction.initTransaction(cnx -> {
                // Mes consultations
                ConsultationRepo consultationRepo = ApplicationContext.getRepoFactory(ConsultationRepo.class).create(cnx);
                int mesConsultations = consultationRepo.findByMedecinId(medecinId).size();
                SwingUtilities.invokeLater(() -> cardMesConsultations.setValue(String.valueOf(mesConsultations)));
                
                // Mes RDV
                RDVRepo rdvRepo = ApplicationContext.getRepoFactory(RDVRepo.class).create(cnx);
                int mesRDV = rdvRepo.findByMedecinId(medecinId).size();
                SwingUtilities.invokeLater(() -> cardMesRDV.setValue(String.valueOf(mesRDV)));
                
                // RDV aujourd'hui
                LocalDate aujourdhui = LocalDate.now();
                int rdvAujourdhui = rdvRepo.findByMedecinIdAndDate(medecinId, aujourdhui).size();
                SwingUtilities.invokeLater(() -> cardRDVAujourdhui.setValue(String.valueOf(rdvAujourdhui)));
                
                // Total patients
                PatientRepo patientRepo = ApplicationContext.getRepoFactory(PatientRepo.class).create(cnx);
                int totalPatients = patientRepo.findAll().size();
                SwingUtilities.invokeLater(() -> cardPatients.setValue(String.valueOf(totalPatients)));
                
                return null;
            });
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors du chargement des statistiques", e);
        }
    }
}
