# Modèle de Domaine — CAPA Macif QCM

> Toutes les classes de ce document vivent dans `com.revisions.app.domain` en **Java pur** (records, enums, classes immuables, validation d'invariants dans les constructeurs).

---

## 1. Diagramme du modèle métier

```mermaid
erDiagram
    SECTION ||--|{ QUESTION : "contient (50 à 100)"
    QUESTION ||--|{ ANSWER_CHOICE : "propose (3 à 4)"

    SECTION {
        UUID id PK
        string slug UK
        string title
        string subtitle
        string pdfTitle
        int pageCount
        int displayOrder
        int defaultSessionSize
    }

    QUESTION {
        UUID id PK
        UUID sectionId FK
        string code UK
        string prompt
        string questionType "SINGLE_CHOICE | MULTIPLE_CHOICE"
        string difficulty "STANDARD | TRAP"
        string subTheme
        string explanation
        string trapNote
        string sourceExcerpt
        int sourcePdfPage
        string sourceOriginRef
    }

    ANSWER_CHOICE {
        UUID id PK
        UUID questionId FK
        string choiceKey "A | B | C | D"
        string label
        boolean correct
    }
```

> **Aucune table `USER`, `SESSION` ou `SCORE`** : par choix produit explicite, l'historique et les résultats ne sont jamais persistés en base de données.

---

## 2. Entités & Value Objects

### 2.1 `Section`
Représente un des 6 PDF de formation CAPA Macif.

| Attribut | Type | Contrainte / Rôle |
| :--- | :--- | :--- |
| `id` | `UUID` | Identifiant technique unique |
| `slug` | `String` | Clé URL stable et unique (ex. `assurance-automobile`) |
| `title` | `String` | Titre affiché sur la carte d'accueil |
| `subtitle` | `String` | Résumé court des sous-thèmes (1 ligne lisible sur mobile) |
| `pdfTitle` | `String` | Nom exact du PDF de synthèse correspondant |
| `pageCount` | `int` | Nombre total de pages du PDF de synthèse (`> 0`) |
| `displayOrder` | `int` | Ordre d'affichage sur l'écran d'accueil (`1..6`) |
| `defaultSessionSize` | `int` | Nombre de questions tirées par session (`20` par défaut) |

### 2.2 `Question`
Représente une question QCM autonome, rattachée à une unique `Section` et justifiée par une `SourceReference`.

| Attribut | Type | Contrainte / Rôle |
| :--- | :--- | :--- |
| `id` | `UUID` | Identifiant unique |
| `sectionId` | `UUID` | Section d'appartenance |
| `code` | `String` | Code stable unique (ex. `PERS-001`, `MRH-042`, `AUTO-088`) utilisé pour le seed idempotent |
| `prompt` | `String` | Énoncé de la question (clair, précis, formulé façon examen CAPA) |
| `type` | `QuestionType` | `SINGLE_CHOICE` (1 seule bonne réponse) ou `MULTIPLE_CHOICE` (2+ bonnes réponses) |
| `difficulty` | `Difficulty` | `STANDARD` (notion clé) ou `TRAP` (piège / exception / confusion fréquente / calcul) |
| `subTheme` | `String` | Sous-chapitre du PDF (ex. `Loi Hamon`, `Franchises`, `Permis et catégories`) |
| `choices` | `List<AnswerChoice>` | Liste immuable des propositions (en pratique 4 choix par question) |
| `explanation` | `String` | Explication pédagogique concise de la bonne réponse |
| `trapNote` | `String` *(optionnel)* | Précision sur le piège classique à éviter (affiché dans la carte correction) |
| `sourceReference` | `SourceReference` | Citation exacte du PDF + numéro de page + renvoi support d'origine |

### 2.3 `AnswerChoice`
Proposition de réponse d'une question.

| Attribut | Type | Contrainte / Rôle |
| :--- | :--- | :--- |
| `id` | `UUID` | Identifiant unique utilisé pour la validation (sans exposer `choiceKey` comme indice) |
| `choiceKey` | `String` | Clé stable dans le JSON source (`A`, `B`, `C`, `D`) pour l'idempotence |
| `label` | `String` | Texte court et clair de la proposition |
| `correct` | `boolean` | Indique si cette proposition fait partie de la solution |

### 2.4 `SourceReference` *(Value Object)*
Garantit la traçabilité systématique de chaque question vers son PDF source.

| Attribut | Type | Contrainte / Rôle |
| :--- | :--- | :--- |
| `pdfTitle` | `String` | Titre du PDF de synthèse (ex. `Assurance automobile`) |
| `pdfPage` | `int` | Numéro de page dans le PDF de synthèse (`1 <= pdfPage <= section.pageCount`) |
| `pdfPageCount` | `int` | Nombre total de pages du PDF (pour affichage `Page 05 / 13`) |
| `originRef` | `String` | Renvoi exact figurant en pied de page du PDF (ex. `J3, diapos 32–53 et 65–78`) |
| `excerpt` | `String` | Extrait fidèle du PDF justifiant directement la réponse |

### 2.5 `AnswerValidationResult` *(Value Object)*
Résultat retourné après clic sur **Valider** :
- `questionId` : identifiant de la question évaluée
- `correct` : `true` si et seulement si l'ensemble des `selectedChoiceIds` correspond **exactement** à l'ensemble des `correctChoiceIds`
- `selectedChoiceIds` : choix soumis par l'utilisateur
- `correctChoiceIds` : ensemble exact des identifiants de bonnes réponses
- `explanation` : explication pédagogique
- `trapNote` : note sur le piège (si présente)
- `sourceReference` : extrait + page exacte du PDF + référence d'origine

### 2.6 `ScoreFeedback` *(Value Object)*
Verdict humoristique calculé sans persistance à la fin des 20 questions :
- `score` (`0..total`)
- `total` (`20` par défaut)
- `percentage` (`0..100`)
- `tier` (`ScoreTier` : `BCT_ALERT`, `PROVISOIRE_CONTINGENCE`, `REGLE_PROPORTIONNELLE`, `FORMULE_ELARGIE`, `FORMULE_PROTECTRICE`, `EXPERT_ACPR`)
- `badge` (libellé court)
- `title` (titre humoristique)
- `message` (commentaire humoristique contextualisé assurance / Macif)

---

## 3. Invariants métier (vérifiés dans le `domain`)

1. **Intégrité des choix** :
   - Une `Question` contient au minimum **2 choix** (en pratique **4**).
   - Tous les `label` et `choiceKey` d'une question sont non vides et distincts.
   - En `SINGLE_CHOICE` : exactement **1** choix a `correct == true`.
   - En `MULTIPLE_CHOICE` : au moins **2** choix ont `correct == true` (et au moins 1 distracteur faux).
2. **Traçabilité obligatoire** :
   - `sourceReference.excerpt` est obligatoire et non vide.
   - `sourceReference.pdfPage` est compris entre `1` et `section.pageCount`.
3. **Validation stricte** :
   - Toute sélection soumise doit contenir au moins 1 `choiceId`, et tous les `choiceId` soumis doivent appartenir à la question évaluée (sinon `InvalidAnswerSelectionException`).
   - En `SINGLE_CHOICE`, soumettre plus d'un choix lève `InvalidAnswerSelectionException`.
   - La réponse est marquée `correct = true` uniquement si `Set.copyOf(selectedChoiceIds).equals(correctChoiceIds)` (aucune demi-bonne réponse en QCM d'examen).
4. **Tirage de session** :
   - Si une section possède $N \ge 20$ questions, la session tire exactement `20` questions **distinctes** de manière uniforme/aléatoire.
   - Si $N < 20$ (cas de test uniquement), la session tire $N$ questions distinctes.
   - L'ordre des `choices` est mélangé aléatoirement avant renvoi au client.

---

## 4. Glossaire

| Terme | Définition dans le projet |
| :--- | :--- |
| **Section** | Thème de révision correspondant 1-pour-1 à l'un des 6 PDF fournis. |
| **Banque** | Lot complet de 50 à 100 questions disponibles pour une section. |
| **Session** | Série éphémère de 20 questions tirées aléatoirement, jamais persistée. |
| **Piège (`TRAP`)** | Question construite sur une nuance du PDF (exception, confusion de seuil/délai, différence entre deux régimes ou deux garanties). |
| **Extrait source** | Passage fidèle issu du PDF permettant de vérifier immédiatement la règle et de la retrouver à la page indiquée. |
