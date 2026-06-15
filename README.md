# 🦷 Application de Gestion de Cabinet Dentaire

<div align="center">

![Java](https://img.shields.io/badge/Java-23-orange?style=for-the-badge&logo=java)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql)
![Swing](https://img.shields.io/badge/Java%20Swing-Desktop-green?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-3.8+-red?style=for-the-badge&logo=apache-maven)

**Une application desktop complète pour la gestion administrative et médicale d'un cabinet dentaire**

[Fonctionnalités](#-fonctionnalités) • [Installation](#-installation) • [Configuration](#-configuration) • [Architecture](#-architecture) • [Documentation](#-documentation)

</div>

---

## 📋 Table des Matières

- [À Propos](#-à-propos)
- [Fonctionnalités](#-fonctionnalités)
- [Technologies Utilisées](#-technologies-utilisées)
- [Architecture](#-architecture)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Structure du Projet](#-structure-du-projet)
- [Modules Principaux](#-modules-principaux)
- [Utilisation](#-utilisation)
- [Sécurité](#-sécurité)
- [Base de Données](#-base-de-données)
- [Développement](#-développement)
- [Contribution](#-contribution)
- [Licence](#-licence)

---

## 🎯 À Propos

Cette application est une solution complète de gestion pour cabinets dentaires, développée en Java Swing. Elle permet de gérer l'ensemble des aspects administratifs et médicaux d'un cabinet, depuis la gestion des patients jusqu'à la facturation et la comptabilité.

### Objectifs Principaux

- ✅ **Gestion Complète des Patients** : Dossiers médicaux, antécédents, consultations
- ✅ **Planification** : Agenda mensuel, rendez-vous, disponibilités
- ✅ **Facturation Automatique** : Génération de factures depuis les consultations
- ✅ **Gestion Financière** : Caisse, charges, revenus, statistiques
- ✅ **Sécurité** : Authentification multi-rôles, permissions, audit
- ✅ **Interface Moderne** : Design professionnel et intuitif

---

## ✨ Fonctionnalités

### 🔐 Authentification & Autorisation

- **Système de connexion sécurisé** avec cryptage BCrypt
- **Multi-rôles** : Administrateur, Médecin, Secrétaire
- **Gestion des permissions** par rôle
- **Sessions utilisateurs** avec suivi des connexions
- **Gestion des profils** avec modification des informations personnelles

### 👥 Gestion des Utilisateurs

- Création et gestion des comptes (Admin, Médecin, Secrétaire)
- Attribution de rôles et privilèges
- Recherche et filtrage des utilisateurs
- Historique des modifications

### 🏥 Gestion des Patients

- **CRUD complet** des patients
- **Antécédents médicaux** avec catégorisation
- **Recherche avancée** par nom, prénom, email, téléphone
- **Gestion des assurances** (CNSS, CNSS+, AMO, Privée)
- **Liaison Many-to-Many** patients-antécédents

### 📅 Agenda & Rendez-vous

- **Agenda mensuel** par médecin
- **Planification des RDV** avec vérification de disponibilité
- **Statuts automatiques** : Planifié, Confirmé, En attente, Terminé, Annulé, Absent
- **Gestion des créneaux** et jours non disponibles
- **Recherche et filtrage** des rendez-vous

### 📋 Dossiers Médicaux

#### Consultations
- Création et suivi des consultations
- **Interventions médicales** avec sélection d'actes
- **Statuts** : Planifiée, En cours, Terminée, Annulée
- Historique complet des consultations

#### Ordonnances
- Création d'ordonnances médicales
- **Prescriptions** avec médicaments et posologies
- Association aux consultations et dossiers

#### Certificats
- Génération de certificats médicaux
- Types variés (arrêt de travail, aptitudes, etc.)
- Dates de validité

#### Situation Financière
- **Calcul automatique** des totaux (actes, payé, reste)
- Suivi des paiements
- Génération automatique de factures

### 💰 Facturation & Caisse

#### Facturation
- **Génération automatique** depuis les consultations
- Calcul des totaux et remises
- **Statuts** : En attente, Partiellement payée, Payée
- Recherche et filtrage par statut

#### Caisse
- **Enregistrement des paiements** (encaissements)
- Modes de paiement multiples
- **Statistiques en temps réel** :
  - Total en attente
  - Payé aujourd'hui
  - Factures en retard
- Mise à jour automatique des statuts

### 🏢 Gestion du Cabinet

- **Informations du cabinet** (coordonnées, CIN, etc.)
- **Charges** : Loyer, électricité, salaires, etc.
- **Revenus** : Liés aux factures payées
- **Statistiques financières** :
  - Solde (revenus - charges)
  - Graphiques et rapports
  - Analyses par période

### 📊 Dashboards

#### Dashboard Administrateur
- Vue d'ensemble complète
- Statistiques globales
- Accès à tous les modules

#### Dashboard Médecin
- RDV du jour
- Consultations en cours
- Agenda mensuel

#### Dashboard Secrétaire
- RDV aujourd'hui et à venir
- Factures en attente
- Encaissements du jour

### 🔔 Notifications

- **Système de notifications** en temps réel
- **Priorités** : Faible, Normale, Haute, Urgente
- Marquage comme lues/non lues
- Compteur de notifications non lues




---

## 🛠 Technologies Utilisées

### Backend
- **Java 23** : Langage de programmation principal
- **Maven** : Gestion des dépendances et build
- **MySQL 8.0** : Base de données relationnelle
- **JDBC** : Accès aux données
- **BCrypt** : Cryptage des mots de passe

### Frontend
- **Java Swing** : Interface graphique desktop
- **Design System** : Composants UI modernes et cohérents

### Outils & Bibliothèques
- **Lombok** : Réduction du code boilerplate
- **JUnit** : Tests unitaires

---


### Couches de l'Application

1. **Présentation (MVC)**
   - **Views** : Interfaces Swing (Panels, Frames)
   - **Controllers** : Gestion des interactions utilisateur
   - **DTOs** : Objets de transfert de données

2. **Métier (Services)**
   - **Services** : Logique métier
   - **Validators** : Validation des données
   - **Entities** : Modèles de domaine

3. **Données (Repositories)**
   - **Repositories API** : Interfaces
   - **Repositories Impl** : Implémentations JDBC
   - **Database** : MySQL

### Injection de Dépendances

L'application utilise un système d'injection de dépendances personnalisé via `ApplicationContext`, qui :
- Charge la configuration depuis `application.properties`
- Instancie les composants (Repositories, Services, Controllers)
- Gère le cycle de vie des beans

---

## 📦 Prérequis

Avant d'installer l'application, assurez-vous d'avoir :

- **Java Development Kit (JDK) 23** ou supérieur
- **Maven 3.8+** pour la gestion des dépendances
- **MySQL 8.0+** pour la base de données
- **IDE** (IntelliJ IDEA, Eclipse, ou VS Code) recommandé

### Vérification des Prérequis

```bash
# Vérifier Java
java -version

# Vérifier Maven
mvn -version

# Vérifier MySQL
mysql --version
```

---

## 🚀 Installation


### Configurer database

Éditer le fichier `src/main/resources/config/application.properties` :

```properties
# Configuration de la base de données
datasource.url=jdbc:mysql://localhost:3306/Dentaldb
datasource.username=root
datasource.password=votre_mot_de_passe
```


### Créer la Base de Données

```bash
# Créer la base de données
CREATE DATABASE Dentaldb ;

```

### 3. Initialiser le Schéma

```bash
# Exécuter le script de schéma
schema.sql
seeder.sql
```




### 6. Compiler le Projet

```bash
# Compiler avec Maven
mvn clean compile

# Ou compiler et créer le JAR
mvn clean package
```

### 7. Lancer l'Application

```bash
# Depuis l'IDE
```

---





### Comptes par Défaut (après seed.sql)

| Rôle | Login    | Mot de passe  |
|------|----------|---------------|
| Admin | `admin`  | `Admin@2025`  |
| Médecin | `lahcen` | `Doctor@2O25` |
| Secrétaire | `sec`    | `Sec@2025`    |


---

## 📁 Structure du Projet

```
DesktopApp/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ma/emsi/
│   │   │       ├── App.java                    # Point d'entrée
│   │   │       ├── common/                     # Utilitaires communs
│   │   │       │   ├── consoleLog/            # Système de logging
│   │   │       │   ├── exceptions/            # Exceptions personnalisées
│   │   │       │   └── utils/                 # Utilitaires
│   │   │       ├── config/                     # Configuration
│   │   │       │   ├── ApplicationContext.java # Injection de dépendances
│   │   │       │   └── SessionFactory.java     # Gestion des connexions
│   │   │       ├── entities/                   # Entités du domaine
│   │   │       │   ├── base/                   # Classes de base
│   │   │       │   └── modules/                # Modules métier
│   │   │       │       ├── agenda/             # Agenda & RDV
│   │   │       │       ├── cabinet/            # Cabinet médical
│   │   │       │       ├── dossierMedical/     # Dossiers médicaux
│   │   │       │       ├── enums/              # Énumérations
│   │   │       │       ├── patient/            # Patients
│   │   │       │       └── users/               # Utilisateurs
│   │   │       ├── mvc/                        # Architecture MVC
│   │   │       │   ├── controllers/           # Controllers
│   │   │       │   │   ├── authentificationModule/
│   │   │       │   │   ├── dashboardModule/
│   │   │       │   │   ├── otherModules/
│   │   │       │   │   └── profileModule/
│   │   │       │   ├── dto/                    # Data Transfer Objects
│   │   │       │   └── ui/                     # Interfaces utilisateur
│   │   │       │       ├── frames/             # Frames principales
│   │   │       │       ├── pages/              # Pages/Panels
│   │   │       │       └── palette/             # Composants UI réutilisables
│   │   │       ├── repository/                 # Couche d'accès aux données
│   │   │       │   ├── api/                   # Interfaces Repository
│   │   │       │   ├── impl/                  # Implémentations JDBC
│   │   │       │   └── common/                # Classes communes
│   │   │       ├── security/                   # Sécurité
│   │   │       │   └── Privileges.java         # Définition des privilèges
│   │   │       └── service/                    # Couche métier
│   │   │           ├── agendaService/
│   │   │           ├── authentificationService/
│   │   │           ├── cabinetService/
│   │   │           ├── caisseService/
│   │   │           ├── dossierMedicalService/
│   │   │           ├── notificationService/
│   │   │           ├── patientService/
│   │   │           ├── profileService/
│   │   │           └── securityService/
│   │   └── resources/
│   │       ├── config/
│   │       │   └── application.properties      # Configuration
│   │       ├── dataBase/
│   │       │   ├── schema.sql                  # Schéma de la base
│   │       │   └── seed.sql                    # Données initiales
│   │       └── static/                         # Ressources statiques
│   │           ├── avatars/                    # Avatars utilisateurs
│   │           ├── icons/                      # Icônes
│   │           └── images/                     # Images
│   └── test/                                   # Tests unitaires
│
│
├── pom.xml                                      # Configuration Maven
└── README.md                                    # Ce fichier
```

---

## 🧩 Modules Principaux

### 1. Module Authentification & Utilisateurs
| Module                           | Responsable    | Fonctionnalités principales                                                                                                                                            |
| -------------------------------- | -------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Sécurité & Utilisateurs**      | Lahcen Aouina  | Authentification sécurisée (BCrypt)<br>Gestion des utilisateurs (CRUD)<br>Gestion des rôles et permissions<br>Système d'autorisation                                   |
| **Notifications**                | Lahcen Aouina  | Notifications en temps réel<br>Priorités et catégorisation<br>Marquage comme lues                                                                                      |
| **Profil**                       | Lahcen Aouina  | Gestion du profil utilisateur<br>Modification des informations<br>Changement de mot de passe                                                                           |
| **Patient**                      | Houda & Lahcen | Gestion complète des patients<br>Antécédents médicaux<br>Recherche et filtrage                                                                                         |
| **Ordonnances & Actes Médicaux** | Houda & Lahcen | Gestion des ordonnances et prescriptions<br>Catalogue des médicaments<br>Catalogue des actes médicaux<br>Catalogue des antécédents                                     |
| **Cabinet**                      | Ilyass         | Informations du cabinet<br>Gestion des charges et revenus<br>Statistiques financières                                                                                  |
| **Agenda & Rendez-vous**         | Meriem         | Agenda mensuel par médecin<br>Gestion des rendez-vous<br>Vérification de disponibilité                                                                                 |
| **Dossier Médical**              | Houda & Lahcen | Dossiers médicaux complets<br>Consultations et interventions<br>Ordonnances et prescriptions<br>Certificats médicaux<br>Situation financière<br>Génération de factures |
| **Facturation**                  | Ilyass         | Génération de factures<br>Gestion des situations financières<br>Calcul automatique des totaux                                                                          |
| **Caisse**                       | Ilyass         | Enregistrement des paiements<br>Gestion des encaissements<br>Statistiques financières                                                                                  |

---

## 💻 Utilisation

### Démarrage de l'Application

1. **Lancer MySQL** et s'assurer que la base de données est accessible
2. **Exécuter** la classe `ma.emsi.App` depuis votre IDE
3. **Se connecter** avec un compte utilisateur

### Navigation

L'application utilise un système de navigation par menu latéral :
- **Dashboard** : Vue d'ensemble selon le rôle
- **Patients** : Gestion des patients
- **Agenda** : Planification des rendez-vous
- **Dossiers Médicaux** : Consultations, ordonnances, certificats
- **Factures** : Consultation des factures
- **Caisse** : Enregistrement des paiements
- **Cabinet** : Gestion du cabinet
- **Utilisateurs** : Gestion des utilisateurs (Admin uniquement)
- **Rôles** : Gestion des rôles (Admin uniquement)
- **Notifications** : Centre de notifications
- **Profil** : Informations personnelles

### Raccourcis Clavier

- `Ctrl + Q` : Quitter l'application
- `Ctrl + L` : Déconnexion
- `F5` : Actualiser la page courante

---

## 🔒 Sécurité

### Authentification

- **Cryptage des mots de passe** : BCrypt avec salt automatique
- **Validation des formulaires** : Vérification côté client et serveur
- **Gestion des sessions** : Suivi des connexions actives

### Autorisation

- **Système de rôles** : Admin, Médecin, Secrétaire
- **Privilèges granulaires** : Contrôle d'accès par fonctionnalité
- **Vérification des permissions** : À chaque action sensible

### Audit & Traçabilité

- **Logs système** : Toutes les actions sont enregistrées
- **Logs d'audit** : Créations et modifications sur toutes les tables
- **Rotation automatique** : Gestion de l'espace disque (10MB max par fichier)

### Sauvegarde

- **Sauvegarde automatique** : Via mysqldump
- **Restauration** : Possibilité de restaurer une sauvegarde
- **Gestion des fichiers** : Organisation chronologique

---

## 🗄 Base de Données

### Schéma Principal

La base de données `DentalDb` contient les tables suivantes :

#### Tables Utilisateurs
- `Utilisateurs` : Comptes utilisateurs
- `Roles` : Rôles du système
- `Utilisateurs_Roles` : Association Many-to-Many
- `Privileges` : Privilèges par rôle
- `Notifications` : Notifications système

#### Tables Cabinet
- `CabinetsMedicaux` : Informations du cabinet
- `Charges` : Charges du cabinet
- `Revenues` : Revenus du cabinet
- `Statistiques` : Statistiques financières

#### Tables Patients
- `Patients` : Informations des patients
- `Antecedents` : Catalogue des antécédents
- `Patients_Antecedents` : Association Many-to-Many

#### Tables Agenda
- `AgendasMensuels` : Agendas mensuels des médecins
- `RDV` : Rendez-vous

#### Tables Dossiers Médicaux
- `DossiersMedicaux` : Dossiers médicaux des patients
- `Consultations` : Consultations médicales
- `InterventionsMedecin` : Interventions réalisées
- `Ordonnances` : Ordonnances médicales
- `Prescriptions` : Prescriptions de médicaments
- `Certificats` : Certificats médicaux
- `SituationsFinancieres` : Situations financières
- `Factures` : Factures générées

#### Tables Référentielles
- `Actes` : Catalogue des actes médicaux
- `Medicaments` : Catalogue des médicaments

### Relations Principales

```
Utilisateurs ──┬──> DossiersMedicaux ──> Consultations ──> InterventionsMedecin
               │
               ├──> RDV
               │
               └──> Factures

Patients ──> DossiersMedicaux ──> SituationsFinancieres ──> Factures
```

---

## 🛠 Développement

### Compilation

```bash
# Compiler le projet
mvn clean compile

# Compiler et créer le JAR
mvn clean package

# Exécuter les tests
mvn test
```

### Structure des Tests

Les tests unitaires se trouvent dans `src/test/java/`.

### Conventions de Code

- **Nommage** : CamelCase pour les classes, camelCase pour les méthodes
- **Packages** : Organisation par module
- **Documentation** : JavaDoc pour les classes publiques
- **Logging** : Utilisation de `ConsoleLogger` pour tous les logs

### Ajout d'un Nouveau Module

1. Créer les entités dans `entities/modules/`
2. Créer les repositories (API + Impl) dans `repository/`
3. Créer les services (API + Impl) dans `service/`
4. Créer les controllers (API + Impl) dans `mvc/controllers/`
5. Créer les vues dans `mvc/ui/pages/`
6. Enregistrer dans `ApplicationContext`
7. Ajouter dans `application.properties`

---

## 👥 Contribution

### Équipe de Développement

- **LAHCEN AOUINA** 
- **Ilyass Aichouche** 
- **Meryem Chakir**
- **Houda Essayeb** 

---





### Fonctionnalités Futures
Génération de PDF
Push notification 
ajouter les charts
