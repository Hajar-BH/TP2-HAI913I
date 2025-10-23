package analyzer;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;
import javax.swing.SwingUtilities;

import org.apache.commons.io.FileUtils;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.dom.*;

// Imports de tous les packages du projet
import analyzer.visitors.*;
import analyzer.processor.*;
import analyzer.graph.*;
import analyzer.ui.MainWindow;
import analyzer.coupling.CouplingGraph;
import analyzer.clustering.HierarchicalClustering;
import analyzer.clustering.ModuleIdentifier;

// Imports pour le thème graphique
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.time.LocalTime;

// Imports pour notre logger personnalisé
import analyzer.loggers.LoggerFactory;
import analyzer.loggers.Logger;
import analyzer.loggers.LogLevel;

public class ASTAnalyzerMain {

    // On récupère une instance de notre logger personnalisé
    private static final Logger logger = LoggerFactory.getLogger();

    // Chemin du projet par défaut (inchangé)
    public static final String defaultProjectPath =
            new File(System.getProperty("user.dir"))
                    .getParentFile()
                    .getAbsolutePath() + File.separator + "Projetmetier" + File.separator + "src";

    // Chemin du JRE (inchangé)
    public static final String jrePath = System.getProperty("java.home") + File.separator + "lib";

    public static void main(String[] args) throws IOException {

        // Applique le thème graphique clair ou sombre
        LocalTime now = LocalTime.now();
        if (now.isAfter(LocalTime.of(19, 0)) || now.isBefore(LocalTime.of(7, 0))) {
            FlatDarkLaf.setup(); // Thème sombre
        } else {
            FlatLightLaf.setup(); // Thème clair
        }

        // Message de démarrage
        logger.log(LogLevel.INFO, "Application démarrée (Mode JDT).");

        Scanner scanner = new Scanner(System.in);
        String projectPath = defaultProjectPath; // Commence avec le chemin par défaut
        boolean keepRunning = true;

        // Boucle pour analyser plusieurs projets si l'utilisateur le souhaite
        do {
            // Appelle la méthode qui fait l'analyse
            runAnalysis(projectPath);

            // Demande à l'utilisateur s'il veut continuer
            System.out.println(); // << SAUT DE LIGNE CORRIGÉ
            logger.log(LogLevel.INFO, "=============================================");
            logger.log(LogLevel.INFO, "Voulez-vous analyser un autre projet ? (O/N)");
            String reponse = scanner.nextLine().trim().toUpperCase();

            if (reponse.equals("O")) {
                logger.log(LogLevel.INFO, "Veuillez entrer le chemin complet du nouveau projet :");
                projectPath = scanner.nextLine().trim(); // Lit le nouveau chemin
            } else {
                keepRunning = false; // Arrête la boucle
            }

        } while (keepRunning);

        logger.log(LogLevel.INFO, "Analyse terminée. Au revoir !");
        scanner.close(); // Ferme le scanner
    }

