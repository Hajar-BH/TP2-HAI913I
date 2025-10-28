package analyzer.processor;

import org.eclipse.jdt.core.dom.*;
import java.util.*;

public class MethodClassMap {

    // Dictionnaire associant le nom d’une méthode au nom de sa classe
    private Map<String, String> methodToClass = new HashMap<>();

    public void enregistrerMethode(MethodDeclaration m) {
        // Vérifie que le parent de la méthode est bien une déclaration de classe (TypeDeclaration)
    	if (m.getParent() instanceof TypeDeclaration typeDecl) {
            String className = typeDecl.getName().toString();
            String methodName = m.getName().toString();  // Nom de la méthode
            methodToClass.put(methodName, className); // pour enregistrer dans la map
        }
    }

    public Map<String, String> getMap() {
        return methodToClass;
    }

    //Affiche dans la console l’ensemble des méthodes et leur classe d’origine.
    // pour débogage
    public void afficher() {
        System.out.println("\n=== Méthodes et classes associées ===");
        for (var e : methodToClass.entrySet()) {
            System.out.println("Méthode: " + e.getKey() + " → Classe: " + e.getValue());
        }
    }
}
