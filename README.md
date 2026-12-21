# GymFlow

GymFlow est une application Java/Jakarta EE pour une salle de sport mixte. Elle utilise Java 17, Servlets, JSP/JSTL, JDBC/MySQL, Maven et Tomcat 10.1.

## Fonctions

- Accueil responsive avec activités, équipements, abonnements chargés de MySQL et galerie de photos locales.
- Inscription, connexion et déconnexion par session HTTP.
- Espace CLIENT pour consulter et modifier son profil et voir son abonnement.
- Espace ADMIN avec statistiques réelles, gestion des membres, comptes et rôles.
- Recherche des membres par nom, prénom, e-mail ou téléphone.
- Filter d'authentification et de rôle, journal des actions et compteur de sessions authentifiées.

## Structure du projet

```text
pro1java/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/ma/gymflow/
│       │   │   ├── web/       Servlets : contrôleurs MVC
│       │   │   ├── metier/    validation et règles métier
│       │   │   ├── dao/       interfaces et requêtes JDBC
│       │   │   ├── model/     objets Membre, Utilisateur, Abonnement
│       │   │   ├── filters/   protection et journalisation des requêtes
│       │   │   ├── listener/  suivi des sessions HTTP
│       │   │   └── utils/     connexion, mots de passe, logger
│       │   └── webapp/WEB-INF/views/  pages JSP
│       └── test/              tests automatisés
├── database/gymflow_db.sql   schéma et données initiales
├── build-gymflow.cmd         script de compilation
└── README.md                 guide du projet
```

`backend/target` est créé automatiquement par Maven pendant la compilation. Il ne contient pas le code source; VS Code le masque dans l'explorateur.

La répartition détaillée de la présentation entre les quatre personnes est dans [`documentation/repartition-4-personnes.md`](documentation/repartition-4-personnes.md).

## Base de données

Pour une nouvelle installation, importer `database/gymflow_db.sql` dans phpMyAdmin. La base s'appelle `gymflow_db`.

La base locale existante a déjà reçu la migration `migrate-full-project.sql`. Les tables et données historiques de la base locale restent inchangées.

Valeurs par défaut : MySQL `localhost:3307`, utilisateur `root`, mot de passe vide. Pour changer la configuration, définir `GYMFLOW_DB_URL`, `GYMFLOW_DB_USER` et `GYMFLOW_DB_PASSWORD` avant de démarrer Tomcat.

## Compilation et lancement

1. Démarrer MySQL et Tomcat 10.1.
2. Depuis la racine du projet, lancer `.\build-gymflow.cmd` dans PowerShell.
3. Déployer `backend/target/gymflow.war` dans le dossier `webapps` de Tomcat.
4. Ouvrir `http://localhost:8081/gymflow/` (adapter le port si Tomcat utilise une autre configuration).

Dans Eclipse : **File → Import → Existing Maven Projects**, sélectionner `backend`, ajouter Tomcat 10.1 dans **Servers**, puis lancer l'application.

Compte de démonstration de la base initiale : `admin@gymflow.ma` / `Campus@2025`.

## Vérifications Maven

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -o "-Dmaven.repo.local=$PWD\.tools\maven-repo-cache" -f backend\pom.xml test
```

Le build de livraison se fait avec `.\build-gymflow.cmd` (il produit `backend/target/gymflow.war`).

## Stockage des journaux

- Journal : `CATALINA_BASE/logs/gymflow-actions.log`.

## Photographies

Les photographies sont copiées dans `backend/src/main/webapp/images`, donc l'interface ne dépend pas d'un serveur d'images externe. Sources : [salle de cardio](https://unsplash.com/photos/an-empty-gym-with-a-lot-of-exercise-equipment-0Wdb7wzLMxo), [haltères](https://unsplash.com/photos/black-and-gray-exercise-equipment-tHTN5m7IsPw), [appareils cardio](https://unsplash.com/photos/modern-gym-with-treadmills-and-exercise-equipment-M60S0E3XuM8), [studio Pilates haut de gamme](https://unsplash.com/photos/modern-pilates-studio-with-reformer-machines-and-elegant-design-GQuXJnv4t60), [salle de sport avec vue sur la ville](https://unsplash.com/photos/modern-gym-with-exercise-equipment-and-city-view-fuyulf8cNmg), [disques de musculation](https://unsplash.com/photos/a-close-up-of-a-set-of-gym-equipment-JUVMefHzC6U). Ces images sont gratuites sous la licence Unsplash.

## Informations de contact

L'adresse, le numéro de téléphone et les horaires exacts restent à fournir. La page d'accueil ne présente donc pas de coordonnées inventées.
