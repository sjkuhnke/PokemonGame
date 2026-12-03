package ai;

import pokemon.*;
import pokemon.Field.Effect;
import util.Perf;

/**
 * Turns a {@link SimState} into a signed "roughly HP-points" value from the AI's perspective (100 is about one full
 * healthy mon). Called once per branch inside {@link MatrixBuilder#buildMatrix} and, restricted to the AI's own moves,
 * inside {@link ActionGen#deadTurn}.
 * <p>
 * The value is a weighted sum of terms, each weighted by {@link EvalWeights}: material (HP and alive mons, priced by
 * {@link MonWeights}), the active matchup (escape-capped, see {@link #matchupTerm}), hazards, bench status, field effects
 * (weather, screens), tempo, forced turns, charging attacks, pending recovery/restrictions/Future Sight damage, and sleep
 * (asleep or drowsy active mon, see {@link #sleepCost}).
 * <p>
 * Deliberate simplifications:
 * <ul>
 * <li>{@code hazardPain} scales {@code calcHazardTeamValue} (which values one layer) by {@link #hazardLayerScale}
 * (Spikes 1 : 1.33 : 2, Toxic Spikes 1 : 1.67).</li>
 * <li>{@code benchStatusValue} uses flat per-status points instead of a move-specific score, since "any bench mon against
 * an unknown future opponent" has no incoming move to score against. Natural Cure mons are skipped.</li>
 * <li>{@code tempo} and {@code forcedTurnPenalty} use flat constants rather than move-specific recharge/lock durations.</li>
 * </ul>
 */
public final class Evaluator {
	static final double WIN = 1000;
	static final double ALIVE_BONUS = 20;

	/**
	 * Matchup credit is capped by what the foe can escape to: when I am winning the active duel, the foe can switch to its best
	 * answer on the bench at the price of the free hit it takes, so the credit is at most (that answer's edge against my active)
	 * + this cost. Without the cap the evaluator books "I kill the foe's active before it acts" (about +90) as an asset that no
	 * real opponent leaves standing, and a real KO (material for the dead mon, but the credit resets against the replacement)
	 * scores no better than a chip that leaves the credit in place. Eval points (same scale as matchupScore, about -90..+90).
	 */
	static double ESCAPE_COST = 30;
	/** A wounded bench mon is a worse answer: its edge is worsened by this many points per missing fraction of its HP. */
	static double HURT_ANSWER_PENALTY = 60;
	/** A hit that would be lethal but is endured (Sturdy / Focus Sash at full HP, False Swipe) counts as at most this fraction of the target's HP in the matchup: it takes a second hit. */
	static double ENDURE_FRAC = 0.5;
	/** Fraction of a telegraphed charge that still lands: the foe can switch, Protect, or KO the charger first. */
	static double CHARGE_HOLD = 0.75;

	// ---- delayed effects (Yawn, sleep, Future Sight): see sleepCost and pendingDelayedDamage ----

	/** Master switch for the sleep term (0 disables it, for A/B self-play). Not a style weight: EvalWeights has no field for it. */
	static double W_SLEEP = 1.0;
	/**
	 * true: a lost turn is priced from the position's own exchange (see {@link #sleepCost(SideState, SideState, double[], double[], Field)}).
	 * false: the flat {@link #SLEEP_TURN_VALUE} per turn, as before. For A/B self-play.
	 */
	static boolean EXCHANGE_SLEEP = true;
	/**
	 * true: {@link #matchupOf} gives {@code matchupScore} the knockout chances from the damage ranges ({@code accuracy x koProb}),
	 * so a hit that takes 91% of a mon's HP is not read as a 91% chance to die. false: the damage fractions double as the chances,
	 * as before. For A/B self-play; flip it only between battles ({@code SimCache.clear()}): the edge table holds values computed with it.
	 */
	static boolean KO_AWARE_MATCHUP = true;
	/** Flat eval points for one turn the active mon loses to sleep (a free hit for the other side is worth about a quarter of a mon). Used when there is no foe to exchange with, or with {@link #EXCHANGE_SLEEP} off. */
	static double SLEEP_TURN_VALUE = 25;
	/** Expected turns lost to a sleep (the engine rolls 1-3). Used instead of the real counter: the counter is hidden information, and the simulator only draws one sample of it. */
	static double SLEEP_MEAN_TURNS = 2.0;
	/** Fraction of a sleep's value that is kept: the sleeper can switch out (the bench mon stays asleep, but the hit is dodged). */
	static double SLEEP_HOLD = 0.7;
	/** A DROWSY mon falls asleep at the end of its NEXT turn, after it has acted once and had a chance to switch: this fraction of a full sleep is credited. */
	static double DROWSY_LAND = 0.8;
	/** Sleep Talk keeps a sleeping mon acting about half the time. */
	static double SLEEP_TALK_FACTOR = 0.5;
	/** Fraction of a pending Future Sight hit that is booked: the target can switch to a resistor or an immune mon before it lands. */
	static double FUTURE_SIGHT_HOLD = 0.75;

