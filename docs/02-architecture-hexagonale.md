# Architecture Hexagonale & Gestion des Transactions

> **Stack** : Java 17, Spring Boot 4.1.0, PostgreSQL 18 (Railway), Maven Wrapper (`./mvnw`).
> **Cible UX** : Application conçue **essentiellement pour téléphone (mobile-first)**, **100 % stateless côté session**.
> **Principe fondamental** : **toutes les dépendances pointent vers l'intérieur (`domain`)**. Le domaine métier ne connaît ni Spring, ni JPA, ni HTTP, ni Jackson, ni PostgreSQL.

---

## 1. Vue d'ensemble (Ports & Adapters)

```mermaid
flowchart LR
    subgraph PRES["Presentation — Adapters Entrants (Driving)"]
        REST["REST Controllers<br/>(SectionController · QuizController · HealthController)"]
    end

    subgraph APP["Application (Orchestration & Transactions)"]
        PORT_IN["Ports Entrants<br/>(Use Case Interfaces)"]
        SVC["Application Services<br/>(Frontière Transactionnelle Read-Only)"]
    end

    subgraph DOM["Domain (Java Pur — Zéro Framework)"]
        MODEL["Entités & Value Objects<br/>(Section, Question, AnswerChoice,<br/>SourceReference, ScoreFeedback)"]
        RULES["Règles métier<br/>(Validation QCM, Tirage aléatoire,<br/>Barème humoristique)"]
        PORT_OUT["Ports Sortants (SPI)<br/>(SectionRepository, QuestionRepository)"]
    end

    subgraph INFRA["Infrastructure — Adapters Sortants (Driven)"]
        JPA["Persistence Adapters<br/>(JPA Entities, Spring Data Repositories)"]
        SEED["QuizDataSeeder<br/>(Chargement idempotent JSON → DB)"]
        JSON[("data/*.json<br/>6 banques QCM")]
        DB[("PostgreSQL")]
    end

    REST --> PORT_IN
    SVC -. implements .-> PORT_IN
    SVC --> MODEL
    SVC --> RULES
    SVC --> PORT_OUT
    JPA -. implements .-> PORT_OUT
    JPA --> DB
    SEED --> JSON
    SEED --> JPA
```

---

## 2. Arborescence des packages

Racine : `com.revisions.app`

```text
com.revisions.app
├── RevisionsBackendApplication.java
├── domain
│   ├── model
│   │   ├── section/           # Section, SectionId, SectionSummary
│   │   ├── question/          # Question, QuestionId, QuestionType, Difficulty, AnswerChoice, SourceReference
│   │   └── quiz/              # QuizQuestionView, AnswerValidationResult, ScoreFeedback, ScoreTier
│   ├── service/               # ScoreFeedbackEvaluator (règles pures de paliers humoristiques)
│   ├── exception/             # DomainException, SectionNotFoundException, QuestionNotFoundException, InvalidAnswerSelectionException
│   └── port
│       ├── in/                # ListSectionsUseCase, DrawQuizSessionUseCase, ValidateAnswerUseCase, EvaluateQuizScoreUseCase
│       └── out/               # SectionRepository, QuestionRepository
├── application
│   ├── query/                 # DrawQuizSessionQuery, ValidateAnswerQuery, EvaluateScoreQuery
│   └── service/               # SectionApplicationService, QuizApplicationService
├── presentation
│   ├── HealthController.java
│   ├── SectionController.java
│   ├── QuizController.java
│   ├── GlobalExceptionHandler.java
│   ├── dto/                   # Records Request / Response JSON
│   └── mapper/                # WebMappers Domain -> DTO
└── infrastructure
    ├── config/                # BeanConfiguration, CorsConfiguration
    ├── persistence/
    │   ├── entity/            # SectionJpaEntity, QuestionJpaEntity, AnswerChoiceJpaEntity
    │   ├── repository/        # SpringDataSectionRepository, SpringDataQuestionRepository
    │   ├── mapper/            # PersistenceMappers JPA <-> Domain
    │   └── adapter/           # SectionPersistenceAdapter, QuestionPersistenceAdapter
    └── seed/                  # QuizDataSeeder (idempotent upsert JSON -> PostgreSQL au démarrage)
```

