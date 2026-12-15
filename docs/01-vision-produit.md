# Vision Produit — Révisions QCM CAPA Macif

> **Statut** : Vision consolidée — **application mobile-first** (smartphone `360px–430px` prioritaire), **sans compte ni persistance de session**.

---

## 1. Pitch

Application web **mobile-first** dédiée à la préparation de l'examen **CAPA Macif (CAPA 2 IAS / Parcours d'intégration Macif)** sous forme de **QCM interactifs** construits **exclusivement** à partir des supports PDF fournis :

1. **Choisir une section thématique (= 1 PDF)** :
   - L'écran d'accueil présente la liste des **6 sections**, chacune correspondant à l'un des 6 PDF de synthèse du parcours Macif.
   - Chaque carte affiche le titre, les thèmes couverts, le nombre de pages du PDF et le volume de questions disponibles dans la banque.
2. **S'entraîner sur une session de 20 questions aléatoires** :
   - À la sélection d'une section, **20 questions distinctes** sont tirées aléatoirement dans le lot de la section (50 à 100 questions par PDF selon la densité du support).
   - L'ordre des choix multiples est également mélangé à chaque tirage pour éviter la mémorisation visuelle de la position de la bonne réponse.
   - Les réponses sont sélectionnables facilement au pouce (grandes zones tactiles), suivies d'un bouton **Valider**.
3. **Apprendre immédiatement grâce à la justification sourcée** :
   - Dès la validation, l'application affiche clairement la/les **bonne(s) réponse(s)**, indique si l'utilisateur a réussi ou est tombé dans un piège, puis affiche :
     - **L'extrait fidèle du PDF** qui justifie la réponse (et l'explication du piège le cas échéant) ;
     - **Le numéro de page exact dans le PDF** (ex. `Page 06 / 13`) ainsi que le renvoi aux supports stagiaires d'origine (ex. `J3, diapos 75–78`).
4. **Terminer avec un score humoristique — puis tout oublier** :
   - À l'issue des **20 questions**, un écran de résultat affiche la note (`X / 20`), un **message humoristique** calibré sur le score (clin d'œil assurance / CAPA Macif) et un récapitulatif éphémère en mémoire des questions de la session.
   - **Aucune persistance** : ni compte utilisateur, ni base d'historique, ni statistiques sauvegardées. Une fois la session quittée ou relancée, tout est oublié.

---

## 2. Inventaire des 6 sections (1 PDF = 1 section)

| # | Slug | Titre de la section | Support source | Pages PDF | Cible banque QCM |
| :-: | :--- | :--- | :--- | :-: | :-: |
| 1 | `assurances-de-personnes` | **Assurances de personnes** | Synthèse NT 10.1 à NT 10.4 (Santé, Prévoyance, Dépendance, Emprunteur) | 16 | **90 – 100** |
| 2 | `macif-habitation` | **Macif Habitation** | Synthèse NT 09 J1 + J2 (Logement, biens, garanties, RC, sinistre, indemnisation) | 9 | **60 – 70** |
| 3 | `deux-roues-et-voiturette` | **Assurance deux-roues et voiturette** | Synthèse NT 08 et NT 08 bis (2R J1–J2, Voiturette) | 10 | **65 – 75** |
| 4 | `assurance-automobile` | **Assurance automobile** | Synthèse Auto J1 à J6 (RC, garanties, CRM, noviciat, reprise, outils, offres, FVA) | 13 | **90 – 100** |
| 5 | `vie-du-societaire-contrat-comptabilite` | **Vie du sociétaire, contrat et comptabilité** | Synthèse NT 06 J1 à J3 (Droit du contrat, impayé, résiliation, événements de vie, Hamon, compta) | 11 | **70 – 80** |
| 6 | `assurance-et-relation-client` | **Assurance et relation client** | Synthèse Parcours CAPA 2 IAS J1 à J5 + Contrôle Permanent 2027 | 12 | **75 – 85** |

> **Total cible** : entre **450 et 510 questions** soigneusement rédigées, vérifiées et piégeuses, couvrant l'ensemble des 71 pages de synthèse.

---

## 3. Principes fondamentaux (Règles non négociables)

1. **Exclusivité absolue des sources** : 100 % des questions, réponses, chiffres, délais, sigles et extraits proviennent **uniquement** des 6 PDF fournis. Aucune règle externe (même vraie en droit français) ne doit être inventée si elle ne figure pas dans les PDF.
2. **Qualité pédagogique & pièges réalistes** : privilégier les questions de réflexion, mises en situation chiffrées issues du cours, distinctions subtiles (ex. carence vs franchise, CRM déclaré vs retenu, ACPR vs engagement Macif, exception vs règle générale) plutôt que du simple par cœur évident.
3. **Zéro persistance utilisateur** : aucune authentification, aucun stockage de scores, aucune donnée personnelle collectée.
4. **Zéro bucket d'images** : interface purement typographique, icônes SVG légères et badges CSS — aucun stockage objet externe requis.
5. **Ergonomie smartphone-first** : une session complète de 20 questions doit pouvoir se faire à une main sur téléphone, rapidement et sans friction.

---

## 4. Découpage en phases (Roadmap)

### Phase 1 — Spécifications & Banque de questions sourcée *(en cours)*
- Rédaction et validation des fichiers `.md` d'architecture (backend & frontend).
- Conception et validation des 6 fichiers JSON de banque de questions (`src/main/resources/data/*.json`) avec 60 à 100 questions par PDF, extraits fidèles et numéros de pages exacts.

### Phase 2 — Socle Backend Hexagonal & Seeding PostgreSQL
- Modèle `domain` pur Java (`Section`, `Question`, `AnswerChoice`, `SourceReference`, `ScoreFeedback`).
- Seeder idempotent chargeant les 6 sections et leurs banques de questions dans PostgreSQL au démarrage.
- Endpoints REST stateless : liste des sections, tirage aléatoire de 20 questions, validation d'une réponse, calcul du feedback humoristique final.
- Tests unitaires (`domain` / `application`) et tests d'intégration API.

### Phase 3 — Interface Frontend Angular 18 Mobile-First
- Écran d'accueil : cartes des 6 sections avec compteurs de questions et badge thématique.
- Écran de quiz : progression `X / 20`, choix tactiles larges, bouton **Valider**, panneau de correction avec extrait du PDF et référence de page, bouton **Question suivante**.
- Écran de fin de session : score sur 20, verdict humoristique illustré, revue éphémère des erreurs de la session, relance d'une nouvelle session aléatoire.
- Déploiement continu sur Railway (`revisions-backend` + `revisions-frontend`).

### Phase 4 — Enrichissements éventuels *(optionnels, à la demande)*
- Mode « Examen blanc transversal » (20 questions tirées aléatoirement parmi les 6 PDF réunis).
- Filtre de difficulté (Standard / Pièges uniquement) au lancement d'une session.

---

## 5. Hors périmètre explicite

- **Pas de comptes utilisateurs** (inscription, connexion, rôles, profils).
- **Pas d'historique de sessions ni de statistiques sauvegardées** en base ou en localStorage.
- **Pas de bucket S3 / pas d'hébergement d'images ou de PDF**.
- **Pas d'appel IA / LLM à l'exécution** : toutes les questions, réponses et justifications sont conçues en amont, vérifiées et servies de façon déterministe (0 € coût variable).
- **Pas de contenu extérieur** aux PDF fournis pour le CAPA Macif.
