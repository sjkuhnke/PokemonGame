package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import ai.AIConfig;
import ai.MoveDecision;
import animation.AnimationFrame;
import animation.AnimationFrame.Target;
import animation.BattleAnimation;
import animation.BattleAnimationManager;
import animation.EffectParticle;
import animation.ShinySparkle;
import animation.StatParticle;
import entity.PlayerCharacter;
import overworld.GamePanel;
import pokemon.*;
import pokemon.Bag.Entry;
import pokemon.Field.Effect;
import pokemon.Field.FieldEffect;
import util.Print;
import util.Task;
import util.ToolTip;

public class BattleUI extends AbstractUI {
	
	// TRAINER/POKEMON IDS
	public int index;
	public int staticID;

	// BATTLE POKEMON
	public Pokemon user;
	public Pokemon foe;

	// TEMPORARY POKEMON POINTERS
	public Pokemon tempUser;
	public Pokemon tempFoe;
	private int pendingUserSlot = -1;
	private int pendingFoeSlot = -1;
	
	// TRAINER AI FIELDS
	private final ExecutorService aiExecutor = Executors.newSingleThreadExecutor();
	private Future<MoveDecision> foeMoveFuture;

	// DISPLAY STATE - USER
	public String userName;
	public PType[] userType;
	public int userHP;
	public int maxUserHP;
	public double userBarHP;
	public Status userStatus;
	public int userExp;
	public int userExpMax;
	public int userLevel;
	public int userX;
	public int userY;
	public Point2D userOriginalPos;

	// DISPLAY STATE - FOE
	public String foeName;
	public PType[] foeType;
	public int foeHP;
	public int maxFoeHP;
	public double foeBarHP;
	public Status foeStatus;
	public int foeLevel;
	public Move foeMove;
	public int foeX;
	public int foeY;
	public Point2D foeOriginalPos;

	// FIELD EFFECTS
	public FieldEffect weather;
	public FieldEffect terrain;
	protected Pokemon currentAbilityHost;
	protected Ability currentAbility;

	// FOE STATE
	public int foeFainted;

	// BALL STATE
	public int ballIndex;
	public ArrayList<Entry> balls;

	// STATE MACHINE
	public int subState = 0;
	public int dialogueState = DIALOGUE_FREE_STATE;
	public int moveNum = 0;
	protected int dialogueCounter = 0;
	protected int abilityCounter = 0;
	protected int cooldownCounter = 0;
	public boolean selectedLead;

	// BATTLE STATE
	protected Field field;
	protected boolean baton;
	public boolean catchable;
	public boolean invalidEncounter;
	public char encType;
	public int difficulty;

	// PARTY STATE
	public boolean cancellableParty;
	public boolean showMoveSummary;
	public boolean showFoeSummary;
	public Pokemon foeSummary;
	public int foeSummaryIndex;

	// IMAGES
	protected BufferedImage battle;
	protected BufferedImage userHPBar;
	protected BufferedImage foeHPBar;
	protected BufferedImage currentIcon;
	protected BufferedImage statusedIcon;
	protected BufferedImage faintedIcon;
	protected BufferedImage emptyIcon;
	private final Map<Pokemon, BufferedImage> shownPartyIcons = new IdentityHashMap<>();
	
	// ANIMATION
	private long animStartTime;
	private int currentAnimFrame;
	private List<EffectParticle> activeEffects;
	private List<StatParticle> statParticles;
	private final List<ShinySparkle> shinySparkles = new ArrayList<>();
	private long shinyStartTime;
	private long shinyLastSpawn;
	private double shinySpawnAngle;

	// STATE CONSTANTS
	public static final int STARTING_STATE = -1;
	public static final int IDLE_STATE = 0;
	public static final int TASK_STATE = 1;
	public static final int MOVE_SELECTION_STATE = 2;
	public static final int PARTY_SELECTION_STATE = 3;
	public static final int SUMMARY_STATE = 4;
	public static final int INFO_STATE = 5;
	public static final int MOVE_MESSAGE_STATE = 6;
	public static final int CHOOSE_LEAD_STATE = 7;
	public static final int COOLDOWN_STATE = 9;
	public static final int END_STATE = 10;

	// DIALOGUE STATE CONSTANTS
	public static final int DIALOGUE_WAITING_STATE = 0;
	public static final int DIALOGUE_STATE = 1;
	public static final int DIALOGUE_FREE_STATE = 2;

	// SWITCH CONSTANTS
	public static final int FREE_SWITCH = 0;
	public static final int NORMAL_SWITCH = 10; // for Normal difficulty swapping out
	
	public BattleUI(GamePanel gp) {
		this.gp = gp;
		
		currentDialogue = "";
		commandNum = 0;
		tasks = new ArrayList<>();
		
		battle = setup("/battle/background", 1);
		userHPBar = setup("/battle/user_hp", 1);
		foeHPBar = setup("/battle/foe_hp", 1);
		ballIcon = setup("/icons/ball", 1);
		currentIcon = setup("/icons/ballcurrent", 1);
		statusedIcon = setup("/icons/ballstatus", 1);
		faintedIcon = setup("/icons/ballfainted", 1);
		emptyIcon = setup("/icons/empty", 1);
		
		userX = 80;
		userY = 235;
		foeX = 515;
		foeY = 70;
		userOriginalPos = new Point2D.Float(userX, userY);
		foeOriginalPos = new Point2D.Double(foeX, foeY);
		
		BattleAnimationManager.getInstance(); // initialize animations
		activeEffects = new ArrayList<>();
		statParticles = new ArrayList<>();
	}
	
	@Override
	public void showMessage(String message) {
		if (dialogueState != DIALOGUE_STATE) {
			if (dialogueState == DIALOGUE_FREE_STATE) {
				dialogueState = DIALOGUE_WAITING_STATE;
				currentDialogue = message;
			} else {
				dialogueCounter++;
				if (dialogueCounter >= 25) {
					dialogueCounter = 0;
					dialogueState = DIALOGUE_STATE;
				}
			}
		}
	}

	@Override
	public void draw(Graphics2D g2) {
		this.g2 = g2;
		
		g2.setFont(gp.marumonica);
		g2.setColor(Color.WHITE);
		
		g2.drawImage(battle, 0, 0, gp.screenWidth, gp.screenHeight, null);
		
		if (weather != null) {
			g2.drawImage(weather.effect.getImage(), 0, 0, gp.screenWidth, gp.screenHeight, null);
		}
		if (terrain != null) {
			g2.drawImage(terrain.effect.getImage(), 0, 0, gp.screenWidth, gp.screenHeight, null);
		}
		
		// Sub states of the battle
		if (subState == STARTING_STATE) {
			startingState();
		}
		
		if (subState == END_STATE) {
			showMessage(currentTask.message);
		}
		
		drawUser();
		drawUserParty();
		drawFoe();
		drawFoeParty();
		
		if (subState == TASK_STATE) {
			taskState();
		}
		
		if (subState == COOLDOWN_STATE) {
			cooldownState();
		}
		
		if (currentAbility != null) {
			drawAbility();
		}
		
		if (subState != IDLE_STATE && subState != MOVE_SELECTION_STATE && subState != INFO_STATE &&
				(currentTask == null ||
				(currentTask.type != Task.MOVE && currentTask.type != Task.PARLAY && currentTask.type != Task.POKEDEX && currentTask.type != Task.EVO))) {
			drawDialogueScreen(false);
		}
		
		if (subState == MOVE_SELECTION_STATE) {
			drawMoveSelectionScreen();
		} else if (subState == PARTY_SELECTION_STATE) {
			drawPartySelectionScreen();
		} else if (subState == IDLE_STATE) {
			drawIdleScreen();
		} else if (subState == SUMMARY_STATE) {
			drawSummary(foe);
		} else if (subState == INFO_STATE) {
			drawInfo();
		} else if (subState == CHOOSE_LEAD_STATE) {
			drawFoeTeamPreview();
		} else if (subState == MOVE_MESSAGE_STATE) {
			showMessage(currentDialogue);
		}
		
		// Dialogue States
		if (dialogueState == DIALOGUE_STATE) {
			drawDialogueState();
		}
		drawKeyStrokes();
	}