> **Alignement avec les packages initiaux** : les 4 couches racine `domain`, `application`, `infrastructure`, `presentation` correspondent directement aux `package-info.java` créés à l'initialisation du projet.

---

## 3. Règles strictes de dépendance

| Couche | Dépendances autorisées | Interdits absolus |
| :--- | :--- | :--- |
| **`domain`** | Java standard (`java.*`) uniquement. | Aucun import `org.springframework.*`, `jakarta.persistence.*`, `com.fasterxml.jackson.*`, ni `application.*`, `infrastructure.*`, `presentation.*`. |
| **`application`** | `domain.*` + `@Transactional` (approche pragmatique). | Aucun import `infrastructure.*`, `presentation.*`, `jakarta.persistence.*`, ni types HTTP (`ResponseEntity`). |
| **`presentation`** | `domain.port.in.*`, `domain.model.*`, `domain.exception.*`, `application.query.*`, Spring Web / Validation. | Ne contient aucune logique métier, n'appelle jamais les repositories JPA ni `infrastructure.*`. |
| **`infrastructure`** | `domain.*`, `application.*`, Spring, JPA, Jackson. | Ne contient aucune règle métier ; les entités JPA ne sortent jamais de `infrastructure.persistence`. |

---

## 4. Gestion des transactions

### Principe directeur
**1 appel de Use Case (méthode publique d'un `ApplicationService`) = 1 frontière transactionnelle.**

1. **100 % Lecture pendant les quiz** : tous les Use Cases exposés à l'API (`ListSectionsUseCase`, `DrawQuizSessionUseCase`, `ValidateAnswerUseCase`) s'exécutent sous `@Transactional(readOnly = true)`. Aucune donnée de session n'est jamais écrite en base.
2. **Écriture uniquement au seeding** : seul `QuizDataSeeder` effectue des écritures transactionnelles au démarrage de l'application pour synchroniser les fichiers JSON vers PostgreSQL.
3. **Hydratation complète** : les `PersistenceAdapters` retournent toujours des objets `domain` entièrement hydratés (une `Question` est toujours chargée avec ses `AnswerChoice` et sa `SourceReference`, zéro lazy loading hors transaction).
4. **Exceptions métier** : toutes les exceptions métier héritent de `DomainException` (`RuntimeException`) et sont traduites proprement en codes HTTP (`400`, `404`) par `GlobalExceptionHandler`.

---

## 5. Stratégie de Seeding idempotent (JSON → PostgreSQL)

Les banques de questions sont versionnées dans le dépôt backend sous `src/main/resources/data/` :

```text
src/main/resources/data/
├── 01-assurances-de-personnes.json
├── 02-macif-habitation.json
├── 03-deux-roues-et-voiturette.json
├── 04-assurance-automobile.json
├── 05-vie-du-societaire-contrat-comptabilite.json
└── 06-assurance-et-relation-client.json
```

### Règles du `QuizDataSeeder` (`ApplicationRunner`)
- **Idempotence** : chaque section est identifiée par son `slug` unique, et chaque question par son `code` stable (ex. `AUTO-001`, `MRH-014`).
- **Upsert au démarrage** :
  - Si la section/question n'existe pas -> insertion.
  - Si elle existe déjà et que le contenu a évolué dans le JSON -> mise à jour propre en place (y compris les choix, l'extrait et la page source).
  - Si une question a été retirée du JSON -> suppression pour éviter les questions orphelines.
- **Validation stricte au chargement** : le seeder échoue explicitement (fail-fast) si une question n'a pas au moins 2 choix, pas au moins 1 bonne réponse, pas d'extrait source ou pas de numéro de page.
- **Désactivable en test unitaire** : contrôlé par une propriété `app.seed.enabled=true` (passée à `false` dans les tests qui préparent leur propre jeu minimal).

---

## 6. Configuration CORS & Déploiement Railway

- **CORS** : autorise les requêtes du frontend Railway (`https://revisions-frontend-production.up.railway.app`) ainsi que `http://localhost:4200` en développement local, configuré via la variable `APP_CORS_ALLOWED_ORIGINS`.
- **Port & PostgreSQL** : déjà câblés dans `application.properties` (`PORT`, `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`).
- **Stateless** : aucun état de session en mémoire serveur ni en base → redémarrage ou scaling horizontal totalement transparent.
