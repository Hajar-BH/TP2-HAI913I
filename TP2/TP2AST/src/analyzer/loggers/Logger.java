package analyzer.loggers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Classe de base abstraite pour notre système de logging.
// Utilise le pattern "Chaîne de Responsabilité".
public abstract class Logger {
    // Le niveau minimum que ce logger spécifique va traiter.
    protected LogLevel minimumLevel;
    // Le logger suivant dans la chaîne (peut être null).
    protected Logger nextLogger;

    // Formatteur pour afficher l'heure (partagé).
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // Constructeur : chaque logger doit avoir un niveau minimum.
    public Logger(LogLevel minimumLevel) {
        this.minimumLevel = minimumLevel;
    }

    // Méthode pour lier les loggers entre eux et former la chaîne.
    // Retourne le logger suivant pour pouvoir chaîner les appels : logger1.setNext(logger2).setNext(logger3);
    public Logger setNext(Logger nextLogger) {
        this.nextLogger = nextLogger;
        return nextLogger;
    }

    // Méthode principale appelée pour envoyer un message de log.
    public void log(LogLevel level, String message) {
        // Si le niveau du message est suffisant pour ce logger, on l'écrit.
        // On compare les positions dans l'enum (DEBUG=0, INFO=1, ERROR=2).
        if (this.minimumLevel.ordinal() <= level.ordinal()) {
            write(formatMessage(level, message));
        }
        // On passe toujours le message au logger suivant, s'il existe.
        if (nextLogger != null) {
            nextLogger.log(level, message);
        }
    }

    // Méthode privée pour formater le message (Heure [NIVEAU] Classe - Message).
    protected String formatMessage(LogLevel level, String message) {
        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
        // Récupère le nom simple de la classe qui a appelé le logger.
        String callerClass = getCallerClassName();
        // Formate le tout.
        return String.format("%s [%-5s] %-20s - %s",
                             timestamp,    // Heure
                             level,        // Niveau (INFO, DEBUG...)
                             callerClass,  // Nom de la classe
                             message);     // Le message lui-même
    }

    // Méthode utilitaire pour trouver le nom de la classe appelante dans la pile d'appels.
    private String getCallerClassName() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        // On parcourt la pile d'appels à partir de l'élément 1 (0 est cette méthode elle-même).
        for (int i = 1; i < stackTrace.length; i++) {
            String className = stackTrace[i].getClassName();
            // On ignore les classes de notre propre package 'loggers'.
            if (!className.startsWith("analyzer.loggers.")) {
                // On retourne juste le nom simple de la classe (sans le package).
                return className.substring(className.lastIndexOf('.') + 1);
            }
        }
        return "UnknownClass"; // Si on ne trouve pas (ne devrait pas arriver).
    }

    // Méthode abstraite que chaque type de logger (Console, Fichier) doit implémenter.
    // C'est elle qui fait l'écriture réelle (sur console, dans un fichier...).
    protected abstract void write(String formattedMessage);
}