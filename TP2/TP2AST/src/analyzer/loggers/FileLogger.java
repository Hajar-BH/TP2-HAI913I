package analyzer.loggers;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

// Implémentation du Logger qui écrit dans un fichier
public class FileLogger extends Logger {
    private final String filePath; // le chemin

    public FileLogger(String filePath, LogLevel minimumLevel) {
        super(minimumLevel);
        this.filePath = filePath;
        // message de démarrage 
        try (PrintWriter out = new PrintWriter(new FileWriter(filePath, false))) {
            out.println("--- Log démarré le " + java.time.LocalDateTime.now() + " ---");
        } catch (IOException e) {
            System.err.println("Erreur lors de l'initialisation du FileLogger ("+ filePath +"): " + e.getMessage());
        }
    }

    // Implémentation de la méthode d'écriture : on utilise PrintWriter et FileWriter.
    @Override
    protected void write(String formattedMessage) {
        // Le 'true' dans FileWriter signifie qu'on ajoute à la fin du fichier (append).
        try (PrintWriter out = new PrintWriter(new FileWriter(filePath, true))) {
            out.println(formattedMessage);
        } catch (IOException e) {
            // Si l'écriture échoue, on affiche une erreur sur la console pour ne pas perdre le message.
            System.err.println("Erreur Fichier Log (" + filePath + "): " + e.getMessage());
            System.err.println("Message original non écrit: " + formattedMessage);
        }
    }
}