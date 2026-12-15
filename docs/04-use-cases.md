# Catalogue des Use Cases & Contrat d'API REST

> Tous les endpoints sont **publics** et **100 % stateless** : aucun token, aucune session serveur, aucune écriture en base lors d'un quiz.

---

## 1. Vue d'ensemble des Use Cases

| Use Case (Port Entrant) | Type | Endpoint REST | Rôle |
| :--- | :--- | :--- | :--- |
| `ListSectionsUseCase` | Query | `GET /api/sections` | Retourne la liste ordonnée des 6 sections avec le nombre de questions disponibles en base |
| `DrawQuizSessionUseCase` | Query | `GET /api/sections/{slug}/session?size=20` | Tire aléatoirement 20 questions distinctes de la section (avec choix mélangés, **sans** révéler la correction) |
| `ValidateAnswerUseCase` | Query | `POST /api/questions/{questionId}/validate` | Vérifie la/les réponse(s) cochée(s) et retourne la bonne réponse, l'explication, l'extrait du PDF et le numéro de page |
| `EvaluateQuizScoreUseCase` | Query | `GET /api/quiz/feedback?score={s}&total={t}` | Retourne le verdict et le message humoristique correspondant au score final |

> **Pourquoi valider côté backend (`POST /api/questions/{id}/validate`) ?**
> - La réponse et l'extrait ne sont pas exposés dans le payload initial du tirage (`GET /session`), ce qui évite les fuites involontaires et garde la logique de correction dans le `domain` Java.
> - L'appel reste purement **read-only** et ultra-rapide (< 20 ms).

---

## 2. Détail des contrats d'API

### 2.1 `GET /api/sections` — Lister les sections (écran d'accueil)

**Réponse `200 OK`** :
```json
[
  {
    "id": "b6d9f1a0-...",
    "slug": "assurances-de-personnes",
    "title": "Assurances de personnes",
    "subtitle": "Santé, Prévoyance, Dépendance et Emprunteur",
    "pdfTitle": "Assurances de personnes",
    "pageCount": 16,
    "questionCount": 95,
    "sessionSize": 20
  }
]
```

---

### 2.2 `GET /api/sections/{slug}/session?size=20` — Tirer une session de 20 questions

- **Paramètre `size`** : optionnel, défaut `20`, borné entre `1` et `50`.
- **Erreurs** :
  - `404 Not Found` si le `slug` de section n'existe pas.

**Réponse `200 OK`** :
```json
{
  "section": {
    "slug": "assurance-automobile",
    "title": "Assurance automobile",
    "pdfTitle": "Assurance automobile",
    "pageCount": 13
  },
  "totalQuestions": 20,
  "questions": [
    {
      "id": "3c90e4b2-...",
      "code": "AUTO-017",
      "prompt": "À la Macif, quelle période sert de référence pour calculer le CRM appliqué à l'échéance du 1er avril ?",
      "type": "SINGLE_CHOICE",
      "difficulty": "TRAP",
      "subTheme": "Bonus-malus (CRM)",
      "choices": [
        { "id": "a1...", "label": "Du 1er avril N-1 au 31 mars N" },
        { "id": "b2...", "label": "L'année civile du 1er janvier au 31 décembre" },
        { "id": "c3...", "label": "Les 12 mois s'achevant 1 mois avant le 1er avril" },
        { "id": "d4...", "label": "Du 1er février N-1 au 31 janvier N" }
      ]
    }
  ]
}
```

> **Note** : les champs `correct`, `explanation`, `trapNote` et `sourceReference` ne sont volontairement **pas** présents dans cette réponse.

---

### 2.3 `POST /api/questions/{questionId}/validate` — Valider une réponse

**Requête** :
```json
{
  "selectedChoiceIds": ["b2..."]
}
```

**Erreurs** :
- `400 Bad Request` si `selectedChoiceIds` est vide, contient un `choiceId` étranger à la question, ou contient plusieurs choix sur une question `SINGLE_CHOICE`.
- `404 Not Found` si `questionId` n'existe pas.

**Réponse `200 OK`** :
```json
{
  "questionId": "3c90e4b2-...",
  "correct": true,
  "selectedChoiceIds": ["b2..."],
  "correctChoiceIds": ["b2..."],
  "explanation": "À la Macif, la période de référence retenue est l'année civile (du 1er janvier au 31 décembre) pour une application à l'échéance du 1er avril suivant.",
  "trapNote": "Piège classique : la règle générale dit « 12 mois s'achevant 2 mois avant l'échéance », ce qui mènerait au 31 janvier, mais la Macif retient l'année civile du 1er janvier au 31 décembre.",
  "source": {
    "pdfTitle": "Assurance automobile",
    "pdfPage": 5,
    "pdfPageCount": 13,
    "originRef": "J2, diapos 26–40 · J3, 32–53 et 65–78",
    "excerpt": "En règle générale, les 12 mois s'achèvent 2 mois avant l'échéance. À la Macif, l'année civile du 1er janvier au 31 décembre sert de référence pour une application à l'échéance du 1er avril suivant."
  }
}
```

---

### 2.4 `GET /api/quiz/feedback?score={score}&total={total}` — Obtenir le verdict humoristique

- **Paramètres** : `score` (`0 <= score <= total`), `total` (`>= 1`, typiquement `20`).
- **Erreurs** : `400 Bad Request` si `score < 0`, `total <= 0` ou `score > total`.

**Réponse `200 OK`** :
```json
{
  "score": 16,
  "total": 20,
  "percentage": 80,
  "tier": "FORMULE_PROTECTRICE",
  "badge": "Formule Protectrice",
  "title": "Solide ! Ton dossier passe sans dérogation.",
  "message": "Encore deux ou trois pièges à déjouer et tu peux viser le CRM 0,50 + réduction spéciale à 0,90 le jour du CAPA !"
}
```

---

## 3. Format standard des erreurs (`GlobalExceptionHandler`)

```json
{
  "code": "INVALID_ANSWER_SELECTION",
  "message": "Une seule réponse peut être sélectionnée pour cette question."
}
```

| Exception métier | Code HTTP | `code` |
| :--- | :---: | :--- |
| `SectionNotFoundException` | `404` | `SECTION_NOT_FOUND` |
| `QuestionNotFoundException` | `404` | `QUESTION_NOT_FOUND` |
| `InvalidAnswerSelectionException` | `400` | `INVALID_ANSWER_SELECTION` |
| Validation DTO (`@Valid`, paramètres invalides) | `400` | `VALIDATION_ERROR` |
