# Groupe J3

## Membres

- Lorenzo LANGE
- Jeremie D'HOLLANDE
- Tom COX
- Adonaï MONVOISIN

## Evaluation UE1

### Fonctionnalités

#### Chargement de fichier CSV
La fonctionnalité de chargement de CSV a été réalisée par Jérémie, Charge un CSV avec un nombre de colonnes quelconque, accompagné d'un fichier descripteur -desc optionnel. Types gérés : numérique, ordinal(v1;v2;...) et ignoré.
Sans descripteur, tout est numérique. Limites : un type inconnu dans le descripteur n'est pas géré, et une ligne mal formée lève une erreur.

#### Vue sur terminal
Elle a été réalisée par Tom au tout début du projet pour nous aider à la visualisation des données avant d'y avoir la vue JavaFX.

#### Nuage de points
Elle a été réalisée par Adonaï, elle permet de visualiser un nuage de points, chaque point ayant sa catégorie associée, elle est actualisée à chaque ajout de point, catégorisation de point et changement des axes de visualisation.

#### Vues de nuage simultanés
Elle a été implémentée par Adonaï, elle donne la possibilité de dupliquer la vue pour avoir plusieu rs axes de vision en simultané.
Tout étant synchronisé, quand les données changent sur une vue, elles changent sur l'autre aussi.

#### Formulaire pour ajouter un point
Elle a été réalisée par Lorenzo et Adonaï, il suffit de cliquer sur un bouton dédié qui ouvre une nouvelle fenêtre de formulaire
et entrer chaque valeur. En cliquant sur valider, le point est ajouté avec comme catégorie non définie, donc il est distingué des
autres points.

#### Catégoriser les points
Elle a été réalisée par Adonaï, elle parcourt chaque donnée non catégorisée et donne une catégorie de manière aléatoire.

#### Classification K-NN 
Elle a été réalisée par Jeremie, Adonaï et Lorenzo. Elle remplace la catégorisation aléatoire du jalon 1. L'utilisateur choisit k et la distance (Manhattan ou euclidienne, normalisée ou non) dans FormulaireAlgoKnn.

#### Affichage des valeurs réelles
Elle a été réalisée par . Les données affichées et saisies sont les valeurs réelles, pas les valeurs numérisées.

#### Gestion des exceptions 
Elle a été réalisée par Adonaï. Elle permet d'afficher une fenêtre d'alerte lorsqu'il y a un bug.

### UML Jalon 1

L'UML implémente un design pattern d'Observateur, qui permet au modèle de notifier la vue principale du nuage de points.
On a le modèle qui contient les classes EnsembleDonnees et Donnee, Donnee imbrique EnsembleDonnees. C'est la classe
EnsembleDonnees qui va jouer le rôle d'observé dans le design pattern. La vue est constituée d'une classe Vue2D qui va afficher
le nuage de points et les boutons utiles. Cette classe implémente l'interface DonneesObserver et hérite de Stage qui est une
classe de JavaFX. L'autre classe de la vue se nomme FormulairePoint, elle hérite de Stage, mais n'est pas un observateur du modèle.
Le contrôleur est constitué d'une seule classe Controller qui fait le parallèle entre la vue et le modèle, quand la vue veut agir
sur le modèle, elle appelle le contrôleur. Mais le modèle peut agir sur la vue directement, car la vue observe le modèle.

## Evaluation UE2

### Analyse des données

Les données sont chargées depuis un CSV, accompagné d'un fichier descripteur
de même nom avec le suffixe -desc. Chaque ligne du descripteur associe une
colonne à un type. Sans descripteur, toutes les colonnes sont numériques.
La dernière colonne est la catégorie.

- Numérique : valeur lue telle quelle (double).
- Ordinal(v1;v2;...) : la i-ème valeur de la liste devient i/n (ex. petit;moyen;grand = 1/3, 2/3, 1). Une valeur absente de la liste provoque une erreur.
- Ignoré : conservé pour l'affichage mais exclu des calculs de distance.

Chaque donnée stocke pour chaque champ un objet "Valeur" contenant la valeur
numérisée (calculs) et le texte réel (affichage et saisie).
Les lignes dont le nombre de colonnes est incorrect sont rejetées.
Classes concernées : EnsembleDonnees, Donnee, Valeur.

### Implémentation de k-NN

La classe "KNN" prend en paramètres un EnsembleDonnees, un nombre de voisins k et une Distance. Seuls les champs non ignorés sont utilisés (la catégorie, dernière colonne, est exclue). Les ordinaux sont numérisés au chargement : la i-ème valeur d'une liste de n valeurs devient i/n.

Distances : L'interface Distance a quatre implémentations : euclidienne et Manhattan, chacune normalisée ou non. L'utilisateur choisit dans FormulaireAlgoKnn, et EnsembleDonnees.classifierDonnees instancie la distance voulue. Ajouter une distance ne demande pas de modifier KNN (design pattern
Stratégie).

Normalisation : KNN calcule le min et le max de chaque champ sur le jeu d'apprentissage. Les distances normalisées divisent chaque écart par l'amplitude (max − min), pour qu'une colonne à grande échelle ne domine pas. Un champ d'amplitude nulle est ignoré.

Algorithme : "Predire" trie les données d'apprentissage par distance croissante, garde les k plus proches et retourne la catégorie majoritaire. En cas d'égalité, celle du voisin le plus proche l'emporte. Les points ajoutés par l'utilisateur sont stockés à part : ils ne sont jamais voisins d'un autre point.

Classes : KNN, Distance, DistanceEuclidienne, DistanceEuclidienneNormalisee,
DistanceManhattan, DistanceManhattanNormalisee, EnsembleDonnees.
