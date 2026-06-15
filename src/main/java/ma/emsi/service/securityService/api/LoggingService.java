package ma.emsi.service.securityService.api;

import java.util.List;

/**
 * Service pour gérer les logs système persistants
 */
public interface LoggingService {
    
    /**
     * Enregistre un log système
     * @param level Niveau du log (INFO, WARN, ERROR, DEBUG)
     * @param message Message du log
     */
    void log(String level, String message);
    
    /**
     * Récupère les logs système récents
     * @param limit Nombre maximum de logs à récupérer
     * @return Liste des logs avec [date, level, message]
     */
    List<String[]> getSystemLogs(int limit);
    
    /**
     * Efface tous les logs système
     */
    void clearSystemLogs();
    
    /**
     * Obtient le chemin du fichier de logs
     * @return Chemin absolu du fichier de logs
     */
    String getLogFilePath();
}