	// ---- HP buffer: the AI's own HP beyond what the foe can take from it in the next few turns is worth less (see hpBufferDiscount) ----

	/** Weight of the HP-buffer term. 0 = off (the default), 1 = on. Not a style weight, so self-play can A/B it. */
	static double W_BUFFER = 0.0;
	/** Fraction of an excess HP point's material value that is removed (not 1.0: the HP still matters for later matchups). */
	static double BUFFER_DISCOUNT = 0.75;
	/** How many foe attacks' worth of damage the active mon is assumed to need to absorb. */
	static double BUFFER_TURNS = 1.5;
	/** Margin on the foe's expected damage when sizing the HP the active mon needs. */
	static double BUFFER_SAFETY = 1.25;
	/** Fraction of max HP that is always counted as needed (crits, rolls, secondary effects, a foe that switches to something stronger). */
	static double BUFFER_FLOOR = 0.10;

	private Evaluator() {}

	/** Eval with explicit mon weights and no escape cap (the matchup term is the live matchup). Used where no {@link MonWeights} context exists, e.g. lead selection. */
	public static double eval(SimState s, EvalWeights style, double[] aiWeights, double[] playerWeights) {
		return evalCore(s, style, aiWeights, playerWeights, null);
	}

	/** Eval with the decision's {@link MonWeights}: mon weights plus the escape-capped matchup (see {@link #ESCAPE_COST}). */
	public static double eval(SimState s, EvalWeights style, MonWeights w) {
		long t0 = Perf.start();
		try {
			return evalCore(s, style, w.ai, w.player, w);
		} finally {
			Perf.stop(Perf.EVAL, t0);
		}
	}

	private static double evalCore(SimState s, EvalWeights style, double[] aiWeights, double[] playerWeights, MonWeights ctx) {
		if (s.player.shell.wiped()) return WIN;
		if (s.ai.shell.wiped()) return -WIN;

		double v = style.wMaterial * (material(s.ai, aiWeights) - material(s.player, playerWeights));
		v += style.wMatchup * matchupTerm(s, ctx);
		v += style.wHazard * (hazardPain(s.player, s.field) - hazardPain(s.ai, s.field));
		v += style.wStatus * (benchStatusValue(s.player, s.field) - benchStatusValue(s.ai, s.field));
		v += style.wField * fieldValue(s);
		v += style.wTempo * tempo(s);
		v += forcedTurnPenalty(s);
		v += chargeCredit(s.ai, s.player, s.field, playerWeights) - chargeCredit(s.player, s.ai, s.field, aiWeights);
		v += style.wPending * pendingValue(s, aiWeights, playerWeights);
		if (W_SLEEP != 0) v += W_SLEEP * (sleepCost(s.player, s.ai, playerWeights, aiWeights, s.field) - sleepCost(s.ai, s.player, aiWeights, playerWeights, s.field));
		if (W_BUFFER != 0) v -= W_BUFFER * hpBufferDiscount(s.ai, s.player, s.field, aiWeights);
		return v;
	}

	/**
	 * Material the side's ACTIVE mon loses to {@link #W_BUFFER}'s idea that HP is only worth what it buys against the foe's
	 * damage. {@code material} counts every HP point at full price, so a heal at 50% HP is worth +50 whether or not the foe can
	 * hurt the mon, and the escape-capped matchup term (built on full-HP duels) cannot say otherwise. The HP the mon needs is
	 * {@code BUFFER_FLOOR + BUFFER_TURNS * foeHit * BUFFER_SAFETY} (fraction of max HP, capped at 1), where foeHit is the foe's best
	 * expected hit; HP above that is excess and is discounted by {@link #BUFFER_DISCOUNT}.
	 * <p>
	 * Deliberately independent of the foe's HP and of who is faster, and applied to the AI's own mon only: an earlier version sized
	 * the need from how fast the AI wins the duel and discounted both sides, which taxed progress (damaging the foe shortened the
	 * race, lowered the need, and discounted the AI's HP; discounting the foe's HP cancelled the credit for removing it). The
	 * foe's HP is the work the AI has left, not a buffer. Limitation: the foe's side gets no such discount, so a foe's pointless
	 * heal is still priced at full material. Returns eval points (positive = value taken off the AI).
	 */
	public static double hpBufferDiscount(SideState mine, SideState theirs, Field field, double[] myWeights) {
		Pokemon a = mine.active(), f = theirs.active();
		if (a == null || f == null || a.isFainted() || f.isFainted()) return 0;
		int aMax = a.getStat(0);
		double hpFrac = a.currentHP * 1.0 / aMax;
		double takenFrac;
		try (SimContext.Scope sc = SimContext.enter(SimPolicy.DEFAULT)) {
			DamageRange taken = bestRange(f, a, field);
			takenFrac = taken == null ? 0 : taken.expectedCapped(aMax) * 1.0 / aMax;
		}
		double needed = Math.min(1.0, BUFFER_FLOOR + BUFFER_TURNS * takenFrac * BUFFER_SAFETY);
		double excess = Math.max(0, hpFrac - needed);
		int idx = mine.shell.indexOf(a);
		double w = (myWeights != null && idx >= 0 && idx < myWeights.length) ? myWeights[idx] : 1.0;
		return 100.0 * w * excess * BUFFER_DISCOUNT;
	}

