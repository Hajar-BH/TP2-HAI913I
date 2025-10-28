package analyzer.clustering;

import java.util.*;

import analyzer.dendrogram.DendrogramNode;

public class HierarchicalClustering {

    private Map<String, Map<String, Double>> couplage;
    private DendrogramNode dendrogramRoot; // Racine de l'arbre complet

    public HierarchicalClustering(Map<String, Map<String, Double>> couplage) {
        this.couplage = couplage;
    }

    // Méthode pour obtenir la racine du dendrogramme complet 
    public DendrogramNode getDendrogramRoot() {
        // On calcule l'arbre complet 
        if (dendrogramRoot == null) {
            buildFullDendrogram();
        }
        return dendrogramRoot;
    }

    //Construit l'arbre complet du dendrogramme et stocke la racine
    private void buildFullDendrogram() {
        List<DendrogramNode> nodes = new ArrayList<>();
        for (String c : couplage.keySet()) {
            nodes.add(new DendrogramNode(c));
        }

        while (nodes.size() > 1) {
            double max = -1;
            int iMax = -1, jMax = -1;
            for (int i = 0; i < nodes.size(); i++) {
                for (int j = i + 1; j < nodes.size(); j++) {
                    double avg = moyenneCouplage(nodes.get(i).classes, nodes.get(j).classes);
                    if (avg > max) {
                        max = avg;
                        iMax = i;
                        jMax = j;
                    }
                }
            }
            if (iMax == -1) break; 

            DendrogramNode fusionNode = new DendrogramNode(nodes.get(iMax), nodes.get(jMax), max);
            nodes.remove(jMax);
            nodes.remove(iMax);
            nodes.add(fusionNode);
        }
        // La racine est le dernier nœud restant
        if (!nodes.isEmpty()) {
            this.dendrogramRoot = nodes.get(0);
        }
    }

     // l'arbre complet est construit si ce n'est pas déjà fait.
    public List<Set<String>> cluster(int maxModules) {
        // l'arbre complet est construit
        if (dendrogramRoot == null) {
            buildFullDendrogram();
        }

        // Si l'arbre n'a pas pu être construit, retourner une liste vide
        if (dendrogramRoot == null) {
            return new ArrayList<>();
        }

        // Parcourir l'arbre pour trouver les clusters au niveau de coupe M/2
        List<DendrogramNode> nodesAtCut = new ArrayList<>();
        Queue<DendrogramNode> queue = new LinkedList<>();
        queue.add(dendrogramRoot);

        while (!queue.isEmpty()) {
            DendrogramNode current = queue.poll();

            // Si le nœud courant est une feuille ou si on a atteint le bon nombre de clusters, on le garde
            if (current.left == null || nodesAtCut.size() + queue.size() >= maxModules -1 ) { // -1 car on va ajouter current
                 nodesAtCut.add(current);
            } else {
                // Sinon, on continue à descendre dans l'arbre
                if (current.left != null) queue.add(current.left);
                if (current.right != null) queue.add(current.right);
            }

            // On arrête si on a trouvé exactement le bon nombre de modules
            if(nodesAtCut.size() + queue.size() == maxModules) {
                 nodesAtCut.addAll(queue); 
                 break;
            }
        }

        List<Set<String>> resultClusters = new ArrayList<>();
        for (DendrogramNode node : nodesAtCut) {
            resultClusters.add(node.classes);
        }

        return resultClusters;
    }

    private double moyenneCouplage(Set<String> A, Set<String> B) {
        double sum = 0;
        int count = 0;
        for (String c1 : A) {
            for (String c2 : B) {
                Double val = couplage.getOrDefault(c1, Map.of()).get(c2);
                if (val != null) {
                    sum += val;
                    count++;
                }
            }
        }
        return count > 0 ? sum / count : 0;
    }
}