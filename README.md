# Gestion et réservation de matériel
 
Resmat est une application web de gestion et de réservation de matériel : catalogue, disponibilités, réservations, emprunts et retours.
 
---
 
## Fonctionnalités principales
 
- **Authentification** : inscription (rôle Emprunteur), connexion, déconnexion, profil et changement de mot de passe.
- **Catalogue** : gestion des catégories, des types de matériel et des matériels (avec photo), et recherche par mot-clé.
- **Réservations** : demande de réservation par type de matériel, acceptation ou refus (motif obligatoire) par un gestionnaire.
- **Emprunts** : enregistrement de la remise et du retour du matériel, avec signalement d'une dégradation.
- **Calendrier** : disponibilités par type de matériel (libre, partiel, complet) et réservation directe depuis une date.
- **Utilisateurs** : gestion des comptes et des rôles par l'administrateur.
- **Rôles** : Administrateur, Gestionnaire, Emprunteur.

 
## Technologies utilisées
 
Technologie , Utilisation

Java 17, Langage de programmation
2. Spring Boot 4.1 (Spring MVC) = Framework backend
3. Spring Data JPA / Hibernate = Accès à la base de données
4. Spring Security Crypto (BCrypt) = Hachage des mots de passe
5. Mustache (`.hbs`) = Pages web (templates)
6. Bootstrap 5 / CSS = Interface utilisateur
7. MariaDB 11 = Base de données
8. Docker et Docker Compose = Lancement de la base de données
9. DBeaver = Consultation de la base de données
10. Maven (Maven Wrapper) = Gestion des dépendances et build
11. Git = Gestion du code source
12. Eclipse = Environnement de développement


---
 
## Installation et lancement du projet
 
### Prérequis
 
Installer les outils suivants :
 
Outil , Version , Vérification
1. **Java (JDK)** = 17 ou supérieur / java -version
2. **Docker** récent = docker --version
3. **Docker Compose** = récent (inclus avec Docker Desktop) / docker compose version
4. **Git** , récent = git --version
5. **Eclipse** = IDE for Enterprise Java and Web Developers
6. **DBeaver** = Community

 
### Récupérer le projet
 
```bash

git clone https://github.com/Mahdi-Ashuri/Resmat.git

```
 
Puis dans Eclipse : File > Import > Maven > Existing Maven Projects, et sélectionner le dossier Resmat.
 
---
 
## Création de la base de données
 
L'application utilise une base MariaDB nommée resmat. Les tables sont créées automatiquement au premier démarrage : il suffit que la base et son utilisateur existent.
 
Dans un terminal, à la racine du projet (là où se trouve compose.yml) :
 
```bash

docker compose up -d

```
 
Vérifier que la base tourne :
 
```bash

docker compose ps

```
 
Paramètres créés par compose.yml :
 
Élément , Valeur

Conteneur = resmat-mariadb
Base = resmat
Utilisateur = resmat
Mot de passe = MyPassword
Port = 3306
 
### Consulter la base avec DBeaver (optionnel)
 
1. Ouvrir DBeaver puis Nouvelle connexion > MariaDB.
2. Renseigner : hôte localhost, port 3306, base resmat, utilisateur resmat, mot de passe MyPassword.
3. Cliquer sur Tester la connexion, puis Terminer.
---
 
## Lancement de l'application
 
La base de données doit être démarrée avant l'application.
 
1. Dans Eclipse, ouvrir la classe ResmatApplication (src/main/java/com/example/Resmat/ResmatApplication.java).
2. Clic droit sur le fichier, puis Run As > Java Application.
3. Attendre le message Started ResmatApplication dans la console.
4. Ouvrir l'application dans le navigateur :
http://localhost:8080
 
---
 
## Accès par rôle
 
Rôle , Pages accessibles

 
1. Administrateur = Toutes, dont la gestion des utilisateurs (/utilisateurs)
2. Gestionnaire = Toutes sauf /utilisateurs
3. Catalogue et calendrier en lecture seule, ses propres réservations, son profil

 
### Comptes de test

1. Si il n'existe pas compte Administrateur Login : `admin` Mot de passe : `Admin123!`
2. Administrateur Login : `admin` Mot de passe : `AM1234.`
3. Gestionnaire Login: `gestion` Mot de passe : `AM1234.`
4. Emprunteur Login: `emprunt` Mot de passe : `AM1234.`
 
---
 
## Structure du projet
 
