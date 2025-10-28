# Analyseur Statique de Code Java (TP HAI913I)

Ce projet est un analyseur statique pour code source Java, développé dans le cadre du module HAI913I (Évolution et Restructuration des Logiciels). L'outil est capable d'analyser un projet Java pour en extraire des métriques, calculer le couplage entre les classes, et identifier des modules logiciels potentiels via un clustering hiérarchique.

L'analyse peut être effectuée à l'aide de deux moteurs de parsing différents : **Eclipse JDT** et **Spoon**.

## Fonctionnalités Principales

* **Analyse Statique (TP1)** : Calcule 13 métriques sur le code (nombre de classes, de méthodes, de lignes de code, complexité moyenne, etc.).
* **Graphe d'Appel (TP1)** : Génère un graphe visuel des appels de méthodes (qui appelle qui).
* **Graphe de Couplage (TP2)** : Calcule et affiche un graphe de couplage pondéré entre les classes, basé sur la métrique définie dans le TP.
* **Identification de Modules (TP2)** : Applique un algorithme de clustering hiérarchique pour regrouper les classes en modules cohérents, en se basant sur un seuil de couplage interne (`CP`).
* **Double Moteur d'Analyse (TP3)** : Effectue l'analyse complète en utilisant soit Eclipse JDT, soit Spoon, permettant de valider et comparer les résultats.
* **Journalisation (Logging)** : Utilise un système de logging personnalisé pour tracer les étapes de l'analyse et faciliter le débogage (génère un fichier `analyzer.log`).
* **Interface Graphique** : Présente les résultats dans une interface graphique (Swing) moderne avec plusieurs onglets.

## Prérequis

Pour compiler et exécuter ce projet, vous aurez besoin de :

1.  **JDK 17** (ou supérieur) : Le projet est configuré pour Java 17.
2.  **Apache Maven** : Pour la gestion des dépendances (JDT, Spoon, JGraphX, FlatLaf).

## Installation

1.  **Cloner le dépôt :**
    ```sh
    git clone [https://github.com/Hajar-BH/TP_AnalyseStatique.git](https://github.com/Hajar-BH/TP_AnalyseStatique.git)
    cd TP_AnalyseStatique
    ```

2.  **Importer le projet :**
    * Ouvrez votre IDE (Eclipse, IntelliJ IDEA, VS Code...).
    * Importez le projet en tant que "Projet Maven existant". L'IDE détectera le fichier `pom.xml` et téléchargera automatiquement toutes les dépendances nécessaires (`spoon-core`, `org.eclipse.jdt.core`, `jgraphx`, `flatlaf`, etc.).

3.  **Projet Cible (Projetmetier) :**
    * Le projet inclut un projet d'exemple `Projetmetier` qui est utilisé comme cible d'analyse par défaut. Si vous l'avez dans un autre dossier, assurez-vous que le chemin dans `ASTAnalyzerMain.java` et `SpoonAnalyzerMain.java` (variable `defaultProjectPath`) est correct.

## Manuel d'utilisation

Vous pouvez lancer l'analyse de deux manières différentes : en utilisant le moteur JDT ou le moteur Spoon.

### 1. Lancer l'analyse avec Eclipse JDT

Cette exécution lance l'analyse complète, y compris l'onglet "Statistiques" du TP1.

* **Comment l'exécuter ?**
    * Trouvez le fichier `src/main/java/analyzer/ASTAnalyzerMain.java` dans votre IDE.
    * Faites un clic droit sur le fichier et sélectionnez **"Run As" > "Java Application"**.

* **Déroulement :**
    1.  L'application se lance.
    2.  Le thème graphique (clair ou sombre) est appliqué selon l'heure.
    3.  L'analyse JDT du projet par défaut (`Projetmetier`) démarre.
    4.  La console affiche les logs de l'analyse (Statistiques, Graphe d'appel, Graphe de couplage, Identification de modules).
    5.  L'interface graphique (GUI) s'ouvre avec **3 onglets** : "Statistiques", "Graphe d'appel", et "Graphe de couplage".
    6.  La console vous demande ensuite : `Voulez-vous analyser un autre projet ? (O/N)`.
        * Si vous répondez `O`, vous pouvez coller un chemin absolu vers un autre projet Java à analyser.
        * Si vous répondez `N`, l'application se termine.

### 2. Lancer l'analyse avec Spoon

Cette exécution lance l'analyse du TP2 (Graphe d'appel et Couplage/Modules) en utilisant Spoon.

* **Comment l'exécuter ?**
    * Trouvez le fichier `src/main/java/analyzer/SpoonAnalyzerMain.java`.
    * Faites un clic droit sur le fichier et sélectionnez **"Run As" > "Java Application"**.

* **Déroulement :**
    1.  L'application se lance.
    2.  Le thème graphique est appliqué.
    3.  L'analyse Spoon du projet par défaut (`Projetmetier`) démarre.
    4.  La console affiche les logs (Graphe d'appel, Graphe de couplage, Identification de modules). Les résultats doivent être identiques à ceux de JDT.
    5.  L'interface graphique (GUI) s'ouvre avec **2 onglets** : "Graphe d'appel" et "Graphe de couplage" (l'onglet "Statistiques" est masqué, car non calculé par Spoon dans cette configuration).
    6.  La console vous demande ensuite : `Voulez-vous analyser un autre projet avec Spoon ? (O/N)`.

### 3. Fichiers de sortie

* **`analyzer.log`** : Un fichier est généré à la racine de votre projet. Il contient les logs détaillés de l'analyse (y compris les messages de niveau `DEBUG` qui ne sont pas visibles dans la console). Très utile pour le débogage.
* **`stats.csv`** : Si vous cliquez sur le bouton "Exporter en CSV" dans l'onglet "Statistiques" (lors d'une analyse JDT), ce fichier sera créé à la racine avec les 13 métriques.