package analyzer.dendrogram;

import java.util.*;

//Représente un nœud dans le dendrogramme 
public class DendrogramNode {
    public final Set<String> classes; // Classes contenues dans ce cluster
    public final DendrogramNode left;
    public final DendrogramNode right;
    public final double couplingValue; // Le couplage max entre left et right

    // Constructeur pour les nœuds feuilles (classes initiales)
    public DendrogramNode(String className) {
        this.classes = new HashSet<>(Arrays.asList(className));
        this.couplingValue = 0.0; // Valeur nulle pour le niveau initial
        this.left = null;
        this.right = null;
    }

    // Constructeur pour les nœuds internes 
    public DendrogramNode(DendrogramNode c1, DendrogramNode c2, double coupling) {
        // Le couplage doit être enregistré pour le nœud, car il représente la hauteur de fusion
        this.couplingValue = coupling; 
        this.left = c1;
        this.right = c2;
        
        // les classes des deux branches
        this.classes = new HashSet<>();
        this.classes.addAll(c1.classes);
        this.classes.addAll(c2.classes);
    }
    
    // Génère une représentation textuelle indentée du dendrogramme.
    public String toHierarchyString(String indent) {
        StringBuilder sb = new StringBuilder();
        String nodeLabel = String.join(", ", this.classes);
        
        if (this.left == null) {
             sb.append(indent).append("- Classe: ").append(nodeLabel).append("\n");
        } else {
             sb.append(indent).append("|- Cluster: (").append(nodeLabel)
               .append(") Couplage: ").append(String.format("%.4f", this.couplingValue)).append("\n");
             
             // Appel récursif pour les branches
             sb.append(left.toHierarchyString(indent + "  |  "));
             sb.append(right.toHierarchyString(indent + "  |  "));
        }
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return toHierarchyString("");
    }
}