	private void drawFoeTeamPreview() {
		if (!foe.trainerOwned()) return;
		
		int x = (int) (gp.tileSize * 4.25);
		int y = gp.tileSize;
		int width = (int) (gp.tileSize * 7.5);
		int height = gp.tileSize * 6;
		
		drawSubWindow(x, y, width, height);
		
		// Draw trainer name
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 28F));
		String trainerName = foe.trainer.toString();
		drawOutlinedText(trainerName, getCenterAlignedTextX(trainerName, x + width / 2), y + (int)(gp.tileSize * 0.75), Color.WHITE, Color.BLACK);
		
		// Draw team
		int startX = x + gp.tileSize * 3 / 4;
		int startY = y + gp.tileSize;
		int spriteSize = 80;
		int spacing = gp.tileSize / 2;
		
		Pokemon[] team = foe.trainer.getTeam();
		Pokemon selectedPokemon = null;
		int selectedDrawX = 0;
		int selectedDrawY = 0;
		
		for (int i = 0; i < team.length; i++) {
			if (team[i] != null) {
				int drawX = startX + ((i % 3) * (spriteSize + spacing));
				int drawY = startY + ((i / 3) * (spriteSize + spacing + gp.tileSize / 4));
				
				if (commandNum == i) {
					g2.setColor(Color.YELLOW);
					g2.setStroke(new BasicStroke(3));
					g2.drawRoundRect(drawX - 5, drawY + 2, spriteSize + 10, spriteSize + gp.tileSize / 2 + 10, 15, 15);
					selectedPokemon = team[i];
					selectedDrawX = drawX;
					selectedDrawY = drawY;
				}
				
				// Draw sprite
				g2.setColor(Color.WHITE);
				g2.drawImage(team[i].getSprite(), drawX, drawY, null);
				
				// Draw name and level
				g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
				String name = team[i].getName();
				g2.drawString(name, drawX, drawY + spriteSize + gp.tileSize / 4);
				
				g2.setFont(g2.getFont().deriveFont(14F));
				String level = "Lv. " + team[i].getLevel();
				g2.drawString(level, drawX, drawY + spriteSize + gp.tileSize * 2 / 3);
			}
		}
		
		drawCalcWindow();
		if (gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(user, null, foe.trainer.team[0], true);
		}
		
		drawUserTeamPreview();
		
		if (selectedPokemon != null) {
			drawPreviewPanel(selectedPokemon, selectedDrawX, selectedDrawY + spriteSize + gp.tileSize);
		}
	}
	
	private void drawUserTeamPreview() {
		int offset = foe.trainer.team.length;
		// Draw title
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 36F));
		String title = "Choose your lead Pokemon!";
		drawOutlinedText(title, getCenterAlignedTextX(title, gp.screenWidth / 2), gp.tileSize * 3 / 4, Color.WHITE, Color.BLACK);
		
		// Draw team preview
		int startX = gp.tileSize * 2;
		int startY = gp.tileSize * 9;
		int spriteSize = 80;
		int spacing = gp.tileSize * 2;
		
		Pokemon[] team = gp.player.p.getTeam();
		for (int i = 0; i < team.length && team[i] != null; i++) {
			Pokemon p = team[i];
			int drawX = startX + (i * spacing);
			int drawY = startY;
			
			// Draw selection box
			if (commandNum == i + offset) {
				g2.setColor(Color.YELLOW);
				g2.setStroke(new BasicStroke(3));
				g2.drawRoundRect(drawX - 5, drawY - 5, spriteSize + 10, spriteSize + gp.tileSize + 10, 15, 15);
			}
			
			// Draw sprite
			boolean egg = p instanceof Egg;
			g2.setColor(Color.WHITE);
			g2.drawImage(p.isFainted() && !egg ? p.getFaintedSprite() : p.getSprite(), drawX, drawY, null);
			
			// Draw name and level
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 18F));
			String name = p.getName();
			g2.drawString(name, drawX, drawY + spriteSize + gp.tileSize / 4);
			
			g2.setFont(g2.getFont().deriveFont(16F));
			String level = "Lv. " + p.getLevel();
			g2.drawString(level, drawX, drawY + spriteSize + gp.tileSize * 2 / 3);
			
			// Draw detailed panel for selected Pokemon
			if (commandNum == i + offset) {
				drawPreviewPanel(p, drawX, (int) (gp.tileSize * 4.25));
			}
		}
		
		// Handle input
		if (gp.keyH.leftPressed) {
			gp.keyH.leftPressed = false;
			if (commandNum >= offset) {
				// In player team - move left
				if (commandNum > offset) commandNum--;
			} else {
				// In foe team - move left in grid
				if (commandNum % 3 > 0) commandNum--;
			}
		}
		if (gp.keyH.rightPressed) {
			gp.keyH.rightPressed = false;
			if (commandNum >= offset) {
				// In player team - move right
				int maxIndex = offset;
				for (int i = 0; i < team.length; i++) {
					if (team[i] != null) maxIndex = i + offset;
				}
				if (commandNum < maxIndex) commandNum++;
			} else {
				// In foe team - move right in grid
				Pokemon[] foeTeam = foe.trainer.getTeam();
				if (commandNum % 3 < 2 && commandNum + 1 < foeTeam.length && foeTeam[commandNum + 1] != null) {
					commandNum++;
				}
			}
		}
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			// Move up in the grid
			if (commandNum >= offset) {
				// In player team - move to foe team (bottom row, same column if possible)
				int playerIndex = commandNum - offset;
				int foeTeamSize = foe.trainer.team.length;
				// Go to bottom row of foe team
				if (foeTeamSize > 3) {
					commandNum = Math.min(3 + playerIndex, foeTeamSize - 1);
				} else {
					commandNum = Math.min(playerIndex, foeTeamSize - 1);
				}
			} else {
				// In foe team - move up in grid
				if (commandNum >= 3) commandNum -= 3;
			}
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			// Move down in the grid
			if (commandNum >= offset) {
				// Already in player team - do nothing
			} else {
				// In foe team
				Pokemon[] foeTeam = foe.trainer.getTeam();
				if (commandNum + 3 < foeTeam.length && foeTeam[commandNum + 3] != null) {
					// Move down in grid
					commandNum += 3;
				} else {
					// Move to player team
					int col = commandNum % 3;
					int playerTeamSize = 0;
					for (int i = 0; i < team.length && team[i] != null; i++) {
						playerTeamSize++;
					}
					commandNum = offset + Math.min(col, playerTeamSize - 1);
				}
			}
		}
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (commandNum >= offset) { // player team
				int playerIndex = commandNum - offset;
				Pokemon pokemon = gp.player.p.team[playerIndex];
				if (!pokemon.isFainted()) {
					Pokemon current = gp.player.p.current;
					gp.player.p.setCurrent(pokemon);
					gp.player.p.team[0] = pokemon;
					gp.player.p.team[playerIndex] = current;
					user = pokemon;
					commandNum = 0;
					selectedLead = true;
					subState = STARTING_STATE;
				}
			}
		}
		
		drawToolTips(commandNum >= offset ? "Select" : null, null, null, null, "Calc");
	}
	
	private void drawPreviewPanel(Pokemon p, int baseX, int baseY) {
		int x = baseX - (int)(gp.tileSize * 2.25);
		int y = baseY;
		int width = (int)(gp.tileSize * 6.75);
		int height = (int)(gp.tileSize * 4.5);
		
		// Make sure panel doesn't go off screen
		if (x + width > gp.screenWidth) {
			x = gp.screenWidth - width - gp.tileSize / 2;
		}
		if (x < gp.tileSize / 2) {
			x = gp.tileSize / 2;
		}
		
		drawPanelWithBorder(x, y, width, height, 230, Color.YELLOW);
		
		g2.setColor(Color.WHITE);
		int contentX = x + gp.tileSize / 3;
		int contentY = y + gp.tileSize / 2;
		
		// Draw Pokemon name and level
		g2.setFont(g2.getFont().deriveFont(24F));
		String nameLevel = p.getName() + " Lv. " + p.getLevel();
		g2.drawString(nameLevel, contentX, contentY);
		
		contentY += gp.tileSize / 8;
		
		// Draw types
		g2.drawImage(p.type1.getImage(), contentX, contentY, null);
		contentX += gp.tileSize * 0.75;
		if (p.type2 != null) {
			g2.drawImage(p.type2.getImage(), contentX, contentY, null);
		}
		
		contentX = x + gp.tileSize / 4;
		contentY += gp.tileSize * 1.1;
		
		int lineX = x + gp.tileSize / 8;
		int lineY = contentY - gp.tileSize / 2;
		g2.setColor(new Color(180, 180, 180));
		g2.setStroke(new BasicStroke(1));
		g2.drawLine(lineX, lineY, lineX + width - gp.tileSize / 4, lineY);
		
		// hp/status
		g2.setFont(g2.getFont().deriveFont(22F));
		g2.setColor(p.isFainted() ? new Color(200, 0, 0) : Color.WHITE);
		String hpString = String.format("HP: %.1f%% (%d/%d)", p.currentHP * 100.0 / p.getStat(0), p.currentHP, p.getStat(0));
		g2.drawString(hpString, contentX, contentY);
		if (p.status != Status.HEALTHY) {
			g2.drawImage(p.status.getImage(), contentX + (int)(gp.tileSize * 3.5), contentY - gp.tileSize / 3, null);
		}
		
		contentY += gp.tileSize / 2;
		
		// draw ability/item
		g2.setFont(g2.getFont().deriveFont(18F));
		g2.setColor(Color.WHITE);
		String abilityItemString = "Ability: " + p.ability.toString();
		if (p.item != null) {
			abilityItemString += " / @ " + p.item.toString();
		}
		g2.drawString(abilityItemString, contentX, contentY);
		if (p.item != null) {
			g2.drawImage(p.item.getImage(), contentX + (int)(gp.tileSize * 5.5), contentY - gp.tileSize / 3, null);
		}
		
		contentY += gp.tileSize / 2;
		
		// draw stats
		String statString = String.format("Atk %d / Def %d / SpA %d / SpD %d / Spe %d", p.getStat(1), p.getStat(2), p.getStat(3), p.getStat(4), p.getStat(5));
		g2.drawString(statString, contentX, contentY);
		
		contentY += gp.tileSize / 2;
		
		lineY = contentY - gp.tileSize / 3;
		g2.setColor(new Color(180, 180, 180));
		g2.setStroke(new BasicStroke(1));
		g2.drawLine(lineX, lineY, lineX + width - gp.tileSize / 4, lineY);
		
		// Draw moveset
		g2.setFont(g2.getFont().deriveFont(16F));
		for (Moveslot m : p.moveset) {
			if (m != null) {
				String moveString = "- " + m.move.toString();
				Color color = m.move.mtype.getColor();
				drawOutlinedText(moveString, contentX, contentY, color, Color.BLACK);
				contentY += gp.tileSize / 3;
			}
		}
	}

	// ---- Nuzlocke Replacement shiny clause prompt ----
	private ArrayList<Pokemon> shinyCandidates = new ArrayList<>();
	private Item shinyBall;
	private int shinyChoice;
	
	private void startShinyReplacePrompt(Pokemon shiny, Item ball) {
		shinyCandidates = gp.player.p.getShinyReplacementCandidates(shiny);
		shinyBall = ball;
		shinyChoice = 0;
		Task t = Task.createTask(Task.REPLACE_SHINY, "", shiny);
		t.start = 0;
		Task.insertTask(t, 0);
	}
	
	private void drawReplaceShinyWindow() {
		Pokemon shiny = currentTask.p;
		int idx = Math.max(0, Math.min(currentTask.start, shinyCandidates.size() - 1));
		if (shinyCandidates.isEmpty()) {
			currentTask = null;
			return;
		}
		Pokemon target = shinyCandidates.get(idx);
		boolean multiple = shinyCandidates.size() > 1;
		currentDialogue = Item.breakString("Your Shiny Clause lets " + shiny.name() + " replace " + target.nickname + " (Lv. " + target.level
				+ ", met at " + target.metAt + (multiple ? ") [" + (idx + 1) + "/" + shinyCandidates.size() + "]" : ")") + ". "
				+ target.nickname + " will be kept in the boxes as fainted and can't be revived.", 63);
		
		String[] options = multiple ? new String[] {"Replace", "Next", "Let go"} : new String[] {"Replace", "Let go"};
		int x = gp.tileSize * 11;
		int height = (int) (gp.tileSize * (1.0 + options.length * 0.9));
		int y = gp.tileSize * 4 - (height - (int) (gp.tileSize * 2.5));
		drawSubWindow(x, y, gp.tileSize * 3, height);
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			if (shinyChoice > 0) shinyChoice--;
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			if (shinyChoice < options.length - 1) shinyChoice++;
		}
		int ty = y + gp.tileSize;
		for (int i = 0; i < options.length; i++) {
			g2.drawString(options[i], x + gp.tileSize, ty);
			if (shinyChoice == i) g2.drawString(">", x + gp.tileSize - 24, ty);
			ty += (int) (gp.tileSize * 0.9);
		}
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			String choice = options[shinyChoice];
			if (choice.equals("Next")) {
				currentTask.start = (idx + 1) % shinyCandidates.size();
				return;
			}
			if (choice.equals("Replace")) {
				String oldName = target.nickname;
				if (gp.player.p.replaceWithShiny(shiny, target, shinyBall)) {
					Task end = Task.createTask(Task.END, Item.breakString("Replaced " + oldName + " with " + shiny.name() + "!", 63));
					Task.insertTask(end, 0);
					Task nick = Task.createTask(Task.NICKNAME, "Would you like to nickname " + shiny.name() + "?", shiny);
					nick.wipe = true;
					Task.insertTask(nick, 0);
				} else {
					Task end = Task.createTask(Task.END, Item.breakString("There's no room in your boxes to keep " + oldName + ", so " + shiny.name() + " got away.", 63));
					Task.insertTask(end, 0);
				}
			} else {
				Task end = Task.createTask(Task.END, "You let " + shiny.name() + " go.");
				Task.insertTask(end, 0);
			}
			shinyCandidates = new ArrayList<>();
			shinyChoice = 0;
			currentTask = null;
		}
	}
	
	protected void endTask() {
		subState = COOLDOWN_STATE;
		userX = (int) userOriginalPos.getX();
		userY = (int) userOriginalPos.getY();
		foeX = (int) foeOriginalPos.getX();
		foeY = (int) foeOriginalPos.getY();
	}

	protected void cooldownState() {
		currentTask = null;
		cooldownCounter++;
		if (cooldownCounter >= 50) {
			cooldownCounter = 0;
			currentAbility = null;
			subState = TASK_STATE;
		}
	}

	protected void taskState() {
		if (!tasks.isEmpty() && currentTask == null) {
			currentTask = tasks.remove(0);
		}
		
		if (currentTask != null) {
			drawTask();
		}
		
		if (tasks.isEmpty() && currentTask == null) {
			subState = IDLE_STATE;
			startFoePrecompute();
		}
	}

	protected void startFoePrecompute() {
		if (foe.trainerOwned() && foeMoveFuture == null) {
			foeMoveFuture = aiExecutor.submit(() -> foe.bestMove2(user, difficulty));
		}
	}

	protected void drawAbility() {		
		if (currentTask != null && currentTask.type == Task.ABILITY) abilityCounter++;
		
		int x = gp.screenWidth - (4 * gp.tileSize);
		int y = gp.screenHeight - (6 * gp.tileSize);
		int width = gp.tileSize * 4;
		int height = gp.tileSize * 2;
		
		drawSubWindow(x, y, width, height);
		x += gp.tileSize * 2;
		y += gp.tileSize * 3 / 4;
		String topText = currentAbilityHost.nickname + "'s";
		g2.drawString(topText, this.getCenterAlignedTextX(topText, x), y);
		y += gp.tileSize * 3 / 4;
		String bottomText = currentAbility.toString() + ":";
		g2.drawString(bottomText, this.getCenterAlignedTextX(bottomText, x), y);
		
		if (abilityCounter > 25) {
			abilityCounter = 0;
			currentTask = null;
		}
	}

	protected void drawTask() {
		String message = null;
		switch (currentTask.type) {
		case Task.TEXT:
			message = currentTask.message.contains("\n") ? currentTask.message : Item.breakString(currentTask.message, 63);
			displayMessage(message);
			if (currentTask.wipe && currentTask.p != null) {
				currentTask.p.spriteVisible = true;
			}
			break;
		case Task.DAMAGE:
			if (!currentTask.p.isVisible()) {
				currentTask = null;
				return;
			}
			currentDialogue = currentTask.message;
			if (currentTask.wipe) {
				if (currentTask.foe != null) currentTask.foe.spriteVisible = true;
			}
			if (currentTask.p == user) {
				userBarHP = stepBar(userHP, userBarHP, maxUserHP, currentTask.finish);
				userHP = (int) Math.ceil(userBarHP);
				if (userBarHP == currentTask.finish) {
					endTask();
				}
			} else {
				foeBarHP = stepBar(foeHP, foeBarHP, maxFoeHP, currentTask.finish);
				foeHP = (int) Math.ceil(foeBarHP);
				if (foeBarHP == currentTask.finish) {
					endTask();
				}
			}
			break;
		case Task.ABILITY:
			currentAbilityHost = currentTask.p;
			currentAbility = currentTask.ability;
			break;
		case Task.SWAP_IN:
			currentDialogue = currentTask.message;
			if (currentTask.wipe) { // player side
				user = currentTask.p;
				tempUser = currentTask.foe;
				userHP = tempUser == null ? user.currentHP : tempUser.currentHP;
				maxUserHP = tempUser == null ? user.getStat(0) : tempUser.getStat(0);
				userStatus = tempUser == null ? user.status : tempUser.status;
				userExp = tempUser == null ? user.exp : tempUser.exp;
				userExpMax = tempUser == null ? user.expMax : tempUser.expMax;
				userLevel = tempUser == null ? user.level : tempUser.level;
				userName = tempUser == null ? user.nickname : tempUser.nickname;
				userType = tempUser == null ? new PType[] {user.type1, user.type2} : new PType[] {tempUser.type1, tempUser.type2};
				drawUserPokeball(true);
			} else {
				foe = currentTask.p;
				tempFoe = currentTask.foe;
				foeHP = tempFoe == null ? foe.currentHP : tempFoe.currentHP;
				maxFoeHP = tempFoe == null ? foe.getStat(0) : tempFoe.getStat(0);
				foeStatus = tempFoe == null ? foe.status : tempFoe.status;
				foeLevel = tempFoe == null ? foe.level : tempFoe.level;
				foeName = tempFoe == null ? foe.nickname : tempFoe.nickname;
				foeType = tempFoe == null ? new PType[] {foe.type1, foe.type2} : new PType[] {tempFoe.type1, tempFoe.type2};
				drawFoePokeball(true);
			}
			if (counter >= 100) {
				counter = 0;
				if (currentTask.p.playerOwned()) moveNum = 0;
				if (currentTask.wipe) {
					tempUser = null;
				} else {
					tempFoe = null;
				}
				currentTask = null;
			}
			break;
		case Task.SWAP_OUT:
			currentDialogue = currentTask.message;
			if (currentTask.wipe) { // player side
				drawUserPokeball(false);
			} else if (currentTask.p.trainerOwned()) {
				drawFoePokeball(false);
			} else {
				counter++;
			}
			if (counter >= 100) {
				counter = 0;
				endTask();
			}
			break;
		case Task.FAINT:
			currentDialogue = currentTask.message;
			counter++;
			if (counter >= 75) {
				currentTask.p.setVisible(false);
				if (foe.trainerOwned()) foeFainted = foe.trainer.getNumFainted();
			}
			if (counter >= 100) {
				counter = 0;
				if (currentTask.p.playerOwned() && hasAlive() && !gp.player.p.wiped()) {
					Task.addTask(Task.PARTY, "");
				}
				endTask();
			}
			break;
		case Task.END:
			if (tasks.size() != 0 && !currentTask.wipe) {
				tasks.add(currentTask);
				currentTask = null;
				return;
			}
			if (currentTask.wipe) gp.wipe(user, foe);
			subState = END_STATE;
			break;
		case Task.PARTY:
			currentDialogue = "";
			cancellableParty = false;
			partyNum = 0;
			baton = currentTask.wipe;
			subState = PARTY_SELECTION_STATE;
			break;
		case Task.STATUS:
			message = currentTask.message.contains("\n") ? currentTask.message : Item.breakString(currentTask.message, 63);
			displayMessage(message);
			if (currentTask.p == user) {
				userStatus = currentTask.status;
			} else {
				foeStatus = currentTask.status;
			}
			break;
		case Task.CATCH:
			currentDialogue = currentTask.message;
			drawFoePokeball(false, currentTask.item);
			if (counter >= 75) {
				counter = 0;
				if (currentTask.wipe) {
					if (gp.player.p.isShinyReplacement(foe)) {
						// Replacement shiny clause: don't hand the shiny to catchPokemon (it would reject it as a dupe), ask which Pokemon it replaces
						startShinyReplacePrompt(foe, currentTask.item);
					} else {
						boolean caughtBefore = gp.player.p.pokedex[foe.id] == 2;
						boolean caught = user.getPlayer().catchPokemon(foe, true, currentTask.item);
						if (caught && caughtBefore) setNicknaming(true);
					}
				} else {
					currentTask.p.setVisible(true);
					Task.addTask(Task.TEXT, "Oh no, " + foe.name() + " broke free!");
					turn(null, foe.randomMove());
					setupBalls();
				}
				currentTask = null;
			}
			break;
		case Task.REPLACE_SHINY:
			currentDialogue = currentTask.message;
			drawReplaceShinyWindow();
			break;
		case Task.NICKNAME:
			currentDialogue = currentTask.message;
			setNickname(currentTask.p, true);
			if (currentTask.wipe) {
				currentTask.wipe = false;
				setNicknaming(true);
			}
			if (nicknaming == 0) {
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					foe.nickname = nickname.toString().trim();
					nickname = new StringBuilder();
					if (foe.nickname == null || foe.nickname.trim().isEmpty()) foe.nickname = foe.name();
					nicknaming = -1;
					currentTask = null;
				}
			}
			break;
		case Task.EXP:
			currentDialogue = currentTask.message;
			if (currentTask.p.isVisible()) {
				if (userExp < currentTask.finish) {
					int step = Math.max(1, userExpMax / 90);
					userExp = Math.min(currentTask.finish, userExp + step);
				} else {
					endTask();
				}
			} else {
				endTask();
			}
			break;
		case Task.LEVEL_UP:
			currentDialogue = currentTask.message;
			if (currentTask.p.isVisible()) {
				userLevel++;
				userExp = 0;
				userExpMax = currentTask.start;
				userHP += currentTask.finish;
				maxUserHP += currentTask.finish;
			}
			endTask();
			break;
		case Task.MOVE:
			drawMoveOptions(currentTask.move, currentTask.p);
			break;
		case Task.EVO:
			drawEvolution(currentTask);
			break;
		case Task.WEATHER:
			displayMessage(currentTask.message);
			weather = currentTask.fe;
			break;
		case Task.TERRAIN:
			displayMessage(currentTask.message);
			terrain = currentTask.fe;
			break;
		case Task.SPRITE:
			if (currentTask.p == user) {
				user.setSprites();
				maxUserHP = currentTask.p.getStat(0);
				userName = currentTask.p.nickname;
				userType = currentTask.types;
			} else {
				foe.setSprites();
				maxFoeHP = currentTask.p.getStat(0);
				foeName = currentTask.p.nickname;
				foeType = currentTask.types;
			}
			currentTask = null;
			break;
		case Task.SEMI_INV:
			message = currentTask.message.contains("\n") ? currentTask.message : Item.breakString(currentTask.message, 64);
			showMessage(message);
			currentTask.p.spriteVisible = currentTask.wipe;
			break;
		case Task.EVOLUTION:
		case Task.TYPES:
			if (currentTask.p == user) {
				userType = currentTask.types;
				userName = currentTask.p.nickname;
			} else {
				foeType = currentTask.types;
				foeName = currentTask.p.nickname;
			}
			if (!currentTask.message.isEmpty()) {
				showMessage(currentTask.message);
			} else {
				endTask();
			}
			break;
		case Task.USE_MOVE:
			drawMoveAnimation();
			if (currentTask != null) {
				currentDialogue = currentTask.message.contains("\n") ? currentTask.message : Item.breakString(currentTask.message, 64);
				currentTask.p.spriteVisible = currentTask.wipe;
			}
			break;
		case Task.STAT:
			drawStatChange();
			currentDialogue = currentTask.message.contains("\n") ? currentTask.message : Item.breakString(currentTask.message, 63);
			break;
		case Task.SHINY:
			currentDialogue = currentTask.message;
			drawShinySparkle();
			break;
		case Task.POKEDEX:
			if (drawPokedexRegistration()) currentTask = null;
			break;
		}
	}
	
	/**
	 * A method for determining whether to pause and wait for the user's input
	 * If this is the last task before idling, then the message will not pause
	 * @param message to be displayed
	 */
	protected void displayMessage(String message) {
		if (tasks.isEmpty()) {
			showMessage(message);
		} else {
			currentDialogue = message;
			endTask();
		}
	}
	
	public void drawSummary(Pokemon foe) {
		drawCalcWindow();
		
		super.drawSummary(foe);
		
		if (gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(user, null, foe, true);
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			if (moveSummaryNum == -1) {
				subState = BattleUI.PARTY_SELECTION_STATE;
			} else {
				moveSummaryNum = -1;
				moveSwapNum = -1;
			}
		}
	}
	
	protected void drawIdleScreen() {
		currentDialogue = "What will\n" + user.nickname + " do?";
		currentAbility = null;
		drawDialogueScreen(false);
		drawCalcWindow();
		if (gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(user, null, foe, true);
		}
		drawCatchWindow();
		drawActionScreen(user);
		String dText = foe.trainerOwned() ? "Foe" : commandNum < 0 && ballIndex >= 0 ? "Info" : null;
		if (!showFoeSummary) drawToolTips("OK", null, null, dText, "Calc");
	}

	protected void drawUser() {
		if (user == null) return; // hasn't started yet
		Pokemon draw = user.trainer == null ? user : user.trainer.findVisiblePokemon();
		if (draw == null) return;
		if (draw.spriteVisible) drawUserSprite(draw);
		drawHPImage(draw);
		drawHPBar(draw, barValue(userHP, userBarHP), maxUserHP);
		drawNameLabel(draw, userName, userLevel);
		drawUserHP();
		drawStatus(draw);
		drawTypes(draw);
		drawExpBar();
	}

	protected void drawFoe() {
		if (foe == null) return; // hasn't started yet
		Pokemon draw = foe.trainerOwned() ? foe.trainer.findVisiblePokemon() : foe;
		if (draw == null || !draw.isVisible()) return;
		drawHPImage(draw);
		drawHPBar(draw, barValue(foeHP, foeBarHP), maxFoeHP);
		drawNameLabel(draw, foeName, foeLevel);
		if (draw.spriteVisible) drawFoeSprite(draw);
		drawStatus(draw);
		drawTypes(draw);
		drawCaughtIndicator();
	}
	
	private double barValue(int hp, double bar) {
		return Math.ceil(bar) == hp ? bar : hp;
	}
	
	private double stepBar(int hp, double bar, int maxHP, int finish) {
		double cur = barValue(hp, bar);
		double step = maxHP <= 1 ? 1.0 / 40.0 : 1.0;
		if (cur > finish) cur = Math.max(finish, cur - step);
		else if (cur < finish) cur = Math.min(finish, cur + step);
		return cur;
	}

	protected void drawCaughtIndicator() {
		if (foe.playerOwned() || (foe.trainerOwned() && !catchable) || user.getPlayer().pokedex[foe.id] != 2) return;
		g2.drawImage(ballIcon, 454, 50, null);
	}
	
	protected void drawUserParty() {
		int x = 10;
		int y = 10;
		drawPartyIcons(user, x, y);
	}
	
	private void drawPartyIcons(Pokemon current, int x, int y) {
		if (current == null) return;
		int width = 20;
		Pokemon[] team = current.trainer.getSlotOrderedTeam();
		for (Pokemon p : team) {
			BufferedImage image;
			if (p == null || p instanceof Egg) {
				image = emptyIcon;
			} else if (p.isVisible()) {
				image = currentIcon;
			} else if (hasPendingSwapIn(p)) {
				// hasn't been sent out on screen yet: keep showing the pre-turn icon
				image = shownPartyIcons.getOrDefault(p, ballIcon);
			} else {
				image = p.isFainted() ? faintedIcon : p.status != Status.HEALTHY ? statusedIcon : ballIcon;
				shownPartyIcons.put(p, image);
			}
			g2.drawImage(image, x, y, null);
			x += width;
		}
	}
	
	private boolean hasPendingSwapIn(Pokemon p) {
		if (currentTask != null && currentTask.type == Task.SWAP_IN && currentTask.p == p) return true;
		for (int i = 0; i < tasks.size(); i++) {
			Task t = tasks.get(i);
			if (t.type == Task.SWAP_IN && t.p == p) return true;
		}
		return false;
	}
	
	protected void drawFoeParty() {
		if (!foe.trainerOwned() || staticID > 0) return;
		int x = gp.screenWidth - 130;
		int y = 10;
		
		drawPartyIcons(foe, x, y);
	}

	protected void drawStatus(Pokemon p) {
		if (p.playerOwned()) {
			if (userStatus != Status.HEALTHY) g2.drawImage(userStatus.getImage(), 339, 326, null);
		} else {
			if (foeStatus != Status.HEALTHY) g2.drawImage(foeStatus.getImage(), 232, 78, null);
		}
	}

	protected void drawTypes(Pokemon p) {
		boolean player = p.trainer == user.trainer;
		PType[] types = player ? userType : foeType;
		if (player) {
			g2.drawImage(types[0].getImage(), 340, 298, null);
			if (types[1] != null) g2.drawImage(types[1].getImage(), 364, 298, null);
		} else {
			g2.drawImage(types[0].getImage(), 232, 50, null);
			if (types[1] != null) g2.drawImage(types[1].getImage(), 256, 50, null);
		}
	}

	protected void drawHPImage(Pokemon p) {
		if (p.playerOwned()) {
			g2.drawImage(userHPBar, 302, 280, null);
		} else {
			g2.drawImage(foeHPBar, 222, 39, null);
		}
	}

	protected void drawUserHP() {
		g2.setColor(Color.BLACK);
		g2.setFont(g2.getFont().deriveFont(24F));
		String hpLabel = userHP + " / " + maxUserHP;
		g2.drawString(hpLabel, this.getCenterAlignedTextX(hpLabel, 490), 362);
		
	}

	protected void drawDialogueState() {
		int x = gp.screenWidth - gp.tileSize;
		int y = gp.screenHeight - gp.tileSize;
		int width = gp.tileSize / 2;
		int height = gp.tileSize / 2;
		g2.setColor(Color.WHITE);
		g2.fillPolygon(new int[] {x, (x + width), (x + width / 2)}, new int[] {y, y, y + height}, 3);
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			switch(subState) {
			case STARTING_STATE:
				setStartingTasks();
				break;
			case END_STATE:
				if (tasks.isEmpty()) {
					user.setVisible(false);
					foeMoveFuture = null;
					gp.endBattle(index, staticID, foe);
					if (gp.gameState != GamePanel.TASK_STATE) gp.gameState = GamePanel.PLAY_STATE;
				}
				break;
			case MOVE_MESSAGE_STATE:
				subState = MOVE_SELECTION_STATE;
				break;
			}
			dialogueState = DIALOGUE_FREE_STATE;
			currentDialogue = "";
			currentTask = null;
			currentAbility = null;
		}
	}
	
	protected void setStartingTasks() {
		shownPartyIcons.clear();
		if (gp.player.p.difficulty == Player.EXTREME && !selectedLead && foe.trainerOwned()) {
			subState = CHOOSE_LEAD_STATE;
			return;
		}
		
		subState = TASK_STATE;
		
		if (user.isFainted()) {
			// Make sure the front Pokemon isn't fainted
			int index = 0;
			Pokemon user = gp.player.p.getCurrent();
			while (user.isFainted() || (gp.player.p.nuzlocke && user.isOverLevelCap(gp.player.p.badges, gp.player.p))) {
				Pokemon.createTask = false;
				gp.player.p.swapToFront(gp.player.p.team[++index], index, null);
				user = gp.player.p.getCurrent();
				Pokemon.createTask = true;
			}
			this.user = user;
		}
		
		gp.player.p.clearBattled();
		gp.player.p.amulet = user.item == Item.AMULET_COIN;
		user.battled = true;
		
		foeMoveFuture = null;
		
		tempUser = user.clone();
		tempFoe = foe.clone();
		partyNum = 0;
		
		field = new Field();
		user.getFieldEffects().clear();
		foe.getFieldEffects().clear();
		Pokemon.field = field;
		userHP = user.currentHP;
		maxUserHP = user.getStat(0);
		invalidEncounter = false;
		if (gp.player.p.nuzlocke && !gp.player.p.canCatchPokemonHere(PlayerCharacter.getMetAt(), foe) && !gp.player.p.bag.contains(Item.TEMPLE_BALL) && !gp.player.p.canCatchShiny(foe)) {
			invalidEncounter = true;
		}
		
		if (foe.trainerOwned() && staticID == -1) {
			Task.addSwapInTask(foe, false);
			foeFainted = foe.trainer.getNumFainted();
		} else {
			if (foe.shiny) {
				Task.addTask(Task.SHINY, currentDialogue, foe);
			}
		}
		foe.checkOmniBoost();
		Task.addSwapInTask(user, true);
		if (staticID == 235) { // dragowrath
			for (Pokemon p : user.getPlayer().team) {
				if (p != null && p.item != null) {
					p.lostItem = p.item;
					p.item = null;
					Task.addTask(Task.TEXT, p.nickname + " dropped its " + p.lostItem.toString() + " in a panic!");
				}
			}
		}
		
		if (user.getAbility(field) == Ability.NEUTRALIZING_GAS) {
			Task.addAbilityTask(user);
			Task.addTask(Task.TEXT, "Neutralizing gas filled the area!");
			field.setEffect(field.new FieldEffect(Effect.NEUTRALIZING_GAS), false);
		} else if (foe.getAbility(field) == Ability.NEUTRALIZING_GAS) {
			Task.addAbilityTask(foe);
			Task.addTask(Task.TEXT, "Neutralizing gas filled the area!");
			field.setEffect(field.new FieldEffect(Effect.NEUTRALIZING_GAS), false);
		}
		
		Pokemon fasterInit = user.getFaster(foe, 0, 0, field);
		Pokemon slowerInit = fasterInit == user ? foe : user;
		boolean slowerSwapIn = true;
		fasterInit.swapIn(slowerInit, true);
		if (slowerInit.playerOwned()) {
			if (slowerInit.trainer.hasValidMembers(foe) && hasAlive() && slowerInit.hasStatus(Status.SWITCHING)) {
				Task.addTask(Task.PARTY, "");
				subState = TASK_STATE;
				slowerSwapIn = false;
				return;
			}
		} else {
			if (slowerInit.trainer != null && slowerInit.trainer.hasValidMembers(foe) && slowerInit.hasStatus(Status.SWITCHING)) {
				slowerInit = foe.trainer.swapOut2(fasterInit, FREE_SWITCH, false, false);
				if (slowerInit == user) { user = slowerInit; }
				else { foe = slowerInit; }
				slowerSwapIn = false;
			}
		}
		
		if (slowerSwapIn) slowerInit.swapIn(fasterInit, true);
		if (fasterInit.playerOwned()) {
			if (fasterInit.trainer.hasValidMembers(foe) && hasAlive() && fasterInit.hasStatus(Status.SWITCHING)) {
				Task.addTask(Task.PARTY, "");
				subState = TASK_STATE;
				return;
			}
		} else {
			if (fasterInit.trainer != null && fasterInit.trainer.hasValidMembers(foe) && fasterInit.hasStatus(Status.SWITCHING)) {
				fasterInit = foe.trainer.swapOut2(slowerInit, FREE_SWITCH, false, false);
				if (fasterInit == user) { user = fasterInit; }
				else { foe = fasterInit; }
			}
		}
	}

	protected void drawFoePokeball(boolean arriving, Item ballType) {
		counter++;
		if (arriving) {
			if (counter < 50) {
				if (arriving) g2.drawImage(ballType.getImage2(), 570, 188, null);
			} else {
				foe.setVisible(true);
				foe.spriteVisible = true;
			}
		} else {
			if (counter >= 50) {
				currentTask.p.setVisible(false);
				g2.drawImage(ballType.getImage2(), 570, 188, null);
			}
		}
	}
	
	protected void drawFoePokeball(boolean arriving) {
		drawFoePokeball(arriving, arriving ? foe.ball : currentTask.p.ball);
	}
	
	protected void drawUserPokeball(boolean arriving) {
		counter++;
		if (arriving) {
			if (counter < 50) {
				g2.drawImage(user.ball.getBackImage(), 133, 348, null);
			} else {
				user.setVisible(true);
				user.spriteVisible = true;
			}
		} else {
			if (counter >= 50) {
				currentTask.p.setVisible(false);
				g2.drawImage(currentTask.p.ball.getBackImage(), 133, 348, null);
			}
		}
	}
	
	protected void drawFoeSprite(Pokemon p) {
		g2.drawImage(p.getFrontSprite(), foeX, foeY, null);
	}
	
	protected void drawUserSprite(Pokemon p) {
		g2.drawImage(p.getBackSprite(), userX, userY, null);
	}

	protected void drawHPBar(Pokemon p, double amt, double maxHP) {
		double hpRatio = amt / maxHP;
		g2.setColor(getHPBarColor(hpRatio));
		int x;
		int y;
		int width = amt == 0 ? 0 : Math.max((int) (hpRatio * 120), 1);
		int height = 8;
		if (p.playerOwned()) {
			x = 426;
			y = 330;
		} else {
			x = 319;
			y = 82;
		}
		g2.fillRect(x, y, width, height);
		g2.setColor(getHPBarColor(hpRatio).darker());
		g2.fillRect(x, y, width, 3);
	}
	
	protected void drawExpBar() {
		double xpRatio = userExp * 1.0 / userExpMax;
		int x = 386;
		int y = 370;
		int width = (int) (xpRatio * 160);
		int height = 5;
		g2.setColor(new Color(30, 60, 200, 200));
		g2.fillRect(x, y, width, height);
		
	}
	
	protected void drawNameLabel(Pokemon p, String name, int level) {
		g2.setColor(Color.BLACK);
		g2.setFont(g2.getFont().deriveFont(24F));
		
		int x;
		int y;
		int levelX;
		int levelY;
		g2.setFont(g2.getFont().deriveFont(getFontSize(name, gp.tileSize * 2.5F)));
		
		if (p.playerOwned()) {
			x = getRightAlignedTextX(name, 494);
			y = 318;
			levelX = 523;
			levelY = 318;
		} else {
			x = getRightAlignedTextX(name, 387);
			y = 70;
			levelX = 416;
			levelY = 70;
		}
		g2.drawString(name, x, y);
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.drawString(level + "", levelX, levelY);
	}

	protected String getStateName() {
		switch (subState) {
		case STARTING_STATE: return "Starting State";
		case IDLE_STATE: return "Idle State";
		case TASK_STATE: return "Task State";
		case MOVE_SELECTION_STATE: return "Move Select State";
		case PARTY_SELECTION_STATE: return "Party Select State";
		case COOLDOWN_STATE: return "Cooldown State";
		case END_STATE: return "End State";
		default: return "Not added to getStateName() yet";
		}
		
	}
	
	protected String getDialogueStateName() {
		switch (dialogueState) {
		case DIALOGUE_FREE_STATE: return "Dialogue Free State";
		case DIALOGUE_WAITING_STATE: return "Dialogue Waiting State";
		case DIALOGUE_STATE: return "Dialogue State";
		default: return "Not added to getDialogueStateName() yet";
		}
		
	}
	
	protected void drawActionScreen(Pokemon p) {
		int x = gp.tileSize * 6;
		int y = gp.screenHeight - (gp.tileSize * 4);
		int width = gp.screenWidth - x;
		int height = gp.tileSize * 4;
		
		drawActionBackground(p, x, y, width, height);
		
		x += gp.tileSize;
		y += gp.tileSize / 4;
		width = (int) (gp.tileSize * 3.5);
		height = (int) (gp.tileSize * 1.5);
		g2.setFont(g2.getFont().deriveFont(48F));
		
		g2.setColor(Color.RED.darker());
		g2.fillRoundRect(x, y, width, height, 10, 10);
		g2.setColor(Color.WHITE);
		g2.drawString("FIGHT", x + 30, y + 50);
		if (commandNum == 0) {
			g2.drawRoundRect(x, y, width, height, 10, 10);
			if (gp.keyH.wPressed && !showFoeSummary) {
				gp.keyH.wPressed = false;
				subState = MOVE_SELECTION_STATE;
			}
		}
		
		x += width + gp.tileSize;
		g2.setColor(Color.GREEN.darker());
		g2.fillRoundRect(x, y, width, height, 10, 10);
		g2.setColor(Color.WHITE);
		g2.drawString("PARTY", x + 30, y + 50);
		if (commandNum == 1) {
			g2.drawRoundRect(x, y, width, height, 10, 10);
			if (gp.keyH.wPressed && !showFoeSummary) {
				gp.keyH.resetKeys(false);
				currentDialogue = "";
				cancellableParty = true;
				subState = PARTY_SELECTION_STATE;
			}
		}
		
		x = gp.tileSize * 7;
		y += height + 16;
		g2.setColor(Color.YELLOW.darker());
		g2.fillRoundRect(x, y, width, height, 10, 10);
		g2.setColor(Color.WHITE);
		g2.drawString("INFO", x + 30, y + 50);
		if (commandNum == 2) {
			g2.drawRoundRect(x, y, width, height, 10, 10);
			if (gp.keyH.wPressed && !showFoeSummary) {
				gp.keyH.wPressed = false;
				currentDialogue = "";
				subState = INFO_STATE;
			}
		}
		
		x += width + gp.tileSize;
		g2.setColor(Color.BLUE.darker());
		g2.fillRoundRect(x, y, width, height, 10, 10);
		g2.setColor(Color.WHITE);
		g2.drawString("RUN", x + 30, y + 50);
		if (commandNum == 3) {
			g2.drawRoundRect(x, y, width, height, 10, 10);
			if (gp.keyH.wPressed && !showFoeSummary) {
				gp.keyH.wPressed = false;
				subState = TASK_STATE;
				if (foe.trainerOwned()) {
					Task.addTask(Task.TEXT, staticID < 0 ? "No! There's no running from a trainer battle!" : "The Pokemon's presense is keeping you from fleeing!");
				} else {
					Pokemon faster = user.getFaster(foe, 0, 0, field);
					boolean isFaster = faster == user || user.getItem(field) == Item.SHED_SHELL || user.type1 == PType.GHOST || user.type2 == PType.GHOST;
					
					if (isFaster || new Random().nextBoolean()) {
						Task.addTask(Task.END, "Got away safely!");
					} else {
						Task.addTask(Task.TEXT, "Couldn't escape!");
						foeMove = foe.randomMove();
						turn(null, foeMove);
					}
				}
			}
		}
		
		if (gp.keyH.dPressed) {
			gp.keyH.dPressed = false;
			if (commandNum < 0 && ballIndex >= 0) {
				moveSummaryNum = -1;
				showFoeSummary = !showFoeSummary;
			} else if (foe.trainerOwned() && !catchable) {
				if (foeSummary == null && !showFoeSummary) foeSummary = foe;
				if (showFoeSummary) foeSummary = null;
				moveSummaryNum = -1;
				showFoeSummary = !showFoeSummary;
			}
		}
		if (gp.keyH.upPressed) {
			if (commandNum > 1 || (shouldDrawCatchWindow() && !showFoeSummary)) {
				gp.keyH.upPressed = false;
				commandNum -= 2;
			}
		}
		if (gp.keyH.downPressed) {
			if (commandNum < 2 && !showFoeSummary) {
				gp.keyH.downPressed = false;
				commandNum += 2;
			}
		}
		if (gp.keyH.leftPressed) {
			gp.keyH.leftPressed = false;
			if (commandNum >= 0) {
				if (!showFoeSummary) {
					if (commandNum % 2 == 1) {
						commandNum--;
					}
				} else if (foe.trainerOwned()) {
					if (foeSummary != null && foeSummary.trainer != null && moveSummaryNum < 0) {
						foeSummaryIndex = foeSummary.trainer.indexOf(foeSummary);
						foeSummaryIndex = (foeSummaryIndex - 1 + foeSummary.trainer.team.length) % foeSummary.trainer.team.length;
						foeSummary = foeSummary.trainer.team[foeSummaryIndex];
					}
				}
			} else {
				if ((!foe.trainerOwned() || staticID >= 0) && balls.size() > 1) {
					if (--ballIndex < 0) {
						ballIndex = balls.size() - 1;
					}
				}
			}
		}
		if (gp.keyH.rightPressed) {
			gp.keyH.rightPressed = false;
			if (commandNum >= 0) {
				if (!showFoeSummary) {
					if (commandNum % 2 == 0) {
						commandNum++;
					}
				} else if (foe.trainerOwned()) {
					if (foeSummary != null && foeSummary.trainer != null && moveSummaryNum < 0) {
						foeSummaryIndex = foeSummary.trainer.indexOf(foeSummary);
						foeSummaryIndex = (foeSummaryIndex + 1) % foeSummary.trainer.team.length;
						foeSummary = foeSummary.trainer.team[foeSummaryIndex];
					}
				}
			} else {
				if ((!foe.trainerOwned() || staticID >= 0) && balls.size() > 1) {
					if (++ballIndex >= balls.size()) {
						ballIndex = 0;
					}
				}
			}
		}
		
		if (showFoeSummary) {
			if (commandNum < 0) {
				drawBallInfo();
			} else if (foe.trainerOwned()) {
				drawFoeSummaryParty();
				drawSummary(foeSummary, user);
			}
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				if (moveSummaryNum < 0) {
					foeSummary = null;
					showFoeSummary = false;
				} else {
					moveSummaryNum = -1;
				}
			}
		}
	}
	
	private void drawBallInfo() {
		Entry ballEntry = balls.get(ballIndex);
		int x = gp.tileSize*4;
		int y = gp.tileSize*2;
		int width = gp.tileSize*8;
		int height = gp.tileSize*6;
		
		drawSubWindow(x, y, width, height, 250);
		
		int centerX = x + gp.tileSize * 4;
		y += gp.tileSize;
		
		x += gp.tileSize / 2;
		g2.setFont(g2.getFont().deriveFont(32F));
		String ballTitle = ballEntry.getItem().toString();
		g2.drawString(ballTitle, x, y);
		
		x = (int) (centerX + gp.tileSize * 2.5);
		g2.drawImage(ballEntry.getItem().getImage2(), x, (int) (y - (gp.tileSize*0.75)), null);
		
		x -= 4;
		g2.setFont(g2.getFont().deriveFont(24F));
		String amt = ballEntry.getCount() + " x";
		g2.drawString(amt, getRightAlignedTextX(amt, x), y);
		
		x = centerX;
		y += gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(22F));
		String[] desc = Item.breakString(ballEntry.getItem().getDesc(), 38).split("\n");
		int offset = (int) (gp.tileSize * 0.75);
		for (String s : desc) {
			g2.drawString(s, getCenterAlignedTextX(s, x), y);
			y += offset;
		}
		
		y += gp.tileSize / 2;
		g2.setFont(g2.getFont().deriveFont(28F));
		String formattedCatchRate = user.getCatchRateFormatted(foe, ballEntry, encType);
		g2.drawString(formattedCatchRate, getCenterAlignedTextX(formattedCatchRate, x), y);
		
		drawToolTips("Use", null, "Back", "Back");
	}

	protected void drawFoeSummaryParty() {
		if (!foe.trainerOwned()) return;
		int windowWidth = gp.tileSize * 3;
		
		int x = gp.screenWidth / 2 - windowWidth / 2;
		int y = 0;
		int width = 20;
		int height = gp.tileSize / 2;
		
		Color background = new Color(0, 0, 0, 200);
		g2.setColor(background);
		g2.fillRoundRect(x, y, windowWidth, height, 10, 10);
		
		Color border = new Color(255, 255, 255);
		g2.setColor(border);
		g2.setStroke(new BasicStroke(2));
		g2.drawRoundRect(x+3, y+3, windowWidth-6, height-6, 8, 8);
		
		g2.setStroke(new BasicStroke(5));
		
		x += gp.tileSize / 4;
		y += 4;
		
		int yellowIndex = foeSummary.trainer.indexOf(foeSummary);
		for (int i = 0; i < 6; i++) {
		   BufferedImage image = ballIcon;

			if (i < foe.trainer.getTeam().length) {
				if (foeSummary.trainer.team[i].isFainted()) {
					image = faintedIcon;
				}
				if (i == yellowIndex && foe.isVisible()) {
					image = currentIcon;
				}
			} else {
				image = emptyIcon;
			}
			g2.drawImage(image, x, y, null);
			x += width;
		}
		
	}

	protected void drawMoveSelectionScreen() {
		currentDialogue = "What will\n" + user.nickname + " do?";
		drawDialogueScreen(false);
		drawMoves();
		if (gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(user, null, foe, true);
		}
		if (gp.keyH.dPressed) {
			gp.keyH.dPressed = false;
			showMoveSummary = !showMoveSummary;
		}
		drawCalcWindow();
		drawToolTips("OK", null, "Back", "Info", "Calc");
	}
	
	protected void drawCalcWindow() {
		g2.setFont(g2.getFont().deriveFont(24F));
		int x = gp.screenWidth - (gp.tileSize * 2);
		int y = (int) (gp.screenHeight - (gp.tileSize * 5.5));
		int width = gp.tileSize * 2;
		int height = (int) (gp.tileSize * 1.5);
		
		drawSubWindow(x, y, width, height, 125);
		x += gp.tileSize / 4;
		y += gp.tileSize / 4;
		g2.drawImage(Item.CALCULATOR.getImage2(), x, y, null);
		
		x += gp.tileSize;
		y += gp.tileSize * 0.75;
		
		ToolTip calcKey = new ToolTip(gp, "", "", true, gp.config.calcKey);
		g2.drawString(calcKey.toString(), x, y);
		
	}
	
	public boolean shouldDrawCatchWindow() {
		if (foe.trainerOwned() && (staticID < 0 || !catchable)) return false;
		if (invalidEncounter) return false;
		if (!user.spriteVisible) return false;
		return true;
	}
	
	protected void drawCatchWindow() {
		if (!shouldDrawCatchWindow()) return;
		g2.setFont(g2.getFont().deriveFont(24F));
		int x = gp.screenWidth - (gp.tileSize * 4);
		int y = (int) (gp.screenHeight - (gp.tileSize * 5.5));
		int width = gp.tileSize * 2;
		int height = (int) (gp.tileSize * 1.5);
		
		drawSubWindow(x, y, width, height, 125);
		x += gp.tileSize / 2;
		y += gp.tileSize / 4;
		if (ballIndex >= 0) {
			Entry ballEntry = balls.get(ballIndex);
			g2.drawImage(ballEntry.getItem().getImage2(), x, y, null);
			String amount = ballEntry.getCount() + "";
			g2.drawString(amount, getRightAlignedTextX(amount, x + 44), y + 42);
		}
		if (commandNum < 0) {
			g2.drawRoundRect(x, y, gp.tileSize, gp.tileSize, 12, 12);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (ballIndex >= 0) {
					showFoeSummary = false;
					Entry ballEntry = balls.get(ballIndex);
					Task t = Task.addTask(Task.CATCH, "You threw a " + ballEntry.getItem().toString() + "!", foe);
					t.item = ballEntry.getItem();
					t.setWipe(user.getCapture(foe, ballEntry, encType));
					subState = TASK_STATE;
				}
			}
		}
		g2.setColor(Color.WHITE);
		y += gp.tileSize * 0.75;
		if (balls.size() > 1) {
			g2.drawString("<", x - gp.tileSize / 4, y);
			g2.drawString(">", (int) (x + (gp.tileSize * 1.25) - 7), y);
		}
	}

	protected void drawPartySelectionScreen() {
		drawCalcWindow();
		
		drawParty(null);
		
		if (gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(user, null, foe, true);
		}
		
		String sText = cancellableParty ? "Back" : null;
		drawToolTips("Info", "Swap", sText, null, "Calc");
	}

	protected void drawActionBackground(Pokemon p, int x, int y, int width, int height) {
		Color background = new Color(175, 175, 175);
		g2.setColor(background);
		g2.fillRoundRect(x, y, width, height, 35, 35);
		
		Color border = p.type1.getColor();
		Color border2 = p.type2 == null ? border : p.type2.getColor();
		g2.setPaint(new GradientPaint(x+5, y+5, border, width-10, height-10, border2));
		g2.setStroke(new BasicStroke(5));
		g2.drawRoundRect(x+5, y+5, width-10, height-10, 25, 25);
	}
	
	protected void drawMoves() {
		int x = gp.tileSize * 6;
		int y = gp.screenHeight - (gp.tileSize * 4);
		int width = gp.screenWidth - x;
		int height = gp.tileSize * 4;
		
		drawActionBackground(user, x, y, width, height);
		
		x += gp.tileSize;
		y += gp.tileSize / 4;
		width = (int) (gp.tileSize * 3.5);
		height = (int) (gp.tileSize * 1.5);
		g2.setFont(g2.getFont().deriveFont(24F));
		Moveslot[] moves = user.moveset;
		for (int i = 0; i < moves.length; i++) {
			if (moves[i] != null) {
				if (i == 2) {
					x = gp.tileSize * 7;
					y += height + 16;
				} else if (i != 0) {
					x += width + gp.tileSize;
				}
				
				Move move = moves[i].move;
				PType mtype = move.getType(user, Pokemon.field);
				Color color = mtype.getColor();
				if (!user.moveUsable(moves[i].move)) color = new Color(100, 100, 100, 200);
				g2.setColor(color);
				g2.fillRoundRect(x, y, width, height, 10, 10);
				String text = moves[i].move.toString();
				g2.setFont(g2.getFont().deriveFont(getFontSize(text, width + gp.tileSize / 2)));
				g2.setColor(moves[i].getPPColor());
				g2.drawString(text, getCenterAlignedTextX(text, (x + width / 2)), y + 30);
				g2.setFont(g2.getFont().deriveFont(24F));
				String pp = showMoveSummary ? moves[i].move.cat == 2 ? "Status" : mtype.effectiveness(foe, user, moves[i].move) : moves[i].currentPP + " / " + moves[i].maxPP;
				g2.drawString(pp, getCenterAlignedTextX(pp, (x + width / 2)), y + 55);
				if (moveNum == i) {
					g2.setColor(Color.WHITE);
					g2.drawRoundRect(x, y, width, height, 10, 10);
				}
			}
		}
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (gp.player.p.nuzlocke && user.level > Trainer.getLevelCap(gp.player.p.getEffectiveBadges(foe), gp.player.p)) {
				if (user.getPlayer().canSwitch(foe)) {
					subState = MOVE_MESSAGE_STATE;
					showMessage(user.nickname + " is over the level cap: switch it out!");
				} else {
					wipe();
				}
				return;
			}
			
			if (moves[moveNum].currentPP == 0 && !user.movesetEmpty()) {
				subState = MOVE_MESSAGE_STATE;
				showMessage("No more PP remaining!");
				return;
			}
			if (!user.moveUsable(moves[moveNum].move) && !user.movesetEmpty()) {
				subState = MOVE_MESSAGE_STATE;
				showMessage(moves[moveNum].move + " cannot be used!");
				return;
			}
			Move move = moves[moveNum].move;
			if (user.movesetEmpty()) move = Move.STRUGGLE;
			
			foeMove = foe.trainerOwned() ? resolveFoeMove() : foe.randomMove();
			
			showMoveSummary = false;
			turn(move, foeMove);
		}
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			subState = IDLE_STATE;
			showMoveSummary = false;
		}
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			if (moveNum > 1) {
				moveNum -= 2;
			}
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			if (moveNum < 2 && user.moveset[moveNum + 2] != null) {
				moveNum += 2;
			}
		}
		if (gp.keyH.leftPressed) {
			gp.keyH.leftPressed = false;
			if (moveNum % 2 == 1) {
				moveNum--;
			}
		}
		if (gp.keyH.rightPressed) {
			gp.keyH.rightPressed = false;
			if (moveNum % 2 == 0 && user.moveset[moveNum + 1] != null) {
				moveNum++;
			}
		}
		if (showMoveSummary) {
			drawMoveSummary(gp.tileSize * 3, gp.tileSize * 2, user, foe, moves[moveNum], null);
		}
	}
	
	private Move resolveFoeMove() {
		if (foeMoveFuture == null) {
			// precompute wasn't started (or was already consumed); compute now
			foeMoveFuture = aiExecutor.submit(() -> foe.bestMove2(user, difficulty));
		}
		try {
			MoveDecision d = foeMoveFuture.get();
			foeMoveFuture = null;
			return foe.resolveDecision(d);
		} catch (InterruptedException | ExecutionException e) {
			foeMoveFuture = null;
			Print.error("AI move computation failed", e);
			return foe.getValidMoveset().get(0);
		}
	}
	
	public void turn(Move uMove, Move fMove) {
		boolean foeSwitchedFirst = false;
		if (pendingUserSlot >= 0) {
			int slot = pendingUserSlot;
			pendingUserSlot = -1;
			if (foe.trainer != null && foe.hasStatus(Status.SWAP) && foe.getFaster(user, 0, 0, field) == foe) {
				foe = foe.trainer.swapOut2(user, foe.getStatusNum(Status.SWAP), false, false);
				fMove = null;
				foeMove = null;
				foeSwitchedFirst = true;
			}
			performPlayerSwitch(slot, foe);
		}

		// Priority stuff
		int uP, fP;
		uP = uMove == null ? 0 : uMove.getPriority(user);
		fP = fMove == null ? 0 : fMove.getPriority(foe);
		
		if (uMove != null && fMove != null && !foe.hasStatus(Status.SWAP)) {
			uP = user.checkQuickClaw(uP);
			fP = foe.checkQuickClaw(fP);
		}
		if (uMove != null) uP = user.checkCustap(uP, foe);
		if (fMove != null) fP = foe.checkCustap(fP, user);
		
		Pokemon faster;
		Pokemon slower;
		
		if (uMove == null || fMove == null) {
			faster = uMove == null ? user : foe;
		} else {
			faster = user.getFaster(foe, uP, fP, field);
		}
		
		slower = faster == user ? foe : user;
		
		boolean userCanMove = true;
		boolean foeCanMove = !foeSwitchedFirst;
		int switchSlot = foe.hasStatus(Status.SWAP) ? foe.getStatusNum(Status.SWAP) : FREE_SWITCH;
		
		if (faster == user) { // player Pokemon is faster
			if (switchSlot > 0) { // AI wants to swap out
				slower = foe.trainer.swapOut2(user, switchSlot, false, false);
				foeMove = null;
				foeCanMove = false;
			}
			
			if (uMove == Move.SUCKER_PUNCH && (foeMove == null || fMove == null || fMove.cat == 2)) uMove = Move.FAILED_SUCKER;
			faster.moveInit(slower, uMove, true);
			faster = faster.trainer.getCurrent();
			if (slower.trainer != null && slower != slower.trainer.getCurrent()) {
				slower = slower.trainer.getCurrent();
				foeCanMove = false;
			}
			
			// Check for swap (AI)
			if (foe.trainer != null && foe.trainer.hasValidMembers(foe) && slower.hasStatus(Status.SWITCHING)) {
				slower = foe.trainer.swapOut2(faster, FREE_SWITCH, false, false);
				foeMove = null;
				foeCanMove = false;
			}
			// Check for swap (player)
			if (user.trainer.hasValidMembers(foe) && hasAlive() && faster.hasStatus(Status.SWITCHING)) {
				Task t = Task.addTask(Task.PARTY, "");
				t.wipe = faster.lastMoveUsed == Move.BATON_PASS;
				subState = TASK_STATE;
				return;
			}
			
			if (!(foe.trainer != null && slower != foe.trainer.getCurrent()) && foeCanMove) {
				slower.moveInit(faster, fMove, false);
				faster = faster.trainer.getCurrent();
				if (foe.trainer != null) slower = foe.trainer.getCurrent();
				foeMove = null;
			}
			// Check for swap (AI)
			if (foe.trainer != null && foe.trainer.hasValidMembers(foe) && foeCanMove && slower.hasStatus(Status.SWITCHING)) {
				slower = foe.trainer.swapOut2(faster, FREE_SWITCH, slower.lastMoveUsed == Move.BATON_PASS, false);
			}
			// Check for swap (player)
			if (user.trainer.hasValidMembers(foe) && hasAlive() && faster.hasStatus(Status.SWITCHING)) {
				Task.addTask(Task.PARTY, "");
				subState = TASK_STATE;
				return;
			}
		} else { // enemy Pokemon is faster
			if (switchSlot > 0) { // AI wants to swap out
				faster = foe.trainer.swapOut2(slower, switchSlot, false, false);
				foeMove = null;
				foeCanMove = false;
			}
			
			if (fMove == Move.SUCKER_PUNCH && (uMove == null || uMove.cat == 2)) fMove = Move.FAILED_SUCKER;
			if (foeCanMove) {
				faster.moveInit(slower, fMove, true);
				if (faster.trainer != null) faster = faster.trainer.getCurrent();
				if (slower.trainer != null && slower != slower.trainer.getCurrent()) {
					slower = slower.trainer.getCurrent();
					userCanMove = false;
				}
				foeMove = null;
			}
			// Check for swap (player)
			if (user.trainer.hasValidMembers(foe) && hasAlive() && slower.hasStatus(Status.SWITCHING)) {
				Task.addTask(Task.PARTY, "");
				subState = TASK_STATE;
				return;
			}
			// Check for swap (AI)
			if (foe.trainer != null && foe.trainer.hasValidMembers(foe) && faster.hasStatus(Status.SWITCHING)) {
				faster = foe.trainer.swapOut2(slower, faster.getStatusNum(Status.SWITCHING), faster.lastMoveUsed == Move.BATON_PASS, false);
				foeCanMove = false;
				foeMove = null;
			}
			
			if (userCanMove) {
				slower.moveInit(faster, uMove, false);
				if (faster.trainer != null) faster = faster.trainer.getCurrent();
				slower = slower.trainer.getCurrent();
			}
			// Check for swap (AI)
			if (foe.trainer != null && foe.trainer.hasValidMembers(foe) && faster.hasStatus(Status.SWITCHING)) {
				faster = foe.trainer.swapOut2(slower, FREE_SWITCH, false, false);
			}
			// Check for swap
			if (user.trainer.hasValidMembers(foe) && hasAlive() && slower.hasStatus(Status.SWITCHING)) {
				Task t = Task.addTask(Task.PARTY, "");
				t.wipe = slower.lastMoveUsed == Move.BATON_PASS;
				subState = TASK_STATE;
				return;
			}
		}
		subState = TASK_STATE;
		
		if (hasAlive()) faster.endOfTurn(slower);
		if (hasAlive()) slower.endOfTurn(faster);
		if (hasAlive()) field.endOfTurn(faster, slower);
		
		Pokemon next = foe.trainer == null ? foe : foe.trainer.getCurrent();
		while (next.isFainted() || next.hasStatus(Status.SWITCHING)) {
			if (foe.trainer != null) {
				if (foe.trainer.hasNext()) {
					boolean userSide = foe.trainer.hasUser(user);
					if (!next.isFainted()) {
						next = foe.trainer.swapOut2(user, FREE_SWITCH, false, false);
					} else {
						if (userNeedsReplacement()) {
							// both sides need a replacement: the AI commits to a slot now, from the player's TEAM only, and
							// does not enter until the player has picked theirs (drawParty -> enterSimultaneousReplacements).
							pendingFoeSlot = foe.trainer.pickSimultaneousReplacement(user.trainer, AIConfig.forDifficulty(user.getPlayer().difficulty));
							if (pendingFoeSlot >= 0) break;
						}
						next = foe.trainer.next(user, userSide);
						Task.addSwapInTask(next, userSide);
						next.swapIn(user, true);
					}
					user.getPlayer().clearBattled();
					user.battled = true;
				} else {
					int money = foe.trainer.getMoney();
					if (user.getPlayer().amulet) money *= 2;
					user.getPlayer().setMoney(user.getPlayer().getMoney() + money);
					String message = foe.trainer.toString() + " was defeated!";
					if (money > 0) message += "\nWon $" + money + "!";
					Task.addTask(Task.END, message);
					if (foe.trainer.getMoney() == 500 && user.getPlayer().badges < 8) {
						user.getPlayer().badges++;
						user.getPlayer().beatGymTrainers();
						for (Pokemon p : user.trainer.team) {
							if (p != null) p.awardHappiness(15, true);
						}
						user.getPlayer().updateHappinessCaps();
						gp.player.setClerkItems();
					} else if (foe.trainer.eliteFour) {
						for (Pokemon p : user.trainer.team) {
							if (p != null) p.awardHappiness(15, true);
						}
					}
					break;
				}
			} else if (!user.getPlayer().wiped()) {
				subState = TASK_STATE;
				Task.addTask(Task.END, foe.name() + " was defeated!");
				break;
			}
		}
		if (user.getPlayer().wiped()) {
			foeMoveFuture = null;
			pendingFoeSlot = -1;
			wipe();
		}
	}
	
	private void wipe() {
		subState = TASK_STATE;
		boolean fullWipe = staticID != 235;
		if (fullWipe) {
			String message = "Player wiped to " + (foe.trainerOwned() ? foe.trainer.toString() : "a wild " + foe.getName());
			gp.saveScum(message); // for if they save scum
			gp.player.p.invalidateNuzlocke(message); // for if they don't save scum
			int loss = gp.player.p.getMoney() >= 500 ? 500 : gp.player.p.getMoney();
			Task.addTask(Task.TEXT, "You have no more Pokemon that can fight!\nYou lost $" + loss + "!");
			Task t = Task.addTask(Task.END, "");
			t.setWipe(true);
		} else { // dragowrath
			Task.addTask(Task.END, "You have no more Pokemon that can fight!");
		}
	}

	protected boolean hasAlive() {
		if (!foe.isFainted()) return true;
		
		if (foe.trainer != null && foe.trainer.getTeam() != null) {
			if (foe.trainer.hasNext()) return true;
		}

		return false;
	}
	
	/** player's switch. {@code opp} is the foe's mon that is out at this moment. */
	private void performPlayerSwitch(int slot, Pokemon opp) {
		if (baton && !gp.player.p.isDryPassing()) {
			gp.player.p.team[slot].statStages = user.statStages.clone();
			gp.player.p.team[slot].vStatuses = new ArrayList<>(user.vStatuses);
			gp.player.p.team[slot].removeStatus(Status.SWITCHING);
			gp.player.p.team[slot].removeStatus(Status.SWAP);
			gp.player.p.team[slot].perishCount = user.perishCount;
		}
		gp.player.p.swapToFront(gp.player.p.team[slot], slot, opp);
		opp.removeStatus(Status.TRAPPED);
		opp.removeStatus(Status.SPUN);
		opp.removeStatus(Status.SPELLBIND);
		gp.player.p.getCurrent().swapIn(opp, true);
		user = gp.player.p.getCurrent();
	}

	/** True when the player's active has fainted and they still have a mon to send (party screen will open). */
	private boolean userNeedsReplacement() {
		return user.trainer.getCurrent().isFainted() && !user.getPlayer().wiped();
	}

	/**
	 * Both sides fainted: the player has now picked {@code slot}, and the AI's slot was chosen earlier (without seeing it).
	 * Both enter together, faster first, so entry abilities and hazards resolve against the NEW mons, as in the main games.
	 */
	private void enterSimultaneousReplacements(int slot) {
		int foeSlot = pendingFoeSlot;
		pendingFoeSlot = -1;
		Pokemon aiNew = foe.trainer.nextAt(foeSlot);
		if (aiNew == null) { // defensive: the slot went stale, fall back to the old behaviour
			performPlayerSwitch(slot, foe);
			return;
		}
		Pokemon plNew = gp.player.p.team[slot];
		boolean aiFirst = aiNew.getFaster(plNew, 0, 0, field) == aiNew;

		if (aiFirst) Task.addSwapInTask(aiNew, false);
		gp.player.p.swapToFront(plNew, slot, aiNew);
		if (!aiFirst) Task.addSwapInTask(aiNew, false);
		user = gp.player.p.getCurrent();

		if (aiFirst) {
			aiNew.swapIn(user, true);
			user.swapIn(aiNew, true);
		} else {
			user.swapIn(aiNew, true);
			aiNew.swapIn(user, true);
		}
		
		user.getPlayer().clearBattled();
		user.battled = true;
		baton = false;
	}
	
	@Override
	public void drawParty(Item item) {
		super.drawParty(item);
		currentTask = null;
		if (gp.keyH.aPressed) {
			gp.keyH.aPressed = false;
			Pokemon select = gp.player.p.team[partyNum];
			if (select.isFainted()) {
				currentDialogue = select.getNickname() + " has no energy to battle!";
			} else if (select == select.trainer.getCurrent()) {
				currentDialogue = select.getNickname() + " is already out!";
			} else if (cancellableParty && user.isTrapped(foe)) {
				currentDialogue = "You are trapped and cannot switch!";
			} else if (gp.player.p.nuzlocke && select.level > Trainer.getLevelCap(gp.player.p.getEffectiveBadges(foe), gp.player.p)) {
				Pokemon current = user.getPlayer().getCurrent();
				user.getPlayer().setCurrent(select);
				boolean hasValid = user.getPlayer().hasValidMembers(foe);
				user.getPlayer().setCurrent(current);
				if (hasValid) {
					currentDialogue = select.nickname + " is over the level cap!";
				} else {
					pendingFoeSlot = -1;
					wipe();
				}
			} else {
				boolean fainted = user.isFainted();
				if (fainted) foeMove = null;

				if (cancellableParty && !fainted) {
					// Voluntary switch: the foe's move is already decided (precompute), the switch itself happens inside turn(),
					// where it is ordered against the foe's own switch by speed.
					foeMove = foe.trainerOwned() ? resolveFoeMove() : foe.randomMove();
					pendingUserSlot = partyNum;
					partyNum = 0;
					moveNum = 0;
					commandNum = 0;
					dialogueCounter = 0;
					baton = false;
					subState = TASK_STATE;
					turn(null, foeMove);
					return;
				}

				if (fainted && pendingFoeSlot >= 0) {
					// both sides fainted: enter the two replacements together.
					enterSimultaneousReplacements(partyNum);
				} else {
					performPlayerSwitch(partyNum, foe);
				}
				partyNum = 0;
				moveNum = 0;
				commandNum = 0;
				dialogueCounter = 0;
				baton = false;
				subState = TASK_STATE;
				if (!fainted) turn(null, foeMove); // resumes the turn after a mid-turn pivot / Baton Pass
				return;
			}
		}
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			subState = SUMMARY_STATE;
			return;
		}
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			if (cancellableParty) {
				subState = IDLE_STATE;
				return;
			}
		}
		if (!currentDialogue.equals("")) {
			drawDialogueScreen(false);
			dialogueCounter++;
			if (dialogueCounter >= 50) {
				dialogueCounter = 0;
				currentDialogue = "";
			}
		}
	}
	
	protected void drawInfo() {
		drawCalcWindow();
		
		int x = gp.tileSize * 3;
		int y = gp.tileSize / 2;
		int width = gp.tileSize * 10;
		int height = (int) (gp.tileSize * 10.5);
		drawSubWindow(x, y, width, height, 255);
		
		x += gp.tileSize / 2;
		y += gp.tileSize;
		int userX = x;
		int startY = y;
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.drawString(user.nickname, x, y);
		
		y += gp.tileSize / 4;
		g2.drawImage(user.type1.getImage(), x, y, null);
		x += gp.tileSize / 2 + 4;
		if (user.type2 != null) g2.drawImage(user.type2.getImage(), x, y, null);
		
		x = userX;
		y = startY;
		x = gp.tileSize * 8 - 68;
		x -= gp.tileSize / 2;
		y -= gp.tileSize / 2;
		g2.drawImage(user.getSprite(), x, y, null);
		
		g2.setColor(Color.WHITE);
		x += 80 + gp.tileSize / 2;
		y += gp.tileSize / 2;
		int foeX = x;
		int foeY = y;
		g2.drawString(foe.nickname, x, y);
		
		y += gp.tileSize / 4;
		g2.drawImage(foe.type1.getImage(), x, y, null);
		x += gp.tileSize / 2 + 4;
		if (foe.type2 != null) g2.drawImage(foe.type2.getImage(), x, y, null);
		
		x = foeX;
		y = foeY;
		x = (gp.tileSize * 3 + width) - 80;
		x -= gp.tileSize / 2;
		y -= gp.tileSize / 2;
		g2.drawImage(foe.getSprite(), x, y, null);
		
		x = userX;
		y = (int) (startY + gp.tileSize * 1.5);
		startY = y;
		g2.setFont(g2.getFont().deriveFont(20F));
		
		for (int i = 2; i < 16; i++) {
			g2.setColor(Color.WHITE);
			String type = Pokemon.getStatType(i / 2, false);
			int stage;
			if (i % 2 == 0) {
				stage = user.statStages[i / 2 - 1];
			} else {
				stage = foe.statStages[i / 2 - 1];
			}
			String amt = stage > 0 ? "+" + stage : stage + "";
			
			if (stage > 0) g2.setColor(Color.red.darker());
			if (stage < 0) g2.setColor(Color.blue);
			
			g2.drawString(type + ": " + amt, x, y);
			if (i % 2 == 0) {
				x = foeX;
			} else {
				x = userX;
				y += gp.tileSize / 2;
			}
		}
		
		x = userX + gp.tileSize * 3;
		int endY = y;
		y = startY;
		g2.setColor(Color.WHITE);
		ArrayList<String> addVStatus = user.getStatusLabels();
		for (String s : addVStatus) {
			g2.drawString(s, (int) (x - gp.tileSize * 1.5), y);
			y += gp.tileSize / 3;
		}
		
		x = foeX + gp.tileSize * 2;
		y = startY;
		g2.setColor(Color.WHITE);
		addVStatus = foe.getStatusLabels();
		for (String s : addVStatus) {
			g2.drawString(s, x, y);
			y += gp.tileSize / 3;
		}
		
		y = endY;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(24F));
		String fieldLabel = "Field Effects:";
		int middleX = gp.tileSize * 3 + width / 2;
		g2.drawString(fieldLabel, getCenterAlignedTextX(fieldLabel, middleX), y);
		
		y += gp.tileSize * 0.75;
		
		if (field.weather != null) {
			String weather = field.weather.toString();
			String turns = field.weatherTurns + "/" + field.weather.effect.turns;
			g2.setColor(field.weather.getColor());
			g2.drawString(weather, getCenterAlignedTextX(weather, middleX - gp.tileSize), y);
			g2.setColor(Color.WHITE);
			g2.drawString(turns, getCenterAlignedTextX(turns, middleX + gp.tileSize), y);
			y += gp.tileSize / 2;
		}
		
		if (field.terrain != null) {
			String terrain = field.terrain.toString();
			String turns = field.terrainTurns + "/" + field.terrain.effect.turns;
			g2.setColor(field.terrain.getColor());
			g2.drawString(terrain, getCenterAlignedTextX(terrain, middleX - gp.tileSize), y);
			g2.setColor(Color.WHITE);
			g2.drawString(turns, getCenterAlignedTextX(turns, middleX + gp.tileSize), y);
			y += gp.tileSize / 2;
		}
		
		for (FieldEffect fe : field.fieldEffects) {
			String effect = fe.toString();
			boolean showTurns = !(fe.turns < 0 || fe.effect.turns < 0);
			String turns = showTurns ? fe.turns + "/" + fe.effect.turns : "";
			g2.setColor(fe.getColor());
			g2.drawString(effect, getCenterAlignedTextX(effect, middleX - (showTurns ? gp.tileSize : 0)), y);
			g2.setColor(Color.WHITE);
			g2.drawString(turns, getCenterAlignedTextX(turns, middleX + gp.tileSize), y);
			y += gp.tileSize / 2;
		}
		
		x = userX;
		y += gp.tileSize / 2;
		startY = y;
		
		for (FieldEffect fe : user.getFieldEffects()) {
			String effect = fe.toString();
			boolean showTurns = !(fe.turns < 0 || fe.effect.turns < 0);
			String turns = showTurns ? fe.turns + "/" + fe.effect.turns : "";
			if (field.getHazards(user.getFieldEffects()).contains(fe)) {
				int layers = field.getLayers(user.getFieldEffects(), fe.effect);
				int maxLayers = 1;
				if (fe.effect == Effect.SPIKES) maxLayers = 3;
				if (fe.effect == Effect.TOXIC_SPIKES) maxLayers = 2;
				turns = "( " + layers + " / " + maxLayers + " )";
			}
			g2.setColor(fe.getColor());
			g2.drawString(effect, x, y);
			g2.setColor(Color.WHITE);
			g2.drawString(turns, x + gp.tileSize * 3, y);
			y += gp.tileSize / 2;
		}
		
		x = foeX;
		y = startY;

		for (FieldEffect fe : foe.getFieldEffects()) {
			String effect = fe.toString();
			boolean showTurns = !(fe.turns < 0 || fe.effect.turns < 0);
			String turns = showTurns ? fe.turns + "/" + fe.effect.turns : "";
			if (field.getHazards(foe.getFieldEffects()).contains(fe)) {
				int layers = field.getLayers(foe.getFieldEffects(), fe.effect);
				int maxLayers = 1;
				if (fe.effect == Effect.SPIKES) maxLayers = 3;
				if (fe.effect == Effect.TOXIC_SPIKES) maxLayers = 2;
				turns = "( " + layers + " / " + maxLayers + " )";
			}
			g2.setColor(fe.getColor());
			g2.drawString(effect, x, y);
			g2.setColor(Color.WHITE);
			g2.drawString(turns, x + gp.tileSize * 3, y);
			y += gp.tileSize / 2;
		}
		
		if (gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(user, null, foe, true);
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			subState = IDLE_STATE;
		}
		
		drawToolTips(null, null, "Back", null, "Calc");
	}

	protected void startingState() {
		pendingUserSlot = -1;
		pendingFoeSlot = -1;
		if (foe.trainerOwned() && staticID == -1) {
			showMessage("You are challenged by " + foe.trainer.toString() + "!");
			foeStatus = foe.status;
			catchable = false;
		} else {
			catchable = (staticID > 0 && foe.trainer.catchable) || !foe.trainerOwned();
			foe.setVisible(true);
			foeHP = foe.currentHP;
			maxFoeHP = foe.getStat(0);
			foeLevel = foe.level;
			foeStatus = foe.status;
			foeName = foe.nickname;
			foeType = new PType[] {foe.type1, foe.type2};
			showMessage("A wild " + foe.nickname + " appeared!");
		}
	}

	public void setupBalls() {
		balls = gp.player.p.getBalls();
		ballIndex = (ballIndex == -1 && !balls.isEmpty()) ? 0 : Math.min(ballIndex, balls.size() - 1);
	}
	
	private void drawMoveAnimation() {
		if (animStartTime == 0) {
			animStartTime = System.currentTimeMillis();
		}
		
		long elapsed = System.currentTimeMillis() - animStartTime;
		BattleAnimation anim = currentTask.animation;
		
		for (int i = currentAnimFrame; i < anim.getFrames().size(); i++) {
			AnimationFrame frame = anim.getFrames().get(i);
			
			if (elapsed >= frame.delay) {
				executeAnimationFrame(frame, elapsed - frame.delay);
				
				if (elapsed >= frame.delay + frame.duration) {
					currentAnimFrame++;
				}
			}
		}
		
		drawActiveEffects();
		
		if (currentAnimFrame >= anim.frames.size()) {
			animStartTime = 0;
			currentAnimFrame = 0;
			endTask();
		}
	}

	private void drawActiveEffects() {
		Iterator<EffectParticle> iterator = this.activeEffects.iterator();
		while (iterator.hasNext()) {
			EffectParticle particle = iterator.next();
			if (!particle.update()) {
				iterator.remove();
				continue;
			}
			particle.draw(this.g2);
		}
	}

	private void executeAnimationFrame(AnimationFrame frame, long elapsed) {
		if (frame.target == Target.BOTH) {
			Pokemon attacker = this.currentTask.p;
			Pokemon defender = this.currentTask.foe;
			
			if (attacker != null) {
				this.executeFrameForTarget(attacker, frame, elapsed);
			}
			if (defender != null) {
				this.executeFrameForTarget(defender, frame, elapsed);
			}
		} else {
			Pokemon target = this.getTargetPokemon(frame.target);
			if (target != null) {
				this.executeFrameForTarget(target, frame, elapsed);
			}
		}
	}

	private void executeFrameForTarget(Pokemon target, AnimationFrame frame, long elapsed) {
		switch (frame.type) {
		case EFFECT: {
			animateEffect(target, frame, elapsed);
			break;
		}
		case MOVE: {
			animateMove(target, frame, elapsed);
			break;
		}
		case SHAKE: {
			animateShake(target, frame, elapsed);
			break;
		}
		case WAIT: {
			break;
		}
		}
	}

	private Pokemon getTargetPokemon(AnimationFrame.Target target) {
		switch (target) {
		case ATTACKER: return currentTask.p;
		case DEFENDER: return currentTask.foe;
		case BOTH: return this.currentTask.p;
		}
		return null;
	}

	private void animateEffect(Pokemon target, AnimationFrame frame, long elapsed) {
		String spriteName = (String) frame.getProperty("sprite");
		BufferedImage sprite = BattleAnimationManager.getInstance().getSprite(spriteName);
		
		if (sprite == null) return;
		
		int count = ((Number) frame.getPropertyOrDefault("count", 1)).intValue();
		int delayBetween = ((Number) frame.getPropertyOrDefault("delayBetween", 0)).intValue();
		double spreadX = ((Number) frame.getPropertyOrDefault("spreadX", 0.0)).doubleValue();
		double spreadY = ((Number) frame.getPropertyOrDefault("spreadY", 0.0)).doubleValue();
		
		// Create multiple particles with staggered timing
		for (int i = 0; i < count; i++) {
			int particleDelay = i * delayBetween;
			
			// Only create this particle if we're past its delay and haven't created it yet
			if (elapsed >= particleDelay && elapsed < particleDelay + 50) {
				createSingleEffectParticle(target, frame, sprite, i, count, spreadX, spreadY);
			}
		}
	}

	private void createSingleEffectParticle(Pokemon target, AnimationFrame frame, BufferedImage sprite, int particleIndex,
			int totalParticles, double spreadX, double spreadY) {
		
		boolean isUser = target == user;
		double startXOffset = ((Number) frame.getProperty("startX")).doubleValue();
		double startYOffset = ((Number) frame.getProperty("startY")).doubleValue();
		double endXOffset = ((Number) frame.getProperty("endX")).doubleValue();
		double endYOffset = ((Number) frame.getPropertyOrDefault("endY", 0.0)).doubleValue();
		boolean towardsTarget = (boolean) frame.getPropertyOrDefault("towardsTarget", false);
		String easing = (String) frame.getPropertyOrDefault("easing", "linear");
		
		int[] attackerCenter = isUser ? user.getSpriteCenter() : foe.getSpriteCenter();
		int[] defenderCenter = isUser ? foe.getSpriteCenter() : user.getSpriteCenter();
		
		// Calculate actual positions
		int baseX = (isUser ? userX : foeX) + attackerCenter[0]*2;
		int baseY = (isUser ? userY : foeY) + attackerCenter[1]*2;
		int targetX = (isUser ? foeX : userX) + defenderCenter[0]*2;
		int targetY = (isUser ? foeY : userY) + defenderCenter[1]*2;
		
		// Calculate spread offset for this particle
		double spreadOffsetX = 0;
		double spreadOffsetY = 0;
		if (totalParticles > 1) {
			// Distribute particles evenly around center
			double angle = (2 * Math.PI * particleIndex) / totalParticles;
			spreadOffsetX = Math.cos(angle) * spreadX * 100;
			spreadOffsetY = Math.sin(angle) * spreadY * 100;
		}
		
		double startX, startY, endX, endY;
		
		if (towardsTarget) {
			double vectorX = targetX - baseX;
			double vectorY = targetY - baseY;
			
			startX = baseX + (vectorX * startXOffset) + spreadOffsetX;
			startY = baseY + (vectorY * startXOffset) + spreadOffsetY;
			
			endX = baseX + (vectorX * endXOffset);
			endY = baseY + (vectorY * endXOffset);
		} else {
			startX = baseX + (targetX - baseX) * startXOffset + spreadOffsetX;
			startY = baseY + (targetY - baseY) * startYOffset + startYOffset * 50 + spreadOffsetY;
			endX = baseX + (targetX - baseX) * endXOffset;
			endY = baseY + (targetY - baseY) * endYOffset + endYOffset * 50;
		}
		
		EffectParticle particle = new EffectParticle(sprite, startX, startY, endX, endY, frame.duration, easing);
		activeEffects.add(particle);
	}

	private void animateMove(Pokemon target, AnimationFrame frame, long elapsed) {
		double progress = Math.min(1.0, (double) elapsed / frame.duration);
		
		String easing = (String) frame.getProperty("easing");
		progress = applyEasing(progress, easing);
		
		double offsetX = ((Number) frame.getProperty("offsetX")).doubleValue();
		double offsetY = ((Number) frame.getPropertyOrDefault("offsetY", 0.0)).doubleValue();
		boolean towardsTarget = (boolean) frame.getPropertyOrDefault("towardsTarget", false);
		
		boolean isUser = target == user;
		Point2D originalPos = isUser ? userOriginalPos : foeOriginalPos;
		
		int deltaX, deltaY;
		
		if (towardsTarget) {
			int[] attackerCenter = isUser ? user.getSpriteCenter() : foe.getSpriteCenter();
			int[] defenderCenter = isUser ? foe.getSpriteCenter() : user.getSpriteCenter();
			
			int attackerCenterX = (int) originalPos.getX() + attackerCenter[0]*2;
			int attackerCenterY = (int) originalPos.getY() + attackerCenter[1]*2;
			int defenderCenterX = (isUser ? foeX : userX) + defenderCenter[0]*2;
			int defenderCenterY = (isUser ? foeY : userY) + defenderCenter[1]*2;
			
			double vectorX = defenderCenterX - attackerCenterX;
			double vectorY = defenderCenterY - attackerCenterY;
			
			deltaX = (int) (vectorX * offsetX * progress);
			deltaY = (int) (vectorY * offsetX * progress);
		} else {
			int targetX = isUser ? foeX : userX;
			deltaX = (int) ((targetX - originalPos.getX()) * offsetX * progress);
			deltaY = (int) (offsetY * 50 * progress);
		}
		
		if (isUser) {
			userX = (int) originalPos.getX() + deltaX;
			userY = (int) originalPos.getY() + deltaY;
		} else {
			foeX = (int) originalPos.getX() + deltaX;
			foeY = (int) originalPos.getY() + deltaY;
		}
		
		if (progress >= 1.0 && offsetX == 0.0 && offsetY == 0.0) {
			if (isUser) {
				userX = (int) originalPos.getX();
				userY = (int) originalPos.getY();
			} else {
				foeX = (int) originalPos.getX();
				foeY = (int) originalPos.getY();
			}
		}
	}

	private void animateShake(Pokemon target, AnimationFrame frame, long elapsed) {
		int intensity = ((Number) frame.getPropertyOrDefault("intensity", 1)).intValue();
		double progress = (double) elapsed / frame.duration;
		
		// Simple shake: oscillate position
		int offset = (int) (Math.sin(progress * Math.PI * 8) * intensity);
		
		if (target == user) {
			userX += offset;
		} else {
			foeX += offset;
		}
		
	}
	
	private double applyEasing(double t, String easing) {
		if (easing == null) return t;
		
		switch (easing.toLowerCase()) {
		case "linear": return t;
		case "decel": return 1 - Math.pow(1 - t, 2);
		case "accel": return t * t;
		case "ballistic": return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
		default: return t;
		}
	}
	
	private void drawStatChange() {
		if (animStartTime == 0) {
			animStartTime = System.currentTimeMillis();
		}
		
		long elapsed = System.currentTimeMillis() - animStartTime;
		int duration = 600; // total animation duration
		
		if (elapsed < duration) {
			boolean isUser = currentTask.p == user;
			
			int[] spriteCenter = currentTask.p.getSpriteCenter();
			int baseX = (isUser ? userX : foeX) + spriteCenter[0]*2;
			int baseY = (isUser ? userY : foeY) + spriteCenter[1]*2;
			
			// Determine if it's a buff or debuff
			boolean isBuff = currentTask.counter > 0;
			int particleCount = Math.abs(currentTask.counter); // More particles for bigger changes
			if (!isBuff) baseY -= 40;
			
			// Create particles at intervals
			if (elapsed % 100 == 0 || elapsed < 50) {
				for (int i = 0; i < particleCount; i++) {
					createStatParticle(baseX, baseY, isBuff, elapsed);
				}
			}
			
			drawStatParticles();
		} else {
			animStartTime = 0;
			endTask();
		}
	}

	private void createStatParticle(int baseX, int baseY, boolean isBuff, long elapsed) {
		// Random offset around the Pokemon
		int offsetX = (int) (Math.random() * 80 - 40); // Spread particles in a circle
		int startY = baseY + (int) (Math.random() * 40 - 20); // Start near center
		
		// Buff: particles rise (orange/red)
		// Debuff: particles fall (blue)
		int endY = isBuff ? startY - 80 : startY + 40;
		
		StatParticle particle = new StatParticle(
			baseX + offsetX, startY, baseX + offsetX, endY, 
			500, isBuff
		);
		statParticles.add(particle);
	}
	
	private void drawStatParticles() {
		Iterator<StatParticle> iterator = statParticles.iterator();
		while (iterator.hasNext()) {
			StatParticle particle = iterator.next();
			if (!particle.update()) {
				iterator.remove();
			} else {
				particle.draw(g2);
			}
		}
	}
	
	private void drawShinySparkle() {
		long now = System.currentTimeMillis();
		if (shinyStartTime == 0) {
			shinyStartTime = now;
			shinyLastSpawn = 0;
			shinySpawnAngle = Math.random() * Math.PI * 2;
			shinySparkles.clear();
		}
		long elapsed = now - shinyStartTime;

		boolean isUser = currentTask.p == user;
		Image sprite = isUser ? currentTask.p.getBackSprite() : currentTask.p.getFrontSprite();
		int[] sc = currentTask.p.getSpriteCenter();
		int cx = (isUser ? userX : foeX) + sc[0] * 2;
		int cy = (isUser ? userY : foeY) + sc[1] * 2;
		int rx = sprite != null ? sprite.getWidth(null) / 2 : 60;
		int ry = sprite != null ? sprite.getHeight(null) / 2 : 60;

		// Spawn sparkles in opposite pairs, rotating the spawn angle so they form spiral arms
		if (elapsed < 500 && now - shinyLastSpawn >= 30) {
			shinyLastSpawn = now;
			shinySpawnAngle += 0.9;
			for (int i = 0; i < 2; i++) {
				float angle = (float) (shinySpawnAngle + i * Math.PI);
				float startR = 0.15f + (float) Math.random() * 0.25f;  // begin near the center...
				float endR = 0.8f + (float) Math.random() * 0.3f;      // ...and spiral out past the edge
				float spin = 3f + (float) Math.random() * 1.5f;      // radians per second
				float size = 7 + (float) Math.random() * 9;
				long life = 300 + (long) (Math.random() * 200);
				shinySparkles.add(new ShinySparkle(angle, startR, endR, spin, size, life, now));
			}
		}

		Object oldAA = g2.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Iterator<ShinySparkle> it = shinySparkles.iterator();
		while (it.hasNext()) {
			if (!it.next().draw(g2, now, cx, cy, rx, ry)) it.remove();
		}
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				oldAA == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAA);

		if (elapsed >= 1000) {
			shinySparkles.clear();
			shinyStartTime = 0;
			currentTask = null;
		}
	}
}