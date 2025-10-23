package analyzer.ui;

import javax.swing.*;
import analyzer.processor.ApplicationStatistics;
import analyzer.coupling.CouplingGraph;
import analyzer.graph.CallGraph;
import analyzer.graph.CallGraphWindow;
import com.formdev.flatlaf.FlatLightLaf; 

public class MainWindow extends JFrame {

    // Constructeur mis à jour pour gérer les stats optionnelles (stats peut être null)
    public MainWindow(ApplicationStatistics stats, CallGraph graphe, CouplingGraph grapheCouplage) {
        setTitle("Analyse Statique - Résultats");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Création du conteneur à onglets principal
        JTabbedPane tabs = new JTabbedPane();

        // Onglet 1 : Statistiques (CONDITIONNEL)
        // On vérifie si les stats ne sont pas nulles AVANT de créer la fenêtre
        if (stats != null) {
            StatisticsWindow statsPanel = new StatisticsWindow(stats);
            tabs.addTab("Statistiques", statsPanel.getContentPane());
        }

        // Onglet 2 : Graphe d’appel (Toujours affiché)
        if (graphe != null) {
            CallGraphWindow graphPanel = new CallGraphWindow(graphe);
            tabs.addTab("Graphe d'appel", graphPanel.getContentPane());
        }

        // Onglet 3 : Graphe de couplage pondéré (Toujours affiché)
        if (grapheCouplage != null) {
            CouplingGraphWindow couplingPanel = new CouplingGraphWindow(grapheCouplage);
            tabs.addTab("Graphe de couplage", couplingPanel.getContentPane());
        }

        add(tabs);
    }
}