package analyzer.ui;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.view.mxGraph;
import com.mxgraph.layout.mxCircleLayout;
import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import analyzer.coupling.CouplingGraph;

public class CouplingGraphWindow extends JFrame {

    public CouplingGraphWindow(CouplingGraph graphe) {
        setTitle("Graphe de Couplage entre Classes");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        mxGraph graph = new mxGraph();
        Object parent = graph.getDefaultParent();
        graph.getModel().beginUpdate();

        try {
            Map<String, Map<String, Double>> couplages = graphe.getCouplage();
            Map<String, Object> noeuds = new java.util.HashMap<>();
            Set<String> toutesLesClasses = new HashSet<>();

            // ÉTAPE 1: Identifier TOUTES les classes uniques (source ET cible)
            for (Map.Entry<String, Map<String, Double>> entry : couplages.entrySet()) {
                toutesLesClasses.add(entry.getKey());
                toutesLesClasses.addAll(entry.getValue().keySet());
            }

            // ÉTAPE 2: Créer un nœud pour CHAQUE classe identifiée
            for (String nomClasse : toutesLesClasses) {
                noeuds.put(nomClasse, graph.insertVertex(parent, null, nomClasse, 0, 0, 100, 40,
                        "shape=ellipse;fillColor=#A3E4D7;fontSize=12"));
            }

            // ÉTAPE 3: Créer les arêtes (maintenant tous les nœuds existent !)
            Set<String> printedPairs = new HashSet<>();
            for (var entry : couplages.entrySet()) {
                String source = entry.getKey();
                for (var dest : entry.getValue().entrySet()) {
                    String cible = dest.getKey();
                    // On crée une clé unique pour la paire pour ne pas dessiner A->B et B->A
                    String cle = source.compareTo(cible) < 0 ? source + "-" + cible : cible + "-" + source;

                    if (!printedPairs.contains(cle)) {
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

        mxCircleLayout layout = new mxCircleLayout(graph);
        layout.setRadius(200);
        layout.execute(graph.getDefaultParent());
        
        mxGraphComponent graphComponent = new mxGraphComponent(graph);
        // On place le composant dans un panel scrollable
        JScrollPane scrollPane = new JScrollPane(graphComponent);
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // On ajoute le panel à la fenêtre
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
    }
}