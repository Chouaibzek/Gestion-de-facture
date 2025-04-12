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

![Diagramme de classe](./images/diagramme_classe.png)

## Choix de l'Architecture
/
L'architecture retenue pour ce projet est _model-view-controller_. 


## Plan de Tests Fonctionnels

Les tests fonctionnels élémentaires pour le projet sont les suivants :

### 1. Objectif du test

   - Vérifier que l’importation des factures sous différents formats fonctionne correctement.
   - S’assurer que l’OCR extrait correctement les informations clés.
   - Tester l’enregistrement et la récupération des factures depuis la base de données.
   - Vérifier l’affichage des factures dans l’interface utilisateur.
   - Tester les fonctionnalités de mise à jour et de suppression des factures.

## 2. Pré-requis

   Avant d'exécuter les tests, les éléments suivants doivent être en place :

   ### Configuration système :
   - Accès à un environnement de test fonctionnel avec une installation correcte de l'application.
   - Une base de données configurée et connectée à l'application.
   - Serveur OCR opérationnel et intégré à l'application.

   ### Données nécessaires :
   - Factures valides au format image (JPEG, PNG) et PDF contenant des informations claires (ID, Prénom, Fournisseur, Date, EstPayé).
   - Factures invalides ou corrompues (images floues, fichiers non pris en charge comme TXT ou DOC).
   - Plusieurs factures enregistrées pour tester les fonctionnalités d'affichage, suppression et mise à jour.


   ### Scénarios spécifiques :
   - Pour les tests multi-threading OCR (T09), plusieurs fichiers doivent être prêts pour un import simultané afin de simuler une charge réelle.


## 3. Scénarios du test


| ID   | Fonctionnalité                       | Scénario                                             | Entrée                        | Résultat Attendu                                                                 | Statut   |
|------|--------------------------------------|-----------------------------------------------------|-------------------------------|----------------------------------------------------------------------------------|----------|
| T01  | Importation de Facture (Image)       | Importer une facture en format image (JPEG, PNG)    | Fichier image valide          | La facture est analysée et affichée avec les bonnes informations                | ✅ / ❌   |
| T02  | Importation de Facture (PDF)         | Importer une facture en format PDF                 | Fichier PDF valide            | La facture est analysée et affichée avec les bonnes informations                | ✅ / ❌   |
| T03  | OCR - Extraction des Informations    | Vérifier que l’OCR extrait correctement les données | Image/PDF avec texte clair    | ID, Prénom, Fournisseur, Date, EstPayé correctement extraits                    | ✅ / ❌   |
| T04  | OCR - Gestion des erreurs            | Tester un fichier contenant du texte illisible      | Image floue/mauvaise qualité  | Message d’erreur ou extraction partielle                                        | ✅ / ❌   |
| T05  | Enregistrement en Base de Données    | Vérifier que la facture est sauvegardée après l’import | Facture extraite valide       | La facture est enregistrée en base et peut être récupérée                       | ✅ / ❌   |
| T06  | Affichage des Factures               | Vérifier que les factures s’affichent correctement dans l’interface | Plusieurs factures enregistrées | La liste des factures s’affiche avec toutes les informations                    | ✅ / ❌   |
| T07  | Suppression de Facture               | Supprimer une facture enregistrée                  | ID de facture existant        | La facture est supprimée de l’interface et de la base de données                | ✅ / ❌   |
| T08  | Mise à Jour d’une Facture            | Modifier les informations d’une facture            | Facture existante avec modifications | Les informations sont mises à jour et affichées correctement                 | ✅ / ❌   |
| T09  | Multi-threading OCR                  | Vérifier que l’application supporte plusieurs analyses en parallèle | Importer plusieurs fichiers simultanément | Les analyses sont traitées sans blocage de l’application                     | ✅ / ❌   |
| T10  | Gestion des Erreurs (Fichier Invalide) | Importer un fichier non pris en charge (TXT, DOC)  | Fichier non compatible        | Message d’erreur approprié s’affiche                                            | ✅ / ❌   |
| T11  | Gestion des Erreurs (Base de Données)  | Tester l’application sans connexion à la BD        | Déconnecter la BD et tenter une action  | Message d’erreur affiché et application ne plante pas                           | ✅ / ❌   |


## Calendrier Hebdomadaire des Tâches

### Semaine 1 - 6H

| Qui       | Description  
|--         | --
|Tous       | Analyse du projet.
|Ilias      | Description du projet.
|Chouaib    | Diagramme de classes.
|Tous       | Création des branches.


### Semaine 2 - 6H

| Qui       | Description  
|--         | --
|Ilias      | Mise à jour du Readme (Plan de test fonctionnel et description du projet).
|Chouaib    | Mise à jour du diagramme de classe.
|Tous       | Modélisation de l'interface graphique sur SceneBuilder.



### Semaine 3 - 6H

...


## Installation et utilisation

Pour utiliser l'application, suivez les étape suivantes : 

1. Clonez ce repository :
   ```bash
   git clone ...
   ```

2. Démarrez le projet en exécutant la commande 
   ```bash
   mvn ...
   ```


## Problèmes connus de l'application

Lors de la réalisation des tests fonctionnels, nous avons constatés les problèmes suivants : 

- ...

## Retrospective

Nous avons constaté les différences suivantes entre le diagramme de classes imaginés au départ et l'implémentation réalisée : 

- ...


