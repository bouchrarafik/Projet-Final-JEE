# 🏦 Digital Banking — Application de Gestion Bancaire Full Stack

<div align="center">

![Digital Banking](https://img.shields.io/badge/Digital-Banking-0052CC?style=for-the-badge&logo=bank&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.0-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-15-DD0031?style=for-the-badge&logo=angular&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Security-000000?style=for-the-badge&logo=JSON%20web%20tokens)
![H2](https://img.shields.io/badge/H2-Database-4479A1?style=for-the-badge&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3.0-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)

<br/>

| | |
|---|---|
| **Université** | ENSET Mohammedia — École Normale Supérieure de l'Enseignement Technique |
| **Réalisé par** | **Bouchra RAFIK** |
| **Encadré par** | **M. Mohamed YOUSSFI** |
| **Module** | Java EE — Développement Web Full Stack |
| **Année universitaire** | 2025 – 2026 |

</div>

---

## 1. Présentation

**Digital Banking** est une application web complète de gestion bancaire développée en **Java EE (Spring Boot 3)** pour le backend et **Angular 15** pour le frontend.

Elle couvre l'ensemble du cycle bancaire numérique : gestion des clients, création et suivi de comptes bancaires (courants et épargne), exécution d'opérations financières (débit, crédit, virement), tableau de bord analytique temps réel, administration des utilisateurs et des rôles, sécurité JWT multicouche, documentation API interactive via Swagger UI, et un chatbot bancaire intelligent basé sur un système RAG (Retrieval-Augmented Generation).

---

## 2. Fonctionnalités

| # | Fonctionnalité | Description |
|---|---|---|
| 1 | **Authentification JWT** | Login sécurisé, tokens Bearer HS256, expiration 24h, sessions Angular gérées par intercepteur |
| 2 | **Gestion des Clients** | CRUD complet (créer, lire, modifier, supprimer) avec recherche dynamique par nom |
| 3 | **Comptes Courants** | Création, consultation, découvert autorisé configurable |
| 4 | **Comptes Épargne** | Création, consultation, taux d'intérêt configurable |
| 5 | **Opérations Bancaires** | Débit, crédit, virement inter-comptes avec validation des soldes |
| 6 | **Historique Paginé** | Navigation page par page dans les opérations d'un compte |
| 7 | **Tableau de Bord** | KPIs temps réel, graphiques Chart.js (répartition comptes, opérations par type) |
| 8 | **Chatbot RAG** | Assistant bancaire intelligent avec base de connaissances et retrieval contextuel |
| 9 | **Panel Administration** | Gestion des utilisateurs, assignation et retrait de rôles (ADMIN / USER) |
| 10 | **Swagger UI** | Documentation API interactive complète (OAS 3.0) testable en ligne |
| 11 | **Sécurité multicouche** | Guards Angular, intercepteurs HTTP, `@PreAuthorize` Spring Security |

---

## 3. Architecture

### Stack Technique

#### Backend
| Technologie | Version | Rôle |
|---|---|---|
| **Java** | 17 | Langage de programmation |
| **Spring Boot** | 3.2.0 | Framework principal |
| **Spring Data JPA** | 3.2.0 | ORM & accès données (Hibernate) |
| **Spring Security** | 6.x | Authentification & autorisation |
| **JWT (jjwt)** | 0.11.5 | Tokens d'authentification signés HS256 |
| **H2 Database** | 2.x | Base de données en mémoire (développement) |
| **MySQL** | 8.x | Base de données production (optionnel) |
| **Lombok** | 1.18.x | Réduction du code boilerplate |
| **SpringDoc OpenAPI** | 2.3.0 | Documentation Swagger automatique |
| **Maven** | 3.x | Gestionnaire de dépendances |

#### Frontend
| Technologie | Version | Rôle |
|---|---|---|
| **Angular** | 15.1.0 | Framework SPA |
| **TypeScript** | 4.9.4 | Langage typé |
| **Bootstrap** | 5.3.3 | Framework CSS responsive |
| **Bootstrap Icons** | 1.11.3 | Icônes vectorielles |
| **Chart.js / ng2-charts** | 4.4.0 | Graphiques du dashboard |
| **RxJS** | 7.8.0 | Programmation réactive |
| **Angular Router** | 15.x | Navigation SPA avec guards |

### Architecture de Sécurité

```
[Client Angular]
      │
      │  HTTP + Authorization: Bearer <JWT>
      ▼
[JwtAuthenticationFilter]  — Valide le token à chaque requête
      │
      ▼
[SecurityConfig]           — Règles d'accès par rôle (ADMIN / USER)
      │
      ▼
[Controller]               — @PreAuthorize("hasRole('ADMIN')")
      │
      ▼
[Service]                  — Logique métier
      │
      ▼
[Repository JPA]           — H2 (dev) / MySQL (prod)
```

**Flux d'authentification JWT :**
1. L'utilisateur poste ses credentials via `POST /api/auth/login`
2. Le serveur génère un JWT signé (HS256, expire après 24h)
3. L'`AuthInterceptor` Angular attache automatiquement le token à chaque requête
4. Le `JwtAuthenticationFilter` valide le token et charge le contexte Spring Security
5. Les endpoints protégés vérifient les rôles via `@PreAuthorize`

### Modèle de Données JPA

```
Customer (1) ──────────── (N) BankAccount
                                   │
                            ┌──────┴──────┐
                            │             │
                     CurrentAccount   SavingAccount
                     (overDraft)      (interestRate)
                            │
                       (1) ─┴─ (N)
                     AccountOperation
                     (CREDIT │ DEBIT)

AppUser (N) ──── (N) AppRole
```

> Héritage JPA `SINGLE_TABLE` avec discriminateur `TYPE` (`'CA'` / `'SA'`)

---

## 4. Installation

### Prérequis

```bash
java --version        # Java 17+
mvn --version         # Maven 3.6+
node --version        # Node.js 16+
npm --version         # npm 8+
ng version            # Angular CLI 15+
```

### Cloner le projet

```bash
git clone https://github.com/bouchrarafik/digital-banking-jee.git
cd "Projet Final JEE"
```

### Configuration MySQL (optionnel — production)

Modifier `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ebanking_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=votre_mot_de_passe
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
```

---

## 5. Lancement

### Backend Spring Boot

```bash
cd backend
mvn spring-boot:run
```

Le serveur démarre sur **http://localhost:8085**

| URL | Description |
|---|---|
| `http://localhost:8085/swagger-ui.html` | Documentation API interactive Swagger |
| `http://localhost:8085/api-docs` | Spécification OpenAPI JSON |
| `http://localhost:8085/h2-console` | Console H2 (`jdbc:h2:mem:ebanking-db`, user: `sa`) |

### Frontend Angular

```bash
cd frontend
npm install
ng serve
```

L'interface est accessible sur **http://localhost:4200**

---

## 6. Comptes de Démonstration

| Rôle | Nom d'utilisateur | Mot de passe | Droits |
|---|---|---|---|
| **ADMIN** | `admin` | `1234` | Toutes les fonctionnalités — CRUD, admin, opérations |
| **USER** | `user1` | `1234` | Consultation uniquement — pas de création ni suppression |

---

## 7. Captures d'Écran

### 7.1 Démarrage du Backend

*Compilation Maven, initialisation Spring Boot, génération du schéma JPA/Hibernate et logs de démarrage Tomcat.*

---

**Compilation et démarrage Maven**

![Maven spring-boot:run](screenshots/1.png)

*Exécution de `mvn spring-boot:run` — compilation des sources et téléchargement des dépendances Spring Boot.*

---

![Spring Boot banner startup](screenshots/2.png)

*Spring Boot 3 — banner de démarrage, chargement du contexte applicatif, initialisation de Spring Security et configuration JPA.*

---

![Tomcat started port 8085](screenshots/8.png)

*Tomcat démarré avec succès sur le **port 8085** — application prête à recevoir les requêtes.*

---

**Logs JPA / Hibernate — Initialisation du schéma et des données**

![Hibernate DDL tables](screenshots/3.png)

*Hibernate génère automatiquement le schéma : tables `bank_account`, `account_operation`, `customer`, `app_user`, `app_role` avec contraintes de clés étrangères.*

---

![Hibernate INSERT CurrentAccount](screenshots/4.png)

*Hibernate — `INSERT INTO bank_account` pour les comptes courants (`type='CA'`) avec soldes initiaux et découverts autorisés.*

---

![Hibernate INSERT operations](screenshots/5.png)

*Hibernate — `INSERT INTO account_operation` + `UPDATE bank_account` : génération des opérations initiales et mise à jour des soldes.*

---

![Hibernate SELECT JOIN](screenshots/6.png)

*Hibernate — requêtes `SELECT` avec `LEFT JOIN` entre `bank_account` et `customer` pour charger les associations JPA.*

---

![Product Manager Angular app](screenshots/7.png)

*Vue d'une autre application Angular (Product Manager) démarrée en parallèle lors des tests de démonstration.*

---

### 7.2 Documentation API — Swagger UI

*Swagger UI est accessible sur `http://localhost:8085/swagger-ui.html`. Il expose tous les endpoints REST organisés par groupe fonctionnel et permet de tester chaque requête directement depuis le navigateur avec authentification JWT.*

---

#### Présentation des Endpoints

![Swagger main page Dashboard](screenshots/9.png)

*Page d'accueil Swagger UI — **Digital Banking API v1.0 (OAS 3.0)** — serveur local `localhost:8085`, section Dashboard avec `GET /api/dashboard/stats`.*

---

![Swagger Chatbot UserMgmt BankAccounts](screenshots/10.png)

*Groupes **Chatbot** (`POST /api/chatbot/message`), **User Management** (GET/POST/DELETE users, POST/DELETE roles) et **Bank Accounts** avec leurs endpoints.*

---

![Swagger Bank Accounts endpoints](screenshots/11.png)

*Groupe **Bank Accounts** — endpoints complets : `POST /accounts/transfer`, `/saving`, `/debit`, `/current`, `/credit` ; `GET /accounts`, `/{id}`, `/{id}/pageOperations`, `/{id}/operations`.*

---

![Swagger Customer Management](screenshots/12.png)

*Groupe **Customer Management** — endpoints CRUD : `PUT /customers/{id}`, `GET /customers`, `POST /customers`, `DELETE /customers/{id}`, `GET /customers/search`.*

---

![Swagger Authentication endpoints](screenshots/13.png)

*Groupe **Authentication** — `POST /api/auth/login` (connexion et génération JWT) et `GET /api/auth/profile` (profil utilisateur connecté).*

---

![Swagger Schemas DTOs 1](screenshots/14.png)

*Section **Schemas** — modèles de données : `CustomerDTO`, `ChatMessageDTO`, `AuthRequestDTO`, `AuthResponseDTO`, `AppRole`, `AppUser`, `TransferRequestDTO`.*

---

![Swagger Schemas DTOs 2](screenshots/15.png)

*Schemas suite — `SavingBankAccountDTO`, `DebitDTO`, `CurrentBankAccountDTO`, `CreditDTO`, `BankAccountDTO`, `DashboardStatsDTO`, `AccountHistoryDTO`, `AccountOperationDTO`.*

---

#### Tests — Authentification JWT

![Swagger POST auth/login form](screenshots/16.png)

*`POST /api/auth/login` — corps de requête JSON avec `username` et `password` pour générer un token JWT.*

---

![Swagger POST auth/login JWT response](screenshots/17.png)

*Réponse **200 OK** — token JWT généré : `accessToken` (Bearer), `tokenType: Bearer`, `username: admin`, `roles: [ROLE_ADMIN]`.*

---

![Swagger Authorize Bearer JWT](screenshots/18.png)

*Fenêtre **Available Authorizations** — saisie du token JWT Bearer pour sécuriser tous les tests suivants dans Swagger UI.*

---

#### Tests — Dashboard & Statistiques

![Swagger GET dashboard stats response](screenshots/19.png)

*`GET /api/dashboard/stats` — réponse JSON : **5 clients**, **10 comptes**, **200 opérations**, solde total **6.142.194 MAD**, répartition CurrentAccount / SavingAccount, opérations récentes.*

---

![Swagger dashboard 20](screenshots/20.png)

*Suite des tests Swagger — exploration des endpoints Dashboard et préparation des tests Chatbot.*

---

#### Tests — Chatbot Bancaire RAG

![Swagger POST chatbot message response](screenshots/21.png)

*`POST /api/chatbot/message` — réponse **200 OK** du chatbot : message d'aide contextuel listant les thèmes disponibles (comptes, virements, clients, sécurité).*

---

#### Tests — Comptes Bancaires

![Swagger GET accounts list](screenshots/22.png)

*`GET /accounts` — liste complète des comptes bancaires : `CurrentAccount` (avec overDraft) et `SavingAccount` (avec interestRate) pour chaque client.*

---

![Swagger GET accounts continued](screenshots/23.png)

*Suite de la liste des comptes — comptes additionnels avec soldes, statuts et informations des clients associés.*

---

![Swagger GET account by id form](screenshots/24.png)

*`GET /accounts/{accountId}` — formulaire de test avec saisie de l'identifiant UUID du compte à récupérer.*

---

![Swagger GET account response CurrentAccount](screenshots/25.png)

*Réponse **200 OK** — compte courant de Hassan Youssfi : `id` UUID, `balance: 501.954 MAD`, `status: CREATED`, `overDraft: 9.000`.*

---

![Swagger account tests 26](screenshots/26.png)

*Tests supplémentaires sur les endpoints de consultation des comptes bancaires.*

---

![Swagger GET pageOperations response](screenshots/27.png)

*`GET /accounts/{id}/pageOperations?page=0&size=5` — réponse paginée : solde, page courante, total pages, liste des 5 opérations (DEBIT/CREDIT) avec montants, dates et descriptions.*

---

![Swagger pageOperations continued](screenshots/28.png)

*Suite de l'historique paginé — opérations DEBIT et CREDIT avec montants, dates ISO et descriptions.*

---

#### Tests — Gestion des Clients

![Swagger GET customer accounts form](screenshots/30.png)

*`GET /customers/{customerId}/accounts` — formulaire de paramètre avec `customerId: 1` pour récupérer les comptes de Hassan Youssfi.*

---

![Swagger GET customer accounts response](screenshots/31.png)

*Réponse **200 OK** — comptes de Hassan Youssfi : `CurrentAccount` (overDraft: 9.000) + `SavingAccount` (interestRate: 5.5) avec tous leurs détails.*

---

![Swagger customer accounts tests 32](screenshots/32.png)

*Suite des tests de récupération des comptes associés à un client.*

---

![Swagger GET customer by id response](screenshots/33.png)

*`GET /customers/1` — réponse **200 OK** : `{ "id": 1, "name": "Client Test", "email": "client@test.com" }`.*

---

![Swagger customer tests 34](screenshots/34.png)

*Tests supplémentaires sur les endpoints de gestion des clients.*

---

![Swagger GET customers list response](screenshots/35.png)

*`GET /customers` — liste complète des 5 clients : Client Test, Mouhamed Ali, Samira Rafik, Karim Benali, Fatima Zahra.*

---

![Swagger GET customers search form](screenshots/36.png)

*`GET /customers/search` — formulaire de recherche avec `keyword: "Ali"` pour filtrer les clients dynamiquement.*

---

![Swagger customer search results](screenshots/37.png)

*Résultat de la recherche — clients filtrés par le mot-clé "Ali" retournés en JSON.*

---

![Swagger POST customer test](screenshots/38.png)

*`POST /customers` — formulaire de création d'un nouveau client avec nom et email.*

---

![Swagger customer POST response](screenshots/39.png)

*Réponse à la création du client — nouveau client créé avec son `id` assigné automatiquement.*

---

#### Tests — Création de Comptes Bancaires

![Swagger POST accounts current form](screenshots/41.png)

*`POST /accounts/current` — paramètres : `initialBalance: 10000`, `overDraft: 5000`, `customerId: 2` pour créer un compte courant pour Mouhamed Ali.*

---

![Swagger POST accounts current response](screenshots/40.png)

*Réponse **201 Created** — nouveau compte courant de Mouhamed Ali : `balance: 10.000 MAD`, `status: CREATED`, `overDraft: 5.000`.*

---

![Swagger POST accounts saving test](screenshots/42.png)

*`POST /accounts/saving` — formulaire de création d'un compte épargne avec solde initial et taux d'intérêt.*

---

![Swagger POST accounts saving response](screenshots/43.png)

*Réponse **201 Created** — nouveau compte épargne créé avec `interestRate` configuré et `status: CREATED`.*

---

#### Tests — Opérations (Débit, Crédit, Virement)

![Swagger POST accounts credit test](screenshots/44.png)

*`POST /accounts/credit` — corps de requête avec `accountId`, `amount` et `description` pour créditer un compte.*

---

![Swagger POST accounts debit response](screenshots/45.png)

*`POST /accounts/debit` — réponse **200 OK** : opération de débit exécutée (`amount: 200`, `description: "Test débit"`).*

---

#### Tests — Administration des Utilisateurs

![Swagger GET admin users response](screenshots/46.png)

*`GET /api/admin/users` — réponse **200 OK** : `admin` (ROLE_ADMIN) et `user` (ROLE_USER) avec mots de passe hashés BCrypt.*

---

![Swagger admin user management](screenshots/47.png)

*Tests de création et de gestion des utilisateurs via l'API d'administration.*

---

![Swagger admin role assignment](screenshots/48.png)

*`POST /api/admin/users/{userId}/roles/{roleName}` — assignation d'un rôle à un utilisateur.*

---

![Swagger admin role tests](screenshots/49.png)

*Tests de gestion des rôles — assignation et retrait de rôles aux utilisateurs.*

---

![Swagger GET admin roles response](screenshots/50.png)

*`GET /api/admin/roles` — réponse **200 OK** : `{ "id": 1, "roleName": "ADMIN" }` et `{ "id": 2, "roleName": "USER" }`.*

---

![Swagger admin tests 51](screenshots/51.png)

*Tests supplémentaires de l'API d'administration des utilisateurs et rôles.*

---

![Swagger admin tests 52](screenshots/52.png)

*Suite des opérations d'administration testées via Swagger UI.*

---

![Swagger DELETE admin user form](screenshots/53.png)

*`DELETE /api/admin/users/{id}` — formulaire avec `id: 2` pour supprimer un utilisateur système.*

---

![Swagger admin final tests](screenshots/54.png)

*Résultat de la suppression et vérification de la liste des utilisateurs après opération.*

---

### 7.3 Frontend Angular

*Interface utilisateur développée en **Angular 15** avec **Bootstrap 5**, accessible sur `http://localhost:4200`.*

---

#### Page de Connexion

![Login page Digital Banking](screenshots/55.png)

*Page de connexion **Digital Banking — ENSET Mohammedia** — formulaire d'authentification avec validation, affichage des comptes de démonstration (`admin / 1234` et `user1 / 1234`).*

---

#### Tableau de Bord

![Dashboard KPIs and charts](screenshots/56.png)

***Tableau de Bord** — KPIs en temps réel : **5 clients**, **10 comptes**, **200 opérations**, **6.225.823,90 MAD** de solde total. Graphique circulaire de répartition (Compte Courant / Compte Épargne) et histogramme des opérations par type (CREDIT en vert / DEBIT en rouge).*

---

![Dashboard account details and recent operations](screenshots/57.png)

*Suite du Tableau de Bord — détail des comptes : **5 Comptes Courants**, **5 Comptes Épargne**, **Solde Épargne : 3.334.242,18 MAD**. Tableau des **Opérations Récentes** (#200 à #196) avec types, montants et descriptions.*

---

#### Gestion des Clients

![Customer list complete](screenshots/58.png)

*Page **Gestion des Clients** — liste complète des 5 clients (Hassan Youssfi, Mouhamed Ali, Samira Rafik, Karim Benali, Fatima Zahra) avec avatar, email et boutons d'action : Comptes, Modifier, Supprimer.*

---

![Customer list view 2](screenshots/59.png)

*Vue alternative de la liste des clients — même interface responsive affichant les 5 clients avec leurs actions CRUD.*

---

![Customer search filter Ali](screenshots/60.png)

*Recherche dynamique — filtrage par mot-clé **"Ali"** → **1 résultat** affiché : Mouhamed Ali (ali@gmail.com). Total : 1 client(s).*

---

![New customer form](screenshots/61.png)

*Formulaire **Nouveau Client** — saisie du nom complet (RAFIK Bouchra) et de l'email institutionnel, validation côté client avant enregistrement.*

---

![Edit customer form](screenshots/62.png)

*Formulaire **Modifier Client** — mise à jour des informations d'un client existant (Naji Amal) avec bouton "Mettre à jour".*

---

![Delete customer confirmation](screenshots/63.png)

*Dialogue de **confirmation de suppression** — "Supprimer le client Hassan Youssfi ?" — protection contre les suppressions accidentelles.*

---

![Customers list after CRUD operations](screenshots/64.png)

*Liste des clients après opérations CRUD — **7 clients** dont RAFIK Bouchra et NADIFI Dina nouvellement ajoutés, Mouhamed Ali (#2) supprimé.*

---

#### Opérations Bancaires & Virements
Vérifie uniquement que toutes les images du README s'affichent correctement sur GitHub. Corrige si nécessaire les chemins relatifs et la syntaxe Markdown, sans modifier le contenu du README.
![Account operations page 4](screenshots/65.png)

*Page **Opérations du Compte** — Compte Courant de Hassan Youssfi — Solde : **632.627,18 MAD**, Découvert : 9.000 MAD. Formulaires Débit et Crédit à gauche, historique paginé (Page 4/4) à droite avec CREDIT/DEBIT en couleur.*

---

![Account operations page 5](screenshots/66.png)

*Dernière page de l'historique (Page 5/5) — première opération du compte : CREDIT de **99.031,07 MAD** (Credit virement). Solde : 623.627,18 MAD.*

---

![Transfer form virement](screenshots/67.png)

*Formulaire **Virement** — saisie du compte destinataire (UUID), montant (**12.000 MAD**) et description avant exécution du virement inter-comptes.*

---

![Operations with transfer history](screenshots/68.png)

*Historique après virements — les transferts apparaissent comme **DEBIT** sur le compte source avec la référence UUID du compte destinataire. Nouveau formulaire de virement en cours (60.000 MAD).*

---

![Account operations final state](screenshots/69.png)

*État final du compte — Solde : **471.627,18 MAD** après virements et débits. Historique Page 1/5 montrant les transactions récentes dont les transferts inter-comptes (DEBIT).*

---

## 8. Documentation API — Référence Rapide

### Authentification
| Méthode | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/login` | Connexion et génération du token JWT |
| `GET` | `/api/auth/profile` | Profil de l'utilisateur connecté |

### Clients
| Méthode | Endpoint | Accès |
|---|---|---|
| `GET` | `/customers` | Authentifié |
| `GET` | `/customers/search?keyword=...` | Authentifié |
| `GET` | `/customers/{id}` | Authentifié |
| `POST` | `/customers` | ADMIN |
| `PUT` | `/customers/{id}` | ADMIN |
| `DELETE` | `/customers/{id}` | ADMIN |

### Comptes & Opérations
| Méthode | Endpoint | Accès |
|---|---|---|
| `GET` | `/accounts` | Authentifié |
| `GET` | `/accounts/{id}` | Authentifié |
| `GET` | `/customers/{id}/accounts` | Authentifié |
| `GET` | `/accounts/{id}/pageOperations` | Authentifié |
| `POST` | `/accounts/current` | ADMIN |
| `POST` | `/accounts/saving` | ADMIN |
| `POST` | `/accounts/debit` | Authentifié |
| `POST` | `/accounts/credit` | Authentifié |
| `POST` | `/accounts/transfer` | Authentifié |

### Dashboard, Chatbot & Administration
| Méthode | Endpoint | Accès |
|---|---|---|
| `GET` | `/api/dashboard/stats` | Authentifié |
| `POST` | `/api/chatbot/message` | Authentifié |
| `GET` | `/api/admin/users` | ADMIN |
| `POST` | `/api/admin/users` | ADMIN |
| `DELETE` | `/api/admin/users/{id}` | ADMIN |
| `GET` | `/api/admin/roles` | ADMIN |
| `POST` | `/api/admin/users/{id}/roles/{role}` | ADMIN |

---

## 9. Structure du Projet

```
Projet Final JEE/
├── backend/                              # Spring Boot 3 — API REST
│   ├── pom.xml
│   └── src/main/
│       ├── java/ma/rafik/ebankingbackend/
│       │   ├── EbankingBackendApplication.java
│       │   ├── entities/                 # Customer, BankAccount (abstract),
│       │   │                             # CurrentAccount, SavingAccount,
│       │   │                             # AccountOperation, AppUser, AppRole
│       │   ├── enums/                    # AccountStatus, OperationType
│       │   ├── repositories/             # JPA Repositories (5 interfaces)
│       │   ├── dtos/                     # CustomerDTO, BankAccountDTO, CreditDTO,
│       │   │                             # DebitDTO, TransferRequestDTO,
│       │   │                             # DashboardStatsDTO, ChatMessageDTO…
│       │   ├── mappers/                  # BankAccountMapperImpl
│       │   ├── services/                 # BankAccountService (interface)
│       │   │                             # BankAccountServiceImpl
│       │   ├── security/                 # SecurityConfig, JwtService,
│       │   │                             # JwtAuthenticationFilter, SecurityController
│       │   ├── web/                      # CustomerRestController,
│       │   │                             # BankAccountRestController,
│       │   │                             # DashboardController, ChatbotController,
│       │   │                             # UserManagementController, OpenApiConfig
│       │   └── exceptions/               # CustomerNotFoundException,
│       │                                 # BankAccountNotFoundException,
│       │                                 # BalanceNotSufficientException
│       └── resources/
│           └── application.properties
│
├── frontend/                             # Angular 15 — SPA
│   ├── angular.json / package.json / tsconfig.json
│   └── src/app/
│       ├── guards/                       # auth.guard.ts
│       ├── interceptors/                 # auth.interceptor.ts
│       ├── models/                       # customer, account, auth, dashboard
│       ├── services/                     # auth, customer, account,
│       │                                 # dashboard, chatbot services
│       ├── pages/                        # login, dashboard, customers,
│       │                                 # new-customer, edit-customer,
│       │                                 # customer-accounts, accounts,
│       │                                 # admin-template, not-authorized
│       ├── shared/                       # navbar, chatbot
│       ├── app.module.ts
│       └── app-routing.module.ts
│
├── screenshots/                          # Captures d'écran (69 fichiers)
└── README.md
```

---

## 10. Conclusion

Ce projet **Digital Banking** est une application full-stack complète qui illustre les meilleures pratiques du développement web moderne avec Java EE et Angular :

- **Backend robuste** : Spring Boot 3, JPA/Hibernate, Spring Security 6 & JWT HS256
- **Frontend réactif** : Angular 15 avec Guards, Intercepteurs HTTP et composants modulaires
- **Sécurité multicouche** : authentification JWT, autorisation par rôles `@PreAuthorize`, CORS configuré
- **Architecture en couches** : Entités → Repositories → Services → DTOs → Controllers
- **Documentation API** automatisée et interactive via Swagger / OpenAPI 3.0
- **Dashboard analytique** avec KPIs temps réel et graphiques Chart.js
- **Chatbot bancaire** intelligent avec système RAG basique
- **Code propre et maintenable** : structuré pour la scalabilité et la production

---

<div align="center">

Développé avec ❤️ par **Bouchra RAFIK**

**ENSET Mohammedia** — Année universitaire 2025 – 2026

Encadré par **M. Mohamed YOUSSFI**

</div>
