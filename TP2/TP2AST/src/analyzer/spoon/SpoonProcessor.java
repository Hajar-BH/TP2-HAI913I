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

//Ce processeur va être appelé par Spoon pour chaque méthode du code source analysé
public class SpoonProcessor extends AbstractProcessor<CtMethod<?>> {

    private final Map<String, Set<String>> callGraph = new HashMap<>();
    private final Map<String, String> methodClassMap = new HashMap<>();

    // Getters pour récupérer les résultats à la fin
    public Map<String, Set<String>> getCallGraph() {
        return callGraph;
    }

    public Map<String, String> getMethodClassMap() {
        return methodClassMap;
    }

    //Cette méthode est le cœur de l'analyse Spoon
    //Elle est appelée pour chaque méthode (CtMethod) trouvée
    
    @Override
    public void process(CtMethod<?> method) {
        String methodName = method.getSimpleName();
        
        // Trouve la classe parente de la méthode
        CtType<?> parentClass = method.getParent(CtType.class);
        if (parentClass == null) {
            return; // Ignore les méthodes hors classes 
        }
        String className = parentClass.getSimpleName();

        methodClassMap.put(methodName, className);

        // On demande à Spoon de chercher tous les éléments de type "Invocation"
        method.getBody().getElements(e -> e instanceof CtInvocation)
              .forEach(invocationElement -> {
                  
                  CtInvocation<?> invocation = (CtInvocation<?>) invocationElement;
                  CtExecutableReference<?> execRef = invocation.getExecutable();
                  
                  if (execRef != null) {
                      String calleeMethodName = execRef.getSimpleName();
                      
                      // on remplit le CallGraph (Méthode Appelante -> Méthode Appelée)
                      callGraph.computeIfAbsent(methodName, k -> new HashSet<>())
                               .add(calleeMethodName);
                  }
              });
    }
}