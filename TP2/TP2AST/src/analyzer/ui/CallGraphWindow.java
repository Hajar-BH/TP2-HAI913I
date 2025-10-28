package analyzer.ui;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.view.mxGraph;
import com.mxgraph.layout.mxCircleLayout;
import com.mxgraph.util.mxRectangle;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import analyzer.graph.CallGraph;

public class CallGraphWindow extends JFrame { // une fenêtre pour l'affichage du graphe d'appel des méthodes.


    public CallGraphWindow(CallGraph graphe) {
        setTitle("Graphe d'appel - TP Analyse Statique");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        mxGraph graph = new mxGraph();// Création du graphe JGraphX
        Object parent = graph.getDefaultParent();
        
        // Map pour associer chaque nom de méthode à son nœud graphique
        Map<String, Object> noeuds = new HashMap<>();

        graph.getModel().beginUpdate();
        try {
            // Crée un nœud pour chaque méthode détectée
            for (String methode : graphe.getTousAppels().keySet()) {
                noeuds.put(methode, graph.insertVertex(
                        parent, null, methode, 0, 0, 80, 40,
                        "shape=ellipse;fillColor=#AED6F1;fontSize=12"
                ));
            }

            // Crée les liens entre les méthodes
            for (Map.Entry<String, Set<String>> entry : graphe.getTousAppels().entrySet()) {
                String source = entry.getKey();
                for (String cible : entry.getValue()) {
                    if (!noeuds.containsKey(cible)) {
                        noeuds.put(cible, graph.insertVertex(
                                parent, null, cible, 0, 0, 80, 40,
                                "shape=ellipse;fillColor=#AED6F1;fontSize=12"
                        ));
                    }
                    graph.insertEdge(parent, null, "", noeuds.get(source), noeuds.get(cible));
                }
            }
        } finally {
            graph.getModel().endUpdate();
        }

        // Mise en forme circulaire
        mxCircleLayout layout = new mxCircleLayout(graph);
        layout.setRadius(250);
        layout.execute(graph.getDefaultParent());

        mxGraphComponent graphComponent = new mxGraphComponent(graph);
        getContentPane().add(graphComponent, BorderLayout.CENTER);
    }
}
