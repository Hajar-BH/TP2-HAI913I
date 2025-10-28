package analyzer.graph;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.view.mxGraph;
import com.mxgraph.layout.mxCircleLayout;
import com.mxgraph.util.mxRectangle;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// Hérite de JPanel 
public class CallGraphWindow extends JPanel { 

    public CallGraphWindow(CallGraph graphe) {
        
        // création du graphe 
        mxGraph graph = new mxGraph();
        Object parent = graph.getDefaultParent();
        Map<String, Object> noeuds = new HashMap<>();

        graph.getModel().beginUpdate();
        try {
            for (String methode : graphe.getTousAppels().keySet()) {
                noeuds.put(methode, graph.insertVertex(
                        parent, null, methode, 0, 0, 60, 40,
                        "shape=ellipse;fillColor=#AED6F1;fontSize=12"
                ));
            }
            for (Map.Entry<String, Set<String>> entry : graphe.getTousAppels().entrySet()) {
                String source = entry.getKey();
                for (String cible : entry.getValue()) {
                    if (!noeuds.containsKey(cible)) {
                        noeuds.put(cible, graph.insertVertex(
                                parent, null, cible, 0, 0, 60, 40,
                                "shape=ellipse;fillColor=#AED6F1;fontSize=12"
                        ));
                    }
                    graph.insertEdge(parent, null, "", noeuds.get(source), noeuds.get(cible));
                }
            }
        } finally {
            graph.getModel().endUpdate();
        }

        mxCircleLayout layout = new mxCircleLayout(graph);
        layout.setRadius(250);
        layout.execute(graph.getDefaultParent());

        mxGraphComponent graphComponent = new mxGraphComponent(graph);

        // Zoom et Pan 
        graphComponent.setPanning(true);
        graphComponent.getGraphControl().addMouseWheelListener(e -> {
            if (e.getWheelRotation() < 0)
                graphComponent.zoomIn();
            else
                graphComponent.zoomOut();
            e.consume();
        });

        // Auto-ajustement 
        SwingUtilities.invokeLater(() -> {
            graphComponent.getGraph().getView().validate();
            mxRectangle bounds = graphComponent.getGraph().getView().getGraphBounds();
            Dimension size = graphComponent.getViewport().getExtentSize();
            if (bounds != null && bounds.getWidth() > 0 && bounds.getHeight() > 0) {
                double sx = size.getWidth() / bounds.getWidth();
                double sy = size.getHeight() / bounds.getHeight();
                double scale = Math.min(sx, sy) * 0.9;
                graphComponent.zoomTo(scale, true);
            }
        });

        // La barre d’outils 
        JToolBar toolBar = new JToolBar();
        JButton zoomInBtn = new JButton("🔍 +");
        JButton zoomOutBtn = new JButton("🔍 -");
        JButton fitBtn = new JButton("🖥 Ajuster");

        zoomInBtn.addActionListener(e -> graphComponent.zoomIn());
        zoomOutBtn.addActionListener(e -> graphComponent.zoomOut());
        fitBtn.addActionListener(e -> {
            graphComponent.getGraph().getView().validate();
            mxRectangle bounds = graphComponent.getGraph().getView().getGraphBounds();
            Dimension size = graphComponent.getViewport().getExtentSize(); // Obtenir la taille du viewport
             if (size == null || size.width == 0 || size.height == 0) { // S'assurer que la taille est valide
                 size = graphComponent.getSize(); // Utiliser la taille du composant si viewport invalide
             }
            if (bounds != null && bounds.getWidth() > 0 && bounds.getHeight() > 0 && size != null && size.width > 0 && size.height > 0) {
                double sx = size.getWidth() / bounds.getWidth();
                double sy = size.getHeight() / bounds.getHeight();
                double scale = Math.min(sx, sy) * 0.9; // Appliquer une marge
                graphComponent.zoomTo(scale, true); // Centrer le zoom
            } else {
                 // Fallback si les dimensions ne sont pas valides
                 graphComponent.zoomActual(); // Ou une autre action de zoom par défaut
            }
        });

        toolBar.add(zoomInBtn);
        toolBar.add(zoomOutBtn);
        toolBar.add(fitBtn);

        // Définition du layout pour le JPanel et l'ajout des composants 
        setLayout(new BorderLayout()); // Définir le layout pour ce JPanel
        add(toolBar, BorderLayout.NORTH); // Ajouter la barre d'outils
        add(graphComponent, BorderLayout.CENTER); // Ajouter le graphe
    }
    
}