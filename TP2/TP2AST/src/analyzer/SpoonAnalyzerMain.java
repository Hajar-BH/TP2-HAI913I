package analyzer;

import java.io.File;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import javax.swing.SwingUtilities;

// Imports pour le thème
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.time.LocalTime;

// Imports de la logique du TP2
import analyzer.clustering.HierarchicalClustering;
import analyzer.clustering.ModuleIdentifier;
import analyzer.coupling.CouplingGraph;

// Import de Spoon
import analyzer.spoon.SpoonProcessor;
import spoon.Launcher;
import analyzer.ui.MainWindow;

// Imports pour notre logger personnalisé
import analyzer.loggers.LoggerFactory;
import analyzer.loggers.Logger;
import analyzer.loggers.LogLevel;


public class SpoonAnalyzerMain {

    // Instance unique du logger
    private static final Logger logger = LoggerFactory.getLogger();

    // Chemin du projet par défaut
    public static final String defaultProjectPath =
            new File(System.getProperty("user.dir"))
                    .getParentFile()
                    .getAbsolutePath() + File.separator + "Projetmetier" + File.separator + "src";

    public static void main(String[] args) {

        // Applique le thème clair ou sombre
        LocalTime now = LocalTime.now();
        if (now.isAfter(LocalTime.of(19, 0)) || now.isBefore(LocalTime.of(7, 0))) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }

        // Log de démarrage
        logger.log(LogLevel.INFO, "Application démarrée (Mode Spoon).");

        Scanner scanner = new Scanner(System.in);
        String projectPath = defaultProjectPath;
        boolean keepRunning = true;

        // Boucle pour analyser plusieurs projets
        do {
            // Exécute l'analyse Spoon
            runSpoonAnalysis(projectPath);

            // Demande si l'utilisateur veut continuer
            System.out.println(); // << SAUT DE LIGNE CORRIGÉ
            logger.log(LogLevel.INFO, "=============================================");
            logger.log(LogLevel.INFO, "Voulez-vous analyser un autre projet avec Spoon ? (O/N)");
            String reponse = scanner.nextLine().trim().toUpperCase();

            if (reponse.equals("O")) {
                logger.log(LogLevel.INFO, "Veuillez entrer le chemin complet du nouveau projet :");
                projectPath = scanner.nextLine().trim();
            } else {
                keepRunning = false;
            }

        } while (keepRunning);

        logger.log(LogLevel.INFO, "Analyse Spoon terminée. Au revoir !");
        scanner.close();
    }

    // Méthode contenant toute la logique d'analyse Spoon
    public static void runSpoonAnalysis(String projectPath) {

        logger.log(LogLevel.INFO, "=============================================");
        logger.log(LogLevel.INFO, "Analyse avec Spoon du projet : " + projectPath);
        logger.log(LogLevel.INFO, "=============================================");

        // Configuration de Spoon
        Launcher launcher = new Launcher();
        launcher.addInputResource(projectPath); // Indique le dossier source
        SpoonProcessor processor = new SpoonProcessor(); // Notre processeur qui extrait les infos
        launcher.addProcessor(processor);

        // Lance l'analyse Spoon
        try {
             launcher.run(); // Spoon parse et appelle notre processor
             logger.log(LogLevel.INFO, "Analyse Spoon terminée avec succès.");
        } catch (Exception e) {
             // Loggue l'erreur si Spoon échoue
             logger.log(LogLevel.ERROR,"ERREUR: Spoon n'a pas pu analyser le projet '" + projectPath + "'. Vérifiez le chemin. Détails: " + e.getMessage());
             // Affiche plus de détails en mode DEBUG
             logger.log(LogLevel.DEBUG, "Stack trace de l'erreur Spoon: \n" + getStackTraceAsString(e));
            return; // Arrête l'analyse pour ce projet
        }

        // Récupère les résultats extraits par notre processeur
        Map<String, Set<String>> callGraphMap = processor.getCallGraph();
        Map<String, String> methodClassMap = processor.getMethodClassMap();

        // Convertit les résultats de Spoon dans nos objets standards
        analyzer.graph.CallGraph grapheAppel = new analyzer.graph.CallGraph();
        for (var entry : callGraphMap.entrySet()) {
            for (String callee : entry.getValue()) {
                grapheAppel.ajouterAppel(entry.getKey(), callee);
            }
        }
        int M = (int) methodClassMap.values().stream().distinct().count(); // Compte les classes uniques
        logger.log(LogLevel.INFO, "Nombre de classes détectées par Spoon : " + M);

        // --- Affichage des résultats ---

        System.out.println(); // << SAUT DE LIGNE CORRIGÉ
        logger.log(LogLevel.INFO, "---------------------------------------------");
        logger.log(LogLevel.INFO, "-         RÉSULTATS TP2 - SPOON             -");
        logger.log(LogLevel.INFO, "---------------------------------------------");

        // Graphe d'appel (généré par Spoon)
        logger.log(LogLevel.INFO, "\n=== Graphe d'appel (Spoon) ==="); // \n ici pour espacer du titre
        logger.log(LogLevel.INFO, grapheAppel.toString());
        System.out.println(); // << SAUT DE LIGNE CORRIGÉ

        // Graphe de Couplage (calculé à partir des données Spoon)
        logger.log(LogLevel.INFO, "=== Graphe de Couplage (Spoon) ===");
        CouplingGraph grapheCouplage = new CouplingGraph(grapheAppel, methodClassMap);
        logger.log(LogLevel.INFO, grapheCouplage.toString());
        System.out.println(); // << SAUT DE LIGNE CORRIGÉ

        // Identification de Modules (calculée à partir des données Spoon)
        logger.log(LogLevel.INFO, "=== Identification de Modules (Spoon) ===");
        double CP = 0.1; // Seuil
        HierarchicalClustering clustering = new HierarchicalClustering(grapheCouplage.getCouplage());
        ModuleIdentifier identifier = new ModuleIdentifier(clustering, grapheCouplage, CP, M);
        identifier.afficherModules(); // Affiche via le logger (a déjà ses sauts de ligne internes)
        System.out.println(); // << SAUT DE LIGNE CORRIGÉ

        // Lancement de l'interface graphique (sans l'onglet stats)
        SwingUtilities.invokeLater(() -> {
            MainWindow fenetre = new MainWindow(null, grapheAppel, grapheCouplage);
            fenetre.setTitle("Analyse Spoon - " + new File(projectPath).getName());
            fenetre.setVisible(true);
        });
    }

    // Méthode utilitaire pour obtenir la stack trace en String (pour le log DEBUG)
    private static String getStackTraceAsString(Throwable throwable) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }
}