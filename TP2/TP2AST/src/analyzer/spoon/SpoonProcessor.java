package analyzer.spoon;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import spoon.processing.AbstractProcessor;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.declaration.CtType;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.reference.CtExecutableReference;

//Ce processeur va être appelé par Spoon pour chaque méthode du code source analysé.

public class SpoonProcessor extends AbstractProcessor<CtMethod<?>> {

    // Nos objets de résultats (les mêmes que dans le TP1/TP2)
    private final Map<String, Set<String>> callGraph = new HashMap<>();
    private final Map<String, String> methodClassMap = new HashMap<>();

    // Getters pour récupérer les résultats à la fin
    public Map<String, Set<String>> getCallGraph() {
        return callGraph;
    }

    public Map<String, String> getMethodClassMap() {
        return methodClassMap;
    }

    //Cette méthode est le cœur de l'analyse Spoon.
    //Elle est appelée pour chaque méthode (CtMethod) trouvée.
    
    @Override
    public void process(CtMethod<?> method) {
        String methodName = method.getSimpleName();
        
        // Trouve la classe parente de la méthode
        CtType<?> parentClass = method.getParent(CtType.class);
        if (parentClass == null) {
            return; // Ignore les méthodes hors classes (ex: dans des interfaces)
        }
        String className = parentClass.getSimpleName();

        // 1. Remplir la MethodClassMap (Méthode -> Classe)
        methodClassMap.put(methodName, className);

        // 2. Trouver tous les appels DANS cette méthode
        // On demande à Spoon de chercher tous les éléments de type "Invocation"
        method.getBody().getElements(e -> e instanceof CtInvocation)
              .forEach(invocationElement -> {
                  
                  CtInvocation<?> invocation = (CtInvocation<?>) invocationElement;
                  CtExecutableReference<?> execRef = invocation.getExecutable();
                  
                  if (execRef != null) {
                      String calleeMethodName = execRef.getSimpleName();
                      
                      // 3. Remplir le CallGraph (Méthode Appelante -> Méthode Appelée)
                      callGraph.computeIfAbsent(methodName, k -> new HashSet<>())
                               .add(calleeMethodName);
                  }
              });
    }
}