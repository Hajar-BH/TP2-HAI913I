package analyzer.spoon;

import java.util.Map;
import java.util.Set;
import analyzer.coupling.CouplingGraph; // On réutilise 
import analyzer.graph.CallGraph;       // On réutilise 


public class SpoonCouplingCalculator {

    private CouplingGraph grapheCouplage; 

    public SpoonCouplingCalculator(Map<String, Set<String>> callGraphMap, Map<String, String> methodClassMap) {
        
        // On emballe la map brute de Spoon dans notre objet CallGraph standard
        CallGraph grapheAppel = new CallGraph();
        for (var entry : callGraphMap.entrySet()) {
            for (String callee : entry.getValue()) {
                grapheAppel.ajouterAppel(entry.getKey(), callee);
            }
        }
        
        // On appelle notre classe CouplingGraph du TP2 
        this.grapheCouplage = new CouplingGraph(grapheAppel, methodClassMap);
    }
    
    // Méthode pour que le Main puisse récupérer le résultat
    public CouplingGraph getCouplingGraph() {
        return this.grapheCouplage;
    }
}