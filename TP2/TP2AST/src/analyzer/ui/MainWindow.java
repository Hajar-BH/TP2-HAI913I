package analyzer.ui;

import javax.swing.*;

import analyzer.processor.ApplicationStatistics;
import analyzer.coupling.CouplingGraph;
import analyzer.graph.CallGraph;
import analyzer.clustering.HierarchicalClustering;
import analyzer.graph.CallGraphWindow;         
import analyzer.dendrogram.DendrogramNode;    
import analyzer.dendrogram.DendrogramWindow;  
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.Font;
import java.awt.Color; 

// Fenêtre principale de l'application d'analyse statique.
public class MainWindow extends JFrame { 

    private JTextArea consoleTextArea;//Zone de texte affichant les messages de la console dans l'interface


    public MainWindow(ApplicationStatistics stats, CallGraph graphe, CouplingGraph grapheCouplage) {

        setTitle("Analyse Statique - Résultats");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane(); // Conteneur principal avec des onglets


        // Préparation du Dendrogramme pour le Bonus 
        DendrogramNode dendroRoot = null;
        if (grapheCouplage != null) {
             // on vérifie si la map de couplage n'est pas vide avant de tenter le clustering
             if (grapheCouplage.getCouplage() != null && !grapheCouplage.getCouplage().isEmpty()) {
                 try {
                     HierarchicalClustering tempClustering = new HierarchicalClustering(grapheCouplage.getCouplage());
                     // cluster(1) pour forcer la génération de l'arbre complet
                     tempClustering.cluster(1);
                     dendroRoot = tempClustering.getDendrogramRoot();
                 } catch (Exception e) {
                     System.err.println("Erreur lors de la génération du dendrogramme: " + e.getMessage());
                     dendroRoot = null;
                 }
            } else {
                 System.err.println("Impossible de générer le dendrogramme: données de couplage vides ou nulles.");
                 dendroRoot = null;
            }
        }

        // Onglet 1 : Statistiques (CONDITIONNEL)
     // On vérifie si l'objet stats existe ET s'il contient des données réelles (ex: lignes > 0)
        if (stats != null && stats.getNombreLignesApplication() > 0) {
            StatisticsWindow statsPanel = new StatisticsWindow(stats);
            // On ajoute le panneau de contenu de la JFrame
            tabs.addTab("Statistiques", statsPanel.getContentPane());
        }

        // Onglet 2 : Graphe d’appel
        if (graphe != null) {
            // Assumer que CallGraphWindow est un JPanel 
            CallGraphWindow graphPanel = new CallGraphWindow(graphe);
            tabs.addTab("Graphe d'appel", graphPanel); // Ajouter le JPanel directement
        }

        // Onglet 3 : Graphe de couplage pondéré
        if (grapheCouplage != null) {
            // Assumer que CouplingGraphWindow est un JPanel 
            CouplingGraphWindow couplingPanel = new CouplingGraphWindow(stats, grapheCouplage);
            tabs.addTab("Graphe de couplage", couplingPanel); // Ajouter le JPanel directement
        }

        // Onglet 4 : Dendrogramme (BONUS)
        if (dendroRoot != null) {
            // Assumer que DendrogramWindow est une JFrame
            DendrogramWindow dendroPanel = new DendrogramWindow(dendroRoot);
            // Ajouter le panneau de contenu de la JFrame
            tabs.addTab("Dendrogramme", dendroPanel.getContentPane());
        }

        // Onglet 5 : Console
        consoleTextArea = new JTextArea();
        consoleTextArea.setEditable(false);
        consoleTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        consoleTextArea.setForeground(Color.BLACK);
        consoleTextArea.setBackground(Color.WHITE);
        JScrollPane consoleScrollPane = new JScrollPane(consoleTextArea);
        tabs.addTab("Console", consoleScrollPane);

        // Ajouter les onglets à la fenêtre principale
        add(tabs);
    }

    public JTextArea getConsoleTextArea() {
        return this.consoleTextArea;
    }
}