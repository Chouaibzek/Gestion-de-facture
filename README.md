# Gestion facture pour fournisseur

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white) ![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat&logo=sqlite&logoColor=white) ![Markdown](https://img.shields.io/badge/Markdown-000000?style=flat&logo=markdown&logoColor=white)    

## Auteurs

- Groupe D122
- g60287 Abouchouar Ilias
- g60992 Zekhini Chouaib

## Description du Projet

Ce projet est une application Java permettant de gérer automatiquement les factures importées en utilisant OCR. Il permet d'importer les factures sous formes d'images ou de fichiers PDF, d'extraire les informations essentielles (ID, prénom, fournisseur, date, estPayé) et de les stocker dans une base de données. 


## Diagramme de Classe

Le diagramme de classe ci-dessous illustre la structure du modèle de l'application. 

![Diagramme de classe](uml.png)

## Choix de l'Architecture
/
L'architecture retenue pour ce projet est _model-view-controller_. 


## Plan de Tests Fonctionnels

Les tests fonctionnels élémentaires pour le projet sont les suivants :

### 1. Objectif du test

   - Vérifier que l’importation des factures fonctionne correctement.
   - S’assurer que l’OCR extrait correctement les informations clés.
   - Tester l’enregistrement et la récupération des factures depuis la base de données.
   - Vérifier l’affichage des factures dans l’interface utilisateur.

## 2. Pré-requis

   Avant d'exécuter les tests, les éléments suivants doivent être en place :

   ### Configuration système :
   - Accès à un environnement de test fonctionnel avec une installation correcte de l'application.
   - Une base de données configurée et connectée à l'application.
   - Serveur OCR opérationnel et intégré à l'application.

   ### Données nécessaires :
   - Factures valides au format PDF contenant des informations claires (Id, Date, Montant,TVA, Statut).
   - Plusieurs factures enregistrées pour tester les fonctionnalités d'affichage.


   ### Scénarios spécifiques :
   - Pour les tests multi-threading OCR (T06), plusieurs fichiers doivent être prêts pour un import simultané afin de simuler une charge réelle.


## 3. Scénarios du test


| ID   | Fonctionnalité                       | Scénario                                             | Entrée                        | Résultat Attendu                                                                 | Statut   |
|------|--------------------------------------|-----------------------------------------------------|-------------------------------|----------------------------------------------------------------------------------|----------|
| T01  | Importation de Facture (PDF)         | Importer une facture en format PDF                 | Fichier PDF valide            | La facture est analysée et affichée avec les bonnes informations                | ✅ / ❌   |
| T02  | OCR - Extraction des Informations    | Vérifier que l’OCR extrait correctement les données | Image/PDF avec texte clair    | ID, Prénom, Fournisseur, Date, EstPayé correctement extraits                    | ✅ / ❌   |
| T03  | OCR - Gestion des erreurs            | Tester un fichier contenant du texte illisible      | Image floue/mauvaise qualité  | Message d’erreur ou extraction partielle                                        | ✅ / ❌   |
| T04  | Enregistrement en Base de Données    | Vérifier que la facture est sauvegardée après l’import | Facture extraite valide       | La facture est enregistrée en base et peut être récupérée                       | ✅ / ❌   |
| T05  | Mise à Jour d’une Facture            | Modifier le statut d’une facture            | Facture existante avec modifications | Les informations sont mises à jour et affichées correctement                 | ✅ / ❌   |
| T06  | Multi-threading OCR                  | Vérifier que l’application supporte plusieurs analyses en parallèle | Importer plusieurs fichiers simultanément | Les analyses sont traitées sans blocage de l’application                     | ✅ / ❌   |
| T07  | Gestion des Erreurs (Fichier Invalide) | Importer un fichier non pris en charge (TXT, DOC)  | Fichier non compatible        | Message d’erreur approprié s’affiche                                            | ✅ / ❌   |
| T08  | Gestion des Erreurs (Base de Données)  | Tester l’application sans connexion à la BD        | Déconnecter la BD et tenter une action  | Message d’erreur affiché et application ne plante pas                           | ✅ / ❌   |


## Calendrier Hebdomadaire des Tâches

### Semaine 1 (20-31 mars 2025) - 6H

| Qui | Description |
| :-- | :-- |
| Tous | Analyse du projet. |
| Ilias | Description du projet. |
| Chouaib | Diagramme de classes. |
| Tous | Création des branches. |

### Semaine 2 (1-8 avril 2025) - 6H

| Qui | Description |
| :-- | :-- |
| Ilias | Mise à jour du Readme (Plan de test fonctionnel et description du projet). |
| Chouaib | Mise à jour du diagramme de classe. |
| Tous | Modélisation de l'interface graphique sur SceneBuilder. |

### Semaine 3 (8-15 avril 2025) - 6H

| Qui | Description |
| :-- | :-- |
| Ilias | Implémentation du repository et de la base de données. |
| Chouaib | Création des classes pour scanner les fichiers et développement du contrôleur. |
| Tous | Résolution des conflits de merge. |

### Semaine 4 (15-22 avril 2025) - 6H

| Qui | Description |
| :-- | :-- |
| Ilias | Mise à jour des dépendances SQL et création des tables de la base de données. |
| Chouaib | Mise à jour de la classe Facture. |
| Tous | Résolution des conflits de merge. |

### Semaine 5 (22-28 avril 2025) - 6H

| Qui | Description |
| :-- | :-- |
| Ilias | Optimisation de l'affichage des factures et refactoring MVC. |
| Chouaib | Modification du design FXML et mise à jour du contrôleur. |
| Tous | Résolution des conflits de merge. |

### Semaine 6 (28 avril-6 mai 2025) - 6H

| Qui | Description |
| :-- | :-- |
| Ilias | Refactoring des classes de vue et de contrôleur, adaptation du nouveau fichier FXML. |
| Chouaib | Opérations de fusion des branches. |
| Tous | Intégration des travaux dans la branche principale. |

### Semaine 7 (6-11 mai 2025) - 6H

| Qui | Description |
| :-- | :-- |
| Ilias | Implémentation de la recherche de fournisseurs par nom et résolution des problèmes d'interface. |
| Chouaib | Implémentation du pattern Observer et correction des redondances dans l'affichage des fournisseurs. |
| Ilias | Ajout de la classe ThreadManager pour permettre l'ajout de plusieurs fichiers. |
| Tous | Ajustements finaux du design de l'application et résolution des conflits existant et mise à jour du Readme et du diagramme UML. |


## Installation et utilisation

Pour utiliser l'application, suivez les étape suivantes : 

1. Clonez ce repository :
   ```bash
   git clone https://git.esi-bru.be/60287/4prj1d-d122-60287-60992.git
   ```

2. Démarrez le projet en exécutant la commande 
   ```bash
   mvn javafx:run
   ```


## Problèmes connus de l'application

Lors de la réalisation des tests fonctionnels, nous avons constatés les problèmes suivants : 

- Certaines adresses de certains fournisseur ne sont pas très bien reconnus par OCR.

- Le format de la date n'est pas celui souhaité.

- Quand on fait une recherche et qu'on clique sur un fournisseur et qu'on change le statut, tous les autres fournisseurs qui ne sont pas liés à la recherche réapparaissent.

## Retrospective

Nous avons constaté les différences suivantes entre le diagramme de classes imaginé au départ et l'implémentation réalisée :

- Nous avons décidé de laisser tomber l'API de Google (Document AI) pour pouvoir utiliser notre propre implémentation OCR à l'aide Tesseract.

- Nous avons ajouté le design pattern Observer/Observable pour améliorer la communication entre les composants du système.

- Le `ThreadManager` a été améliorer avec des méthodes supplémentaires comme `addObserver()` et `removeObserver()` pour s'intégrer au pattern Observer.

- Une classe `FactureScanner` a été ajoutée pour remplacer la fonctionnalité initialement prévue avec Google Document AI.

- Une classe `FactureScannerApp` a été créée comme point d'entrée de l'application.

- De nombreuses méthodes ont été ajoutées dans presque toutes les classes pour une implémentation plus détaillée et complète.

- Des méthodes spécifiques pour la gestion des paiements et le calcul des montants ont été ajoutées.

- Nous avons mis la classe `ThreadManager` à l'intérieur du package model car il était initialement prévue pour être en dehors.