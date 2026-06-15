package ma.emsi.mvc.controllers.otherModules.impl;

import lombok.AllArgsConstructor;
import ma.emsi.mvc.controllers.otherModules.api.RolesController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.pages.otherPages.RolesPanel;

import javax.swing.*;

@AllArgsConstructor
public class RolesControllerImpl implements RolesController {
    
    @Override
    public JPanel getView(UserPrincipal principal) {
        return new RolesPanel(principal);
    }
}

