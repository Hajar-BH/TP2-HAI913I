package analyzer.ui;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.view.mxGraph;
import com.mxgraph.layout.mxCircleLayout;
import com.mxgraph.util.mxRectangle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList; // Pour la liste des classes
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import analyzer.coupling.CouplingGraph;
import analyzer.processor.ApplicationStatistics;

// Classe héritant de JPanel
public class CouplingGraphWindow extends JPanel {

    // Variables membres pour accéder aux composants depuis les méthodes
    private mxGraph graph;
    private mxGraphComponent graphComponent;
    private ApplicationStatistics stats;
    private CouplingGraph couplingData;
    private JCheckBox showZerosCheckBox; // Le bouton de bascule

    public CouplingGraphWindow(ApplicationStatistics stats, CouplingGraph graphe) {
        this.stats = stats;
        this.couplingData = graphe; // Stocker les données

        // Initialisation du graphe et du composant
        graph = new mxGraph();
        graphComponent = new mxGraphComponent(graph);
        graphComponent.getViewport().setBackground(Color.WHITE);
        graphComponent.setPanning(true); // pour activer le pan
        graphComponent.getGraphControl().addMouseWheelListener(e -> { // Activer le zoom molette
            if (e.getWheelRotation() < 0) graphComponent.zoomIn(); else graphComponent.zoomOut();
            e.consume();
        });

        // La barre d’outils
        JToolBar toolBar = new JToolBar();
        JButton zoomInBtn = new JButton("🔍 +");
        JButton zoomOutBtn = new JButton("🔍 -");
        JButton fitBtn = new JButton("🖥 Ajuster");
        // Création de la checkbox
        showZerosCheckBox = new JCheckBox("Afficher couplage nul (0.0)");

        // une couleur bleu clair pour attirer l'attention
        showZerosCheckBox.setBackground(new Color(173, 216, 230)); // Light Blue
        showZerosCheckBox.setOpaque(true);
       
        // Listeners pour les boutons
        zoomInBtn.addActionListener(e -> graphComponent.zoomIn());
        zoomOutBtn.addActionListener(e -> graphComponent.zoomOut());
        fitBtn.addActionListener(e -> fitGraph()); // Appel à la méthode d'ajustement
        // Listener pour la checkbox : appelle redrawGraph quand on la coche/décoche
        showZerosCheckBox.addActionListener(e -> redrawGraph());

        // Ajout des composants à la barre d'outils
        toolBar.add(zoomInBtn);
        toolBar.add(zoomOutBtn);
        toolBar.add(fitBtn);
        toolBar.addSeparator(); 
        toolBar.add(showZerosCheckBox); 

        // Mise en page du JPanel 
        setLayout(new BorderLayout());
        add(toolBar, BorderLayout.NORTH); // Barre d'outils en haut
        add(graphComponent, BorderLayout.CENTER); // Graphe au centre

        // Dessin initial du graphe (sans les zéros par défaut) 
        redrawGraph();
        // Auto-ajustement initial après le premier dessin
        SwingUtilities.invokeLater(this::fitGraph);
    }