	/** Names of the {@link #breakdown} terms, in order. */
	static final String[] TERMS = { "material", "matchup", "hazard", "status", "field", "tempo", "forced", "charge", "pending", "sleep", "buffer" };

	/**
	 * {@link #eval(SimState, EvalWeights, MonWeights)} split into its weighted terms (same order as {@link #TERMS}); the
	 * entries sum to the eval. For diagnosis only: a terminal state puts +-{@link #WIN} in slot 0. A test compares the sum
	 * with eval, so a term added to evalCore and forgotten here is caught.
	 */
	static double[] breakdown(SimState s, EvalWeights style, MonWeights w) {
		double[] t = new double[TERMS.length];
		if (s.player.shell.wiped()) { t[0] = WIN; return t; }
		if (s.ai.shell.wiped()) { t[0] = -WIN; return t; }
		double[] aw = w.ai, pw = w.player;
		t[0] = style.wMaterial * (material(s.ai, aw) - material(s.player, pw));
		t[1] = style.wMatchup * matchupTerm(s, w);
		t[2] = style.wHazard * (hazardPain(s.player, s.field) - hazardPain(s.ai, s.field));
		t[3] = style.wStatus * (benchStatusValue(s.player, s.field) - benchStatusValue(s.ai, s.field));
		t[4] = style.wField * fieldValue(s);
		t[5] = style.wTempo * tempo(s);
		t[6] = forcedTurnPenalty(s);
		t[7] = chargeCredit(s.ai, s.player, s.field, pw) - chargeCredit(s.player, s.ai, s.field, aw);
		t[8] = style.wPending * pendingValue(s, aw, pw);
		t[9] = W_SLEEP != 0 ? W_SLEEP * (sleepCost(s.player, s.ai, pw, aw, s.field) - sleepCost(s.ai, s.player, aw, pw, s.field)) : 0;
		t[10] = W_BUFFER != 0 ? -W_BUFFER * hpBufferDiscount(s.ai, s.player, s.field, aw) : 0;
		return t;
	}

	/** material(side) = sum over alive mons of 100 * hpFrac * monWeight, plus {@link #ALIVE_BONUS} per alive mon. */
	public static double material(SideState side, double[] weights) {
		Pokemon[] team = side.bench();
		double total = 0;
		int alive = 0;
		for (int i = 0; i < team.length; i++) {
			Pokemon p = team[i];
			if (p == null || p.isFainted()) continue;
			double hpFrac = p.currentHP * 1.0 / p.getStat(0);
			double w = (weights != null && i < weights.length) ? weights[i] : 1.0;
			total += 100.0 * hpFrac * w;
			alive++;
		}
		return total + ALIVE_BONUS * alive;
	}

	/**
	 * The live active-vs-active matchup (current HP, stages, status): each side's best move as an expected-damage fraction
	 * of the foe's current HP (expected damage capped at the HP, not just the max roll), fed into the mon's
	 * {@code matchupScore} formula together with who is faster.
	 */
	public static double activeMatchup(SimState s) {
		Pokemon aiMon = s.ai.active(), plMon = s.player.active();
		if (aiMon == null || plMon == null || aiMon.isFainted() || plMon.isFainted()) return 0;

		DamageRange myR, foeR;
		try (SimContext.Scope sc = SimContext.enter(SimPolicy.DEFAULT)) {
			myR = bestRange(aiMon, plMon, s.field);
			foeR = bestRange(plMon, aiMon, s.field);
		}
		boolean iAmFaster = aiMon.getFaster(plMon, 0, 0, s.field) == aiMon;
		return matchupOf(aiMon, myR, plMon, foeR, iAmFaster);
	}

	/**
	 * Chance one use of the attacker's best move knocks out a defender with {@code hp} HP: accuracy x {@code koProb} (which has the
	 * crit mixture and Sturdy / Focus Sash in it but not accuracy). 0 for a null range.
	 */
	static double koChance(DamageRange r, double hp) {
		if (r == null || hp <= 0) return 0;
		return Math.min(1.0, r.accuracy * r.koProb(hp));
	}

