package analyzer.processor;

import java.util.*;
import org.eclipse.jdt.core.dom.*;

public class ApplicationStatistics {

    // Compteurs
	private int nombreClasses = 0;
    private int nombreMethodes = 0;
    private int nombreLignesApplication = 0;

    // Structures d’agrégation des données
    private Set<String> packagesUniques = new HashSet<>();
    private ArrayList<Integer> methodesParClasse = new ArrayList<>();
    private ArrayList<Integer> attributsParClasse = new ArrayList<>();
    private ArrayList<Integer> lignesParMethode = new ArrayList<>();
    private ArrayList<Integer> parametresParMethode = new ArrayList<>();

    private List<InfosClasse> classesInfos = new ArrayList<>();
    private List<InfosMethode> methodesInfos = new ArrayList<>();

    public static class InfosClasse {
        public String nom; // Rendu public pour un accès facile
        int nbMethodes;
        int nbAttributs;

        InfosClasse(String nom, int nbMethodes, int nbAttributs) {
            this.nom = nom;
            this.nbMethodes = nbMethodes;
            this.nbAttributs = nbAttributs;
        }

        @Override
        public String toString() {
            return nom + " (M=" + nbMethodes + ", A=" + nbAttributs + ")";
        }
    }
    // les infos détailées sur une méthodes
    public static class InfosMethode {
        String nom;
        String classe;
        int nbLignes;

        InfosMethode(String classe, String nom, int nbLignes) {
            this.classe = classe;
            this.nom = nom;
            this.nbLignes = nbLignes;
        }

        @Override
        public String toString() {
            return classe + "." + nom + " (" + nbLignes + " lignes)";
        }
    }
    	public void ajouterClasseParNom(String className) {
        // On vérifie si la classe n'est pas déjà ajoutée
    		boolean existeDeja = classesInfos.stream().anyMatch(c -> c.nom.equals(className));
        
    		if (!existeDeja) {
            // On crée un InfosClasse "simple" juste avec le nom.
    			classesInfos.add(new InfosClasse(className, 0, 0));
            // On incrémente aussi le compteur total
    			nombreClasses++; 
    		}
    	}

    // MÉTHODE GETTER
    public List<InfosClasse> getClassesInfos() {
        return this.classesInfos;
    }

    public void ajouterClasse(TypeDeclaration c) {
        nombreClasses++;
        methodesParClasse.add(c.getMethods().length);
        attributsParClasse.add(c.getFields().length);

        classesInfos.add(new InfosClasse(
                c.getName().toString(),
                c.getMethods().length,
                c.getFields().length
        ));
    }

    // ici on enregistre une méthode et calcule automatiquement le nombre de lignes de code utiles
     
    public void ajouterMethode(MethodDeclaration m, CompilationUnit cu) {
        nombreMethodes++;

        int lignes = 0;
        if (m.getBody() != null) {
            String[] contenu = m.getBody().toString().split("\n");
            for (String ligne : contenu) {
                String trim = ligne.trim();
                if (!trim.isEmpty()
                        && !trim.equals("{")
                        && !trim.equals("}")
                        && !trim.startsWith("//")
                        && !trim.startsWith("/*")
                        && !trim.startsWith("*")) {
                    lignes++;
                }
            }
        }
        // Mise à jour des statistiques globales
        lignesParMethode.add(lignes);
        parametresParMethode.add(m.parameters().size());
        nombreLignesApplication += lignes;

        if (m.getParent() instanceof TypeDeclaration typeDecl) {
            methodesInfos.add(new InfosMethode(
                    typeDecl.getName().toString(),
                    m.getName().toString(),
                    lignes
            ));
        }
    }

    public void ajouterPackage(String nomPackage) {
        if (nomPackage != null) {
            packagesUniques.add(nomPackage);
        }
    }

    public int getNombreClasses() { return nombreClasses; }
    public int getNombreMethodes() { return nombreMethodes; }
    public int getNombrePackages() { return packagesUniques.size(); }
    public int getNombreLignesApplication() { return nombreLignesApplication; }

    public double moyenneMethodesParClasse() {
        return methodesParClasse.stream().mapToInt(Integer::intValue).average().orElse(0);
    }
    public double moyenneAttributsParClasse() {
        return attributsParClasse.stream().mapToInt(Integer::intValue).average().orElse(0);
    }
    public double moyenneLignesParMethode() {
        return lignesParMethode.stream().mapToInt(Integer::intValue).average().orElse(0);
    }
    public int maxParametres() {
        return parametresParMethode.stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    public List<InfosClasse> top10PourcentClassesParMethodes() {
        int n = Math.max(1, (int) (classesInfos.size() * 0.1));
        return classesInfos.stream()
                .sorted(Comparator.comparingInt(c -> -c.nbMethodes))
                .limit(n)
                .toList();
    }
    public List<InfosClasse> top10PourcentClassesParAttributs() {
        int n = Math.max(1, (int) (classesInfos.size() * 0.1));
        return classesInfos.stream()
                .sorted(Comparator.comparingInt(c -> -c.nbAttributs))
                .limit(n)
                .toList();
    }
    
    public List<String> classesDansDeuxCategories() {
        var topMeth = top10PourcentClassesParMethodes().stream().map(c -> c.nom).toList();
        var topAttr = top10PourcentClassesParAttributs().stream().map(c -> c.nom).toList();
        return topMeth.stream().filter(topAttr::contains).toList();
    }
    
    public List<String> classesAvecPlusDeXMethodes(int x) {
        return classesInfos.stream()
                .filter(c -> c.nbMethodes > x)
                .map(c -> c.nom + " (" + c.nbMethodes + " méthodes)")
                .toList();
    }
    public List<InfosMethode> top10PourcentMethodesParLignes() {
        int n = Math.max(1, (int) (methodesInfos.size() * 0.1));
        return methodesInfos.stream()
                .sorted(Comparator.comparingInt(m -> -m.nbLignes))
                .limit(n)
                .toList();
    }
}