    /**
     * Redessine le graphe (nœuds et arêtes) en fonction de l'état de la checkbox.
     */
    private void redrawGraph() {
        boolean showZeros = showZerosCheckBox.isSelected(); // Lire l'état de la checkbox
        graph.getModel().beginUpdate(); // Commencer la transaction pour modifier le graphe
        try {
            // Effacer tous les anciens nœuds et arêtes
            graph.removeCells(graph.getChildVertices(graph.getDefaultParent()));

            Map<String, Object> noeuds = new HashMap<>(); // Pour mapper nom de classe -> objet vertex
            Set<String> classesToDraw = new HashSet<>(); // Ensemble des classes à afficher

            // ici on détermine quelles classes dessiner
            if (showZeros) {
                // Si on affiche les zéros, on dessine TOUTES les classes
                if (stats != null) { // Utiliser 'stats' si disponible (mode JDT)
                    for (ApplicationStatistics.InfosClasse infoClasse : stats.getClassesInfos()) {
                        classesToDraw.add(infoClasse.nom);
                    }
                } else { // Sinon (mode Spoon), déduire les classes depuis les données de couplage
                    for (Map.Entry<String, Map<String, Double>> entry : couplingData.getCouplage().entrySet()) {
                        classesToDraw.add(entry.getKey());
                        classesToDraw.addAll(entry.getValue().keySet());
                    }
                     // S'assurer que les clés principales sont incluses même si elles n'ont pas de voisins > 0
                     classesToDraw.addAll(couplingData.getCouplage().keySet());
                }
            } else {
                // Si on cache les zéros, on ne dessine que les classes ayant un couplage > 0
                for (Map.Entry<String, Map<String, Double>> entry : couplingData.getCouplage().entrySet()) {
                    // Si une classe a au moins un voisin avec couplage > 0
                    if (!entry.getValue().isEmpty()) {
                        classesToDraw.add(entry.getKey()); // Ajouter la source
                        classesToDraw.addAll(entry.getValue().keySet()); // Ajouter les cibles
                    }
                }
                 // on s'assure d'inclure les clés sources qui ont des voisins (utile si stats est null)
                 if (stats == null) {
                    classesToDraw.addAll(couplingData.getCouplage().keySet().stream()
                        .filter(key -> !couplingData.getCouplage().getOrDefault(key, Map.of()).isEmpty())
                        .toList());
                 }
            }

            for (String nomClasse : classesToDraw) {
                noeuds.put(nomClasse, graph.insertVertex(graph.getDefaultParent(), null, nomClasse, 0, 0, 100, 40,
                        "shape=ellipse;fillColor=#A3E4D7;fontSize=12"));
            }

            // On dessine  les ARÊTES 
            Set<String> printedPairs = new HashSet<>(); // Pour éviter de dessiner une arête deux fois
            // Parcourir les données de couplage pour dessiner les arêtes existantes (> 0)
            for (var entry : couplingData.getCouplage().entrySet()) {
                String source = entry.getKey();
                if (noeuds.containsKey(source)) { // Seulement si le nœud source est dessiné
                    for (var dest : entry.getValue().entrySet()) {
                        String cible = dest.getKey();
                        if (noeuds.containsKey(cible)) { // Seulement si le nœud cible est dessiné
                            String cle = source.compareTo(cible) < 0 ? source + "-" + cible : cible + "-" + source;
                            double poids = dest.getValue();

                            // ici on dessine l'arête si son poids est > 0 (toujours affichée)
                            if (poids > 0.0 && !printedPairs.contains(cle)) {
                                graph.insertEdge(graph.getDefaultParent(), null, String.format("%.3f", poids),
                                        noeuds.get(source), noeuds.get(cible), "endArrow=none;");
                                printedPairs.add(cle);
                            }
                        }
                    }
                }
            }

            // on dessine explicitement les arêtes nulles si l'option est cochée
            if (showZeros) {
                List<String> drawnClasses = new ArrayList<>(noeuds.keySet()); // Liste des classes affichées
                for (int i = 0; i < drawnClasses.size(); i++) {
                    for (int j = i + 1; j < drawnClasses.size(); j++) {
                        String c1 = drawnClasses.get(i);
                        String c2 = drawnClasses.get(j);
                        String cle = c1.compareTo(c2) < 0 ? c1 + "-" + c2 : c2 + "-" + c1;

                        // si cette paire a déjà une arête dessinée (donc poids > 0)
                        if (!printedPairs.contains(cle)) {
                            // Si l'arête n'existe pas, c'est qu'elle est nulle. On la dessine.
                            graph.insertEdge(graph.getDefaultParent(), null, "0.000",
                                    noeuds.get(c1), noeuds.get(c2),
                                    "endArrow=none;dashed=true;strokeColor=gray;fontColor=gray;"); // Style différent
                            printedPairs.add(cle); // Marquer comme dessinée
                        }
                    }
                }
            }

        } finally {
            graph.getModel().endUpdate(); // Terminer la transaction
        }

        // Réappliquer le layout après les modifications
        mxCircleLayout layout = new mxCircleLayout(graph);
        layout.setRadius(250);
        layout.execute(graph.getDefaultParent());
    }

    /**
     * Méthode pour ajuster le zoom du graphe pour qu'il s'adapte à la fenêtre.
     */
    private void fitGraph() {
        graphComponent.getGraph().getView().validate();
        mxRectangle bounds = graphComponent.getGraph().getView().getGraphBounds();
        // Utiliser la taille du viewport ou la taille du composant si viewport invalide
        Dimension size = graphComponent.getViewport().getExtentSize();
        if (size == null || size.width <= 0 || size.height <= 0) {
            size = graphComponent.getSize();
        }

        if (bounds != null && bounds.getWidth() > 0 && bounds.getHeight() > 0 && size != null && size.width > 0 && size.height > 0) {
            double sx = size.getWidth() / bounds.getWidth();
            double sy = size.getHeight() / bounds.getHeight();
            double scale = Math.min(sx, sy) * 0.9; // Appliquer une marge de 10%
            graphComponent.zoomTo(scale, true); // Zoomer et centrer
        } else if (graph.getModel().getChildCount(graph.getDefaultParent()) > 0) {
             // Fallback si les dimensions ne sont pas valides mais qu'il y a des nœuds
            graphComponent.zoomActual(); // Afficher à 100%
        }
    }
}