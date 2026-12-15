package com.revisions.app.domain.service;

import com.revisions.app.domain.exception.InvalidAnswerSelectionException;
import com.revisions.app.domain.model.quiz.ScoreFeedback;
import com.revisions.app.domain.model.quiz.ScoreTier;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ScoreFeedbackEvaluator {

	private record Punchline(String badge, String title, String message) {
	}

	private static final Map<ScoreTier, List<Punchline>> PUNCHLINES = Map.of(
			ScoreTier.BCT_ALERT, List.of(
					new Punchline(
							"🚨 Niveau D — Refus",
							"Même le BCT hésite à t'assurer !",
							"Pas de panique : on est en période de carence. Relis les extraits sur les pages indiquées et relance une série, ton CRM ne peut que descendre !"
					),
					new Punchline(
							"🚨 Alerte Sinistralité",
							"Dérogation de niveau D requise d'urgence !",
							"Le tarif vient de passer au CRM 3,50… Bonne nouvelle : ici tout est oublié à la fin de la session. Relance 20 questions pour remonter la pente !"
					)
			),
			ScoreTier.PROVISOIRE_CONTINGENCE, List.of(
					new Punchline(
							"⏳ Contrat provisoire",
							"Contingence de 30 jours renouvelable…",
							"Il manque encore quelques pièces justificatives dans ton dossier ! Quelques sessions de plus et tu sors du provisoire sans relance du SGD."
					),
					new Punchline(
							"⏳ Novice 0 (+50 %)",
							"Première année d'assurance : ça démarre doucement !",
							"Tu as déjà attrapé quelques bons réflexes, mais il reste encore des pièges à apprivoiser avant l'officialisation du contrat."
					)
			),
			ScoreTier.REGLE_PROPORTIONNELLE, List.of(
					new Punchline(
							"⚖️ Règle L.113-9",
							"Indemnité réduite en règle proportionnelle !",
							"Tu as les bases, mais quelques pièges te coûtent encore des points. Encore un petit effort pour passer en valeur à neuf sans vétusté."
					),
					new Punchline(
							"⚖️ Formule Économique",
							"Le socle RC est acquis, il faut étoffer les garanties !",
							"La moitié du chemin est faite. Repasse sur les seuils, délais et exceptions pour basculer en formule Élargie dès la prochaine session."
					)
			),
			ScoreTier.FORMULE_ELARGIE, List.of(
					new Punchline(
							"🛡️ Formule Élargie",
							"Garantie acquise, mais attention aux franchises !",
							"Bon niveau ! Tu maîtrises l'essentiel des supports, il ne reste qu'à verrouiller les seuils, délais et exceptions qui tombent le jour J."
					),
					new Punchline(
							"🛡️ NAB en progression",
							"Bientôt la franchise du premier sinistre !",
							"Très encourageant : tu déjoues déjà une bonne partie des pièges du CAPA. Encore une ou deux séries pour passer en Protectrice."
					)
			),
			ScoreTier.FORMULE_PROTECTRICE, List.of(
					new Punchline(
							"🏆 Formule Protectrice",
							"Solide ! Ton dossier passe sans dérogation.",
							"Très belle maîtrise des supports Macif ! Encore deux ou trois pièges à déjouer et tu vises le sans-faute au CAPA."
					),
					new Punchline(
							"🏆 Formule Confort",
							"Panne 0 km et véhicule de prêt inclus !",
							"Ton dossier est propre, argumenté et conforme. Le jour de l'examen, tu vas dérouler sereinement."
					)
			),
			ScoreTier.EXPERT_ACPR, List.of(
					new Punchline(
							"⭐ CRM 0,50 + RS 0,90",
							"Quasi parfait : l'ACPR t'applaudit !",
							"Impressionnant ! Tu connais les délais, les plafonds et les exceptions sur le bout des doigts. Juste un micro-piège pour rester humble."
					),
					new Punchline(
							"⭐ Contrôle Permanent OK",
							"Zéro anomalie dans CAP… ou presque !",
							"Un score de très haut vol : tu es clairement prêt pour le CAPA Macif."
					)
			),
			ScoreTier.SANS_FAUTE_CAPA, List.of(
					new Punchline(
							"👑 Major CAPA Macif",
							"20/20 ! Zéro franchise, zéro vétusté, 100 % validé !",
							"Sans-faute absolu ! Tu peux directement animer le prochain parcours d'intégration Macif (et réclamer la réduction spéciale maximale)."
					),
					new Punchline(
							"👑 Sans-faute absolu",
							"Officialisation immédiate sans aucune pièce manquante !",
							"Chapeau bas : même les pièges les plus retors des supports n'ont pas tenu face à toi. Le CAPA n'a qu'à bien se tenir !"
					)
			)
	);

	private final Random random;

	public ScoreFeedbackEvaluator() {
		this(new Random());
	}

	public ScoreFeedbackEvaluator(Random random) {
		this.random = random;
	}

	public ScoreFeedback evaluate(int score, int total) {
		if (total <= 0) {
			throw new InvalidAnswerSelectionException("Le nombre total de questions doit être supérieur à 0.");
		}
		if (score < 0 || score > total) {
			throw new InvalidAnswerSelectionException("Le score doit être compris entre 0 et " + total + ".");
		}
		int percentage = (int) Math.round((score * 100.0) / total);
		ScoreTier tier = resolveTier(score, total, percentage);
		List<Punchline> variants = PUNCHLINES.get(tier);
		Punchline chosen = variants.get(random.nextInt(variants.size()));
		return new ScoreFeedback(score, total, percentage, tier, chosen.badge(), chosen.title(), chosen.message());
	}

	private ScoreTier resolveTier(int score, int total, int percentage) {
		if (score == total) {
			return ScoreTier.SANS_FAUTE_CAPA;
		}
		if (percentage >= 90) {
			return ScoreTier.EXPERT_ACPR;
		}
		if (percentage >= 75) {
			return ScoreTier.FORMULE_PROTECTRICE;
		}
		if (percentage >= 60) {
			return ScoreTier.FORMULE_ELARGIE;
		}
		if (percentage >= 45) {
			return ScoreTier.REGLE_PROPORTIONNELLE;
		}
		if (percentage >= 25) {
			return ScoreTier.PROVISOIRE_CONTINGENCE;
		}
		return ScoreTier.BCT_ALERT;
	}
}
