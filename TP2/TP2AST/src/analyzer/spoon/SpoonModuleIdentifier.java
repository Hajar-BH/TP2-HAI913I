package analyzer.spoon;

import analyzer.clustering.HierarchicalClustering; 
import analyzer.clustering.ModuleIdentifier; 
import analyzer.coupling.CouplingGraph;

/**
 * Cette classe pilote l'identification des modules.
 * Elle réutilise toute la logique de Clustering et de filtrage (CP)
 */
public class SpoonModuleIdentifier {

    private ModuleIdentifier identifier; 

    public SpoonModuleIdentifier(CouplingGraph grapheCouplage, double CP, int M) {
        
        // On appelle notre classe de clustering du TP2 (réutilisation)
        HierarchicalClustering clustering = new HierarchicalClustering(grapheCouplage.getCouplage());
        
        // On appelle notre identificateur de modules du TP2 (réutilisation)
        // ici on fait le filtrage CP et les calculs de moyenne interne
        this.identifier = new ModuleIdentifier(clustering, grapheCouplage, CP, M);
    }

    // Méthode pour afficher les modules (elle délègue l'appel)
    public void afficherModules() {
        this.identifier.afficherModules();
    }
}