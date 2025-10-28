package analyzer.dendrogram;

import javax.swing.*;

import java.awt.*;

//Fenêtre pour afficher le dendrogramme (structure d'arbre) en format texte
public class DendrogramWindow extends JFrame {

    public DendrogramWindow(DendrogramNode rootNode) {
        setTitle("Dendrogramme (Structure d'Arbre)");
        
        JTextArea dendroTextArea = new JTextArea();
        dendroTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        dendroTextArea.setEditable(false);
        dendroTextArea.setBackground(Color.WHITE); 
        
        // la structure complète de l'arbre
        if (rootNode != null) {
            dendroTextArea.setText("=== Représentation Hiérarchique du Dendrogramme ===\n\n" + rootNode.toString());
        } else {
            dendroTextArea.setText("Le dendrogramme n'a pas pu être construit.");
        }
        
        JScrollPane scrollPane = new JScrollPane(dendroTextArea);
        
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
    
    // Méthode pour obtenir le JPanel contenu, pour l'intégration dans MainWindow
    public Container getContentPane() {
        return super.getContentPane();
    }
}