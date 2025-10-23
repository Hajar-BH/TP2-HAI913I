package analyzer.graph;

import java.util.*;

public class CallGraph {

    // Structure de données pour stocker les relations d'appel
    private final Map<String, Set<String>> edges = new HashMap<>();

    // === Méthodes TP1 (origine)
    // Ajoute une relation d'appel entre deux méthodes
    public void ajouterAppel(String appelant, String appelee) {
        addEdge(appelant, appelee); // alias interne (TP2 compatible)
    }
    // === Méthodes TP2 (ajout)
    // Alias utilisé dans le TP2 (même fonctionnement)
    public void addEdge(String source, String target) {
        edges.computeIfAbsent(source, k -> new HashSet<>()).add(target);
    }

    // === Accesseurs communs

    // Renvoie toutes les méthodes appelées par une méthode donnée
    public Set<String> getAppels(String methode) {
        return edges.getOrDefault(methode, Collections.emptySet());
    }

    // Renvoie l'ensemble des méthodes présentes dans le graphe
    public Set<String> getMethodes() {
        return edges.keySet();
    }

    // Renvoie la structure complète du graphe (tous les appels)
    public Map<String, Set<String>> getTousAppels() {
        return edges;
    }

    // ==========================
    // === Affichage
    // ==========================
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
