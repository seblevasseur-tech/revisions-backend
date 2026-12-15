# Documentation — Revisions Backend (CAPA Macif QCM)

Ce dossier regroupe les fichiers de conception qui servent de **contrat de référence** pour le développement (humain et agent IA) de l'application de révision CAPA Macif.

> **Priorité transverse** : l'application est pensée **mobile-first** (usage prioritaire sur smartphone), **100 % stateless côté session utilisateur** (aucun compte, aucune persistance après la fin d'un quiz) et **100 % sourcée exclusivement depuis les 6 PDF fournis**.

## Sommaire

1. [01-vision-produit.md](./01-vision-produit.md) — Vision produit, inventaire des 6 sections PDF, parcours QCM mobile-first, roadmap par phases et hors périmètre.
2. [02-architecture-hexagonale.md](./02-architecture-hexagonale.md) — Règles d'architecture hexagonale (Spring Boot 4.1 / Java 17 / PostgreSQL), gestion des transactions, seeder idempotent et conventions de nommage.
3. [03-domaine-modele.md](./03-domaine-modele.md) — Modèle métier (`Section`, `Question`, `AnswerChoice`, `SourceReference`, `ValidationResult`, `ScoreFeedback`), diagramme Mermaid, invariants et glossaire.
4. [04-use-cases.md](./04-use-cases.md) — Catalogue des Queries / Use Cases stateless et contrat d'API REST (`/api/sections`, `/api/questions`, `/api/quiz`).
5. [05-banque-questions-et-scoring.md](./05-banque-questions-et-scoring.md) — Charte qualité des QCM (fidélité stricte aux PDF, typologie des pièges, volumes cibles par PDF), format JSON de seed et barème humoristique sur 20.

## Documentation liée

- Frontend Angular 18 : `revisions-frontend/docs/01-architecture-frontend.md`

## Comment utiliser ces fichiers

- **Faire évoluer avant de coder** : ajuste le modèle, les règles, les paliers humoristiques ou les Use Cases ici avant de lancer l'implémentation.
- **Respecter la règle de source unique** : aucune question ni aucun distracteur ne doit introduire de règle absente des PDF fournis.
- **Garder les fichiers concis** : privilégier des tableaux, règles explicites et diagrammes Mermaid.
