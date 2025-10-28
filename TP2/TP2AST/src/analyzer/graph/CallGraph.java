package analyzer.graph;

import java.util.*;

public class CallGraph {

    private final Map<String, Set<String>> edges = new HashMap<>();

    // l'ajout d'une relation d'appel entre deux méthodes
    public void ajouterAppel(String appelant, String appelee) {
        addEdge(appelant, appelee); 
    }
    public void addEdge(String source, String target) {
        edges.computeIfAbsent(source, k -> new HashSet<>()).add(target);
    }

    // Renvoie toutes les méthodes appelées par une méthode donnée
    public Set<String> getAppels(String methode) {
        return edges.getOrDefault(methode, Collections.emptySet());
    }

    public Set<String> getMethodes() {// Renvoie l'ensemble des méthodes présentes dans le graphe

        return edges.keySet();
    }

    public Map<String, Set<String>> getTousAppels() {
        return edges;// Renvoie la structure complète du graphe (tous les appels)

    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("\n===== Graphe d'appel =====\n");
        for (var entry : edges.entrySet()) {
            sb.append(entry.getKey())
              .append(" → ")
              .append(entry.getValue())
              .append("\n");
        }
        return sb.toString();
    }
}
