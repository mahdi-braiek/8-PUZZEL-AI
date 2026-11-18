# 8-Puzzle AI Solver

![Java](https://img.shields.io/badge/Java-17+-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-4A86CF)
![Algorithms](https://img.shields.io/badge/Algorithms-BFS%20%7C%20A*-6C63FF)
![License](https://img.shields.io/badge/License-MIT-green)

Application Java avec interface Swing pour visualiser et comparer la resolution du jeu **8-Puzzle** avec trois algorithmes de recherche :

- **A\* - Distance de Manhattan**
- **A\* - Distance de Hamming**
- **BFS - Recherche en largeur**

## Apercu

![Interface de l'application](docs/screenshots/interface-overview.svg)

L'interface presente le plateau actif, les statistiques de resolution, le journal des mouvements et la lecture pas a pas de la solution.

## Fonctionnalites

- Melange automatique d'une configuration resolvable
- Saisie manuelle d'une grille personalisee
- Validation des valeurs, doublons et solvabilite
- Comparaison du nombre de noeuds explores
- Mesure du temps d'execution
- Suivi de la taille maximale de la file
- Lecture avant, pause, lecture automatique et etape suivante
- Journal detaille avec chaque mouvement et les valeurs `g`, `h`, `f`

## Installation

### Prerequis

- JDK 17 ou version ulterieure
- Windows, Linux ou macOS

### Execution depuis le depot

```bash
javac -d bin src/*.java
java -cp bin src.PuzzleGUI
```

Sur Windows, vous pouvez egalement lancer le fichier `8-Puzzle_AI.exe` fourni dans le depot.

### Execution depuis Visual Studio Code

1. Ouvrir le dossier du projet
2. Installer l'extension **Extension Pack for Java**
3. Ouvrir `src/PuzzleGUI.java`
4. Choisir **Run Java**

## Utilisation

1. Cliquez sur **Shuffle Board** pour generer une configuration resolvable.
2. Selectionnez **A\* Manhattan**, **A\* Hamming** ou **BFS**.
3. Cliquez sur **Solve Now**.
4. Utilisez **Prev**, **Play** et **Next** pour parcourir la solution.

Une grille personalisee peut etre chargee en entrant les valeurs de `0` a `8`, une fois chacune (`0` represente la case vide).

## Algorithmes

| Algorithme | Heuristique | Proprietes |
|---|---|---|
| BFS | Aucune | Complete, trouve un chemin optimal en nombre d'etapes |
| A* Hamming | Nombre de cases mal placees | Optimal avec une heuristic admissible |
| A* Manhattan | Somme des distances Manhattan | Generalement plus efficace sur ce jeu |

La methode A* maintient pour chaque configuration la meilleure valeur `g` connue. La reconstruction du chemin est effectuee depuis le noeud objectif jusqu'a l'etat initial.

## Structure du projet

```text
src/
  Board.java       Modele du plateau, voisins, heuristiques et solvabilite
  Node.java        Noeud de recherche et priorite de la file
  Solver.java      Implementations BFS et A*
  Statistics.java  Temps, noeuds explores et mesure de memoire
  PuzzleGUI.java   Interface Swing et controles de lecture
docs/
  screenshots/     Captures et apercus de l'application
```

## Exemple de configuration resolvable

```text
1 2 3
4 5 6
7 0 8
```

L'etat ci-dessus necessite un seul deplacement pour atteindre l'objectif :

```text
1 2 3
4 5 6
7 8 0
```

## Licence

Distribue sous licence [MIT](LICENSE).

## Auteur

**mahdi-braiek**
GitHub : [@mahdi-braiek](https://github.com/mahdi-braiek)
