# Analyseur Statique de Code Java (TP HAI913I)

Cet outil analyse un projet Java pour extraire des métriques, calculer le couplage entre les classes et identifier des modules logiciels potentiels à l’aide d’un clustering hiérarchique.
Deux moteurs de parsing sont disponibles : **Eclipse JDT** et **Spoon**. 

## Plan 
- Prérequis
- Manuel d'utilisation
- Liens


## 1. Prérequis

Pour compiler et exécuter ce projet, vous aurez besoin de :
1.  **JDK 17** (ou supérieur) : Le projet est configuré pour Java 17.
2.  **Eclipse IDE** (ou IntelliJ IDEA compatible)
3.  **Apache Maven** : Pour la gestion des dépendances (JDT, Spoon, JGraphX, FlatLaf).

## Installation

1.  **Décompresser le dossier TP2ComprehensionLogiciel.zip**
2.  **Importer le projet Maven :**
    * Ouvrez votre IDE (Eclipse, IntelliJ IDEA...).
            File → Import → Existing Maven Project.
            Cliquez sur Browse, puis sélectionnez le dossier TP2 contenant: 
                projetmetier/        
                TP2AST/
    Maven détectera le fichier `pom.xml` et téléchargera automatiquement toutes les dépendances nécessaires (`spoon-core`, `org.eclipse.jdt.core`, `jgraphx`, `flatlaf`, etc.).

3.  **Vérifiez le projet cible (Projetmetier) :**
    * Le projet inclut un projet d'exemple `Projetmetier` qui est utilisé comme cible d'analyse par défaut. Si vous avez déplacé le dossier, assurez-vous que le chemin dans `ASTAnalyzerMain.java` et `SpoonAnalyzerMain.java` (variable `defaultProjectPath`) est correct.

## 2. Manuel d'utilisation

Vous pouvez lancer l'analyse de deux manières différentes : en utilisant le moteur JDT ou le moteur Spoon.

### 1. Lancer l'analyse avec Eclipse JDT

Cette exécution lance l'analyse complète, y compris l'onglet "Statistiques" du TP1.

* **Comment l'exécuter ?**
    * Trouvez le fichier `src/main/java/analyzer/ASTAnalyzerMain.java` dans votre IDE.
    * Faites un clic droit sur le fichier et sélectionnez **"Run As" > "Java Application"**.

* **Déroulement :**
    1.  L'application se lance.
    2.  L'analyse JDT du projet par défaut (`Projetmetier`) démarre.
    3.  La console affiche les logs de l'analyse (Statistiques, Graphe d'appel, Graphe de couplage, Identification de modules).
    4.  L'interface graphique (GUI) s'ouvre avec **5 onglets** : "Statistiques", "Graphe d'appel", "Graphe de couplage", "Dendrogramme" et "Console".
    5.  La console vous demande ensuite : `Voulez-vous analyser un autre projet ? (O/N)`.
        * Si vous répondez `O`, vous pouvez coller un chemin absolu vers un autre projet Java à analyser.
        * Si vous répondez `N`, l'application se termine.

### 2. Lancer l'analyse avec Spoon

Cette exécution lance l'analyse du TP2 (Graphe d'appel et Couplage/Modules) en utilisant Spoon.

* **Comment l'exécuter ?**
    * Trouvez le fichier `src/main/java/analyzer/SpoonAnalyzerMain.java`.
    * Faites un clic droit sur le fichier et sélectionnez **"Run As" > "Java Application"**.

* **Déroulement :**
    1.  L'application se lance.
    2.  L'analyse Spoon du projet par défaut (`Projetmetier`) démarre.
    3.  La console affiche les logs (Graphe d'appel, Graphe de couplage, Identification de modules). 
    4.  L'interface graphique (GUI) s'ouvre avec **4 onglets** : "Graphe d'appel", "Graphe de couplage", "Dendrogramme" et "Console". (l'onglet "Statistiques" est masqué, car dépend du TP1 et non calculé par Spoon dans cette configuration).
    5.  La console vous demande ensuite : `Voulez-vous analyser un autre projet avec Spoon ? (O/N)`.

### 3. Fichiers de sortie

* **`analyzer.log`** : Un fichier est généré à la racine du projet, contenant les logs détaillés de l’analyse (y compris les messages `DEBUG` invisibles dans la console). Très utile pour le débogage.
* **`stats.csv`** : Si vous cliquez sur le bouton "Exporter en CSV" dans l'onglet "Statistiques" (lors d'une analyse JDT), ce fichier sera créé à la racine avec les 13 métriques du TP1.

## 3. Liens 
Code source :  https://github.com/Hajar-BH/TP2-HAI913I
Vidéo de démonstration :  https://drive.google.com/file/d/1O7oOqzwUXHKLHtNJJCgYQM_0_jpsXSQW/view?usp=sharing