```text

Resmat/

├── compose.yml                          # Lancement de la base MariaDB avec Docker

├── pom.xml                              # Dépendances et configuration Maven

├── mvnw / mvnw.cmd                      # Maven Wrapper (Linux/macOS et Windows)

├── .mvn/wrapper/                        # Configuration du Maven Wrapper

├── .gitignore                           # Fichiers ignorés par Git (target/, uploads/...)

├── .gitattributes                       # Réglages Git (fins de ligne)

├── uploads/materiels/                   # Photos des matériels (créé automatiquement)

│

└── src/

&#x20;   ├── main/

&#x20;   │   ├── java/com/example/Resmat/

&#x20;   │   │   ├── ResmatApplication.java       # Point d'entrée : lance l'application

&#x20;   │   │   ├── ResmatController.java        # Page d'accueil ("/")

&#x20;   │   │   │

&#x20;   │   │   ├── configurations/

&#x20;   │   │   │   ├── AppConfig.java           # Réglage de Mustache (valeurs nulles = vide)

&#x20;   │   │   │   ├── WebConfig.java           # Intercepteur de sécurité, accès aux photos (/photos/\*\*)

&#x20;   │   │   │   └── DonneesInitiales.java    # Création des comptes au démarrage

&#x20;   │   │   │

&#x20;   │   │   ├── controller/                  # Reçoit les requêtes et choisit la page

&#x20;   │   │   │   ├── ConnexionController.java     # Connexion / déconnexion

&#x20;   │   │   │   ├── InscriptionController.java   # Création de compte (rôle Emprunteur)

&#x20;   │   │   │   ├── ProfilController.java        # Profil et changement de mot de passe

&#x20;   │   │   │   ├── UtilisateurController.java   # Gestion des utilisateurs (admin)

&#x20;   │   │   │   ├── CategorieController.java     # Catégories

&#x20;   │   │   │   ├── TypeMaterielController.java  # Types de matériel

&#x20;   │   │   │   ├── MaterielController.java      # Matériels, photo, recherche

&#x20;   │   │   │   ├── ReservationController.java   # Réservations et traitement

&#x20;   │   │   │   ├── EmpruntController.java       # Remise et retour du matériel

&#x20;   │   │   │   └── CalendrierController.java    # Calendrier des disponibilités

&#x20;   │   │   │

&#x20;   │   │   ├── entities/                    # Tables de la base (JPA)

&#x20;   │   │   │   ├── Utilisateur.java

&#x20;   │   │   │   ├── Categorie.java

&#x20;   │   │   │   ├── TypeMateriel.java

&#x20;   │   │   │   ├── Materiel.java

&#x20;   │   │   │   ├── Reservation.java

&#x20;   │   │   │   └── Emprunt.java

&#x20;   │   │   │

&#x20;   │   │   ├── repositories/                # Requêtes vers la base

&#x20;   │   │   │   ├── UtilisateurRepositorie.java

&#x20;   │   │   │   ├── CategorieRepositorie.java

&#x20;   │   │   │   ├── TypeMaterielRepositorie.java

&#x20;   │   │   │   ├── MaterielRepositorie.java

&#x20;   │   │   │   ├── ReservationRepositorie.java

&#x20;   │   │   │   └── EmpruntRepositorie.java

&#x20;   │   │   │

&#x20;   │   │   ├── services/                    # Logique métier et règles de gestion

&#x20;   │   │   │   ├── UtilisateurService.java

&#x20;   │   │   │   ├── CategorieService.java

&#x20;   │   │   │   ├── TypeMaterielService.java

&#x20;   │   │   │   ├── MaterielService.java

&#x20;   │   │   │   ├── PhotoService.java            # Enregistrement des photos

&#x20;   │   │   │   ├── ReservationService.java

&#x20;   │   │   │   ├── EmpruntService.java

&#x20;   │   │   │   └── CalendrierService.java       # Calcul des disponibilités

&#x20;   │   │   │

&#x20;   │   │   └── securite/                    # Sécurité

&#x20;   │   │       ├── AuthInterceptor.java         # Vérifie la connexion et les droits par rôle

&#x20;   │   │       ├── UtilisateurConnecte.java     # Utilisateur stocké en session

&#x20;   │   │       └── LimiteurConnexion.java       # Blocage après 3 échecs de connexion

&#x20;   │   │

&#x20;   │   └── resources/

&#x20;   │       ├── application.properties       # Configuration (base, JPA, photos, Mustache)

&#x20;   │       ├── static/css/style.css         # Feuille de style

&#x20;   │       └── templates/                   # Pages Mustache (.hbs)

&#x20;   │           ├── accueil.hbs

&#x20;   │           ├── include/                     # Parties communes

&#x20;   │           │   ├── header.hbs                   # En-tête et menu

&#x20;   │           │   └── footer.hbs                   # Pied de page

&#x20;   │           ├── connexion/                   # connexion.hbs, inscription.hbs

&#x20;   │           ├── profil/                      # profil.hbs

&#x20;   │           ├── utilisateurs/                # index.hbs, form.hbs

&#x20;   │           ├── categories/                  # index.hbs, form.hbs

&#x20;   │           ├── typesmateriel/               # index.hbs, form.hbs

&#x20;   │           ├── materiels/                   # index.hbs, form.hbs

&#x20;   │           ├── reservations/                # index.hbs, form.hbs, traiter.hbs

&#x20;   │           ├── emprunts/                    # index.hbs, remise.hbs, retour.hbs

&#x20;   │           ├── calendrier/                  # index.hbs

&#x20;   │           └── error/                       # 403.hbs, 404.hbs, 500.hbs

&#x20;   │

&#x20;   └── test/java/com/example/Resmat/

&#x20;       └── ResmatApplicationTests.java      # Test de démarrage de l'application

```
 