package analyzer.loggers;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

// Implémentation du Logger qui écrit sur la console (System.out) ET dans la GUI.
public class ConsoleLogger extends Logger {

    private JTextArea guiConsole = null;
    // Stocke l'historique des messages pour les afficher quand la GUI sera prête
    private final List<String> history = new ArrayList<>();

    public ConsoleLogger(LogLevel minimumLevel) {
        super(minimumLevel);
    }
    
    public void setGUITextArea(JTextArea area) {
        this.guiConsole = area;
        
        // Si la GUI est liée, on vide l'historique dedans
        if (guiConsole != null) {
            SwingUtilities.invokeLater(() -> {
                for (String msg : history) {
                    guiConsole.append(msg + "\n");
                }
                // Fait défiler automatiquement vers le bas
                guiConsole.setCaretPosition(guiConsole.getDocument().getLength());
            });
        }
    }

    @Override
    protected void write(String formattedMessage) {
        // On garde le comportement original : écrire sur la console système
        System.out.println(formattedMessage);
        
        
        history.add(formattedMessage);
        
        if (guiConsole != null) {
            SwingUtilities.invokeLater(() -> {
                guiConsole.append(formattedMessage + "\n");
                guiConsole.setCaretPosition(guiConsole.getDocument().getLength());
            });
        }
    }
}