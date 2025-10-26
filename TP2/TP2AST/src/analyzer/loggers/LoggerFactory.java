package analyzer.loggers;

import javax.swing.JTextArea;

// Factory pour créer et configurer la chaîne de loggers.
public class LoggerFactory {

    private static Logger loggerChainHead;
    
    // On garde une référence statique vers le ConsoleLogger pour le lier à la GUI plus tard
    private static ConsoleLogger globalConsoleLogger;

    public static Logger getLogger() {
        if (loggerChainHead == null) {
            Logger fileLogger = new FileLogger("analyzer.log", LogLevel.DEBUG);
            
            // On crée et on stocke l'instance du ConsoleLogger
            globalConsoleLogger = new ConsoleLogger(LogLevel.INFO);
            
            // On crée la chaîne
            fileLogger.setNext(globalConsoleLogger); // On utilise l'instance stockée

            loggerChainHead = fileLogger;
            loggerChainHead.log(LogLevel.INFO, "Système de logging personnalisé initialisé.");
        }
        return loggerChainHead;
    }
    
    /**
     * Lie un JTextArea de la GUI au ConsoleLogger pour qu'il y affiche
     * les logs (en plus de la console système).
     * @param area Le JTextArea de la GUI.
     */
    public static void setGUIArea(JTextArea area) {
        if (globalConsoleLogger != null) {
            globalConsoleLogger.setGUITextArea(area);
        } else {
            // Au cas où cette méthode serait appelée avant getLogger()
            System.err.println("Avertissement: setGUIArea appelé avant que le logger ne soit initialisé.");
        }
    }
}