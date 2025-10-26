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
import analyzer.spoon.SpoonProcessor;           // La classe qui parse
import analyzer.spoon.SpoonCouplingCalculator; // La classe qui calcule le couplage
import analyzer.spoon.SpoonModuleIdentifier;   // La classe qui identifie les modules
import analyzer.loggers.LoggerFactory;
import analyzer.loggers.Logger;
import analyzer.loggers.LogLevel;
import spoon.Launcher;
import spoon.processing.AbstractProcessor;
import spoon.reflect.declaration.CtType;


public class SpoonAnalyzerMain {

    // Instance unique du logger
    private static final Logger logger = LoggerFactory.getLogger();

    public static final String defaultProjectPath =
            new File(System.getProperty("user.dir"))
                    .getParentFile()
                    .getAbsolutePath() + File.separator + "Projetmetier" + File.separator + "src";

    public static void main(String[] args) {

        FlatLightLaf.setup(); 

        logger.log(LogLevel.INFO, "Application démarrée (Mode Spoon).");

        Scanner scanner = new Scanner(System.in);
        String projectPath = defaultProjectPath;
        boolean keepRunning = true;

        do {
            // Exécute l'analyse Spoon
            runSpoonAnalysis(projectPath);

            System.out.println(); 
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

    public static void runSpoonAnalysis(String projectPath) {

        logger.log(LogLevel.INFO, "=============================================");
        logger.log(LogLevel.INFO, "Analyse avec Spoon du projet : " + projectPath);
        logger.log(LogLevel.INFO, "=============================================");

        // ici parsing avec SpoonProcessor 
        Launcher launcher = new Launcher();
        launcher.addInputResource(projectPath); // le dossier source
        
        // On crée leprocesseur principal qui va extraire les appels
        SpoonProcessor processor = new SpoonProcessor(); 
        launcher.addProcessor(processor);

        // On crée un objet Stats vide pour Spoon
        ApplicationStatistics statsSpoon = new ApplicationStatistics();

        launcher.addProcessor(new AbstractProcessor<CtType<?>>() {
             public void process(CtType<?> type) {
                 if (type.isClass() || type.isInterface()) {
                     statsSpoon.ajouterClasseParNom(type.getSimpleName());
                 }
             }
        });

        // On lance l'analyse Spoon
        try {
             launcher.run(); 
             logger.log(LogLevel.INFO, "Analyse Spoon (Parsing) terminée avec succès.");
        } catch (Exception e) {
             logger.log(LogLevel.ERROR,"ERREUR: Spoon n'a pas pu analyser le projet '" + projectPath + "'. Vérifiez le chemin. Détails: " + e.getMessage());
             logger.log(LogLevel.DEBUG, "Stack trace de l'erreur Spoon: \n" + getStackTraceAsString(e));
            return; 
        }

        // On récupère les résultats extraits par notre processeur
        Map<String, Set<String>> callGraphMap = processor.getCallGraph();
        Map<String, String> methodClassMap = processor.getMethodClassMap();
        
        // On récupère le nombre de classes depuis notre objet stats
        int M = statsSpoon.getNombreClasses(); 
        logger.log(LogLevel.INFO, "Nombre de classes détectées par Spoon : " + M);


        System.out.println(); 
        logger.log(LogLevel.INFO, "---------------------------------------------");
        logger.log(LogLevel.INFO, "-         RÉSULTATS TP2 - SPOON             -");
        logger.log(LogLevel.INFO, "---------------------------------------------");

        // Graphe d'appel (généré par Spoon)
        // l'objet CallGraph pour l'affichage et la GUI
        CallGraph grapheAppel = new CallGraph();
        for (var entry : callGraphMap.entrySet()) {
            for (String callee : entry.getValue()) {
                grapheAppel.ajouterAppel(entry.getKey(), callee);
            }
        }
        logger.log(LogLevel.INFO, "\n=== Graphe d'appel (Spoon) ==="); 
        logger.log(LogLevel.INFO, grapheAppel.toString());
        System.out.println(); 

        // Calcul du Couplage 
        logger.log(LogLevel.INFO, "=== Graphe de Couplage (Spoon) ===");
        SpoonCouplingCalculator calculator = new SpoonCouplingCalculator(callGraphMap, methodClassMap);
        CouplingGraph grapheCouplage = calculator.getCouplingGraph();
        logger.log(LogLevel.INFO, grapheCouplage.toString());
        System.out.println(); 
        
        logger.log(LogLevel.INFO, "=== Identification de Modules (Spoon) ===");
        double CP = 0.1; // Seuil
        // On passe le graphe de couplage à l'identificateur
        SpoonModuleIdentifier identifier = new SpoonModuleIdentifier(grapheCouplage, CP, M);
        identifier.afficherModules(); 
        System.out.println(); 

        
        //  Affichage GUI 
        SwingUtilities.invokeLater(() -> {
            MainWindow fenetre = new MainWindow(statsSpoon, grapheAppel, grapheCouplage);
            LoggerFactory.setGUIArea(fenetre.getConsoleTextArea());
            fenetre.setTitle("Analyse Spoon - " + new File(projectPath).getName());
            fenetre.setVisible(true);
        });
    }

    private static String getStackTraceAsString(Throwable throwable) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }
}