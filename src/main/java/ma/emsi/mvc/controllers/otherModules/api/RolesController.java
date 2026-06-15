package ma.emsi.mvc.controllers.otherModules.api;

import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import javax.swing.JPanel;

public interface RolesController {
    JPanel getView(UserPrincipal principal);
}

