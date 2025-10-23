package analyzer.clustering;

import java.util.*;
import analyzer.coupling.CouplingGraph;

// Imports pour notre logger personnalisé
import analyzer.loggers.LoggerFactory;
import analyzer.loggers.Logger;
import analyzer.loggers.LogLevel;

public class ModuleIdentifier {

    // Instance unique du logger
    private static final Logger logger = LoggerFactory.getLogger();

    // Liste pour stocker les modules finaux identifiés
    private List<Set<String>> modules = new ArrayList<>();
    // Seuil CP utilisé pour le filtrage
    private double cpSeuil;

    // Constructeur : reçoit le résultat du clustering, le graphe de couplage, le seuil et le nb de classes
    public ModuleIdentifier(HierarchicalClustering clustering, CouplingGraph couplingGraph, double CP, int M) {

        this.cpSeuil = CP; // Mémorise le seuil pour l'affichage
        // Obtient les clusters M/2 finaux du clustering
        List<Set<String>> clusters = clustering.cluster(M / 2);

        // Teste chaque cluster potentiel pour voir s'il est un "bon" module
        for (Set<String> cluster : clusters) {
            // Calcule la moyenne du couplage interne
            double couplageInterne = calculateAverageInternalCoupling(cluster, couplingGraph);

            // Loggue le test du cluster
            logger.log(LogLevel.INFO, "  -> Test du cluster " + cluster + " (Couplage interne: " + String.format("%.3f", couplageInterne) + ")");

            // Applique le filtre CP
            if (couplageInterne >= CP) {
                modules.add(cluster); // Ajoute le cluster à la liste des modules valides
                logger.log(LogLevel.INFO, "    -> ACCEPTÉ (Couplage >= " + CP + ")");
            } else {
                logger.log(LogLevel.INFO, "    -> REJETÉ (Couplage < " + CP + ")");
            }
        }
    }

    // Méthode privée pour calculer le couplage interne moyen d'un cluster
    private double calculateAverageInternalCoupling(Set<String> cluster, CouplingGraph couplingGraph) {
        // Si le cluster a moins de 2 classes, son couplage interne est 0
        if (cluster.size() < 2) {
            return 0.0;
        }

        double totalCoupling = 0; // Somme des couplages internes
        int pairCount = 0; // Nombre de paires de classes dans le cluster
        List<String> classList = new ArrayList<>(cluster); // Convertit le Set en List pour accès par index
        Map<String, Map<String, Double>> matrix = couplingGraph.getCouplage(); // Récupère la matrice de couplage

        // Calcule la somme des couplages pour toutes les paires (i, j) avec i < j
        for (int i = 0; i < classList.size(); i++) {
            for (int j = i + 1; j < classList.size(); j++) {
                String c1 = classList.get(i);
                String c2 = classList.get(j);

                // Récupère la valeur de couplage entre c1 et c2, si elle existe
                if (matrix.containsKey(c1) && matrix.get(c1).containsKey(c2)) {
                    totalCoupling += matrix.get(c1).get(c2);
                }
                pairCount++; // Incrémente le compteur de paires
            }
        }
        // Retourne la moyenne (ou 0 si aucune paire n'existe)
        return pairCount > 0 ? totalCoupling / pairCount : 0.0;
    }

    // Retourne la liste des modules qui ont passé le filtre CP
    public List<Set<String>> getModules() {
        return modules;
    }

    // Affiche le résultat final de l'identification des modules
    public void afficherModules() {
        // Le '\n' ici ajoute un saut de ligne avant l'affichage des modules
        logger.log(LogLevel.INFO, "\n=== Modules identifiés (Résultat final pour CP >= " + this.cpSeuil + ") ===");
        int i = 1;
        if (modules.isEmpty()) {
            // Loggue un avertissement si aucun module n'est trouvé
            logger.log(LogLevel.WARN, "Aucun module n'a atteint le seuil de couplage interne requis.");
        } else {
            // Loggue chaque module trouvé
            for (Set<String> m : modules) {
                logger.log(LogLevel.INFO, "Module " + i++ + " : " + m);
            }
        }
    }
}