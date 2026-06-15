package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Certificat;
import ma.emsi.repository.api.common.CrudRepo;

public interface CertificatRepo extends CrudRepo<Certificat, Long> {
    
    /**
     * Trouve tous les certificats d'un dossier médical
     */
    List<Certificat> findByDossierId(Long dossierId);
    
    /**
     * Trouve tous les certificats d'un médecin
     */
    List<Certificat> findByMedecinId(Long medecinId);
}