	/**
	 * THE 1v1 matchup score, from {@code me}'s side: {@code me}'s best range against {@code foe} and {@code foe}'s against {@code me},
	 * at both mons' CURRENT HP, and who moves first. {@code Evaluator.activeMatchup} (the leaf of every matrix cell),
	 * {@code SwitchInScorer} (the static replacement scorer) and {@code MonWeights.duel} (the edge table) all call this, so a mon is
	 * scored one way everywhere. Damage fractions feed the chip and exposure terms; the knockout chances ({@link #koChance}) feed
	 * the kill and death terms, which is the same split the matrix's branches use. Either range may be null (nothing lands).
	 */
	static double matchupOf(Pokemon me, DamageRange myR, Pokemon foe, DamageRange foeR, boolean iAmFaster) {
		double myFrac = fracOf(myR, foe.currentHP);
		double foeFrac = fracOf(foeR, me.currentHP);
		if (!KO_AWARE_MATCHUP) return me.matchupScore((int) Math.round(myFrac * 100), foeFrac * 100, iAmFaster);
		return me.matchupScore(myFrac, koChance(myR, foe.currentHP), foeFrac, koChance(foeR, me.currentHP), iAmFaster);
	}

	/**
	 * Debug only: the inputs {@link #activeMatchup} feeds to {@code matchupScore}, as {my best expected hit as a percent of the
	 * foe's current HP, the foe's as a percent of mine, 1 if the AI acts first else 0, my knockout chance in percent, the foe's in
	 * percent}. Null when there is no live matchup.
	 */
	static double[] matchupInputs(SimState s) {
		Pokemon aiMon = s.ai.active(), plMon = s.player.active();
		if (aiMon == null || plMon == null || aiMon.isFainted() || plMon.isFainted()) return null;
		DamageRange myR, foeR;
		try (SimContext.Scope sc = SimContext.enter(SimPolicy.DEFAULT)) {
			myR = bestRange(aiMon, plMon, s.field);
			foeR = bestRange(plMon, aiMon, s.field);
		}
		boolean iAmFaster = aiMon.getFaster(plMon, 0, 0, s.field) == aiMon;
		return new double[] { 100 * fracOf(myR, plMon.currentHP), 100 * fracOf(foeR, aiMon.currentHP), iAmFaster ? 1 : 0,
				100 * koChance(myR, plMon.currentHP), 100 * koChance(foeR, aiMon.currentHP) };
	}

	/** The attacker's best expected hit on {@code defender} as a fraction of the defender's max HP (capped at its current HP). Caller holds a SimContext scope. */
	private static double hitFracOfMax(Pokemon attacker, Pokemon defender, Field field) {
		DamageRange r = bestRange(attacker, defender, field);
		return r == null ? 0 : r.expectedCapped(defender.currentHP) / (double) defender.getStat(0);
	}

	private static double weightOf(double[] w, int i) {
		return (w != null && i >= 0 && i < w.length) ? w[i] : 1.0;
	}

	/**
	 * The matchup term of eval: {@link #activeMatchup} (live: current HP, stages, status), capped at the foe's best escape:
	 * min(live, min over the foe's alive bench of (the AI active's full-HP edge against that mon * 90, worsened for a wounded mon)
	 * + {@link #ESCAPE_COST}). The cap applies at every sign of live, so the term is monotone in the live matchup: a slightly
	 * winning duel is never scored below a losing one. With no context, or no foe bench, it is the live matchup. The AI's own escape
	 * from a bad matchup is deliberately not credited (it keeps the pressure to switch out of one).
	 */
	public static double matchupTerm(SimState s, MonWeights ctx) {
		double live = activeMatchup(s);
		if (ctx == null || ctx.edge == null) return live;
		Pokemon aiMon = s.ai.active(), plMon = s.player.active();
		if (aiMon == null || plMon == null) return live;
		int ai = s.ai.shell.indexOf(aiMon), pl = s.player.shell.indexOf(plMon);
		if (ai < 0 || pl < 0 || ai >= ctx.edge.length) return live;
		double best = Double.POSITIVE_INFINITY;
		Pokemon[] foeTeam = s.player.bench();
		for (int j = 0; j < foeTeam.length && j < ctx.edge[ai].length; j++) {
			Pokemon p = foeTeam[j];
			if (j == pl || p == null || p.isFainted()) continue;
			double hpFrac = p.currentHP * 1.0 / p.getStat(0);
			best = Math.min(best, ctx.edge[ai][j] * 90 + (1 - hpFrac) * HURT_ANSWER_PENALTY);
		}
		if (best == Double.POSITIVE_INFINITY) return live; // the foe has nothing to escape to
		return Math.min(live, best + ESCAPE_COST);
	}

	/** Attacker's best valid move against defender, ranked by expected-capped damage. Null if nothing lands. Cached by {@link SimCache}. */
	static DamageRange bestRange(Pokemon attacker, Pokemon defender, Field field) {
		return SimCache.bestRange(attacker, defender, field);
	}

