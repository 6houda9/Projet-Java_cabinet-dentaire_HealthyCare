package ma.emsi.service.securityService.impl;

import ma.emsi.service.securityService.api.LoggingService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implémentation du service de logging avec écriture dans un fichier
 */
public class LoggingServiceImpl implements LoggingService {
    
    private static final String LOG_DIR = System.getProperty("user.home") + File.separator + "DesktopAppLogs";
    private static final String LOG_FILE = "system.log";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_LOG_SIZE = 10 * 1024 * 1024; // 10 MB
    
    private Path logFilePath;
    
    public LoggingServiceImpl() {
        try {
            Path logDir = Paths.get(LOG_DIR);
            if (!Files.exists(logDir)) {
                Files.createDirectories(logDir);
            }
            this.logFilePath = logDir.resolve(LOG_FILE);
            
            // Vérifier la taille du fichier et le rotation si nécessaire
            if (Files.exists(logFilePath) && Files.size(logFilePath) > MAX_LOG_SIZE) {
                rotateLogFile();
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de l'initialisation du système de logging: " + e.getMessage());
        }
    }
    
    @Override
    public void log(String level, String message) {
        if (logFilePath == null) return;
        
        try {
            String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
            String logLine = String.format("[%s] [%s] %s%n", timestamp, level, message);
            
            Files.writeString(logFilePath, logLine, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du log: " + e.getMessage());
        }
    }
    
    @Override
    public List<String[]> getSystemLogs(int limit) {
        if (logFilePath == null || !Files.exists(logFilePath)) {
            return Collections.emptyList();
        }
        
        List<String[]> logs = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(logFilePath);
            
            // Prendre les dernières lignes (les plus récentes)
            int startIndex = Math.max(0, lines.size() - limit);
            for (int i = lines.size() - 1; i >= startIndex && logs.size() < limit; i--) {
                String line = lines.get(i);
                if (line.trim().isEmpty()) continue;
                
                // Parser le log: [timestamp] [level] message
                String[] parts = parseLogLine(line);
                if (parts != null && parts.length == 3) {
                    logs.add(0, parts); // Ajouter au début pour avoir l'ordre chronologique
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture des logs: " + e.getMessage());
        }
        
        return logs;
    }
    
    @Override
    public void clearSystemLogs() {
        if (logFilePath == null) return;
        
        try {
            if (Files.exists(logFilePath)) {
                Files.delete(logFilePath);
                // Créer un nouveau fichier vide
                Files.createFile(logFilePath);
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de l'effacement des logs: " + e.getMessage());
        }
    }
    
    @Override
    public String getLogFilePath() {
        return logFilePath != null ? logFilePath.toAbsolutePath().toString() : "";
    }
    
    /**
     * Parse une ligne de log au format [timestamp] [level] message
     */
    private String[] parseLogLine(String line) {
        try {
            int firstBracket = line.indexOf('[');
            int firstCloseBracket = line.indexOf(']', firstBracket);
            if (firstBracket == -1 || firstCloseBracket == -1) return null;
            
            String timestamp = line.substring(firstBracket + 1, firstCloseBracket);
            
            int secondBracket = line.indexOf('[', firstCloseBracket + 1);
            int secondCloseBracket = line.indexOf(']', secondBracket);
            if (secondBracket == -1 || secondCloseBracket == -1) return null;
            
            String level = line.substring(secondBracket + 1, secondCloseBracket);
            String message = line.substring(secondCloseBracket + 1).trim();
            
            return new String[]{timestamp, level, message};
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Rotation du fichier de logs quand il devient trop grand
     */
    private void rotateLogFile() {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path rotatedFile = logFilePath.getParent().resolve("system_" + timestamp + ".log");
            Files.move(logFilePath, rotatedFile);
            Files.createFile(logFilePath);
        } catch (IOException e) {
            System.err.println("Erreur lors de la rotation du fichier de logs: " + e.getMessage());
        }
    }
}

