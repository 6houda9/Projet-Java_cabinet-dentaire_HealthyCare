package ma.emsi.mvc.controllers.otherModules.impl;

import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.emsi.mvc.controllers.otherModules.api.UsersController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.pages.otherPages.UsersPanel;

@RequiredArgsConstructor
public class UsersControllerImpl implements UsersController {

    @Override
    public JPanel getView(UserPrincipal principal) {
        // Créer toujours une nouvelle instance pour éviter le cache
        return new UsersPanel(principal);
    }
}
