package ma.emsi.mvc.controllers.profileModule.impl;



import java.util.function.Consumer;
import javax.swing.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import ma.emsi.mvc.controllers.profileModule.api.ProfileController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.profileDtos.ProfileData;
import ma.emsi.mvc.ui.pages.profilePages.ProfilePanel;
import ma.emsi.service.profileService.api.ProfileService;

@Getter @Setter
@AllArgsConstructor
public class ProfileControllerImpl implements ProfileController {

    private final ProfileService service;

    @Override
    public JPanel getView(UserPrincipal principal) {
        return getView(principal, null);


    }

    @Override
    public JPanel getView(UserPrincipal principal, Consumer<ProfileData> onProfileSaved) {
        if (principal == null || principal.id() == null) {
            return new JPanel(); // ou panel "Session invalide"
        }
        
        ProfileData data = null;
        try {
            data = service.loadByUserId(principal.id());
        } catch (Exception e) {
            // Gérer les erreurs de connexion gracieusement
            JPanel errorPanel = new JPanel();
            errorPanel.setLayout(new java.awt.BorderLayout());
            JLabel errorLabel = new JLabel("<html><div style='text-align: center; padding: 20px;'>" +
                    "<h3 style='color: #e74c3c;'>Erreur de connexion</h3>" +
                    "<p>Le serveur MySQL n'est pas accessible.</p>" +
                    "<p>Veuillez vérifier que MySQL est démarré.</p>" +
                    "</div></html>", JLabel.CENTER);
            errorPanel.add(errorLabel, java.awt.BorderLayout.CENTER);
            return errorPanel;
        }

        // ✅ IMPORTANT : ProfilePanel doit accepter ce callback
        return new ProfilePanel(this, service, data, onProfileSaved);
    }
}
