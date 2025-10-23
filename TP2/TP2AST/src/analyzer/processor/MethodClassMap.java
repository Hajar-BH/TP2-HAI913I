package analyzer.processor;

import org.eclipse.jdt.core.dom.*;
import java.util.*;

public class MethodClassMap {

    private Map<String, String> methodToClass = new HashMap<>();

    public void enregistrerMethode(MethodDeclaration m) {
        if (m.getParent() instanceof TypeDeclaration typeDecl) {
            String className = typeDecl.getName().toString();
            String methodName = m.getName().toString();
            methodToClass.put(methodName, className);
        }
    }

    public Map<String, String> getMap() {
        return methodToClass;
    }

    public void afficher() {
        System.out.println("\n=== Méthodes et classes associées ===");
        for (var e : methodToClass.entrySet()) {
            System.out.println("Méthode: " + e.getKey() + " → Classe: " + e.getValue());
        }
    }
}
