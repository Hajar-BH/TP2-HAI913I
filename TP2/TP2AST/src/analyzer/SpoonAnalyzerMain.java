package analyzer;

import java.io.File;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import javax.swing.SwingUtilities;
import com.formdev.flatlaf.FlatLightLaf;
import analyzer.processor.ApplicationStatistics;

import analyzer.coupling.CouplingGraph;
import analyzer.graph.CallGraph;
import analyzer.ui.MainWindow;
import analyzer.spoon.SpoonProcessor;
import analyzer.spoon.SpoonCouplingCalculator;
import analyzer.spoon.SpoonModuleIdentifier;
import analyzer.loggers.LoggerFactory;
import analyzer.loggers.Logger;
import analyzer.loggers.LogLevel;
import spoon.Launcher;
import spoon.processing.AbstractProcessor;
import spoon.reflect.declaration.CtType;


public class SpoonAnalyzerMain {

    private static final Logger logger = LoggerFactory.getLogger();
    
    // Chemin du projet par défaut (projetmetier)
    public static final String defaultProjectPath =
            new File(System.getProperty("user.dir"))
                    .getParentFile()
                    .getAbsolutePath() + File.separator + "Projetmetier" + File.separator + "src";

    public static void main(String[] args) {

        FlatLightLaf.setup(); // Thème clair pour la GUI

        logger.log(LogLevel.INFO, "Application démarrée (Mode Spoon).");

        Scanner scanner = new Scanner(System.in); // le Scanner
        String projectPath = defaultProjectPath;
        boolean keepRunning = true;
        
        // Boucle permettant d’analyser plusieurs projets à la suite
        do {
            // on exécute l'analyse Spoon
            runSpoonAnalysis(projectPath);

            System.out.println();
            logger.log(LogLevel.INFO, "=============================================");
            logger.log(LogLevel.INFO, "Voulez-vous analyser un autre projet avec Spoon ? (O/N)");

            String reponse = "";
            while (reponse.isEmpty()) {
                if (scanner.hasNextLine()) {
                    reponse = scanner.nextLine().trim().toUpperCase();
                } else {
                    logger.log(LogLevel.WARN, "Flux d'entrée fermé ou vide. Arrêt.");
                    keepRunning = false;
                    break;
                }
            }
            // Si l'utilisateur veut relancer l'analyse
            if (keepRunning && reponse.equals("O")) {
                logger.log(LogLevel.INFO, "Veuillez entrer le chemin complet du nouveau projet :");
                if (scanner.hasNextLine()) {
                    projectPath = scanner.nextLine().trim();
                    if (projectPath.isEmpty()) {
                         logger.log(LogLevel.WARN, "Chemin vide fourni. Utilisation du chemin par défaut.");
                         projectPath = defaultProjectPath;
                    }
                } else {
                    logger.log(LogLevel.WARN, "Aucune entrée pour le chemin. Arrêt.");
                    keepRunning = false;
                }
            } else {
                keepRunning = false;
            }

        } while (keepRunning);

        logger.log(LogLevel.INFO, "Analyse Spoon terminée. Au revoir !");
        scanner.close(); 
    }

    public static void runSpoonAnalysis(String projectPath) {

        logger.log(LogLevel.INFO, "=============================================");
        logger.log(LogLevel.INFO, "Analyse avec Spoon du projet : " + projectPath);
        logger.log(LogLevel.INFO, "=============================================");

        // Configuration de Spoon
        Launcher launcher = new Launcher();
        launcher.addInputResource(projectPath);

        ApplicationStatistics statsSpoon = new ApplicationStatistics();

        // Processeur pour le graphe d'appel 
        SpoonProcessor processor = new SpoonProcessor(); // le constructeur ici est simple
        launcher.addProcessor(processor);

        // Processeur dédié pour remplir statsSpoon avec toutes les classes
        launcher.addProcessor(new AbstractProcessor<CtType<?>>() {
             @Override 
             public void process(CtType<?> type) {
                 // on ajoute seulement les classes et interfaces du code source analysé
                 if ((type.isClass() || type.isInterface()) && type.getPosition().isValidPosition()) {
                     String simpleName = type.getSimpleName();
                     statsSpoon.ajouterClasseParNom(simpleName);
                 }
             }
        });

        try {
             launcher.run(); // on exécute tous les processeurs 
             logger.log(LogLevel.INFO, "Analyse Spoon (Parsing) terminée avec succès.");
             // Log de débogage pour vérifier
             logger.log(LogLevel.DEBUG, "Classes trouvées par Spoon et stockées dans statsSpoon : " + statsSpoon.getClassesInfos());

        } catch (Exception e) {
             logger.log(LogLevel.ERROR,"ERREUR: Spoon n'a pas pu analyser le projet '" + projectPath + "'. Vérifiez le chemin. Détails: " + e.getMessage());
             logger.log(LogLevel.DEBUG, "Stack trace de l'erreur Spoon: \n" + getStackTraceAsString(e));
            return;
        }

        // Récupération des structures extraites
        Map<String, Set<String>> callGraphMap = processor.getCallGraph();
        Map<String, String> methodClassMap = processor.getMethodClassMap();


        
        int M = statsSpoon.getNombreClasses();
        logger.log(LogLevel.INFO, "Nombre de classes détectées par Spoon : " + M); 

        System.out.println();
        logger.log(LogLevel.INFO, "---------------------------------------------");
        logger.log(LogLevel.INFO, "-            RÉSULTATS TP2 - SPOON            -");
        logger.log(LogLevel.INFO, "---------------------------------------------");

        // Construction du graphe d’appel 
        CallGraph grapheAppel = new CallGraph();
        for (var entry : callGraphMap.entrySet()) {
            for (String callee : entry.getValue()) {
                grapheAppel.ajouterAppel(entry.getKey(), callee);
            }
        }
        //Calcul du graphe de couplage
        logger.log(LogLevel.INFO, "\n=== Graphe d'appel (Spoon) ===");
        logger.log(LogLevel.INFO, grapheAppel.toString());
        System.out.println();

        logger.log(LogLevel.INFO, "=== Graphe de Couplage (Spoon) ===");
        SpoonCouplingCalculator calculator = new SpoonCouplingCalculator(callGraphMap, methodClassMap);
        CouplingGraph grapheCouplage = calculator.getCouplingGraph(); // getCouplingGraph()
        logger.log(LogLevel.INFO, grapheCouplage.toString());
        System.out.println();

        logger.log(LogLevel.INFO, "=== Identification de Modules (Spoon) ===");
        double CP = 0.1;
        SpoonModuleIdentifier identifier = new SpoonModuleIdentifier(grapheCouplage, CP, M);
        identifier.afficherModules();
        System.out.println();

        SwingUtilities.invokeLater(() -> { // les onglets
            MainWindow fenetre = new MainWindow(statsSpoon, grapheAppel, grapheCouplage);
            // Il contient la liste des classes nécessaires pour CouplingGraphWindow
            LoggerFactory.setGUIArea(fenetre.getConsoleTextArea());
            fenetre.setTitle("Analyse Spoon - " + new File(projectPath).getName());
            fenetre.setVisible(true);
        });
    }

    //Méthode utilitaire : convertit une stack trace en texte.
    //Permet d’afficher proprement les erreurs Spoon dans les logs.
     
    	private static String getStackTraceAsString(Throwable throwable) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }
}