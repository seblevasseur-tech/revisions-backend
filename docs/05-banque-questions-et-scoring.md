# Banque de Questions, Règles de Conception & Scoring Humoristique

---

## 1. Charte stricte de rédaction des QCM (CAPA Macif)

### 1.1 Source unique et vérifiable
- **Interdiction absolue d'importer des connaissances extérieures** : chaque question, chaque bonne réponse et chaque justification doivent être vérifiables mot pour mot dans le PDF de la section concernée.
- **Écarts internes aux supports** : certains PDF signalent explicitement des divergences entre les chapitres et les corrigés (ex. *Assurances de personnes p. 16*, *Assurance automobile p. 13* sur les 7 vs 8 pays de la carte internationale). Les questions ne doivent **jamais** piéger arbitrairement sur un chiffre contradictoire sans mentionner le contexte exact du PDF (ou peuvent au contraire tester la bonne compréhension de la règle / de l'écart signalé).

### 1.2 Typologie des questions et des pièges (`STANDARD` vs `TRAP`)
Pour simuler efficacement le niveau d'exigence du **CAPA Macif**, chaque section panache **~60 % de questions de maîtrise (`STANDARD`)** et **~40 % de questions piégeuses (`TRAP`)** construites selon 6 mécaniques éprouvées :

1. **Confusion de seuils ou délais proches** :
   - Ex. `5 jours ouvrés` (sinistre général) vs `2 jours ouvrés` (vol) vs `30 jours` (CatNat) ;
   - Ex. `10 jours ouvrables` (AR ACPR) vs `3 jours ouvrés` (engagement Macif) ;
   - Ex. `500 kg` (immatriculation remorque) vs `750 kg` (contrat spécifique remorque).
2. **Règle générale vs règle Macif / exception** :
   - Ex. prêt de guidon en deux-roues (la condition des 2 ans de permis de l'auto ne s'applique pas) ;
   - Ex. déménagement dans la même commune (motif écarté pour résilier l'auto) ;
   - Ex. `Macif Hospitalisation` non responsable (exclut Madelin, 100 % Santé et Mon soutien psy).
3. **Glissement de notion voisine** :
   - Ex. **Carence** vs **Franchise** ; **CRM déclaré** vs **CRM retenu** ; **Pièces principales** vs **Surface habitable** (cuisine / salle de bains) ; **Forfaitaire** vs **Indemnitaire**.
4. **Mises en situation concrètes et petits calculs issus du cours** :
   - Ex. règle proportionnelle `L113-9` (`× cotisation payée ÷ cotisation due`), calcul de cotisation fractionnée (`+1,1 %` / `+2,2 %`), cumul d'indemnités emprunteur indemnitaire (`0 €`) vs forfaitaire (`1 300 €`), vétusté appareils électriques (`1 % / mois`, max `70 %`), reprise du CRM à `0,80` au 1er juillet vs 1er novembre.
5. **Pièges d'exclusions et de cas limites** :
   - Ex. rupture conventionnelle exclue de l'option PEM ; vente à distance exclut la RC auto obligatoire de la renonciation (alors que le démarchage à domicile l'inclut !) ; suicide 1re année couvert jusqu'à `120 000 €` pour la résidence principale en emprunteur.
6. **Choix multiples (`MULTIPLE_CHOICE`, ~15 à 20 % des questions)** :
   - Questions où **2 ou 3 propositions sont exactes** (ex. « Quelles situations permettent une exonération du forfait hospitalier selon le support ? »), clairement signalées à l'écran par le badge **« Plusieurs réponses attendues »**.

### 1.3 Qualité des distracteurs (mauvaises réponses)
- **4 propositions par question** (`A`, `B`, `C`, `D`), de longueur et de ton homogènes (pas de bonne réponse systématiquement plus longue ou plus détaillée que les autres).
- Distracteurs plausibles tirés d'autres règles du même PDF (jamais farfelus ou évidents à éliminer).
- Aucune formule paresseuse du type *« Toutes les réponses ci-dessus »* ou *« Aucune des réponses »*.

---

## 2. Répartition cible par PDF (Couverture exhaustive de toutes les pages)

| Fichier JSON (`src/main/resources/data/`) | Section | Pages couvertes | Volume cible |
| :--- | :--- | :---: | :---: |
| `01-assurances-de-personnes.json` | Assurances de personnes | p. 02 à 16 (Santé, Prévoyance, Dépendance, Emprunteur, Repères) | **95 – 100** |
| `02-macif-habitation.json` | Macif Habitation | p. 01 à 09 (Qualité occupant, surfaces, biens, garanties, RC, options, sinistre, indemnisation) | **60 – 70** |
| `03-deux-roues-et-voiturette.json` | Assurance deux-roues et voiturette | p. 02 à 10 (Carte grise, permis, usages, CRM/noviciat, formules, franchises, indemnisation, prêt, suivi) | **65 – 75** |
| `04-assurance-automobile.json` | Assurance automobile | p. 02 à 13 (RC, dommages, conducteurs, CRM, NAB/RS, reprise, permis, outils, habitat mobile, offres, assistance, RI/FVA) | **90 – 100** |
| `05-vie-du-societaire-contrat-comptabilite.json` | Vie du sociétaire, contrat et comptabilité | p. 02 à 11 (Formation, risque, sinistre, impayé, résiliation, traitement Macif, événements de vie, provisoire, Hamon, compta) | **70 – 80** |
| `06-assurance-et-relation-client.json` | Assurance et relation client | p. 02 à 12 (Mécanismes, garanties, distribution/ACPR/ORIAS, conseil, téléphone, renonciation, secret, RGPD, contrôle permanent, réclamation, médiation) | **80 – 90** |

> Chaque page de contenu d'un PDF doit être couverte par au moins **5 à 8 questions** afin qu'aucun chapitre ne soit laissé dans l'angle mort.

---

## 3. Format JSON des fichiers de seed

```json
{
  "slug": "macif-habitation",
  "title": "Macif Habitation",
  "subtitle": "Logement, surfaces, biens, garanties, RC, sinistre et indemnisation",
  "pdfTitle": "Macif Habitation",
  "pageCount": 9,
  "displayOrder": 2,
  "defaultSessionSize": 20,
  "questions": [
    {
      "code": "MRH-001",
      "subTheme": "Pièces, surfaces et dépendances",
      "type": "SINGLE_CHOICE",
      "difficulty": "TRAP",
      "prompt": "Une maison comporte une cuisine de 14 m² et une salle de bains de 8 m². Comment sont-elles traitées dans la description du risque ?",
      "choices": [
        { "key": "A", "label": "Elles comptent dans les pièces principales et dans la surface habitable", "correct": false },
        { "key": "B", "label": "Elles sont exclues des pièces principales, mais peuvent entrer dans la surface habitable", "correct": true },
        { "key": "C", "label": "Elles sont exclues à la fois des pièces principales et de la surface habitable", "correct": false },
        { "key": "D", "label": "Elles comptent dans la surface totale des annexes", "correct": false }
      ],
      "explanation": "La cuisine et la salle de bains ne sont jamais comptées comme pièces principales, mais elles peuvent entrer dans le calcul de la surface habitable (sous réserve d'une hauteur ≥ 1,80 m).",
      "trapNote": "Piège fréquent entre les deux modes de calcul qui coexistent dans un même dossier.",
      "sourcePdfPage": 3,
      "sourceOriginRef": "J1, diapos 20–22, 42 et 96 · J2, 35–38, 45–56 et 106–107",
      "sourceExcerpt": "La cuisine et la salle de bains peuvent y entrer [dans la surface habitable], même si elles sont exclues du décompte des pièces principales."
    }
  ]
}
```

---

## 4. Barème de score humoristique (Session de 20 questions)

Le feedback final est calculé selon le pourcentage de bonnes réponses (adapté pour 20 questions), sur un ton complice inspiré de l'univers assurance & Macif :

| Palier (`ScoreTier`) | Score / 20 | Badge | Titre humoristique | Message affiché |
| :--- | :---: | :--- | :--- | :--- |
| `BCT_ALERT` | **0 – 4** | 🚨 Niveau D — Refus | **Même le BCT hésite à t'assurer !** | Pas de panique : on est en période de carence. Relis les extraits sur les pages indiquées et relance une série, ton CRM ne peut que descendre ! |
| `PROVISOIRE_CONTINGENCE` | **5 – 8** | ⏳ Contrat provisoire | **Contingence de 30 jours renouvelable…** | Il manque encore quelques pièces justificatives dans ton dossier ! Quelques sessions de plus et tu sors du provisoire sans relance du SGD. |
| `REGLE_PROPORTIONNELLE` | **9 – 11** | ⚖️ Règle L.113-9 | **Indemnité réduite en règle proportionnelle !** | Tu as les bases, mais quelques pièges te coûtent encore des points. Encore un petit effort pour passer en valeur à neuf sans vétusté. |
| `FORMULE_ELARGIE` | **12 – 14** | 🛡️ Formule Élargie | **Garantie acquise, mais attention aux franchises !** | Bon niveau ! Tu maîtrises l'essentiel des supports, il ne reste qu'à verrouiller les seuils, délais et exceptions qui tombent le jour J. |
| `FORMULE_PROTECTRICE` | **15 – 17** | 🏆 Formule Protectrice | **Solide ! Ton dossier passe sans dérogation.** | Très belle maîtrise des supports Macif ! Encore deux ou trois pièges à déjouer et tu vises le sans-faute au CAPA. |
| `EXPERT_ACPR` | **18 – 19** | ⭐ CRM 0,50 + RS 0,90 | **Quasi parfait : l'ACPR t'applaudit !** | Impressionnant ! Tu connais les délais, les plafonds et les exceptions sur le bout des doigts. Juste un micro-piège pour rester humble. |
| `SANS_FAUTE_CAPA` | **20 / 20** | 👑 Major CAPA Macif | **20/20 ! Zéro franchise, zéro vétusté, 100 % validé !** | Sans-faute absolu ! Tu peux directement animer le prochain parcours d'intégration Macif (et réclamer la réduction spéciale maximale). |

> **Variété** : chaque palier pourra comporter 2 à 3 variantes de punchlines tirées aléatoirement pour garder l'expérience fun même après plusieurs sessions.