	/** The uncached computation ({@link SimCache} and {@code MonWeights.duel} call this). */
	static DamageRange bestRangeRaw(Pokemon attacker, Pokemon defender, Field field) {
		DamageRange best = null;
		double bestScore = -1;
		for (Move m : ActionGen.effectiveMoves(attacker)) {
			DamageRange r = attacker.calcRange(defender, m, true, field);
			if (!r.usable || r.immune) continue;
			double score = r.expectedCapped(defender.currentHP);
			if (score > bestScore) {
				bestScore = score;
				best = r;
			}
		}
		return best;
	}

	static double fracOf(DamageRange r, double hp) {
		if (r == null || hp <= 0) return 0;
		double f = Math.min(1.0, r.expectedCapped(hp) / hp);
		// A lethal hit that is endured (Focus Sash / Sturdy at full HP, False Swipe) is not a KO: expectedCapped stops it at hp - 1,
		// which would read as ~100%. Count it as needing a second hit. Chip that removes the full-HP condition restores the credit.
		if (r.endures(hp) && Math.max(r.max, r.avg * r.hits) >= hp) f = Math.min(f, ENDURE_FRAC);
		return f;
	}

	/** hazardPain(side) = sum over active hazard effects on the side's own field of calcHazardTeamValue, scaled by layers. */
	public static double hazardPain(SideState side, Field field) {
		Pokemon anchor = side.active();
		if (anchor == null) return 0;
		double total = 0;
		for (Field.FieldEffect fe : side.shell.getFieldEffectList()) {
			Move hazardMove = anchor.hazardMoveForEffect(fe.effect);
			if (hazardMove == null) continue;
			total += anchor.calcHazardTeamValue(hazardMove, side.shell, field) * hazardLayerScale(hazardMove, fe.layers);
		}
		return total;
	}

	/**
	 * calcHazardTeamValue values ONE layer. Spikes deal 1/8, 1/6, 1/4 of max HP for 1, 2, 3 layers (relative
	 * 1 : 1.33 : 2); Toxic Spikes poison at 1 layer and badly poison at 2 (relative 1 : 1.67, matching statusPenalty's
	 * 15 : 25). Everything else is single-layer.
	 */
	public static double hazardLayerScale(Move hazardMove, int layers) {
		int n = Math.max(1, layers);
		if (hazardMove == Move.SPIKES) return n >= 3 ? 2.0 : n == 2 ? 4.0 / 3.0 : 1.0;
		if (hazardMove == Move.TOXIC_SPIKES) return n >= 2 ? 5.0 / 3.0 : 1.0;
		return 1.0;
	}

	/** benchStatusValue = sum over alive BENCH mons (the active is covered by the matchup) of status penalty * hpFrac. */
	public static double benchStatusValue(SideState side, Field field) {
		Pokemon active = side.active();
		double total = 0;
		for (Pokemon p : side.bench()) {
			if (p == null || p.isFainted() || p == active) continue;
			if (p.getAbility(field) == Ability.NATURAL_CURE) continue; // cured on switch-in, so the status costs nothing
			double hpFrac = p.currentHP * 1.0 / p.getStat(0);
			total += statusPenalty(p.status) * hpFrac;
		}
		return total;
	}

	/** Flat per-status points (see the class doc for why this is not move-specific). Natural Cure is handled by the caller. */
	private static double statusPenalty(Status status) {
		if (status == null || status == Status.HEALTHY) return 0;
		switch (status) {
		case BURNED: return 25;
		case FROSTBITE: return 25;
		case PARALYZED: return 25;
		case POISONED: return 15;
		case TOXIC: return 25;
		case ASLEEP: return 40;
		default: return 0;
		}
	}

	/** fieldValue(s) = net weather value (AI perspective, already nets both sides) + AI screens - player screens, each weighted by how long it lasts. */
	public static double fieldValue(SimState s) {
		Pokemon aiAnchor = s.ai.active(), plAnchor = s.player.active();
		if (aiAnchor == null || plAnchor == null) return 0;

		double v = 0;
		if (s.field.weather != null) {
			// weatherTurns counts down and the weather ends at 0; <= 0 while a weather is set means "indefinite".
			v += aiAnchor.scoreWeatherValue(s.field.weather.effect, plAnchor) * durationFactor(s.field.weatherTurns);
		}
		for (Field.FieldEffect fe : s.ai.shell.getFieldEffectList()) {
			if (isScreen(fe.effect)) v += aiAnchor.scoreScreenValue(fe.effect, plAnchor, null) * durationFactor(fe.turns);
		}
		for (Field.FieldEffect fe : s.player.shell.getFieldEffectList()) {
			if (isScreen(fe.effect)) v -= plAnchor.scoreScreenValue(fe.effect, aiAnchor, null) * durationFactor(fe.turns);
		}
		return v;
	}

