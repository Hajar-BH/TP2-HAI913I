package analyzer.coupling;

import java.util.*;
import analyzer.graph.CallGraph;

public class CouplingGraph {

    // Map pour les valeurs finales
    private Map<String, Map<String, Double>> couplage = new HashMap<>();
    // Map pour garder les comptes bruts
    private Map<String, Map<String, Integer>> rawCouplingCounts = new HashMap<>();
    // Variable pour garder le total
    private int totalInterClassCalls = 0;

    public CouplingGraph(CallGraph grapheAppel, Map<String, String> methodToClass) {
        calculerCouplage(grapheAppel, methodToClass);
    }

    private void calculerCouplage(CallGraph grapheAppel, Map<String, String> methodToClass) {
        Map<String, Set<String>> appels = grapheAppel.getTousAppels();
        
        // Map locale pour compter les relations : "ClasseA-ClasseB" -> nombre d'appels
        Map<String, Integer> relationsEntreClasses = new HashMap<>();
        // On utilise la variable de classe 'totalInterClassCalls'
        this.totalInterClassCalls = 0; 

        for (var entry : appels.entrySet()) {
            String sourceMethode = entry.getKey();
            String classeSource = methodToClass.get(sourceMethode);

            for (String cibleMethode : entry.getValue()) {
                String classeCible = methodToClass.get(cibleMethode);

                // Si l'appel est bien inter-classe
                if (classeSource != null && classeCible != null && !classeSource.equals(classeCible)) {
                    this.totalInterClassCalls++; // On incrémente le total
                    
                    String cle = classeSource.compareTo(classeCible) < 0 ? 
                                 classeSource + "-" + classeCible : 
                                 classeCible + "-" + classeSource;
                    relationsEntreClasses.put(cle, relationsEntreClasses.getOrDefault(cle, 0) + 1);
                }
            }
        }
        
        if (this.totalInterClassCalls == 0) {
            return; // Pas de couplage si pas d'appels
        }

        for (var entry : relationsEntreClasses.entrySet()) {
            String[] parts = entry.getKey().split("-");
            String classeA = parts[0];
            String classeB = parts[1];
            
            int rawCount = entry.getValue(); // Le nombre d'appels
            double valeur = (double) rawCount / this.totalInterClassCalls; // La métrique 

            // On stocke la métrique (le double)
            couplage.computeIfAbsent(classeA, k -> new HashMap<>()).put(classeB, valeur);
            couplage.computeIfAbsent(classeB, k -> new HashMap<>()).put(classeA, valeur);
            
            // On stocke le compte brut (l'entier)
            rawCouplingCounts.computeIfAbsent(classeA, k -> new HashMap<>()).put(classeB, rawCount);
            rawCouplingCounts.computeIfAbsent(classeB, k -> new HashMap<>()).put(classeA, rawCount);
        }
    }

    public Map<String, Map<String, Double>> getCouplage() {
        return couplage;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("=== Graphe de Couplage Pondéré ===\n");
        
        // On ajoute le total
        sb.append("Nombre total d'appels inter-classes = ").append(this.totalInterClassCalls).append("\n\n");
        sb.append("Couplages par ordre d'importance :\n");

        
        // Le tri
        class CouplingPair implements Comparable<CouplingPair> {
            String classA;
            String classB;
            double metricValue;
            int rawCount;

            CouplingPair(String a, String b, double metric, int raw) {
                if (a.compareTo(b) < 0) {
                    this.classA = a;
                    this.classB = b;
                } else {
                    this.classA = b;
                    this.classB = a;
                }
                this.metricValue = metric;
                this.rawCount = raw;
            }

            // La méthode pour trier : du plus grand au plus petit
            @Override
            public int compareTo(CouplingPair other) {
                return Double.compare(other.metricValue, this.metricValue);
            }

            @Override
            public int hashCode() { return Objects.hash(classA, classB); }
            
            @Override
            public boolean equals(Object obj) {
                if (this == obj) return true;
                if (obj == null || getClass() != obj.getClass()) return false;
                CouplingPair that = (CouplingPair) obj;
                return classA.equals(that.classA) && classB.equals(that.classB);
            }
        }

        Set<CouplingPair> pairs = new HashSet<>();
        for (var entry : couplage.entrySet()) {
            String source = entry.getKey();
            for (var dest : entry.getValue().entrySet()) {
                String cible = dest.getKey();
                int rawCount = rawCouplingCounts.getOrDefault(source, Map.of()).getOrDefault(cible, 0);
                pairs.add(new CouplingPair(source, cible, dest.getValue(), rawCount));
            }
        }
        
        List<CouplingPair> sortedPairs = new ArrayList<>(pairs);
        Collections.sort(sortedPairs);
        
        // On construit le String à partir de la liste TRIÉE
        int rank = 1;
        for (CouplingPair pair : sortedPairs) {
            String rawCountStr = "(" + pair.rawCount + (pair.rawCount > 1 ? " appels" : " appel") + ")";
            sb.append(String.format("%d) %s ↔ %s : %.4f %s\n",
                    rank++,
                    pair.classA,
                    pair.classB,
                    pair.metricValue,
                    rawCountStr));
        }
        
        return sb.toString();
    }
}