    // Méthode contenant toute la logique d'analyse JDT pour un projet donné
    public static void runAnalysis(String projectPath) throws IOException {

        logger.log(LogLevel.INFO, "=============================================");
        logger.log(LogLevel.INFO, "Début de l'analyse JDT pour : " + projectPath);
        logger.log(LogLevel.INFO, "=============================================");

        String sourcePath = projectPath;

        // Trouve tous les fichiers .java dans le projet
        ArrayList<File> javaFiles = collectJavaFiles(new File(sourcePath));
        if (javaFiles.isEmpty()) {
            // Loggue une erreur si aucun fichier n'est trouvé
            logger.log(LogLevel.ERROR, "Erreur : Aucun fichier .java trouvé dans : " + sourcePath);
            return; // Arrête l'analyse pour ce projet
        }
        logger.log(LogLevel.INFO, "Nombre de fichiers Java trouvés : " + javaFiles.size());

        // Initialise les objets pour stocker les résultats
        ApplicationStatistics stats = new ApplicationStatistics();
        CallGraph graphe = new CallGraph();
        MethodClassMap methodMap = new MethodClassMap(); // Pour TP2

        // Analyse chaque fichier .java trouvé
        for (File file : javaFiles) {
            // Log de débogage (ne s'affiche que si le logger de fichier est en DEBUG)
            logger.log(LogLevel.DEBUG, "Analyse du fichier : " + file.getName());

            String code = FileUtils.readFileToString(file, "UTF-8"); // Lit le contenu du fichier
            CompilationUnit cu = buildAST(code.toCharArray(), sourcePath); // Construit l'AST

            // --- Extraction des informations ---

            // Package
            if (cu.getPackage() != null) {
                stats.ajouterPackage(cu.getPackage().getName().toString());
            }

            // Classes
            TypeDeclarationVisitor typeVisitor = new TypeDeclarationVisitor();
            cu.accept(typeVisitor);
            for (TypeDeclaration c : typeVisitor.getTypes()) {
                stats.ajouterClasse(c);
            }

            // Méthodes et appels
            MethodDeclarationVisitor methodVisitor = new MethodDeclarationVisitor();
            cu.accept(methodVisitor);
            for (MethodDeclaration m : methodVisitor.getMethodes()) {
                stats.ajouterMethode(m, cu); // Ajoute les stats de la méthode
                methodMap.enregistrerMethode(m); // Enregistre la classe de la méthode (pour TP2)

                // Trouve les appels dans la méthode
                MethodInvocationVisitor invocationVisitor = new MethodInvocationVisitor();
                m.accept(invocationVisitor);

                // Ajoute les appels normaux au graphe d'appel
                for (MethodInvocation call : invocationVisitor.getAppels()) {
                    graphe.ajouterAppel(m.getName().toString(), call.getName().toString());
                }
                // Ajoute les appels 'super' au graphe d'appel
                for (SuperMethodInvocation superCall : invocationVisitor.getAppelsSuper()) {
                    graphe.ajouterAppel(m.getName().toString(), superCall.getName().toString());
                }
            }
        }

        // --- Affichage des résultats ---

        System.out.println(); // << SAUT DE LIGNE CORRIGÉ
        logger.log(LogLevel.INFO, "---------------------------------------------");
        logger.log(LogLevel.INFO, "-           RÉSULTATS TP1 - JDT             -");
        logger.log(LogLevel.INFO, "---------------------------------------------");

        // Statistiques (TP1)
        logger.log(LogLevel.INFO, "\n=== Statistiques globales ==="); // \n ici pour espacer du titre
        logger.log(LogLevel.INFO, "1. Nombre de classes : " + stats.getNombreClasses());
        logger.log(LogLevel.INFO, "2. Nombre de lignes de code : " + stats.getNombreLignesApplication());
        logger.log(LogLevel.INFO, "3. Nombre total de méthodes : " + stats.getNombreMethodes());
        logger.log(LogLevel.INFO, "4. Nombre total de packages : " + stats.getNombrePackages());
        logger.log(LogLevel.INFO, "5. Moyenne de méthodes par classe : " + String.format("%.2f", stats.moyenneMethodesParClasse())); // Arrondi
        logger.log(LogLevel.INFO, "6. Moyenne d'attributs par classe : " + String.format("%.2f", stats.moyenneAttributsParClasse())); // Arrondi
        logger.log(LogLevel.INFO, "7. Moyenne de lignes de code par méthode : " + String.format("%.2f", stats.moyenneLignesParMethode())); // Arrondi
        logger.log(LogLevel.INFO, "8. Top 10% classes par méthodes : " + stats.top10PourcentClassesParMethodes());
        logger.log(LogLevel.INFO, "9. Top 10% classes par attributs : " + stats.top10PourcentClassesParAttributs());
        logger.log(LogLevel.INFO, "10. Classes dans les deux catégories : " + stats.classesDansDeuxCategories());
        logger.log(LogLevel.INFO, "11. Classes avec plus de X méthodes (X=2) : " + stats.classesAvecPlusDeXMethodes(2));
        logger.log(LogLevel.INFO, "12. Top 10% méthodes par lignes : " + stats.top10PourcentMethodesParLignes());
        logger.log(LogLevel.INFO, "13. Max paramètres d'une méthode : " + stats.maxParametres());
        System.out.println(); // << SAUT DE LIGNE CORRIGÉ

        // Graphe d'appel (TP1)
        logger.log(LogLevel.INFO, "=== Graphe d'appel ===");
        logger.log(LogLevel.INFO, graphe.toString()); // Affiche directement le graphe

        System.out.println(); // << SAUT DE LIGNE CORRIGÉ
        logger.log(LogLevel.INFO, "---------------------------------------------");
        logger.log(LogLevel.INFO, "-           RÉSULTATS TP2 - JDT             -");
        logger.log(LogLevel.INFO, "---------------------------------------------");

        // Graphe de Couplage (TP2 - Ex 1)
        logger.log(LogLevel.INFO, "\n=== Graphe de Couplage ==="); // \n ici pour espacer du titre
        CouplingGraph grapheCouplage = new CouplingGraph(graphe, methodMap.getMap());
        logger.log(LogLevel.INFO, grapheCouplage.toString()); // Affiche le graphe de couplage
        System.out.println(); // << SAUT DE LIGNE CORRIGÉ

        // Identification de Modules (TP2 - Ex 2)
        logger.log(LogLevel.INFO, "=== Identification de Modules ===");
        double CP = 0.1; // Seuil de couplage
        int M = stats.getNombreClasses(); // Nombre de classes
        HierarchicalClustering clustering = new HierarchicalClustering(grapheCouplage.getCouplage());
        ModuleIdentifier identifier = new ModuleIdentifier(clustering, grapheCouplage, CP, M);
        identifier.afficherModules(); // Affiche les modules en utilisant le logger (cette méthode a déjà ses sauts de ligne internes)
        System.out.println(); // << SAUT DE LIGNE CORRIGÉ

        // Lancement de l'interface graphique
        SwingUtilities.invokeLater(() -> {
            MainWindow fenetre = new MainWindow(stats, graphe, grapheCouplage);
            fenetre.setVisible(true);
            fenetre.setTitle("Analyse Statique - " + new File(projectPath).getName());
        });
    }

