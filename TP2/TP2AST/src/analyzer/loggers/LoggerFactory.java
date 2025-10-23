package analyzer.loggers;

// Factory pour créer et configurer la chaîne de loggers.
// C'est le point d'accès unique pour le reste de l'application.
public class LoggerFactory {

    // Instance unique (singleton) de notre chaîne de loggers.
    private static Logger loggerChainHead;

    // Méthode statique pour obtenir le logger configuré.
    public static Logger getLogger() {
        // Si la chaîne n'a pas encore été créée (premier appel).
        if (loggerChainHead == null) {
            // Crée les différents loggers avec leurs niveaux minimums.
            // Le FileLogger enregistrera TOUT (DEBUG et plus).
            Logger fileLogger = new FileLogger("analyzer.log", LogLevel.DEBUG);
            // Le ConsoleLogger n'affichera que les messages INFO et ERROR.
            Logger consoleLogger = new ConsoleLogger(LogLevel.INFO);

            // Crée la chaîne : FileLogger est le premier, il passe ensuite à ConsoleLogger.
            fileLogger.setNext(consoleLogger);

            // Définit le début de la chaîne (celui qu'on va retourner).
            loggerChainHead = fileLogger;

            // Loggue un message pour indiquer que le système est prêt.
            // Ce message ira dans le fichier (DEBUG >= INFO) et sur la console (INFO >= INFO).
            loggerChainHead.log(LogLevel.INFO, "Système de logging personnalisé initialisé.");
        }
        // Retourne le premier logger de la chaîne.
        return loggerChainHead;
    }
}