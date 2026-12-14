package pokemon;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import ai.AIConfig;
import ai.AIV2;
import ai.LeadSelection;
import ai.PlayerModel;
import ai.ReplacementChooser;
import ai.SimContext;
import ai.TrainerAI;

import java.util.Random;

import overworld.GamePanel;
import pokemon.Field.FieldEffect;
import ui.BattleUI;
import util.*;

public class Trainer implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	String name;
	public Pokemon[] team;
	int money;
	Item item;
	int flagIndex;
	public Pokemon current;
	public boolean update;
	public boolean staticEnc;
	public boolean catchable;
	public boolean cloned;
	public int[] boosts; // index 0: boost amt, index 1: boost index, index 2: boost happened
	public boolean eliteFour;
	
	/** AI engine for this trainer's Pokemon. null = TrainerAI.Config.defaultAI. Not serialized. */
	public transient TrainerAI ai;
	
	/**
	 * Session-only habit model for a non-Player trainer that an AI is fighting (self-play, the betting sim).
	 * {@code Player} overrides {@link #playerModel()} with a saved one. Public so {@code SelfPlay} can carry one across
	 * battles; not serialized.
	 */
	public transient PlayerModel sessionModel;
	/** 1-based team slot this trainer must lead with, overriding EXTREME lead selection; 0 = none. Defaults to 0 so an old save deserializes to "none". Nothing sets it yet. */
	public int fixedLead;
	
	transient ArrayList<FieldEffect> effects;
	transient Item[] teamItems;
	
	public static final int MAX_TRAINERS = 560;
	public static Trainer[] trainers = new Trainer[MAX_TRAINERS];
	
	public static int levelCapIndex = 0;
	public static int[] levelCaps = new int[9];
	
	public Trainer(String name, Pokemon[] team, int money) {
		this(name, team, money, null, 0, true);
	}
	
	public Trainer(String name, Pokemon[] team, Item[] items, int money) {
		this(name, team, items, money, null, 0);
	}
	
	public Trainer(String name, Pokemon[] team, Item[] items, int money, Item item) {
		this(name, team, items, money, item, 0);
	}
	
	public Trainer(String name, Pokemon[] team, Item[] items, int money, int index) {
		this(name, team, items, money, null, index);
	}
	
	public Trainer(String name, Pokemon[] team, Item[] items, int money, Item item, int index) {
		this(name, team, money, item, index, true);
		if (team.length != items.length) throw new IllegalArgumentException("Items array must be same length as team array");
		for (int i = 0; i < team.length; i++) {
			team[i].item = items[i];
			team[i].slot = i;
		}
		this.teamItems = items;
	}

	public Trainer(String name, Pokemon[] team, int money, Item item) {
		this(name, team, money, item, 0, true);
	}
	
	public Trainer(String name, Pokemon[] team, int money, int index) {
		this(name, team, money, null, index, true);
	}
	
	public Trainer(String name, Pokemon[] team, int money, Item item, int index, boolean setTrainers) {
		this.name = name;
		this.team = team;
		this.money = money;
		this.item = item;
		this.flagIndex = index;
		current = team[0];
		
		if (setTrainers) {
			for (Pokemon p : team) {
				p.setTrainer(this);
			}
		}
		
		this.effects = new ArrayList<>();
	}
	
	public Trainer(boolean player, String name) {
		if (player) {
			this.name = name;
			team = new Pokemon[6];
			this.money = 100;
		}
	}

	public Pokemon[] getTeam() {
		return team;
	}
	
	public Item getItem() {
		return item;
	}
	
	/**
	 * Should only be used for testing whether or not a trainer has a flagIndex (!= 0)
	 * 
	 */
	public int getFlagIndex() {
		return flagIndex;
	}
	
	public int getFlagX() {
		return (flagIndex >> 5) & 0xF;
	}
	
	public int getFlagY() {
		return flagIndex & 0x1F;
	}
	
	public void setMoney(int amt) {
		this.money = amt;
		if (money < 0) money = 0;
	}
	
	@Override // implementation
	public String toString() {
		return getName().replaceAll("\\s*\\d+$", "");
	}

	public boolean hasNext() {
		return getNumFainted() < team.length;
	}
	
	public Pokemon next(Pokemon other, boolean userSide) {
		current = getNext2(other);
		return current;
	}
	
	/**
	 * The forced replacement after a faint or free switch, at every difficulty. One non-recursive chooser
	 * ({@link ReplacementChooser}) shared with the simulator, so the replacement the AI plans for (a sack's free
	 * replacement, a "lose the matchup, then bring the answer" line) is the one that actually comes out. Null if no alive
	 * teammate remains.
	 */
	private Pokemon getNext2(Pokemon other) {
		int idx = ReplacementChooser.pickSlot(this, other, Pokemon.field);
		return idx < 0 ? null : team[idx];
	}
	
	private Pokemon getNext(Pokemon other) {
		Pokemon result = null;
		//Move highestBPMove = null;
		int highestBP = Integer.MIN_VALUE;
		for (Pokemon p : team) {
			if (!p.isFainted() && p != current) {
				//System.out.println("\n" + p.name);
				for (Moveslot m : p.moveset) {
					if (m != null) {
						Move move = m.move;
						int effectiveBP = (int) (move.getbp(p, other, Pokemon.field) * getEffective(other, p, move.mtype, move, false) * ((move.mtype == p.type1 || move.mtype == p.type2) ? 1.5 : 1));
						if (effectiveBP > highestBP) {
							//highestBPMove = move;
							highestBP = effectiveBP;
							result = p;
						}
					}
				}
			}
		}
		return result;
	}
	
	/** Brings in team slot {@code slot} as the current mon without any task or swapIn, like next(). null if the slot is not an alive teammate. */
	public Pokemon nextAt(int slot) {
		if (slot < 0 || slot >= team.length || team[slot] == null || team[slot].isFainted()) return null;
		current = team[slot];
		return current;
	}

	/**
	 * Both actives fainted and both sides pick at once: the replacement is chosen from the player's TEAM only (never from
	 * what the player picks), by the lead-selection game on the real field. -1 if there is no candidate.
	 */
	public int pickSimultaneousReplacement(Trainer playerTrainer, AIConfig cfg) {
		return LeadSelection.chooseReplacementSlot(this, playerTrainer, Pokemon.field, cfg);
	}

	public Pokemon getCurrent() {
		return current;
	}
	
	public int getMoney() {
		return money;
	}
	
	/**
	 * A random forced switch (Whirlwind, Roar, Dragon Tail, Circle Throw, Red Card). Trainer shells give simulated callers
	 * their own team[] and current to mutate, so a simulated swap really swaps. Under a {@code SimContext} scope,
	 * {@code SimContext.forceNextSwitch} can steer the pick instead of drawing, which is how the simulator explores every
	 * candidate of those moves instead of getting one arbitrary outcome. A forced index is honored only if it names an alive
	 * teammate other than the current one; otherwise the pick is random as usual.
	 */
	public boolean swapRandom(Pokemon foe) {
		if (!hasValidMembers(foe)) return false;

		Integer forced = SimContext.active() ? SimContext.consumeForcedSwitch() : null;
		int index;
		if (forced != null && forced >= 0 && forced < team.length && team[forced] != null && !team[forced].isFainted() && team[forced] != current) {
			index = forced;
		} else {
			Random rand = Rng.asRandom();
			index = rand.nextInt(team.length);
			while (team[index] == null || team[index].isFainted() || team[index] == current) {
				index = rand.nextInt(team.length);
			}
		}

		Pokemon user = Pokemon.gp != null ? Pokemon.gp.gameState == GamePanel.BATTLE_STATE ? Pokemon.gp.battleUI.user :
			Pokemon.gp.gameState == GamePanel.SIM_BATTLE_STATE ? Pokemon.gp.simBattleUI.user : null : null;
		boolean hasUser = this.hasUser(user);

		swap(current, team[index], hasUser, foe);
		foe.removeStatus(Status.TRAPPED);
		foe.removeStatus(Status.SPUN);
		foe.removeStatus(Status.SPELLBIND);
		current.swapIn(foe, true);
		return true;
	}
	
	public boolean hasValidMembers(Pokemon foe) {
		return hasValidMembers(current, foe);
	}
	
	public boolean hasValidMembers(Pokemon current, Pokemon foe) {
		boolean result = false;
		for (int i = 0; i < team.length; i++) {
			if (this.team[i] != null) {
				if (this.team[i] != current && !this.team[i].isFainted()) {
					result = true;
					break;
				}
			}
		}
		return result;
	}
	
	public boolean canSwitch(Pokemon foe) {
		return canSwitch(foe, current);
	}
	
	public boolean canSwitch(Pokemon foe, Pokemon current) {
		return hasValidMembers(current) && !current.isTrapped(foe);
	}
	
	public boolean wiped() {
		boolean result = true;
		for (int i = 0; i < team.length; i++) {
			if (this.team[i] != null && !this.team[i].isFainted()) {
				result = false;
				break;
			}
		}
		return result;
	}

	public String getName() {
		return name;
	}
	
	// only for use in the manage menu on the title screen to rename a player's save
	public void setName(String name) {
		this.name = name;
	}

	public int getNumFainted() {
		int result = 0;
		for (int i = 0; i < team.length; i++) {
			if (team[i] != null) {
				if (team[i].isFainted()) result++;
			}
		}
		return result;
	}

	public Pokemon getSwap(Pokemon foe, Move m) {
		PType type = null;
		if (m != Move.SPLASH && m != null) {
			type = m.mtype;
		} else if (foe.lastMoveUsed != null) {
			type = foe.lastMoveUsed.mtype;
		}
		if (m == Move.GROWL || type == null) {
			return getNext(foe);
		} else if (foe.lastMoveUsed != null || m == Move.SPLASH || hasResist(foe, type, m)) {
			Pokemon resist = getBestResist(foe, type, m);
			if (resist != current) return resist;
		} else {
			return getNext(foe);
		}
		return getNext(foe);
	}
	
	public Pokemon getBestResist(Pokemon foe, PType type, Move m) {
		Pokemon bestResist = null;
		double bestMultiplier = 1;
		
		for (Pokemon p : team) {
			if (p != current && !p.isFainted()) {
				double multiplier = getEffective(p, foe, type, m, false);
				if (multiplier < bestMultiplier) {
					bestMultiplier = multiplier;
					bestResist = p;
				}
				if (multiplier == 0.0) break;
			}
		}
		
		return bestResist == null ? current : bestResist;
	}
	
	public Pokemon swapOut(Pokemon foe, Move m, boolean baton, boolean userSide) {
		Pokemon result = getSwap(foe, m);
		if (result != current) {
			int[] oldStats = current.statStages.clone();
			ArrayList<StatusEffect> oldVStatuses = new ArrayList<>(current.vStatuses);
			int perishCount = current.perishCount;
			swap(current, result, userSide, foe);
			if (baton) {
				result.statStages = oldStats;
				result.vStatuses = oldVStatuses;
				result.removeStatus(Status.SWITCHING);
				result.removeStatus(Status.SWAP);
				result.perishCount = perishCount;
			}
			result.swapIn(foe, true);
			foe.removeStatus(Status.TRAPPED);
			foe.removeStatus(Status.SPUN);
			foe.removeStatus(Status.SPELLBIND);
		}
		return result;
	}
	
	public Pokemon swapOut2(Pokemon foe, int slot, boolean baton, boolean userSide) {
		Pokemon result = slot == BattleUI.FREE_SWITCH || slot == BattleUI.NORMAL_SWITCH ? getNext2(foe) : team[Math.abs(slot) - 1];
		if (result != current) {
			int[] oldStats = current.statStages.clone();
			ArrayList<StatusEffect> oldVStatuses = new ArrayList<>(current.vStatuses);
			int perishCount = current.perishCount;
			swap(current, result, userSide, foe);
			if (baton) {
				result.statStages = oldStats;
				result.vStatuses = oldVStatuses;
				result.removeStatus(Status.SWITCHING);
				result.removeStatus(Status.SWAP);
				result.perishCount = perishCount;
			}
			result.swapIn(foe, true);
			foe.removeStatus(Status.TRAPPED);
			foe.removeStatus(Status.SPUN);
			foe.removeStatus(Status.SPELLBIND);
		}
		return result;
	}
	
	public boolean hasResist(Pokemon foe, PType type, Move m) {
		for (Pokemon p : team) {
			if (p != current && resists(p, foe, type, m)) return true;
		}
		return false;
	}
	
	public static double getEffective(Pokemon p, Pokemon foe, PType type, Move m, boolean onlyCheckAbility) {
		double multiplier = 1;
		if (m == Move.HIDDEN_POWER || m == Move.RETURN) {
			type = foe.determineHPType();
		}
		if (type == PType.NORMAL) {
			if (foe.getAbility(Pokemon.field) == Ability.GALVANIZE) type = PType.ELECTRIC;
			if (foe.getAbility(Pokemon.field) == Ability.REFRIGERATE) type = PType.ICE;
			if (foe.getAbility(Pokemon.field) == Ability.PIXILATE) type = PType.LIGHT;
		}
		if (foe.getAbility(Pokemon.field) == Ability.NORMALIZE) type = PType.NORMAL;
		if (!onlyCheckAbility) multiplier = p.getEffectiveMultiplier(type, m, foe);
		Ability pAbility = p.getAbility(Pokemon.field);
		if (foe.getAbility(Pokemon.field) == Ability.MOLD_BREAKER) pAbility = Ability.NULL;
		if (foe.getAbility(Pokemon.field) == Ability.TINTED_LENS && multiplier < 1) multiplier *= 2;
		if (pAbility == Ability.DRY_SKIN && type == PType.WATER) multiplier = 0;
		if (pAbility == Ability.BLACK_HOLE && (type == PType.LIGHT || type == PType.GALACTIC)) multiplier = 0;
		if (pAbility == Ability.EVENT_HORIZON && type == PType.LIGHT) multiplier = 0;
		if (pAbility == Ability.NEUROFORCE && type == PType.LIGHT) multiplier = 0;
		if (pAbility == Ability.ILLUMINATION && (type == PType.GHOST || type == PType.DARK || type == PType.LIGHT || type == PType.GALACTIC)) multiplier *= 0.5;
		if (pAbility == Ability.UNERODIBLE && (type == PType.GRASS || type == PType.WATER || type == PType.GROUND)) multiplier *= 0.25;
		if (pAbility == Ability.FLASH_FIRE && type == PType.FIRE) multiplier = 0;
		if (pAbility == Ability.FRIENDLY_GHOST && type == PType.GHOST) multiplier = 0;
		if (pAbility == Ability.WARM_HEART && type == PType.ICE) multiplier = 0;
		if (pAbility == Ability.COLD_HEART && type == PType.PSYCHIC) multiplier = 0;
		if (pAbility == Ability.WHITE_HOLE && type == PType.DRAGON) multiplier = 0;
		if (pAbility == Ability.GALACTIC_AURA && (type == PType.ICE || type == PType.PSYCHIC)) multiplier *= 0.5;
		if (pAbility == Ability.UNWAVERING && (type == PType.DARK || type == PType.GHOST)) multiplier *= 0.5;
		if (pAbility == Ability.JUSTIFIED && type == PType.DARK) multiplier *= 0.5;
		if (pAbility == Ability.INSECT_FEEDER && type == PType.BUG) multiplier = 0;
		if (!p.isGrounded(Pokemon.field, pAbility) && type == PType.GROUND) multiplier = 0;
		if (p.getItem(Pokemon.field) == Item.SNOWBALL && type == PType.ICE) multiplier = 0;
		if (p.getItem(Pokemon.field) == Item.ABSORB_BULB && type == PType.WATER) multiplier = 0;
		if (p.getItem(Pokemon.field) == Item.LUMINOUS_MOSS && type == PType.WATER) multiplier = 0;
		if (p.getItem(Pokemon.field) == Item.CELL_BATTERY && type == PType.ELECTRIC) multiplier = 0;
		if (pAbility == Ability.LIGHTNING_ROD && type == PType.ELECTRIC) multiplier = 0;
		if (pAbility == Ability.MOTOR_DRIVE && type == PType.ELECTRIC) multiplier = 0;
		if (pAbility == Ability.SAP_SIPPER && type == PType.GRASS) multiplier = 0;
		if (pAbility == Ability.HEAT_COMPACTION && type == PType.FIRE) multiplier = 0;
		if (pAbility == Ability.THICK_FAT && (type == PType.FIRE || type == PType.ICE)) multiplier *= 0.5;
		if (pAbility == Ability.VOLT_ABSORB && type == PType.ELECTRIC) multiplier = 0;
		if (pAbility == Ability.WATER_ABSORB && type == PType.WATER) multiplier = 0;
		if (pAbility == Ability.MOSAIC_WINGS && multiplier == 1.0) multiplier = 0.5;
		if (pAbility == Ability.WONDER_GUARD && multiplier < 2.0) multiplier = 0;
		if (pAbility == Ability.MYSTIC_ABSORB && type == PType.MAGIC) multiplier = 0;
		if (pAbility == Ability.DJINN1S_FAVOR && type == PType.MAGIC) multiplier = 0;
		
		if (m != null && m.critChance < 0 && multiplier > 0) return 1;
		
		return multiplier;
	}
	
	public boolean resists(Pokemon p, Pokemon foe, PType type, Move m) {
		if (p.isFainted()) return false;
		return getEffective(p, foe, type, m, false) < 1;
	}
	
	private void swap(Pokemon oldP, Pokemon newP, boolean playerSide, Pokemon foe) {
		Task.addSwapOutTask(oldP, newP, playerSide);
		if (oldP.getAbility(Pokemon.field) == Ability.REGENERATOR && !oldP.isFainted()) {
			oldP.currentHP += current.getStat(0) / 3;
			oldP.verifyHP();
		}
		if (oldP.ability == Ability.ILLUSION) oldP.illusion = true; // just here for calc
		oldP.clearVolatile(foe);
		this.current = newP;
		Task.addSwapInTask(newP, playerSide);
		if (!oldP.cloned) Pokemon.field.switches++;
	}

	public void setCurrent(Pokemon newCurrent) {
		if (newCurrent == null) throw new NullPointerException("New Current cannot be null");
		this.current = newCurrent;
	}
	
	public void setCurrent() {
		setCurrent(team[0]);
	}

	public void heal() {
		for (Pokemon member : team) {
			if (member != null) {
				member.heal();
				member.setVisible(false);
			}
		}
	}
	
	public void setSlots() {
		for (int i = 0; i < team.length; i++) {
			if (team[i] != null) team[i].slot = i;
		}
	}

	public void setSprites() {
		for (Pokemon p : team) {
			if (p != null) p.setSprites();
		}
		
	}
	
	public static Trainer getTrainer(int i) {
		return trainers[i];
	}

	public int indexOf(Pokemon p) {
		for (int i = 0; i < team.length; i++) {
			if (p == team[i]) return i;
		}
		return -1;
	}
	
	/**
	 * Usage: for SimBattle battle betting and for after catching a Legendary
	 * and the game needs to generate a new one when you summon another of the
	 * same species (and therefore same Trainer).
	 * <br><br>
	 * <b>NOTE:</b> The new team Pokemon will be cloned copies of the originals, but
	 * will not have the {@code cloned} tag like usual cloned Pokemon will (explicitly set).
	 * This is because the SimBattle needs to calculate how many switches
	 * would happen on average, and {@code cloned} Pokemon don't count for counting switches
	 * since the AI uses {@code cloned} Pokemon to make decisions with.
	 * 
	 * @return a cloned Trainer with a deep cloned team of Pokemon and a deep cloned {@code effects} ArrayList
	 */
	public Trainer clone() {
		Pokemon[] newTeam = new Pokemon[this.team.length];
		for (int i = 0; i < this.team.length; i++) {
			if (this.team[i] != null) {
				newTeam[i] = this.team[i].clone();
				newTeam[i].cloned = false;
			}
		}
		Trainer result = new Trainer(this.name, newTeam, this.money, this.item, this.flagIndex, true);
		
		result.update = this.update;
		result.staticEnc = this.staticEnc;
		result.catchable = this.catchable;
		result.effects = DeepClonable.deepCloneList(this.effects);
		result.cloned = true;
		if (this.boosts != null) result.boosts = this.boosts.clone();
		
		return result;
	}
	
	public Trainer shallowClone(GamePanel gp) {
		Trainer result = new Trainer(this.name, this.team, this.money, this.item, this.flagIndex, false);
		result.update = this.update;
		if (this.effects != null) result.effects = DeepClonable.deepCloneList(this.effects);
		result.cloned = true;
		result.team = this.team.clone();
		result.boosts = this.boosts;
		return result;
	}
	
	public boolean hasUser(Pokemon user) {
		for (Pokemon p : team) {
			if (p == user) return true;
		}
		return false;
	}
	
	public ArrayList<FieldEffect> getFieldEffectList() {
		return this.effects;
	}

	public void initFieldEffectList() {
		this.effects = new ArrayList<>();
	}

	public ArrayList<Pokemon> getOrderedTeam() {
		ArrayList<Pokemon> result = new ArrayList<>();
		result.add(current);
		for (Pokemon p : team) {
			if (p == current || p == null) continue;
			result.add(p);
		}
		
		return result;
	}

	public void setFieldEffects(ArrayList<FieldEffect> fieldEffects) {
		this.effects = fieldEffects;
	}

	public void reset() {
		this.resetTeam();
		this.heal();
		for (int i = 0; i < team.length; i++) {
			this.team[i].item = this.teamItems[i];
		}
		this.boosts[2] = 0;
	}
	
	public void resetTeam() {
		Pokemon[] teamTemp = Arrays.copyOf(this.team, this.team.length);
		for (int i = 0; i < teamTemp.length; i++) {
			if (teamTemp[i] != null) {
				teamTemp[i].reset();
				this.team[teamTemp[i].slot] = teamTemp[i];
			}
		}
		this.setCurrent(this.team[0]);
	}

	public boolean hasPokemonID(int id) {
		for (Pokemon p : team) {
			if (p != null && p.id == id) return true;
		}
		return false;
	}
	
	public static void addLevelCap(int cap) {
		levelCaps[levelCapIndex] = cap;
		levelCapIndex = Math.min(levelCapIndex + 1, levelCaps.length - 1);
	}
	
	public static int getLevelCap(int badges, Player player) {
		if (player.champion) return 100;
		// if the badge index is outside of our level caps (while fighting E4) then just go with 100
		return Math.min((badges >= levelCaps.length ? 100 : levelCaps[badges]) + player.levelCapBonus, 100);
	}
	
	public Pokemon[] getSlotOrderedTeam() {
		Pokemon[] result = new Pokemon[6];
		for (Pokemon p : team) {
			if (p != null) {
				if (p.slot >= result.length) break;
				result[p.slot] = p;
			}
		}
		return result;
	}

	public Trainer regeneratePokemon(int id) {
		Pokemon base = this.team[0];
		Pokemon newP = new Pokemon(id, base.level, true);
		newP.slot = 0;
		newP.setStaticIVs(true);
		this.team[0] = newP;
		Trainer result = this.clone();
		result.cloned = false;
		return result;
	}

	public Pokemon findVisiblePokemon() {
		for (Pokemon p : getOrderedTeam()) {
			if (p.isVisible()) return p;
		}
		return null;
	}

	public String getBoostString() {
		return (boosts[1] > 0 ? (team[boosts[1]].name + " g") : "G") + "ets a +" + boosts[0] + " omniboost " + (boosts[1] > 0 ? "every time it enters battle!" : "at the start of battle!");
	}

	public String getBattleName() {
		return toString();
	}

	/**
	 * The lead this trainer opens with against {@code foe}. {@code foe} is used ONLY to reach its trainer and that trainer's
	 * difficulty, never as "the player's lead". Only a player opponent on EXTREME triggers lead selection; every other case
	 * keeps the current (team-order) lead, and so does a valid {@link #fixedLead}.
	 */
	public Pokemon pickLead(Pokemon foe) {
		if (!foe.playerOwned()) return current; // AI-vs-AI sim battles keep their fixed leads
		AIConfig cfg = AIConfig.forDifficulty(((Player) foe.trainer).difficulty);
		if (!cfg.selectLead) return current; // non-EXTREME: team order, unchanged
		if (fixedLead > 0 && fixedLead <= team.length && !team[fixedLead - 1].isFainted()) {
			current = team[fixedLead - 1];
			return current;
		}
		return chooseLead(foe.trainer, cfg);
	}

	/** EXTREME lead selection: takes the player's TEAM only, never their lead choice. Sets {@code current} to the chosen mon and returns it. */
	public Pokemon chooseLead(Trainer playerTrainer, AIConfig cfg) {
		Pokemon chosen = LeadSelection.choose(this, playerTrainer, cfg);
		if (chosen != null) current = chosen;
		if (AIV2.AI_DEBUG) Print.debug("[Lead] " + current + " chosen as lead\n");
		return current;
	}
	
	/**
	 * Full trainer shell for {@code SimState.snapshot}: every team slot gets an independent Pokemon clone re-pointed at a
	 * fresh shell Trainer. Real team[], current, and effects are never touched.
	 */
	public Trainer simShell() {
		Set<Integer> all = new HashSet<>();
		for (int i = 0; i < team.length; i++) all.add(i);
		return simShell(all);
	}

	/**
	 * Copy-on-write trainer shell for {@code SimState.fork}. Slots in {@code touchedSlots}, plus the currently active slot
	 * (always), get an independent Pokemon clone re-pointed at a NEW shell Trainer. Every other slot keeps the SAME Pokemon
	 * reference as this trainer's team: shared and read-only for the caller's cell (enforced by convention and by the
	 * invariance tests, not by the type system; see {@link #ownSlot}).
	 * <p>
	 * Cloned mons have {@code SWAP} and {@code TEMP_SWITCHING} stripped: they record a decision already made this turn, and a
	 * snapshot must never carry the opponent's chosen action. this.team, this.current, and this.effects are never mutated by
	 * this call. Throws if {@code current} is not in {@code team}.
	 */
	public Trainer simShell(Set<Integer> touchedSlots) {
		Pokemon[] newTeam = new Pokemon[this.team.length];
		int activeIdx = this.indexOf(this.current);

		Trainer shell = new Trainer(this.name, newTeam, this.money, this.item, this.flagIndex, false);
		shell.cloned = true;
		if (this.boosts != null) shell.boosts = this.boosts.clone();
		if (this.effects == null) this.effects = new ArrayList<>();
		shell.effects = DeepClonable.deepCloneList(this.effects);

		for (int i = 0; i < this.team.length; i++) {
			if (this.team[i] == null) continue;
			boolean touch = touchedSlots.contains(i) || i == activeIdx;
			if (touch) {
				Pokemon c = this.team[i].clone();
				c.vStatuses = DeepClonable.deepCloneList(this.team[i].vStatuses);
				c.removeStatus(Status.SWAP); // a decision already made this turn must not leak into the snapshot
				c.removeStatus(Status.TEMP_SWITCHING);
				c.cloned = true;
				c.trainer = shell;
				newTeam[i] = c;
			} else {
				newTeam[i] = this.team[i];
			}
		}
		if (activeIdx < 0) throw new IllegalStateException("simShell: current " + current + " is not in team " + Arrays.toString(team));
		shell.setCurrent(newTeam[activeIdx]);
		return shell;
	}

	/**
	 * Sim shells only (copy-on-write): makes team[i] this shell's OWN clone if it is still the object shared with the shell
	 * this one was forked from. {@code simShell(touched)} shares every untouched bench slot (and leaves its {@code trainer}
	 * pointing at the source shell); swapping such a mon in would mutate the shared object (hazard damage, Intimidate, ...)
	 * and read the wrong shell's hazards. Call before any swap that can bring team[i] in. Idempotent.
	 */
	public void ownSlot(int i) {
		Pokemon p = team[i];
		if (p == null || p.trainer == this) return;
		Pokemon c = p.clone();
		c.vStatuses = DeepClonable.deepCloneList(p.vStatuses);
		c.removeStatus(Status.SWAP); // a decision already made this turn must not leak into the snapshot
		c.removeStatus(Status.TEMP_SWITCHING);
		c.cloned = true;
		c.trainer = this;
		team[i] = c;
	}
	
	/** What the Trainer AI has learned about how THIS trainer plays; created on first use. See {@link PlayerModel}. */
	public PlayerModel playerModel() {
		if (sessionModel == null) sessionModel = new PlayerModel();
		return sessionModel;
	}
	
	public boolean isGymOrE4() {
		return money == 500 || eliteFour;
	}
	public boolean isE4() {
		return eliteFour;
	}
}