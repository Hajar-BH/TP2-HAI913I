package analyzer.coupling;

import java.util.*;
import analyzer.graph.CallGraph;

public class CouplingGraph {

    private Map<String, Map<String, Double>> couplage = new HashMap<>();

    public CouplingGraph(CallGraph grapheAppel, Map<String, String> methodToClass) {
        calculerCouplage(grapheAppel, methodToClass);
    }

    private void calculerCouplage(CallGraph grapheAppel, Map<String, String> methodToClass) {
        Map<String, Set<String>> appels = grapheAppel.getTousAppels();
        // Map pour compter les relations : "ClasseA-ClasseB" -> nombre d'appels
        Map<String, Integer> relationsEntreClasses = new HashMap<>();
        int totalRelationsInterClasses = 0;

        for (var entry : appels.entrySet()) {
            String sourceMethode = entry.getKey();
            String classeSource = methodToClass.get(sourceMethode);

            for (String cibleMethode : entry.getValue()) {
                String classeCible = methodToClass.get(cibleMethode);

                if (classeSource != null && classeCible != null && !classeSource.equals(classeCible)) {
                    totalRelationsInterClasses++;
                    // On utilise une clé triée pour rendre la relation non-dirigée (A-B est pareil que B-A)
                    String cle = classeSource.compareTo(classeCible) < 0 ? 
                                 classeSource + "-" + classeCible : 
                                 classeCible + "-" + classeSource;
                    relationsEntreClasses.put(cle, relationsEntreClasses.getOrDefault(cle, 0) + 1);
                }
            }
        }
        
        if (totalRelationsInterClasses == 0) return;

        // On calcule la métrique finale
        for (var entry : relationsEntreClasses.entrySet()) {
            String[] parts = entry.getKey().split("-");
            String classeA = parts[0];
            String classeB = parts[1];
            double valeur = (double) entry.getValue() / totalRelationsInterClasses;

            // On remplit la map de manière symétrique pour un accès facile
            couplage.computeIfAbsent(classeA, k -> new HashMap<>()).put(classeB, valeur);
            couplage.computeIfAbsent(classeB, k -> new HashMap<>()).put(classeA, valeur);
        }
    }

    public Map<String, Map<String, Double>> getCouplage() {
        return couplage;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("=== Graphe de Couplage Pondéré ===\n");
        Set<String> printedPairs = new HashSet<>();
        for (var entry : couplage.entrySet()) {
            String source = entry.getKey();
            for (var dest : entry.getValue().entrySet()) {
                String cible = dest.getKey();
                String cle = source.compareTo(cible) < 0 ? source + "-" + cible : cible + "-" + source;
                if (!printedPairs.contains(cle)) {
                    sb.append(source).append(" ↔ ").append(cible)
                      .append(" : ").append(String.format("%.4f", dest.getValue())).append("\n");
                    printedPairs.add(cle);
                }
            }
        }
        return sb.toString();
    }
}