    // Méthode pour trouver les fichiers .java
    private static ArrayList<File> collectJavaFiles(File folder) {
        ArrayList<File> javaFiles = new ArrayList<>();
        if (folder == null || !folder.exists()) {
             // Utilisation du logger pour l'erreur au lieu de System.err
             logger.log(LogLevel.ERROR, "Dossier introuvable : " + folder);
            return javaFiles;
        }
        File[] files = folder.listFiles();
        if (files == null) return javaFiles;
        for (File f : files) {
            if (f.isDirectory()) javaFiles.addAll(collectJavaFiles(f));
            else if (f.getName().endsWith(".java")) javaFiles.add(f);
        }
        return javaFiles;
    }

    // Méthode pour construire l'AST JDT
    private static CompilationUnit buildAST(char[] source, String sourcePath) {
        ASTParser parser = ASTParser.newParser(AST.JLS17);
        parser.setResolveBindings(true);
        parser.setKind(ASTParser.K_COMPILATION_UNIT);
        parser.setBindingsRecovery(true);

        @SuppressWarnings("unchecked")
        Map<String, String> options = (Map<String, String>) JavaCore.getOptions();
        parser.setCompilerOptions(options);

        parser.setUnitName("");
        String[] sources = { sourcePath };
        String[] classpath = { jrePath };
        parser.setEnvironment(classpath, sources, new String[] { "UTF-8" }, true);
        parser.setSource(source);
        return (CompilationUnit) parser.createAST(null);
    }
}