	/** Duration weighting: a field effect with 1 turn left is worth a quarter of one with 4 or more. turns &lt;= 0 means indefinite. */
	public static double durationFactor(int turnsLeft) {
		if (turnsLeft <= 0) return 1.0;
		return Math.min(1.0, turnsLeft / 4.0);
	}

	private static boolean isScreen(Effect e) {
		return e == Effect.REFLECT || e == Effect.LIGHT_SCREEN || e == Effect.AURORA_VEIL;
	}

	/** tempo(s) = small bonus for holding initiative (faster, or foe recharging/trapped); negative if not. */
	public static double tempo(SimState s) {
		Pokemon a = s.ai.active(), p = s.player.active();
		if (a == null || p == null || a.isFainted() || p.isFainted()) return 0;
		boolean aiFaster = a.getFaster(p, 0, 0, s.field) == a;
		double v = aiFaster ? 5 : -5;
		if (p.hasStatus(Status.RECHARGE) || p.hasStatus(Status.TRAPPED)) v += 5;
		if (a.hasStatus(Status.RECHARGE)) v -= 5;
		return v;
	}

	/** forcedTurnPenalty(s): a mon locked into recharge/charging/a locked move costs/gains a turn. */
	public static double forcedTurnPenalty(SimState s) {
		double v = 0;
		Pokemon a = s.ai.active(), p = s.player.active();
		if (a != null && !a.isFainted() && isForced(a)) v -= 15;
		if (p != null && !p.isFainted() && isForced(p)) v += 15;
		return v;
	}

	private static boolean isForced(Pokemon p) {
		return p.hasStatus(Status.RECHARGE) || p.hasStatus(Status.CHARGING) || p.hasStatus(Status.LOCKED);
	}

	// ---- pending recovery effects and action-set restriction ----

	/** Cap so a restriction never outweighs losing a mon; it only breaks ties between otherwise similar rows. */
	private static final double RESTRICTION_MAX = 12;

	/**
	 * pendingValue = (AI side's pending recovery - player side's) - (AI's restriction cost - player's).
	 * Healing Wish / Lunar Dance: the best bench beneficiary's missing HP (plus its status for Lunar Dance and Healing
	 * Wish alike, since both cure it). Wish: the heal the active mon will get, capped at its missing HP.
	 * A Healing Wish sacrifice is a MOVE row that KOs the user; this term is what pays for it.
	 */
	public static double pendingValue(SimState s, double[] aiWeights, double[] playerWeights) {
		double v = pendingRecovery(s.ai, aiWeights, s.field) - pendingRecovery(s.player, playerWeights, s.field);
		v -= restrictionCost(s.ai, s.field);
		v += restrictionCost(s.player, s.field);
		// Future Sight is queued on the TARGET's side: a hit pending on the player's side is value for the AI.
		v += pendingDelayedDamage(s.player, s.ai, playerWeights, s.field) - pendingDelayedDamage(s.ai, s.player, aiWeights, s.field);
		return v;
	}

	/** The value of recovery already set up on a side: Healing Wish / Lunar Dance for the best bench beneficiary, Wish for the active mon. */
	public static double pendingRecovery(SideState side, double[] weights, Field field) {
		double total = 0;
		Pokemon[] team = side.bench();
		Pokemon active = side.active();
		for (Field.FieldEffect fe : side.shell.getFieldEffectList()) {
			if (fe.effect == Effect.HEALING_WISH || fe.effect == Effect.LUNAR_DANCE) {
				double best = 0;
				for (int i = 0; i < team.length; i++) {
					Pokemon p = team[i];
					if (p == null || p.isFainted() || p == active) continue;
					double missing = 1.0 - p.currentHP * 1.0 / p.getStat(0);
					double w = (weights != null && i < weights.length) ? weights[i] : 1.0;
					best = Math.max(best, 100.0 * missing * w + statusPenalty(p.status));
				}
				total += best;
			} else if (fe.effect == Effect.WISH && active != null && !active.isFainted()) {
				int max = active.getStat(0);
				double heal = Math.min(fe.stat, max - active.currentHP);
				int idx = side.shell.indexOf(active);
				double w = (weights != null && idx >= 0 && idx < weights.length) ? weights[idx] : 1.0;
				total += Math.max(0, 100.0 * heal / max * w);
			}
		}
		return total;
	}

