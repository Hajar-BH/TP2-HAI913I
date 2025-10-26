package analyzer.ui;

import javax.swing.*;
import analyzer.processor.ApplicationStatistics;
import analyzer.coupling.CouplingGraph;
import analyzer.graph.CallGraph;
import analyzer.graph.CallGraphWindow;
import java.util.List; 

import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.Font;
import java.awt.Color;


public class MainWindow extends JFrame {

    // pour afficher la console dans la GUI 
    private JTextArea consoleTextArea;


    // Le constructeur est modifié pour gérer le cas Spoon egalement
    public MainWindow(ApplicationStatistics stats, CallGraph graphe, CouplingGraph grapheCouplage) {
        setTitle("Analyse Statique - Résultats");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        // Onglet 1 : Statistiques (CONDITIONNEL)
        if (stats != null) {
            StatisticsWindow statsPanel = new StatisticsWindow(stats);
            tabs.addTab("Statistiques", statsPanel.getContentPane());
        }

        // Onglet 2 : Graphe d’appel
        if (graphe != null) {
            CallGraphWindow graphPanel = new CallGraphWindow(graphe);
            tabs.addTab("Graphe d'appel", graphPanel.getContentPane());
        }

        // Onglet 3 : Graphe de couplage pondéré
        if (grapheCouplage != null) {
            CouplingGraphWindow couplingPanel = new CouplingGraphWindow(stats, grapheCouplage); 
            tabs.addTab("Graphe de couplage", couplingPanel.getContentPane());
        }

        // Onglet 4 : L'onglet console
        
        // On utilise le champ 'consoleTextArea' déclaré plus haut
        consoleTextArea = new JTextArea(); 
        consoleTextArea.setEditable(false);
        consoleTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        consoleTextArea.setForeground(Color.WHITE);
        consoleTextArea.setBackground(Color.DARK_GRAY);

        JScrollPane consoleScrollPane = new JScrollPane(consoleTextArea);

        // l'ajout d'un panneau déroulant comme onglet
        tabs.addTab("Console", consoleScrollPane);

        add(tabs); 
    }
    
    public JTextArea getConsoleTextArea() {
        return this.consoleTextArea; // consoleTextArea ajoutée 
    }
}