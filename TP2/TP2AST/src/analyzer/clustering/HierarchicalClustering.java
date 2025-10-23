package analyzer.clustering;

import java.util.*;

public class HierarchicalClustering {

    private Map<String, Map<String, Double>> couplage;

    public HierarchicalClustering(Map<String, Map<String, Double>> couplage) {
        this.couplage = couplage;
    }

    public List<Set<String>> cluster(int maxModules) {
        List<Set<String>> clusters = new ArrayList<>();
        for (String c : couplage.keySet())
            clusters.add(new HashSet<>(List.of(c)));

        while (clusters.size() > maxModules) {
            double max = -1;
            int iMax = -1, jMax = -1;

            for (int i = 0; i < clusters.size(); i++) {
                for (int j = i + 1; j < clusters.size(); j++) {
                    double avg = moyenneCouplage(clusters.get(i), clusters.get(j));
                    if (avg > max) {
                        max = avg;
                        iMax = i;
                        jMax = j;
                    }
                }
            }

            if (iMax == -1) break;
            clusters.get(iMax).addAll(clusters.get(jMax));
            clusters.remove(jMax);
        }

        return clusters;
    }

    private double moyenneCouplage(Set<String> A, Set<String> B) {
        double sum = 0;
        int count = 0;
        for (String c1 : A) {
            for (String c2 : B) {
                Double val = couplage.getOrDefault(c1, Map.of()).get(c2);
                if (val != null) {
                    sum += val;
                    count++;
                }
            }
        }
        return count > 0 ? sum / count : 0;
    }
}