	/**
	 * Value of the Future Sight hits already queued against {@code defSide}, in the same units as material: the expected
	 * damage on the mon that is out now (average of the min and max roll through {@code takeFutureSight}'s deterministic
	 * modes, capped at its HP), as a percentage of its max HP times its weight, times {@link #FUTURE_SIGHT_HOLD}. Immune
	 * targets (Dark types and so on) contribute 0 on their own, because the same damage code decides. Positive = damage
	 * coming at {@code defSide}. {@code takeFutureSight} reads the static {@code Pokemon.field} and draws from no stream in
	 * modes 1 and -1, so the field is installed for the call and a scope guards the one possible draw (Focus Band).
	 */
	public static double pendingDelayedDamage(SideState defSide, SideState atkSide, double[] defWeights, Field field) {
		Pokemon target = defSide.active(), user = atkSide.active();
		if (target == null || target.isFainted() || user == null) return 0;
		double total = 0;
		for (Field.FieldEffect fe : defSide.shell.getFieldEffectList()) {
			if (fe.effect != Effect.FUTURE_SIGHT) continue;
			int hi, lo;
			Field prev = Pokemon.field;
			Pokemon.field = field;
			try (SimContext.Scope sc = SimContext.enter(SimPolicy.DEFAULT)) {
				hi = target.takeFutureSight(fe.bp, fe.stat, fe.mod, fe.level, fe.crit, fe.ability, 1, user);
				lo = target.takeFutureSight(fe.bp, fe.stat, fe.mod, fe.level, fe.crit, fe.ability, -1, user);
			} finally {
				Pokemon.field = prev;
			}
			double dmg = Math.min(target.currentHP, (hi + lo) / 2.0);
			int idx = defSide.shell.indexOf(target);
			double w = (defWeights != null && idx >= 0 && idx < defWeights.length) ? defWeights[idx] : 1.0;
			total += 100.0 * dmg / target.getStat(0) * w * FUTURE_SIGHT_HOLD;
		}
		return total;
	}

	/**
	 * Expected turns the active mon loses to sleep right now, 0 when none: {@link #SLEEP_MEAN_TURNS} for an {@code ASLEEP} mon
	 * with turns left, the same times {@link #DROWSY_LAND} for a {@code YAWNING} / {@code DROWSY} one that could actually fall
	 * asleep ({@link #canFallAsleep}; this is what makes Yawn visible to a one-turn simulation), halved for a Sleep Talk user.
	 */
	private static double sleepTurnsLost(Pokemon a, Field field) {
		double turns;
		if (a.status == Status.ASLEEP) {
			if (a.sleepCounter <= 0) return 0; // wakes the next time it tries to move
			turns = SLEEP_MEAN_TURNS;
		} else if (a.hasStatus(Status.DROWSY) || a.hasStatus(Status.YAWNING)) {
			if (!canFallAsleep(a, field)) return 0;
			turns = SLEEP_MEAN_TURNS * DROWSY_LAND;
		} else {
			return 0;
		}
		if (a.moveset != null) {
			for (Moveslot ms : a.moveset) {
				if (ms != null && ms.move == Move.SLEEP_TALK) {
					turns *= SLEEP_TALK_FACTOR;
					break;
				}
			}
		}
		return turns;
	}

	/**
	 * The FLAT price of sleep for the side's ACTIVE mon: {@link #SLEEP_TURN_VALUE} per lost turn, times {@link #SLEEP_HOLD}, times
	 * the mon's HP fraction. Kept for callers with no foe to exchange with and for {@link #EXCHANGE_SLEEP} off; eval uses
	 * {@link #sleepCost(SideState, SideState, double[], double[], Field)}.
	 */
	public static double sleepCost(SideState side, Field field) {
		Pokemon a = side.active();
		if (a == null || a.isFainted()) return 0;
		double turns = sleepTurnsLost(a, field);
		if (turns <= 0) return 0;
		double hpFrac = a.currentHP * 1.0 / a.getStat(0);
		return SLEEP_TURN_VALUE * turns * SLEEP_HOLD * hpFrac;
	}

	/**
	 * What sleep costs the side's ACTIVE mon, in eval points (positive = bad for that side), priced from the position instead of
	 * a constant. {@code calcRange} ignores a sleeping attacker and {@link #benchStatusValue} only prices the bench, so without
	 * this term a mon that is asleep, or about to be, is scored as a full threat. Each lost turn costs the exchange it misses:
	 * <ul>
	 * <li>a free hit from the foe: the foe's best expected hit on this mon, as {@code calcRange} computes it (so abilities and
	 * items that change the hit are already in it), as a fraction of its max HP at its weight, capped at the HP it has left;</li>
	 * <li>its own forgone hit: this mon's best expected hit on the foe (fraction of the foe's max HP, at the foe's weight, capped
	 * at the foe's HP), scaled by this mon's HP fraction (a nearly dead mon would rarely get to use it).</li>
	 * </ul>
	 * Both times {@link #sleepTurnsLost} and {@link #SLEEP_HOLD} (the sleeper can switch out). Against a weak foe sleep is cheap,
	 * against a strong one it is expensive, which a flat 25 per turn could not tell. A side's own Rest pays this too, which is the
	 * honest price of Rest.
	 */
	public static double sleepCost(SideState side, SideState foeSide, double[] weights, double[] foeWeights, Field field) {
		Pokemon a = side.active();
		if (a == null || a.isFainted()) return 0;
		double turns = sleepTurnsLost(a, field);
		if (turns <= 0) return 0;
		Pokemon foe = foeSide == null ? null : foeSide.active();
		if (!EXCHANGE_SLEEP || foe == null || foe.isFainted()) return sleepCost(side, field);

		double w = weightOf(weights, side.shell.indexOf(a));
		double fw = weightOf(foeWeights, foeSide.shell.indexOf(foe));
		double maxHp = a.getStat(0);
		double taken, forgone;
		try (SimContext.Scope sc = SimContext.enter(SimPolicy.DEFAULT)) {
			double perHit = hitFracOfMax(foe, a, field);
			taken = 100.0 * w * Math.min(turns * perHit, a.currentHP / maxHp);

			double mine = hitFracOfMax(a, foe, field);
			double foeLeft = foe.currentHP / (double) foe.getStat(0);
			forgone = 100.0 * fw * Math.min(turns * mine, foeLeft) * (a.currentHP / maxHp);
		}
		return SLEEP_HOLD * (taken + forgone);
	}

