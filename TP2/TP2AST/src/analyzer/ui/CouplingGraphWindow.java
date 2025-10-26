package analyzer.ui;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.view.mxGraph;
import com.mxgraph.layout.mxCircleLayout;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import analyzer.coupling.CouplingGraph;
import analyzer.processor.ApplicationStatistics; // <-- IMPORT NÉCESSAIRE

public class CouplingGraphWindow extends JFrame {

    // === NOUVEAU CONSTRUCTEUR ===
    // Il prend maintenant les stats (pour la liste complète des classes)
    // ET le graphe de couplage (pour les liens)
    public CouplingGraphWindow(ApplicationStatistics stats, CouplingGraph graphe) {
        setTitle("Graphe de Couplage entre Classes");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        mxGraph graph = new mxGraph();
        Object parent = graph.getDefaultParent();
        Map<String, Object> noeuds = new java.util.HashMap<>();
        
        graph.getModel().beginUpdate();
        try {
            
            // --- ÉTAPE 1 : DESSINER TOUS LES NŒUDS (MÊME ISOLÉS) ---
            
            // Cas JDT (stats n'est pas null) : on a la liste complète
            if (stats != null) {
                // On utilise getClassesInfos() de ApplicationStatistics
                for (ApplicationStatistics.InfosClasse infoClasse : stats.getClassesInfos()) {
                    String nomClasse = infoClasse.nom;
                    if (!noeuds.containsKey(nomClasse)) {
                        noeuds.put(nomClasse, graph.insertVertex(parent, null, nomClasse, 0, 0, 100, 40,
                                "shape=ellipse;fillColor=#A3E4D7;fontSize=12"));
                    }
                }
            } 
            // Cas Spoon (stats est null) : on utilise l'ancienne méthode
            // (Note : le graphe Spoon n'affichera pas les classes isolées pour l'instant)
            else {
                Set<String> toutesLesClasses = new HashSet<>();
                for (Map.Entry<String, Map<String, Double>> entry : graphe.getCouplage().entrySet()) {
                    toutesLesClasses.add(entry.getKey());
                    toutesLesClasses.addAll(entry.getValue().keySet());
                }
                for (String nomClasse : toutesLesClasses) {
                     noeuds.put(nomClasse, graph.insertVertex(parent, null, nomClasse, 0, 0, 100, 40,
                        "shape=ellipse;fillColor=#A3E4D7;fontSize=12"));
                }
            }


            // --- ÉTAPE 2 : DESSINER LES ARÊTES (LES LIENS) ---
            Set<String> printedPairs = new HashSet<>();
            for (var entry : graphe.getCouplage().entrySet()) {
                String source = entry.getKey();
                for (var dest : entry.getValue().entrySet()) {
                    String cible = dest.getKey();
                    String cle = source.compareTo(cible) < 0 ? source + "-" + cible : cible + "-" + source;

                    // On vérifie que les deux nœuds existent (ils devraient) et que le lien n'est pas déjà dessiné
                    if (!printedPairs.contains(cle) && noeuds.containsKey(source) && noeuds.containsKey(cible)) {
                        double poids = dest.getValue();
                        graph.insertEdge(parent, null, String.format("%.3f", poids),
                                noeuds.get(source), noeuds.get(cible), "endArrow=none;");
                        printedPairs.add(cle);
                    }
                }
            }
        } finally {
            graph.getModel().endUpdate();
        }

        // Layout (inchangé)
        mxCircleLayout layout = new mxCircleLayout(graph);
        layout.setRadius(250); // Augmenté un peu le rayon pour 5 classes
        layout.execute(graph.getDefaultParent());
        
        mxGraphComponent graphComponent = new mxGraphComponent(graph);
        // On met le graphe dans un JScrollPane
        JScrollPane scrollPane = new JScrollPane(graphComponent);
        // On s'assure que le fond du scrollpane est blanc (ou une autre couleur de ton choix)
        scrollPane.getViewport().setBackground(Color.WHITE); 
        
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
    }
}