package analyzer.spoon;

import analyzer.clustering.HierarchicalClustering; // <-- On réutilise !
import analyzer.clustering.ModuleIdentifier; // <-- On réutilise !
import analyzer.coupling.CouplingGraph;

/**
 * Cette classe pilote l'identification des modules.
 * Elle réutilise toute la logique de Clustering et de filtrage (CP) du TP2.
 */
public class SpoonModuleIdentifier {

    private ModuleIdentifier identifier; // <-- Il CONTIENT l'objet du TP2

    public SpoonModuleIdentifier(CouplingGraph grapheCouplage, double CP, int M) {
        
        // 1. On appelle notre classe de clustering du TP2 (réutilisation !)
        HierarchicalClustering clustering = new HierarchicalClustering(grapheCouplage.getCouplage());
        
        // 2. On appelle notre identificateur de modules du TP2 (réutilisation !)
        // C'est lui qui fait le filtrage CP et les calculs de moyenne interne.
        this.identifier = new ModuleIdentifier(clustering, grapheCouplage, CP, M);
    }

    // Méthode pour afficher les modules (elle délègue l'appel)
    public void afficherModules() {
        this.identifier.afficherModules();
    }
}