	/**
	 * Whether a plain sleep would stick on {@code p} right now, decided by running the real {@code sleep()} on a clone, so
	 * there is no second copy of its gates to keep in step. Three details matter:
	 * <ul>
	 * <li>{@code sleep()} reads the static {@code Pokemon.field} (Safeguard, terrain, {@code isGrounded()}), so the sim's field is
	 * installed for the call.</li>
	 * <li>It runs in a {@link SimContext} scope: {@code setSleepCounter} draws from {@code Rng}, and the scope keeps that off the
	 * real stream and makes the Task calls inert.</li>
	 * <li>The clone is passed as its own {@code foe}: a null foe skips the Lum / Chesto Berry cure, and the real foe would be
	 * mutated by Synchronize. {@code clone()} keeps the trainer, so Safeguard on the side's list is seen.</li>
	 * </ul>
	 */
	static boolean canFallAsleep(Pokemon p, Field field) {
		Pokemon c = p.clone();
		Field prev = Pokemon.field;
		Pokemon.field = field;
		try (SimContext.Scope sc = SimContext.enter(SimPolicy.DEFAULT)) {
			c.sleep(false, c);
		} finally {
			Pokemon.field = prev;
		}
		return c.status == Status.ASLEEP;
	}

	/**
	 * Cost of an active mon's move restrictions: RESTRICTION_MAX * (fraction of its moves it can no longer use), only
	 * while a Taunt / Disable / Encore / Torment is actually on it. Choice-item locks are excluded on purpose: the
	 * choice-lock handling in {@link ActionGen#deadTurn} already prices those, and counting them here would double-charge.
	 */
	public static double restrictionCost(SideState side, Field field) {
		Pokemon a = side.active();
		if (a == null || a.isFainted() || a.moveset == null) return 0;
		if (!(a.hasStatus(Status.TAUNTED) || a.hasStatus(Status.ENCORED) || a.hasStatus(Status.TORMENTED) || a.disabledMove != null)) return 0;
		Item it = a.getItem(field);
		if (it != null && it.isChoiceItem()) return 0;
		int total = 0;
		for (Moveslot ms : a.moveset) if (ms != null && ms.move != null) total++;
		int valid = a.getValidMoveset().size();
		if (total == 0 || valid >= total) return 0;
		if (valid == 0) return RESTRICTION_MAX; // Struggle-only
		return RESTRICTION_MAX * (1.0 - valid * 1.0 / total);
	}

	/** Value of the attack a charging mon releases next turn, in the same units as material. */
	private static double chargeCredit(SideState atkSide, SideState defSide, Field f, double[] defW) {
	    Pokemon atk = atkSide.active(), def = defSide.active();
	    if (atk == null || def == null || atk.isFainted() || def.isFainted()) return 0;
	    if (!atk.hasStatus(Status.CHARGING) && !atk.hasStatus(Status.SEMI_INV)) return 0;
	    Move m = atk.lastMoveUsed;
	    if (m == null) return 0;

	    double hold = CHARGE_HOLD;
	    DamageRange out, back;
	    try (SimContext.Scope sc = SimContext.enter(SimPolicy.DEFAULT)) {
	        out  = atk.calcRange(def, m, true, f);
	        back = bestRange(def, atk, f);                       // what the foe threatens in the meantime
	    }
	    // If the foe moves first next turn and can KO the charger, the beam never leaves.
	    if (back != null && def.getFaster(atk, 0, 0, f) == def)
	        hold *= 1 - Math.min(1.0, back.accuracy * back.koProb(atk.currentHP));

	    double dmg = out.expectedCapped(def.currentHP);
	    int idx = defSide.shell.indexOf(def);
	    double w = (defW != null && idx >= 0 && idx < defW.length) ? defW[idx] : 1.0;
	    return 100.0 * dmg / def.getStat(0) * w * hold;
	}
}