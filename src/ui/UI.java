package ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.MultipleGradientPaint;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.swing.SwingUtilities;

import ai.SimCache;
import ai.SimContext;
import docs.DocUtils;
import entity.*;
import object.*;
import overworld.Fog;
import overworld.GamePanel;
import overworld.Xhenos;
import overworld.PMap;
import overworld.Sound;
import pokemon.*;
import pokemon.Bag.SortType;
import pokemon.Nursery.EggGroup;
import puzzle.Puzzle;
import util.Pair;
import util.Print;
import util.Task;
import util.ToolTip;

public class UI extends AbstractUI {
	
	private WorldMapUI worldMap;
	
	// MENU STATE
	public int menuNum = 0;
	public int slotCol = 0;
	public int slotRow = 0;

	// BAG STATE
	public int[] bagNum = new int[Item.KEY_ITEM];
	public int selectedBagNum = -1;
	public int currentPocket = Item.MEDICINE;
	public int bagState;
	public int sellAmt = 1;
	public ArrayList<Bag.Entry> currentItems;

	// BATTLE TRANSITION
	public int btX = 0;
	public int btY = 0;

	// MESSAGE STATE
	public boolean above;
	public boolean showArea;
	public int areaCounter;
	public Pokemon currentPokemon;
	public String currentHeader;

	// BOX STATE
	public int boxNum;
	public int pSelectBox;
	public boolean isGauntlet;
	public Pokemon currentBoxP;
	public boolean release;

	// POKEDEX STATE
	public int[] dexNum = new int[4];
	public int dexMode;
	public int dexType;
	public int abilityDexNum;
	public int levelDexNum;
	public int tmDexNum;
	public int dexVariant;
	private int dexBaseID;
	private int dexBaseNo;
	private DexSort dexSort = DexSort.DEX_NUMBER;   // list order (applies to every dex)
	private boolean dexSortMenu;                      // Ctrl+A sort menu open
	private int dexSortNum;                           // cursor in the sort menu
	private int dexRestoreID = -1;                    // keep this species selected after the order changes
	public int starAmt;
	public int premier;
	public Item tmCheck;
	public boolean wasAPressed;
	public final int maxMenuNum = 8;
	
	// PLAYER
	public int nuzlockeSection;
	public Pokemon[] starters;

	// MOVE REMINDER
	public int remindNum;

	// FLASH EFFECT
	public boolean drawFlash;
	public Color flashColor;

	// STARTER STATE
	public int starter;
	public boolean starterConfirm;
	public boolean addItem;

	// LIGHT DISTORTION
	public boolean drawLightOverlay;
	private final List<BufferedImage> lightFrames;
	private int lightFrameIndex;
	private long lightLastFrameTime;

	// SPACE GIF
	private final List<BufferedImage> spaceFrames;
	private int spaceFrameIndex = 0;
	private int spaceFrameCounter;

	// DIAGONAL CUTSCENE
	private double errorX;
	private double errorY;
	private int startX;
	private int startY;
	private boolean assignedStart;

	// ENCOUNTER DATA
	private ArrayList<ArrayList<Encounter>> encounters;

	// IMAGES
	BufferedImage interactIcon;
	BufferedImage transitionBuffer;
	private BufferedImage[] menuIcons;
	private final BufferedImage[] bagIcons;
	public BufferedImage[] badgeIcons;

	// LETTER STATE
	private final String[][][] letter = new String[3][][];
	private int currentLetter;
	public int pageNum = 0;

	// PLAYER INFO
	private int[] playerScroll = new int[2];
	public TextInputDialog cheatCodeDialog;

	// FOG/LIGHT
	public Fog fog;
	public boolean drawLight;

	// FONT
	public Font currentFont;

	// RANDOM
	private final Random rand = new Random();
	
	// HALL OF FAME STATE
	private int hofPhase = 0; // 0 = pokemon showcase, 1 = credits scroll
	private int hofPokemonIndex = 0; // which team member is showing
	private int hofCounter = 0; // general timer within a phase
	private int hofPhotoIndex = 0;	// how many team members have been revealed
	private int hofPhotoCounter = 0;  // frame counter for current animation step
	private float hofCreditsY = 0; // y-offset for credits scroll (starts at screenHeight)
	private long hofPlayTimeNanos; // playtime captured when the team photo begins
	private static final int HOF_POKEMON_DISPLAY_TIME = 180; // 5 seconds at 60fps
	private static final int HOF_PHOTO_SLIDE_TIME = 60; // frames for one mon to slide+settle
	private static final int HOF_PHOTO_GAP_TIME   = 15; // pause after settling before next starts
	private static final int HOF_PHOTO_HOLD_TIME  = 300; // hold full group photo before moving on
	private static final Color HOF_GOLD  = new Color(255, 215, 0);
	private static final Color HOF_CREAM = new Color(255, 248, 200);

	// CONSTANTS
	public static final int MAX_SHOP_COL = 11;
	public static final int MAX_SHOP_ROW = 4;
	public static final int ITEMS = 0;
	public static final int MAX_TEXTBOX = 43;
	
	public UI(GamePanel gp) {
		this.gp = gp;
		
		currentDialogue = "";
		commandNum = 0;
		tasks = new ArrayList<>();
		textColor = new Color(255, 251, 4);
		
		ballIcon = setup("/icons/ball", 1);
		
		String[] message = loadText("/messages/letter1.txt").split("\n");
		message = breakMessage(message, 53);
		letter[0] = splitMessage(message);
		message = loadText("/messages/letter2.txt").split("\n");
		message = breakMessage(message, 73);
		letter[1] = splitMessage(message);
		message = loadText("/messages/letter3.txt").split("\n");
		message = breakMessage(message, 30);
		letter[2] = splitMessage(message);
		
		try {
			InputStream is = getClass().getResourceAsStream("/font/creattion.ttf");
			creattion = Font.createFont(Font.TRUETYPE_FONT, is);
			is = getClass().getResourceAsStream("/font/monsier-la-doulaise.ttf");
			monsier = Font.createFont(Font.TRUETYPE_FONT, is);
			is = getClass().getResourceAsStream("/font/cryptik.ttf");
			cryptik = Font.createFont(Font.TRUETYPE_FONT, is);
			is = getClass().getResourceAsStream("/font/consolas.ttf");
			consolas = Font.createFont(Font.TRUETYPE_FONT, is);
			is = getClass().getResourceAsStream("/font/kids-sketchy.ttf");
			kids = Font.createFont(Font.TRUETYPE_FONT, is);
		} catch (FontFormatException | IOException e) {
			e.printStackTrace();
		}
		
		bagIcons = new BufferedImage[7];
		for (int i = 0; i < bagIcons.length; i++) {
			String imageName = Item.getPocketName(i + 1).toLowerCase().replace(' ', '_');
			bagIcons[i] = setup("/menu/" + imageName, 2);
		}
		menuIcons = new BufferedImage[maxMenuNum];
		for (int i = 0; i < menuIcons.length; i++) {
			menuIcons[i] = setup("/menu/menu_" + i, 2);
		}
		badgeIcons = new BufferedImage[16];
		for (int i = 0; i < badgeIcons.length / 2; i++) {
			badgeIcons[i] = setup("/player/badge" + (i + 1), 2);
			badgeIcons[i + 8] = makeSilhouette(badgeIcons[i]);
		}
		
		lightFrames = extractFrames("/field/light.gif");
		spaceFrames = extractFrames("/gen/space.gif");
		interactIcon = setup("/interactive/interact", 3);
		fog = new Fog(gp);
	}

	@Override
	public void showMessage(String text) {
		if (text.contains("<@>")) {
			text = text.replace("<@>", gp.player.p.getName());
		}
		above = true;
		if (gp.gameState == GamePanel.PLAY_STATE) {
			gp.gameState = GamePanel.DIALOGUE_STATE;
		} else {
			showMessage = true;
		}
		currentDialogue = text;
	}
	
	@Override
	public void draw(Graphics2D g2) {
		this.g2 = g2;
		
		g2.setFont(gp.marumonica);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setColor(Color.WHITE);
		
		pulseCounter++;
		if (pulseCounter > 120) pulseCounter = 0;
		
		if (drawLightOverlay) {
			float opacity = gp.currentMap == 38 ? 0.7f : 1.4f;
			opacity /= gp.player.p.visor ? 4 : 1;
			opacity = Math.min(opacity, 1.0f);
			drawLightDistortion(opacity);
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
		}
		
		if (drawLight) {
			fog.draw(g2);
		}
		
		if (drawFlash) {
			drawFlash(0);
		}
		
		if (showArea) {
			drawAreaName();
		}
		
		if (showMessage) {
			showMessageControls();
		}
		
		if (gp.gameState == GamePanel.DIALOGUE_STATE) {
			drawDialogueState();
		}
		
		if (gp.gameState == GamePanel.DEX_NAV_STATE) {
			drawDexNav();
		}
		
		if (gp.gameState == GamePanel.LETTER_STATE) {
			drawLetterState();
		}
		
		if (gp.gameState == GamePanel.STARTER_STATE) {
			drawStarterState();
		}
		
		if (gp.gameState == GamePanel.MENU_STATE) {
			drawMenuScreen();
		}
		
		if (gp.gameState == GamePanel.TRANSITION_STATE) {
			drawTransition();
		}
		
		if (gp.gameState == GamePanel.SHOP_STATE) {
			drawShopScreen();
		}
		
		if (gp.gameState == GamePanel.STAR_SHOP_STATE) {
			drawStarShopScreen();
		}
		
		if (gp.gameState == GamePanel.PRIZE_STATE) {
			drawPrizeScreen((NPC_Prize_Shop) npc);
		}
		
		if (gp.gameState == GamePanel.COIN_STATE) {
			drawCoinState();
		}
		
		if (gp.gameState == GamePanel.NURSE_STATE) {
			drawNurseScreen();
		}
		
		if (gp.gameState == GamePanel.START_BATTLE_STATE) {
			drawBattleStartTransition(false);
		}
		
		if (gp.gameState == GamePanel.SIM_START_BATTLE_STATE) {
			drawBattleStartTransition(true);
		}
		
		if (gp.gameState == GamePanel.USE_ITEM_STATE) {
			useItem();
		}
		
		if (gp.gameState == GamePanel.RARE_CANDY_STATE) {
			rareCandyState();
		}
		
		if (gp.gameState == GamePanel.USE_REPEL_STATE) {
			drawRepelScreen();
		}
		
		if (gp.gameState == GamePanel.BOX_STATE) {
			drawBoxScreen();
		}
		
		if (gp.gameState == GamePanel.HALL_OF_FAME) {
			drawHallOfFame();
		}
		
		if (gp.gameState == GamePanel.TASK_STATE) {
			taskState();
		}
		
		if (showMoveOptions) {
			showMoveOptions();
		}
		
		if (showIVOptions) {
			showIVOptions();
		}
		
		if (showStatusOptions) {
			showStatusOptions();
		}
		
		if (showBoxParty) {
			drawParty(null);
			String sText = partySelectedNum >= 0 || itemSwapP != null ? "Deselect" : "Close";
			drawToolTips("Info", "Swap", sText, "Close");
			drawBoxToolTips(true);
		}
		
		if (showBoxSummary) {
			drawSummary(currentBoxP, null);
		}
		
		if (showMessage) {
			drawDialogueScreen(above);
			
			if (messageSkippable()) drawToolTips("OK", null, "OK", "OK");
		}
		
		if (currentTask != null) {
			drawUIComponent(currentTask.ui);
		}
		
		drawKeyStrokes();
	}

	private void drawTask() {
		if (currentTask == null) return;
		switch(currentTask.type) {
		case Task.LEVEL_UP:
		case Task.EVOLUTION:
		case Task.TEXT:
			showMessage(Item.breakString(currentTask.message, MAX_TEXTBOX));
			break;
		case Task.MOVE:
			currentMove = currentTask.move;
			currentPokemon = currentTask.p;
			showMoveOptions = true;
			break;
		case Task.EVO:
			drawEvolution(currentTask);
			break;
		case Task.CLOSE:
			if (tasks.size() != 0) {
				tasks.add(currentTask);
				currentTask = null;
				return;
			}
			gp.gameState = GamePanel.MENU_STATE;
			currentItems = gp.player.p.getItems(currentPocket);
			bagState = 0;
			currentTask = null;
			break;
		case Task.GIFT:
			// currentTask.wipe = gift is egg
			boolean caughtBefore = gp.player.p.pokedex[currentTask.p.id] == 2;
			boolean result = gp.player.p.catchPokemon(currentTask.p, !currentTask.wipe);
			currentTask.p.item = currentTask.item;
			if (!currentTask.wipe && result && caughtBefore) setNicknaming(true);
			currentTask = null;
			break;
		case Task.NICKNAME:
			currentDialogue = currentTask.message;
			drawDialogueScreen(true);
			setNickname(currentTask.p, false);
			if (currentTask.wipe) {
				currentTask.wipe = false;
				setNicknaming(true);
			}
			if (nicknaming == 0) {
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					currentTask.p.nickname = nickname.toString().trim();
					nickname = new StringBuilder();
					if (currentTask.p.nickname == null || currentTask.p.nickname.trim().isEmpty()) currentTask.p.nickname = currentTask.p.name();
					nicknaming = -1;
					currentTask = null;
				}
				drawToolTips("OK", null, null, null);
			}
			break;
		case Task.END:
			showMessage(currentTask.message);
			break;
		case Task.PARTY: // move reminder party
			drawPartyTask();
			break;
		case Task.REMIND:
			if (currentTask != null) currentDialogue = currentTask.message;
			drawDialogueScreen(true);
			drawMoveReminder(currentTask.p);
			break;
		case Task.HP:
			currentDialogue = currentTask.message;
			drawDialogueScreen(true);
			drawHiddenPowerScreen(gp.player.p.team);
			break;
		case Task.FOSSIL:
			currentDialogue = Item.breakString(currentTask.message, MAX_TEXTBOX);
			drawDialogueScreen(true);
			drawFossilScreen(gp.player.p.bag);
			break;
		case Task.CONFIRM:
			currentDialogue = Item.breakString(currentTask.message, MAX_TEXTBOX);
			drawDialogueScreen(true);
			drawConfirmWindow(currentTask.counter);
			break;
		case Task.TELEPORT:
			gp.gameState = GamePanel.TRANSITION_STATE;
			break;
		case Task.FLASH_IN:
			drawFlash(1);
			break;
		case Task.FLASH_OUT:
			if (counter == 0) counter = 25;
			drawFlash(-1);
			break;
		case Task.ITEM:
			drawItem();
			break;
		case Task.UPDATE:
			gp.aSetter.updateNPC(gp.currentMap);
			currentTask = null;
			break;
		case Task.TURN:
			Entity target = currentTask.e == null ? gp.npc[currentTask.start][currentTask.finish] : currentTask.e;
			String direction;
			switch(currentTask.counter) {
			case 0:
				direction = "down";
				break;
			case 1:
				direction = "up";
				break;
			case 2:
				direction = "left";
				break;
			case 3:
				direction = "right";
				break;
			case 4:
				target.facePlayer(gp.player.direction);
				currentTask = null;
				return;
			default:
				System.out.println(currentTask.counter + " isn't a direction for Task.TURN");
				direction = "down";
				break;
			}
			if (currentTask.wipe) {
				target.setDirection(direction);
			} else {
				target.direction = direction;
			}
			currentTask = null;
			break;
		case Task.FLAG:
			gp.player.p.flag[currentTask.start][currentTask.finish] = true;
			currentTask = null;
			break;
		case Task.REGIONAL_TRADE:
			drawRegionalTrade();
			break;
		case Task.BATTLE:
			int trainer = currentTask.counter;
			int id = currentTask.start;
			currentTask = null;
			if (id > 0) {
				Task.addStartBattleTask(trainer, id, 'G');
			} else {
				Task.addStartBattleTask(trainer);
			}
			break;
		case Task.SPOT:
			drawSpot();
			break;
		case Task.START_BATTLE:
			if (currentTask.wipe) {
				startSim();
			} else {
				startBattle();
			}
			break;
		case Task.DIALOGUE: // for the npc speaking
			g2.setFont(getFont(currentTask.counter));
			if (currentTask.e.name == null) {
				currentTask.type = Task.TEXT;
				return;
			}
			showMessage(Item.breakString(currentTask.message, MAX_TEXTBOX));
			drawNameLabel(above);
			break;
		case Task.SPEAK: // for the player speaking
			g2.setFont(getFont(currentTask.counter));
			showMessage(Item.breakString(currentTask.message, MAX_TEXTBOX));
			above = false;
			drawNameLabel(above);
			break;
		case Task.ITEM_SUM:
			drawItemSum();
			break;
		case Task.SHAKE:
			if (!currentTask.message.isEmpty()) {
				showMessage(Item.breakString(currentTask.message, MAX_TEXTBOX));
				if (currentTask.e != null) drawNameLabel(true);
			}
			drawShake();
			break;
		case Task.MOVE_CAMERA:
			drawCameraMove();
			break;
		case Task.MOVE_NPC:
			drawNPCMove();
			break;
		case Task.SLEEP:
			drawSleep();
			break;
		case Task.BLACKJACK:
			gp.keyH.resetKeys();
			gauntlet = currentTask.wipe;
			if (gp.blackjackUI == null) {
				gp.blackjackUI = new BlackjackUI(gp, gauntlet);
			}
			gp.blackjackUI.updateGauntlet(gauntlet);
			gp.gameState = GamePanel.BLACKJACK_STATE;
			currentTask = null;
			break;
		case Task.MUSHROOM:
			drawMushroom(gp.player.p.bag);
			break;
		case Task.COIN:
			break;
		case Task.EVO_INFO:
			drawEvoInfoParty();
			break;
		case Task.ODDS:
			drawOddsTask();
			break;
		case Task.BET_BATTLE:
			showMessage = false;
			drawBetBattle();
			break;
		case Task.GAME_STATE:
			gp.gameState = currentTask.counter;
			currentTask = null;
			break;
		case Task.INTERACTIVE:
			gp.player.interactWith(currentTask.e, currentTask.counter, true);
			currentTask = null;
			break;
		case Task.PARTICLE:
			drawParticles();
			break;
		case Task.RESET:
			gp.puzzleM.reset(currentTask.wipe);
			currentTask = null;
			break;
		case Task.I_TILE:
			gp.aSetter.setInteractiveTile(currentTask.counter);
			currentTask = null;
			break;
		case Task.AWAKE:
			((NPC_Dragon) currentTask.e).awake();
			currentTask = null;
			break;
		case Task.NURSERY_DEPOSIT:
			drawNurseryDeposit();
			break;
		case Task.NURSERY_WITHDRAW:
			drawNurseryWithdraw();
			break;
		case Task.SPACE:
			drawSpace();
			break;
		case Task.SUMMON:
			gp.player.p.summonLegendary(gp, gp.currentMap, currentTask.types);
			System.out.println(gp.npc[232][0]);
			currentTask = null;
			break;
		case Task.DELETE_MOVE:
			drawDeleteMove();
			break;
		case Task.SAVE:
			gp.saveGame(gp.player.p, true);
			currentTask = null;
			break;
		case Task.LOAD:
			gp.iTile[currentTask.start][currentTask.finish].spriteNum++;
			currentTask = null;
			break;
		case Task.HAPPINESS:
			if (currentTask != null) currentDialogue = currentTask.message;
			if (currentTask.p.happiness == commandNum) {
				currentDialogue = currentDialogue.split("\n")[0];
			}
			drawDialogueScreen(true);
			drawHappinessTweaker(currentTask.p);
			break;
		case Task.MINE:
			currentDialogue = Item.breakString(currentTask.message, MAX_TEXTBOX);
			drawDialogueScreen(true);
			drawMineConfirm();
			break;
		case Task.MINING_CHANCES:
			drawMineChances();
			break;
		case Task.POKEDEX:
			if (drawPokedexRegistration()) currentTask = null;
			break;
		}
	}

	private void drawUIComponent(int ui) {
		if (ui < 0) return;
		switch (ui) {
		case Task.MONEY:
			drawMoneyWindow(0, gp.screenHeight - gp.tileSize);
			break;
		case Task.ITEM:
			drawItemWindow(gp.tileSize * 12, (int) (gp.tileSize * 2.5), currentTask.item.getImage2());
			break;
		case Task.MENU_ICON:
			drawItemWindow(gp.tileSize * 12, (int) (gp.tileSize * 2.5), menuIcons[currentTask.counter]);
			break;
		}
	}
	
	private void showMessageControls() {
		if (messageSkippable()) {
			if (gp.keyH.wPressed || gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.wPressed = false;
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.playSFX(Sound.S_MENU_1);
				showMessage = false;
				if (gp.gameState == GamePanel.USE_ITEM_STATE) {
					goBackInBag();
				} else if (gp.gameState == GamePanel.RARE_CANDY_STATE || gp.gameState == GamePanel.TASK_STATE) {
					if (currentTask != null && currentTask.type != Task.SHAKE) {
						currentTask = null;
					}
				}
			}
		}
	}
	
	private void drawDialogueState() {
		drawDialogueScreen(true);
		
		if (gp.keyH.wPressed || gp.keyH.sPressed) {
			gp.keyH.wPressed = false;
			gp.keyH.sPressed = false;
			gp.gameState = GamePanel.PLAY_STATE;
		}
		
		drawToolTips("OK", null, "OK", null);
	}

	private Font getFont(int type) {
		Font font;
		switch (type) {
		case 1:
			font = cryptik;
			break;
		case 2:
			font = consolas;
			break;
		default:
			font = gp.marumonica;
			break;
		}
		return font;
	}
	
	public boolean messageSkippable() {
		return !(currentTask != null && (currentTask.type == Task.SPACE || currentTask.type == Task.ODDS));
	}

	private void drawParticles() {
		currentTask.counter--;
		
		float alpha = Math.max(0, currentTask.counter / (float)currentTask.start);

		for (TemplateParticle p : currentTask.particleList) {
			if (p.alive || !p.started) {
				p.draw(g2, alpha);
			}
		}
		
		if (currentTask.counter <= 0) {
			currentTask = null;
		}
	}
	
	private enum OddsPhase { INTRO, LOADING_SETS, SIMULATING, FAILED }
	private OddsPhase oddsPhase = OddsPhase.INTRO;
	private int oddsFrames;
	private Pokemon.OddsRun oddsRun;
	private Trainer oddsA, oddsB;
	private String oddsError;
	private long oddsStartMs;

	private void drawOddsTask() {
		switch (oddsPhase) {
		case INTRO: // lets the "Calculating odds..." message actually get drawn before any heavy work starts
			showMessage(Item.breakString(currentTask.message, MAX_TEXTBOX));
			if (++oddsFrames >= 20) {
				oddsFrames = 0;
				oddsStartMs = System.currentTimeMillis();
				oddsPhase = OddsPhase.LOADING_SETS;
			}
			break;
		case LOADING_SETS:
			drawOddsProgress("Loading Pokemon sets", 0, elapsedText());
			if (!Pokemon.sets.isEmpty()) {
				startOddsRun();
			} else if (System.currentTimeMillis() - oddsStartMs > 20000) {
				failOdds("The Pokemon sets did not load.");
			}
			break;
		case SIMULATING:
			stepOdds();
			break;
		case FAILED:
			drawOddsError();
			break;
		}
	}

	private void startOddsRun() {
		try {
			ArrayList<Pokemon> t1Team = new ArrayList<>();
			ArrayList<Item> t1Items = new ArrayList<>();
			ArrayList<Pokemon> t2Team = new ArrayList<>();
			ArrayList<Item> t2Items = new ArrayList<>();
			int teamSize = 3;
			for (int i = 0; i < teamSize; i++) {
				Pokemon p = Pokemon.generateCompetitivePokemon(t1Team);
				p.setSprites();
				t1Team.add(p);
				t1Items.add(p.item);
			}
			for (int i = 0; i < teamSize; i++) {
				Pokemon p = Pokemon.generateCompetitivePokemon(t2Team);
				p.setSprites();
				t2Team.add(p);
				t2Items.add(p.item);
			}
			oddsA = new Trainer("Trainer A", t1Team.toArray(new Pokemon[1]), t1Items.toArray(new Item[1]), 0, 1);
			oddsB = new Trainer("Trainer B", t2Team.toArray(new Pokemon[1]), t2Items.toArray(new Item[1]), 0, 2);
			oddsRun = new Pokemon.OddsRun(oddsA, oddsB);
			oddsPhase = OddsPhase.SIMULATING;
		} catch (Throwable t) {
			failOdds(t);
		}
	}

	private void stepOdds() {
		long t0 = System.nanoTime();
		try {
			do {
				oddsRun.step();
			} while (!oddsRun.isDone() && System.nanoTime() - t0 < 8_000_000L);
		} catch (Throwable t) {
			failOdds(t);
			return;
		}
		long ms = (System.nanoTime() - t0) / 1_000_000L;
		if (ms > 1000) System.err.println("[odds] slow step: " + ms + " ms (battle " + oddsRun.battle() + ", turn " + oddsRun.turn() + ")");

		if (oddsRun.isDone()) {
			finishOdds();
			return;
		}
		drawOddsProgress("Calculating odds", oddsRun.fraction(),
				"Battle " + oddsRun.battle() + " of " + Pokemon.OddsRun.BATTLES + "  -  turn " + oddsRun.turn() + "  -  " + elapsedText());
	}

	private String elapsedText() {
		return ((System.currentTimeMillis() - oddsStartMs) / 1000) + "s";
	}

	private void failOdds(Throwable t) {
		t.printStackTrace();
		String msg = t.getMessage();
		failOdds(t.getClass().getSimpleName() + (msg != null ? ": " + msg : ""));
	}

	private void failOdds(String message) {
		SimContext.resetForFrame(); // never leave a half-open sim scope behind (it silently disables every Task)
		oddsError = message;
		oddsPhase = OddsPhase.FAILED;
	}

	private void resetOdds() {
		oddsPhase = OddsPhase.INTRO;
		oddsFrames = 0;
		oddsRun = null;
		oddsA = null;
		oddsB = null;
		oddsError = null;
	}

	private void drawOddsError() {
		int w = gp.tileSize * 11, h = gp.tileSize * 4;
		int x = (gp.screenWidth - w) / 2, y = (gp.screenHeight - h) / 2;
		drawPanelWithBorder(x, y, w, h, 235, Color.RED);
		g2.setFont(gp.marumonica.deriveFont(Font.BOLD, 32F));
		g2.setColor(Color.RED);
		g2.drawString("Couldn't calculate the odds", x + gp.tileSize / 2, y + gp.tileSize);
		g2.setFont(gp.marumonica.deriveFont(20F));
		g2.setColor(Color.WHITE);
		int ty = y + (int) (gp.tileSize * 1.7);
		for (String line : Item.breakString(oddsError, 60).split("\n")) {
			g2.drawString(line, x + gp.tileSize / 2, ty);
			ty += 26;
		}
		drawToolTips("Retry", null, "Cancel", null);

		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			oddsRun = null;
			oddsError = null;
			oddsStartMs = System.currentTimeMillis();
			oddsPhase = OddsPhase.LOADING_SETS;
		}
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			resetOdds();
			currentTask = null; // nothing was charged yet, so backing out is free
		}
	}

	private void drawOddsProgress(String title, double fraction, String detail) {
		int w = gp.tileSize * 9, h = gp.tileSize * 3;
		int x = (gp.screenWidth - w) / 2, y = (gp.screenHeight - h) / 2;
		drawPanelWithBorder(x, y, w, h, 230, Color.WHITE);

		String dots = ".".repeat((int) (System.currentTimeMillis() / 400 % 4)); // animated so it's obvious the game is alive
		g2.setFont(gp.marumonica.deriveFont(Font.BOLD, 32F));
		g2.setColor(Color.WHITE);
		g2.drawString(title + dots, x + gp.tileSize / 2, y + gp.tileSize);

		int bx = x + gp.tileSize / 2, by = y + (int) (gp.tileSize * 1.4), bw = w - gp.tileSize, bh = gp.tileSize / 2;
		g2.setColor(Color.DARK_GRAY);
		g2.fillRect(bx, by, bw, bh);
		g2.setColor(new Color(80, 200, 120));
		g2.fillRect(bx, by, (int) (bw * Math.max(0, Math.min(1, fraction))), bh);
		g2.setColor(Color.WHITE);
		g2.drawRect(bx, by, bw, bh);

		if (detail != null) {
			g2.setFont(gp.marumonica.deriveFont(20F));
			g2.drawString(detail, bx, by + bh + 28);
		}
	}

	private void finishOdds() {
		int[] odds = oddsRun.result();
		Trainer ut = oddsA, ft = oddsB;
		int[] adjustedOdds = adjustSimulatedOdds(odds);
		double n = Pokemon.OddsRun.BATTLES;

		ArrayList<Pair<Double, String>> parlay = new ArrayList<>(Arrays.asList(
			new Pair<>(Pokemon.field.crits / n, "crits"),
			new Pair<>(Pokemon.field.misses / n, "misses"),
			new Pair<>(Pokemon.field.superEffective / n, "super effective hits"),
			new Pair<>(Pokemon.field.switches / n, "switches"),
			new Pair<>(Pokemon.field.knockouts / n, "knockouts"),
			new Pair<>(Pokemon.field.turns / n, "total turns")
		));
		for (Pair<Double, String> p : parlay) {
			p.setFirst(randomizeParlayLine(p.getFirst(), p.getSecond()));
		}

		gauntlet = currentTask.wipe;
		gp.simBattleUI.gauntlet = currentTask.wipe;

		int winStreak = gp.player.p.winStreak;
		gp.player.p.winStreak = 0;
		gp.player.p.addBetCurrency(gauntlet, -Player.BET_INC);
		gp.saveGame(gp.player.p, true);
		gp.player.p.winStreak = winStreak;
		gp.player.p.addBetCurrency(gauntlet, Player.BET_INC);

		parlays = new int[MAX_PARLAYS];
		sheetFilled = false;
		gp.simBattleUI.parlaySheet = parlay;

		Task t = Task.addTask(Task.BET_BATTLE, "");
		t.p = ut.getCurrent();
		t.foe = ft.getCurrent();
		t.trainers = new Trainer[] {ut, ft};
		t.start = adjustedOdds[0];
		t.finish = adjustedOdds[1];

		gp.simBattleUI.weather = null;
		gp.simBattleUI.terrain = null;
		resetOdds();
		currentTask = null;
	}

	private void drawBetBattle() {
		Trainer ut = currentTask.trainers[0];
		Trainer ft = currentTask.trainers[1];
		
		int[] odds = new int[] {currentTask.start, currentTask.finish};
		
		drawSheetWindow();
		drawCoinWindow();
		
		drawParlayBetWindow();
		
		drawPartySummary(ut, gp.tileSize / 2, 1);
		drawPartySummary(ft, (int) (gp.tileSize * 8.5), 2);
		
		if (starterConfirm) { // spinner for how much to bet
			int x = (int) (commandNum == 1 ? gp.tileSize / 2 : gp.tileSize * 8.5);
			drawBattleBets(x, ut, ft, odds);
			drawBattleBetHeader(x, commandNum == 1 ? "A" : "B");
			return;
		}
		
		if (showParlays) {
			drawParlaySheet(true);
			drawParlayPayout();
			return;
		}
		
		if (commandNum < 0) {
			drawForefitScreen();
			drawToolTips("OK", null, "Back", null);
			return;
		}
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (commandNum > 0) {
				starterConfirm = true;
			}
		}
		
		if (gp.keyH.leftPressed) {
			gp.keyH.leftPressed = false;
			if (commandNum == 1) {
				commandNum = 2;
			} else if (commandNum == 2) {
				commandNum = 1;
			}
		}
		if (gp.keyH.rightPressed) {
			gp.keyH.rightPressed = false;
			if (commandNum == 0) {
				commandNum = 1;
			} else if (commandNum == 1) {
				commandNum = 2;
			} else if (commandNum == 2) {
				commandNum = 1;
			}
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			int prevBet = parlayBet;
			int activeBets = getActiveBets();
			parlayBet += Player.BET_INC;
			if (parlayBet > gp.player.p.getMaxParlayBet(gauntlet, activeBets)) parlayBet = 10;
			
			coinColor = Color.WHITE;
			
			int diff = (parlayBet - prevBet);
			gp.player.p.addBetCurrency(gauntlet, -(diff * activeBets));
		}
		
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			int prevBet = parlayBet;
			int activeBets = getActiveBets();
			parlayBet -= Player.BET_INC;
			if (parlayBet < Player.BET_INC) parlayBet = gp.player.p.getMaxParlayBet(gauntlet, activeBets);
			
			coinColor = Color.WHITE;
			
			int diff = (prevBet - parlayBet);
			gp.player.p.addBetCurrency(gauntlet, diff * activeBets);
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			commandNum = commandNum == 0 ? -2 : 0;
		}
		
		if (gp.keyH.aPressed) {
			gp.keyH.aPressed = false;
			showParlays = true;
		}
		drawToolTips(commandNum > 0 ? "Bet" : null, "Parlay", commandNum > 0 ? "Back" : null, null);
	}

	private void drawForefitScreen() {
		int x = gp.tileSize*2;
		int y = gp.tileSize/2;
		int width = gp.screenWidth - (gp.tileSize*4);
		int height = gp.tileSize * 4;
		
		drawSubWindow(x, y, width, height);
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN,28F));
		x += gp.tileSize;
		y += gp.tileSize;
		
		String dialogue = "Are you sure you want to forefit?\nYou will lose 10 " + getBetCurrencyName(gauntlet) + " and your winstreak!";
		
		for (String line : dialogue.split("\n")) {
			g2.drawString(line, x, y);
			y += 40;
		}
		
		x = gp.tileSize * 11;
		y = gp.tileSize * 4;
		width = gp.tileSize * 3;
		height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Yes", x, y);
		if (commandNum == -1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				commandNum = 0;
				currentTask = null;
				gp.player.p.winStreak = 0;
				gp.player.p.addBetCurrency(gauntlet, -Player.BET_INC);
				gp.saveGame(gp.player.p, true);
			}
		}
		y += gp.tileSize;
		g2.drawString("No", x, y);
		if (commandNum == -2) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				commandNum = 0;
			}
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			commandNum = 0;
		}
		
		if (gp.keyH.upPressed || gp.keyH.downPressed) {
			gp.keyH.upPressed = false;
			gp.keyH.downPressed = false;
			commandNum = -(1 - (Math.abs(commandNum) - 1) + 1);
		}
	}

	private int getActiveBets() {
		int result = 0;
		
		// Count the number of lines the player has bet on
		for (int i = 0; i < parlays.length; i++) {
			if (parlays[i] != 0) result++;
		}
		return result;
	}

	private void drawParlayBetWindow() {
		int x = (int) (gp.tileSize * 6.75);
		int y = 0;
		int width = (int) (gp.tileSize * 2.5);
		int height = (int) (gp.tileSize * 3.25);
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize * 1.25;
		y += gp.tileSize * 2;
		y += 4;
		g2.setFont(g2.getFont().deriveFont(30F));
		g2.drawString(parlayBet + "", getCenterAlignedTextX(parlayBet + "", x), y);
		
		x -= gp.tileSize / 4;
		int y2 = y += gp.tileSize / 4;
		int width2 = gp.tileSize / 2;
		int height2 = gp.tileSize / 2;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2, y2, y2 + height2}, 3);
		
		y2 = y -= gp.tileSize * 1.5;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		
		x += gp.tileSize / 4;
		y -= gp.tileSize / 8;
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.drawString("Parlay Bet", getCenterAlignedTextX("Parlay Bet", x), y);
	}
	
	private void drawParlayPayout() {
		int activeBets = getActiveBets();
		if (activeBets < 2) return; // No payout if less than 2 bets are active

		int x = gp.tileSize * 11;
		int y = (int) (gp.tileSize * 2.5);
		int width = gp.tileSize * 5;
		int height = gp.tileSize * 7;

		drawSubWindow(x, y, width, height);

		x += gp.tileSize / 2;
		y += gp.tileSize;

		int lineSpacing = gp.tileSize;

		g2.setFont(g2.getFont().deriveFont(24F));
		g2.setColor(Color.WHITE);
		g2.drawString("Net Payouts:", x, y);
		y += lineSpacing;
		
		int amtPaid = parlayBet * activeBets;

		for (int correct = 2; correct <= activeBets; correct++) {
			int payout = SimBattleUI.calculateParlayPayout(parlays, null, null, parlayBet, correct);
			int netPayout = payout - amtPaid;

			// Display correct bets count and corresponding payout
			String payoutText = correct + " correct: " + (netPayout >= 0 ? "+" : "") + netPayout + " " + getBetCurrencyName(gauntlet);
			g2.drawString(payoutText, x, y);
			y += lineSpacing;
		}
		
	}

	private void drawSheetWindow() {
		int x = gp.tileSize / 2;
		int y = 2;
		int width = gp.tileSize * 5;
		int height = (int) (gp.tileSize * 1.1);
		
		drawSubWindow(x, y, width, height);
		x += gp.tileSize / 2;
		y += gp.tileSize * 0.75;
		
		g2.setFont(g2.getFont().deriveFont(28F));
		g2.setColor(sheetFilled ? Color.GREEN : Color.GRAY);
		
		ToolTip parlayKey = new ToolTip(gp, "Parlay Sheet", "", true, gp.config.aKey);
		String sheetText = parlayKey.toString();
		g2.drawString(sheetText, x, y);
	}

	private void drawCoinWindow() {
		int x = (int) (gp.tileSize * 10.5);
		int y = 2;
		int width = gp.tileSize * 5;
		int height = (int) (gp.tileSize * 1.1);
		
		drawSubWindow(x, y, width, height);
		x += width - gp.tileSize / 2;
		y += gp.tileSize * 0.75;
		
		g2.setFont(g2.getFont().deriveFont(28F));
		g2.setColor(coinColor);
		
		String coinText = gp.player.p.getBetCurrency(gauntlet) + " " + getBetCurrencyName(gauntlet);
		g2.drawString(coinText, getRightAlignedTextX(coinText, x), y);
	}

	private void drawPartySummary(Trainer t, int x, int commandNum) {		
		int y = (int) (gp.tileSize * 1.25);
		int width = gp.tileSize * 7;
		int height = (int) (gp.tileSize * 10.5);
		
		drawSubWindow(x, y, width, height);
		
		if (this.commandNum == commandNum) {
			g2.setColor(Color.RED);
			g2.drawRoundRect(x - 3, y - 3, width + 6, height + 6, 35, 35);
		}
		
		g2.setColor(Color.WHITE);
		
		int pHeight = (int) (gp.tileSize * 3.25);
		int startX = x + gp.tileSize / 2;
		int startY = y + gp.tileSize / 2;
		x = startX;
		y = startY;
		for (Pokemon p : t.getTeam()) {
			g2.drawImage(p.getSprite(), x, y, null);
			x += gp.tileSize * 2;
			g2.setFont(g2.getFont().deriveFont(20F));
			y += gp.tileSize / 2;
			g2.drawString(p.getName(), x, y);
			y += gp.tileSize / 2;
			g2.drawString("@ " + p.item, x, y);
			int startX2 = x;
			x += gp.tileSize * 3.5;
			y -= gp.tileSize / 2;
			g2.drawImage(p.item.getImage(), x, y, null);
			x = startX2;
			y += gp.tileSize;
			g2.drawString(p.ability.toString(), x, y);
			x = startX;
			y += gp.tileSize / 2;
			g2.setFont(g2.getFont().deriveFont(16F));
			for (Moveslot m : p.moveset) {
				String moveName = (m == null) ? "" :
					(m.move == Move.HIDDEN_POWER || m.move == Move.RETURN) ? m.move == Move.HIDDEN_POWER ? m.move + " " + p.determineHPType() : m.move + " " + p.determineHPType() : m.move.toString();
				g2.drawString(moveName, x, y);
				y += gp.tileSize / 3;
			}
			
			x = startX + gp.tileSize * 4;
			startY += pHeight;
			y = (int) (startY - gp.tileSize * 1.5);
			
			g2.drawImage(p.type1.getImage(), x, y, null);
			x += gp.tileSize * 0.75;
			if (p.type2 != null) {
				g2.drawImage(p.type2.getImage(), x, y, null);
			}
			
			y += gp.tileSize;
			
			String nature = p.getNature() + " Nature";
			g2.drawString(nature, getCenterAlignedTextX(nature, x), y);
			
			x = startX;
			y = startY;
		}
		
	}
	
	private void drawBattleBetHeader(int x, String trainer) {
		x = x + gp.tileSize;
		int y = (int) (gp.tileSize * 2.5);
		int width = gp.tileSize * 5;
		int height = (int) (gp.tileSize * 1.25);
		
		drawSubWindow(x, y, width, height, 250);
		
		x += width / 2;
		y += gp.tileSize * 0.9;
		
		g2.setFont(g2.getFont().deriveFont(32F));
		String text = "Bet on Trainer " + trainer;
		g2.drawString(text, getCenterAlignedTextX(text, x), y);
	}
	
	private void drawBattleBets(int x, Trainer ut, Trainer ft, int[] odds) {
		x = (int) (x + gp.tileSize * 2);
		int y = (int) (gp.tileSize * 3.75);
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 3.5);
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize * 0.25;
		y += gp.tileSize * 0.65;
		g2.setFont(g2.getFont().deriveFont(24F));
		
		int americanOdds = calculateOdds(odds, commandNum - 1);
		
		g2.drawString(SimBattleUI.formatOdds(americanOdds), x, y);
		
		x += gp.tileSize * 1.25;
		y += gp.tileSize * 1.35;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		battleBet = battleBet > gp.player.p.getBetCurrency(gauntlet) ? gp.player.p.getBetCurrency(gauntlet) : battleBet;
		g2.drawString(battleBet + "", getCenterAlignedTextX(battleBet + "", x), y);
		
		x -= gp.tileSize / 4;
		int y2 = y += gp.tileSize / 4;
		int width2 = gp.tileSize / 2;
		int height2 = gp.tileSize / 2;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2, y2, y2 + height2}, 3);
		
		y2 = y -= gp.tileSize * 1.5;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		
		x -= gp.tileSize;
		y += gp.tileSize * 2.5;
		g2.setFont(g2.getFont().deriveFont(24F));
		
		int payout = SimBattleUI.calculatePayout(battleBet, commandNum - 1, odds);
		
		g2.drawString("Payout: +" + payout, x, y);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			
			Task t = Task.addTask(Task.START_BATTLE, "");
			t.wipe = true;
			t.trainers = new Trainer[] {ut, ft};
			t.start = odds[0];
			t.finish = odds[1];
			gp.simBattleUI.choice = commandNum;
			commandNum = 0;
			areaCounter = 0;
			showParlays = false;
			starterConfirm = false;
			currentTask = null;
			
			gp.player.p.addBetCurrency(gauntlet, -battleBet);
			
			gp.simBattleUI.simOdds = odds;
			gp.simBattleUI.odds = new int[] { calculateOdds(odds, 0), calculateOdds(odds, 1) };
			gp.simBattleUI.battleBet = battleBet;
			gp.simBattleUI.parlayBet = parlayBet;
			gp.simBattleUI.parlays = parlays.clone();
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			battleBet += Player.BET_INC;
			if (battleBet > gp.player.p.getMaxBet(gauntlet)) battleBet = Player.BET_INC;
		}
		
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			battleBet -= Player.BET_INC;
			if (battleBet < Player.BET_INC) battleBet = gp.player.p.getMaxBet(gauntlet);
		}
		
		if (gp.keyH.leftPressed) {
			gp.keyH.leftPressed = false;
			int max = gp.player.p.getMaxBet(gauntlet);
			battleBet -= max > Player.BET_INC * 10 ? Player.BET_INC * 10 : Player.BET_INC;
			if (battleBet < Player.BET_INC) battleBet += max;
		}
		
		if (gp.keyH.rightPressed) {
			gp.keyH.rightPressed = false;
			int max = gp.player.p.getMaxBet(gauntlet);
			battleBet += max > Player.BET_INC * 10 ? Player.BET_INC * 10 : Player.BET_INC;
			if (battleBet > max) battleBet -= max;
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			starterConfirm = false;
		}
		
		drawToolTips(null, null, "Close", null);
	}

	public static int calculateOdds(int[] odds, int choice) {
		int totalGames = odds[0] + odds[1];

		// If a trainer won 0 games, return max underdog odds
		if (odds[choice] == 0) return +10000;
		// If a trainer won all games, return max favorite odds
		if (odds[choice] == totalGames) return -10000;

		double probability = (double) odds[choice] / totalGames;
		int americanOdds;

		if (probability > 0.5) {
			americanOdds = (int) (- (probability / (1 - probability) * 100));
		} else {
			americanOdds = (int) ((1 - probability) / probability * 100);
		}

		// Cap the odds within reasonable bounds
		if (americanOdds > 10000) americanOdds = 10000;
		if (americanOdds < -10000) americanOdds = -10000;

		return americanOdds;
	}
	
	public static int[] adjustSimulatedOdds(int[] originalOdds) {
		int totalGames = originalOdds[0] + originalOdds[1];
		Random rand = new Random();
		
		// Scale up to 100 games (10x)
		double scaledTeam1Wins = originalOdds[0] * 10.0;
		double scaledTeam2Wins = originalOdds[1] * 10.0;
		double scaledTotal = totalGames * 10.0;
		
		// Apply randomness (0.85x to 1.15x multiplier)
		double randomFactor = 0.85 + rand.nextDouble() * 0.3; // Range: 0.85-1.15
		scaledTeam1Wins *= randomFactor;
		scaledTeam2Wins *= (2.0 - randomFactor); // Ensure total stays ~100
		
		// Clamp to avoid extremes (min 1 win, max 99 wins per team)
		scaledTeam1Wins = Math.max(1, Math.min(scaledTeam1Wins, scaledTotal - 1));
		scaledTeam2Wins = Math.max(1, Math.min(scaledTeam2Wins, scaledTotal - 1));
		
		// Normalize to 100 games (fix rounding errors from randomness)
		double normalizedTotal = scaledTeam1Wins + scaledTeam2Wins;
		scaledTeam1Wins = (scaledTeam1Wins / normalizedTotal) * 100;
		scaledTeam2Wins = (scaledTeam2Wins / normalizedTotal) * 100;
		
		// Apply probability compression (sigmoid-like curve)
		double compressExponent = 0.7; // Tweakable (0.5 = aggressive, 0.8 = mild)
		double team1Prob = scaledTeam1Wins / 100.0;
		double team2Prob = scaledTeam2Wins / 100.0;
		
		// Compress probabilities toward 50%
		if (team1Prob < 0.5) {
			team1Prob = 0.5 * Math.pow(team1Prob / 0.5, compressExponent);
		} else {
			team1Prob = 1 - 0.5 * Math.pow((1 - team1Prob) / 0.5, compressExponent);
		}
		
		if (team2Prob < 0.5) {
			team2Prob = 0.5 * Math.pow(team2Prob / 0.5, compressExponent);
		} else {
			team2Prob = 1 - 0.5 * Math.pow((1 - team2Prob) / 0.5, compressExponent);
		}
		
		// Normalize to ensure probabilities sum to 1
		double sum = team1Prob + team2Prob;
		team1Prob /= sum;
		team2Prob /= sum;
		
		// Convert back to win counts (out of 100)
		int adjustedTeam1Wins = (int) Math.round(team1Prob * 100);
		int adjustedTeam2Wins = (int) Math.round(team2Prob * 100);
		
		// Ensure we never return 0-100 or 100-0
		adjustedTeam1Wins = Math.max(1, Math.min(99, adjustedTeam1Wins));
		adjustedTeam2Wins = Math.max(1, Math.min(99, adjustedTeam2Wins));
		
		return new int[]{adjustedTeam1Wins, adjustedTeam2Wins};
	}
	
	public static double randomizeParlayLine(double originalAvg, String statName) {
		Random rand = new Random();
		
		// 1. Scale randomness - bigger averages get more variance
		double variance = 0.5 + (originalAvg * 0.2);
		
		// 2. Apply adjusted randomness (bell curve distribution)
		double randomized = originalAvg + (rand.nextGaussian() * variance);
		
		// 3. Convert to nearest 0.5 increment
		double result = Math.floor(randomized) + 0.5; // Always rounds down to X.5
		
		// 4. Special case: If original was exactly X.0 and we want ±0.5 variation
		if (originalAvg % 1 == 0) {
			result = originalAvg + (rand.nextBoolean() ? 0.5 : -0.5);
		}
		
		// 5. Enforce stat-specific minimums (all as .5 values)
		switch (statName) {
			case "total turns":
				result = Math.max(3.5, result);
				break;
			case "knockouts":
				result = Math.max(3.5, result);
				result = Math.min(4.5, result);
				break;
			default:
				result = Math.max(0.5, result); // Global minimum
		}
		
		return result;
	}

	private void drawSleep() {
		if (currentTask.counter <= 0) {
			currentTask = null;
		} else {
			currentTask.counter--;
		}
		
	}

	private void drawNPCMove() {
		boolean moveX = currentTask.start % 2 == 0;
		Entity target = currentTask.e;
		int pos = moveX ? target.worldX : target.worldY;
		
		int direction = Integer.signum(currentTask.finish - pos);
		boolean finished = (direction > 0 && pos >= currentTask.finish) ||
						   (direction < 0 && pos <= currentTask.finish) ||
						   (direction == 0);
		
		if (finished) {
			target.spriteNum = 1;
			gp.setRenderableNPCs();
			currentTask = null;
		} else {
			if (moveX) {
				target.worldX += direction * currentTask.counter;
				if (currentTask.wipe) gp.offsetX -= direction * currentTask.counter;
			} else {
				target.worldY += direction * currentTask.counter;
				if (currentTask.wipe) gp.offsetY -= direction * currentTask.counter;
			}
			if (target.walkable) {
				target.spriteCounter++;
				if (target.spriteCounter > (target instanceof PlayerCharacter ? 16 / currentTask.counter : 5)) {
					target.spriteNum++;
					if (target.spriteNum > 4) {
						target.spriteNum = 1;
					}
					target.spriteCounter = 0;
				}
			}
		}
		
	}

	private void drawCameraMove() {
		if (currentTask.wipe) { // diagonal
			//System.out.printf("Frame %d: X=%d, Y=%d\n", counter, gp.offsetX, gp.offsetY);
			int totalFrames = currentTask.counter;
			if (!assignedStart) {
				startX = gp.offsetX;
				startY = gp.offsetY;
				assignedStart = true;
			}
			int distanceX = currentTask.start - startX;
			int distanceY = currentTask.finish - startY;

			double rateX = (double) distanceX / totalFrames;
			double rateY = (double) distanceY / totalFrames;
			
			errorX += rateX;
			errorY += rateY;
			
			int moveX = (int) errorX;
			int moveY = (int) errorY;
			
			gp.offsetX += moveX;
			gp.offsetY += moveY;
			
			errorX -= moveX;
			errorY -= moveY;

			counter++;

			if (counter >= totalFrames) {
				gp.offsetX = currentTask.start;
				gp.offsetY = currentTask.finish;
				counter = 0;
				errorX = 0;
				errorY = 0;
				assignedStart = false;
				currentTask = null;
			}

		} else { // cardinal
			boolean moveX = currentTask.start % 2 == 0;
			int offset = moveX ? gp.offsetX : gp.offsetY;
			
			int direction = Integer.signum(currentTask.finish - offset);
			
			boolean finished = (direction > 0 && offset >= currentTask.finish) ||
							   (direction < 0 && offset <= currentTask.finish) ||
							   (direction == 0);
			
			if (finished) {
				currentTask = null;
			} else {
				if (moveX) {
					gp.offsetX += direction * currentTask.counter;
				} else {
					gp.offsetY += direction * currentTask.counter;
				}
			}
		}
	}

	private void drawShake() {
		if (currentTask.start == -1) {
			currentTask.start = gp.offsetX;
			currentTask.finish = gp.offsetY;
		}
		counter += 1;
		int maxShake = (int) ((currentTask.counter - counter) / 4.0);
		maxShake = Math.max(0, Math.min(maxShake, currentTask.counter/2));

		gp.offsetX = rand.nextInt(2 * maxShake + 1) - maxShake + currentTask.start;
		gp.offsetY = rand.nextInt(2 * maxShake + 1) - maxShake + currentTask.finish;
		if (counter >= currentTask.counter - 1) {
			counter = 0;
			gp.offsetX = currentTask.start;
			gp.offsetY = currentTask.finish;
			showMessage = false;
			currentTask = null;
		}
	}

	private void startBattle() {
		gp.player.p.setSlots();
		gp.keyH.resetKeys(false);
		SimCache.clear();
		
		transitionBuffer = new BufferedImage(gp.screenWidth, gp.screenHeight, BufferedImage.TYPE_INT_ARGB);
		gp.gameState = GamePanel.START_BATTLE_STATE;
		
		Pokemon foe = currentTask.p;
		if (gp.player.p.difficulty == Player.EXTREME) { // extreme difficulty
			if (foe.trainerOwned()) {
				foe = foe.trainer.pickLead(gp.player.p.getCurrent());
			}
		}
		
		if (foe.trainerOwned() && gp.player.p.trackBattleLogs) {
			gp.player.p.startBattleRecord(foe.trainer);
		}
		
		Print.startBattleLog(foe.trainerOwned() ? foe.trainer.getName() : foe.toString());
		
		gp.battleUI.user = gp.player.p.getCurrent();
		gp.battleUI.foe = foe;
		gp.battleUI.index = currentTask.counter;
		gp.battleUI.staticID = currentTask.start;
		gp.battleUI.encType = currentTask.message.charAt(0);
		gp.battleUI.difficulty = gp.player.p.difficulty;
		
		if (foe.trainer != null) {
			foe.trainer.setSprites();
		}
		
		currentTask = null;
	}
	
	private void startSim() {
		gp.keyH.resetKeys(false);
		SimCache.clear();
		
		transitionBuffer = new BufferedImage(gp.screenWidth, gp.screenHeight, BufferedImage.TYPE_INT_ARGB);
		gp.gameState = GamePanel.SIM_START_BATTLE_STATE;
		
		Print.startBattleLog("Sim Battle");
		
		int choice = gp.simBattleUI.choice - 1;
		
		gp.simBattleUI.user = currentTask.trainers[choice].getCurrent();
		gp.simBattleUI.foe = currentTask.trainers[1 - choice].getCurrent();
		
		gp.simBattleUI.user.setSprites();
		gp.simBattleUI.foe.setSprites();
		
//		System.out.println("Odds of " + currentTask.trainers[0].getName() + " winning: " + currentTask.start);
//		System.out.println("Odds of " + currentTask.trainers[1].getName() + " winning: " + currentTask.finish);
		
		currentTask = null;
	}
	
	private void drawNurseryDeposit() {
		drawParty(null);
		
		if (!showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				
				if (gp.player.p.team[partyNum] instanceof Egg) {
					showMessage("We can't take Eggs here! Only hatched Pokemon!");
					return;
				}
				if (partyNum == 0) {
					if (gp.player.p.team[partyNum + 1] == null) {
						showMessage("That's your last Pokemon!");
						return;
					}
				}
				if (gp.player.p.teamWouldBeFainted(partyNum)) {
					showMessage("That's your last Pokemon!");
					return;
				}
				
				Pokemon p = gp.player.p.team[partyNum];
				gp.player.p.team[partyNum] = null;
				gp.player.p.shiftTeamForward(partyNum);
				
				if (partyNum == 0) gp.player.p.setCurrent();
				
				gp.player.p.nursery.deposit(p);
				Task.addTask(Task.TEXT, "Deposited " + p.getNickname() + "!");
				if (!gp.player.p.nursery.isFull()) {
					Task.addTask(Task.DIALOGUE, npc, "We can hold up to 2 Pokemon. Would you like to deposit a Pokemon?");
					Task.addTask(Task.NURSERY_DEPOSIT, "");
				}
				currentTask = null;
				partyNum = 0;
			}
			
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				currentTask = null;
				gp.gameState = GamePanel.PLAY_STATE;
				partyNum = 0;
			}
		}
	}
	
	private void drawNurseryWithdraw() {
		currentDialogue = currentTask.message;
		drawDialogueScreen(true);
		
		int x = gp.tileSize * 3;
		int y = gp.tileSize * 5;
		int width = gp.tileSize * 10;
		int height = gp.tileSize * 6;
		drawSubWindow(x, y, width, height);
		
		Pokemon[] pokemon = gp.player.p.nursery.getPokemon();
		for (int i = 0; i < pokemon.length; i++) {
			Pokemon p = pokemon[i];
			if (p != null) {
				int pX = x + gp.tileSize / 2;
				int pY = y + gp.tileSize / 4;
				int pWidth = gp.tileSize * 9;
				int pHeight = (int) (gp.tileSize * 2.5);
				drawSubWindow(pX, pY, pWidth, pHeight);
				
				if (p.getSprite() == null) {
					p.setSprites();
				}
				
				if (p.item != null) {
					g2.drawImage(p.item.getImage2(), (int) (pX + pWidth - gp.tileSize * 1.5), (int) (pY + gp.tileSize * 0.75), null);
				}
				
				g2.setFont(g2.getFont().deriveFont(32F));
				pX += gp.tileSize / 2;
				pY += gp.tileSize / 2;
				
				if (commandNum == i) g2.drawString(">", pX, pY + gp.tileSize);
				
				pX += gp.tileSize / 2;
				g2.drawImage(p.getSprite(), pX, pY, null);
				pX += gp.tileSize * 2;
				pY += gp.tileSize;
				String label = p.getNickname() + " Lv. " + p.getLevel();
				g2.setFont(g2.getFont().deriveFont(getFontSize(label, pWidth - gp.tileSize * 4)));
				g2.drawString(label, pX, pY);
				
				y += pHeight + gp.tileSize / 2;
			}
		}
		
		if (gp.keyH.upPressed || gp.keyH.downPressed) {
			gp.keyH.upPressed = false;
			gp.keyH.downPressed = false;
			commandNum = 1 - commandNum;
			if (pokemon[commandNum] == null) {
				commandNum = 0;
			}
		}
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			Pokemon withdraw = pokemon[commandNum];
			gp.player.p.addPokemon(gp.player.p.nursery.withdraw(withdraw));
			Task.addTask(Task.TEXT, "Withdrew " + withdraw.getNickname() + "!");
			if (!gp.player.p.nursery.isEmpty()) {
				Task.addTask(Task.NURSERY_WITHDRAW, npc, "Would you like to withdraw a Pokemon?");
			}
			currentTask = null;
			commandNum = 0;
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			currentTask = null;
			gp.gameState = GamePanel.PLAY_STATE;
			commandNum = 0;
		}
	}
	
	private void drawSpot() {
		Entity t = currentTask.e;
		
		int screenX = t.worldX - gp.player.worldX + gp.player.screenX + gp.offsetX;
		int screenY = t.worldY - gp.player.worldY + gp.player.screenY + gp.offsetY;
		
		g2.drawImage(interactIcon, screenX - 3, screenY - gp.tileSize - 16, null);
		
		counter++;
		
		if (counter > 30) {
			counter = 0;
			currentTask = null;
		}
		
	}
	
	private void drawNameLabel(boolean above) {
		int x;
		int y;
		int width;
		int height;
		if (above) {
			x = gp.tileSize*2;
			y = (int) (gp.tileSize * 4.5);
		} else {
			x = gp.tileSize*10;
			y = gp.screenHeight - (gp.tileSize*6);
		}
		width = gp.tileSize*4;
		height = (int) (gp.tileSize * 1.5);
		
		String name = currentTask.e.getName();
		
		drawSubWindow(x, y, width, height);
		y += gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString(name, getCenterAlignedTextX(name, x + width / 2), y);
	}

	private void drawLightDistortion(float alpha) {
		long currentTime = System.currentTimeMillis();
		int totalFrames = lightFrames.size();
		
		if (currentTime - lightLastFrameTime > 75) {
			lightFrameIndex = (lightFrameIndex + 1) % totalFrames;
			lightLastFrameTime = currentTime;
		}
		
		
		BufferedImage current = lightFrames.get(lightFrameIndex);
		BufferedImage next = lightFrames.get((lightFrameIndex + 1) % totalFrames);
		
		drawImageWithAlpha(current, alpha);
		
		drawImageWithAlpha(next, alpha);
	}

	private void drawImageWithAlpha(BufferedImage image, float alpha) {
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		g2.drawImage(image, 0, 0, gp.screenWidth, gp.screenHeight, null);
	}

	private void drawRegionalTrade() {
		int[] acceptedIndices = new int[] {254, 255, 256,  261, 262,  272, 273,  276, 277};
		int[] tradeIndices = new int[] {251, 252, 253,  259, 260,  270, 271,  274, 275};
		
		drawParty(null);
		
		int x = gp.tileSize*3;
		int y = 0;
		int width = gp.tileSize*10;
		int height = gp.tileSize;
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize / 2;
		y += gp.tileSize * 0.75;
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.setColor(Color.WHITE);
		String text = "Select a Xhenovain form:";
		g2.drawString(text, x, y);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			Pokemon p = gp.player.p.team[partyNum];
			int trade = -1;
			for (int i = 0; i < acceptedIndices.length; i++) {
				if (acceptedIndices[i] == p.id) {
					trade = i;
					break;
				}
			}
			if (trade >= 0 && !p.isFainted()) {
				Pokemon tr = new Pokemon(tradeIndices[trade], p.level, true, false);
				Task t = Task.addTask(Task.CONFIRM, "Would you like to trade " + p.nickname + " for my " + tr.name() + "?", tr);
				t.counter = 1;
				currentTask = null;
			} else {
				Task.addTask(Task.TEXT, "That's not a Xhenovian form! Do you have any to show me?");
				Task.addTask(Task.REGIONAL_TRADE, "");
				currentTask = null;
			}
			currentTask = null;
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			currentTask = null;
		}
		
		drawToolTips("OK", null, "Back", null);
	}

	private void drawItem() {
		BufferedImage image = null;
		if (!currentTask.wipe) { // showing item
			if (currentTask.message.isEmpty()) {
				String count = currentTask.counter > 1 ? currentTask.counter + " " : "a ";
				String plural = currentTask.counter > 1 ? "s" : "";
				currentDialogue = currentTask.item.isTM() ? "Obtained " + currentTask.item.toString() + "!" : "You got " + count + currentTask.item.toString() + plural + "!";
			} else {
				currentDialogue = currentTask.message;
			}
			image = currentTask.item.getImage2();
			if (!gp.player.p.bag.contains(currentTask.item)) {
				Task t = Task.createTask(Task.ITEM, "");
				t.item = currentTask.item;
				t.wipe = true;
				t.counter = currentTask.counter;
				Task.insertTask(t, 0);
			}
			if (!addItem) {
				gp.player.p.bag.add(currentTask.item, currentTask.counter);
				addItem = true;
			}
		} else { // showing what pocket i put it in
			String descriptor = !currentTask.item.isTM() ? "the " : "";
			String itemName = currentTask.item.toString();
			if (currentTask.counter > 1 && itemName.contains("Berry")) itemName = itemName.replace("Berry", "Berries");
			String message = "Put " + descriptor + itemName + " in the " + Item.getPocketName(currentTask.item.getPocket()) + " pocket!";
			currentDialogue = Item.breakString(message, MAX_TEXTBOX);
			image = bagIcons[currentTask.item.getPocket() - 1];
		}
		drawDialogueScreen(true);
		drawItemWindow(gp.tileSize * 12, (int) (gp.tileSize * 2.5), image);
		
		if (gp.keyH.wPressed || gp.keyH.sPressed) {
			gp.keyH.wPressed = false;
			gp.keyH.sPressed = false;
			addItem = false;
			currentTask = null;
		}
	}
	
	private void drawItemWindow(int x, int y, BufferedImage image) {
		int width = (int) (gp.tileSize * 1.5);
		int height = (int) (gp.tileSize * 1.5);
		drawSubWindow(x, y, width, height);
		x += gp.tileSize / 4;
		y += gp.tileSize / 4;
		int size = gp.tileSize;
		g2.drawImage(image, x, y, size, size, null);
	}

	private void drawFlash(int i) {
		if (flashColor == null) {
			flashColor = currentTask.color == null ? Color.WHITE : currentTask.color;
		}
		if (i == 0) {
			g2.setColor(flashColor);
			g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		} else {
			counter += i;
			int alpha = flashColor.getAlpha();
			alpha /= 25;
			g2.setColor(new Color(flashColor.getRed(),flashColor.getGreen(),flashColor.getBlue(),Math.abs(counter * alpha)));
			g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
			if (i > 0) {
				if (counter >= 25) {
					counter = 0;
					currentTask = null;
					drawFlash = true;
				}
			} else if (i < 0) {
				drawFlash = false;
				if (counter <= 0) {
					counter = 0;
					currentTask = null;
					flashColor = null;
					drawFlash = false;
				}
			}
		}
		
	}

	private void drawConfirmWindow(int type) {
		int x = gp.tileSize * 11;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		if (currentTask.e != null && currentTask.e.name != null) drawNameLabel(true);
		x += gp.tileSize;
		y += gp.tileSize;
		String yes = type == 7 ? "Faith" : "Yes";
		g2.drawString(yes, x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				switch (type) {
				case 0: // gauntlet at top of splinkty
					Task.addTask(Task.DIALOGUE, gp.npc[146][1], "Don't screw this up, <@>.");
					currentTask = null;
					Task t = Task.addTask(Task.TELEPORT, "");
					t.counter = 149;
					t.start = 49;
					t.finish = 76;
					break;
				case 1: // regional trade confirm
					Task.addTask(Task.TEXT, "You traded for " + currentTask.p.name() + "!");
					gp.player.p.team[partyNum] = currentTask.p;
					if (gp.player.p.pokedex[currentTask.p.id] < 2) {
						Task.addTask(Task.POKEDEX, "", currentTask.p);
					}
					t = Task.addTask(Task.NICKNAME, "Would you like to nickname " + currentTask.p.name() + "?", currentTask.p);
					t.wipe = true;
					gp.player.p.registerDex(currentTask.p, true);
					currentTask.p.trainer = gp.player.p;
					currentTask.p.metAt = "???";
					currentTask = null;
					partyNum = 0;
					break;
				case 2: // kleine village gauntlet
					currentTask = null;
					gp.player.p.flag[2][4] = true;
					gp.eHandler.teleport(28, 82, 36, false);
					break;
				case 3: // casino blackjack table
					Task.addTask(Task.BLACKJACK, "");
					currentTask = null;
					break;
				case 4: // casino battle betting
					above = false;
					if (Pokemon.sets.isEmpty()) {
						showMessage("Loading sets...");
						SwingUtilities.invokeLater(() -> {
							Pokemon.loadCompetitiveSets();
						});
					}
					Task.addTask(Task.ODDS, "Calculating odds...");
					currentTask = null;
					break;
				case 5: // guy eddie
					t = Task.addTask(Task.TELEPORT, "");
					t.counter = 124;
					t.start = 36;
					t.finish = 79;
					t = Task.addTask(Task.TURN, gp.player, "");
					t.counter = 0;
					if (!gp.player.p.flag[0][19]) {
						t = Task.addTask(Task.FLAG, "");
						t.start = 0;
						t.finish = 19;
						Task.addTask(Task.DIALOGUE, npc, "Make it in one piece okay squirt? Haha - yeah, that's portal technology!");
						if (!gp.player.p.flag[1][2]) {
							Task.addTask(Task.DIALOGUE, npc, "I'm sure you'll get your hands on it one day. It's great!");
						} else {
							Task.addTask(Task.DIALOGUE, npc, "You have it too? Wow kiddo, you must be special!");
							Task.addTask(Task.DIALOGUE, npc, "... ah, Professor's kid. Makes sense!");
						}
						Task.addTask(Task.DIALOGUE, npc, "Anyhow mate, this town is home to Merlin, the Magic Gym Leader.");
						Task.addTask(Task.DIALOGUE, npc, "He's far too strong to challenge right now, so most stuff is going to be blocked off for you.");
						Task.addTask(Task.DIALOGUE, npc, "My famous restaurant is right behind you! I'll be in there when you want to go home!");
						Task.addTask(Task.FLASH_IN, "");
						Task.addTask(Task.UPDATE, "");
						Task.addTask(Task.FLASH_OUT, "");
					}
					currentTask = null;
					break;
				case 6: // shell bell trade
					if (gp.player.p.bag.count[Item.EUPHORIAN_GEM.getID()] >= 2) {
						Task.addTask(Task.DIALOGUE, npc, "Awesome, thank you man! Here you go!");
						Task ta = Task.addTask(Task.ITEM, "");
						ta.item = Item.SHELL_BELL;
						gp.player.p.bag.remove(Item.EUPHORIAN_GEM, 2);
						gp.player.p.flag[0][22] = true;
					} else {
						Task.addTask(Task.DIALOGUE, npc, "Hey! You don't have enough Euphorian Gems!");
						Task.addTask(Task.DIALOGUE, npc, "Sorry man, not this time. Let me know if we have a deal!");
					}
					currentTask = null;
					break;
				case 7: // faith
					gp.player.p.flag[7][9] = true;
					gp.player.p.flag[7][10] = false;
					gp.script.runScript(gp.npc[107][13]);
					currentTask = null;
					break;
				case 8: // picking color painting
					Painting painting = (Painting) currentTask.e;
					Puzzle p = gp.puzzleM.getCurrentPuzzle(gp.currentMap);
					p.update(painting);
					currentTask = null;
					break;
				case 9: // checking main painting
					p = gp.puzzleM.getCurrentPuzzle(gp.currentMap);
					p.sendToNext();
					currentTask = null;
					break;
				case 10: // reset gauntlet
					if (gp.currentMap == 194 || gp.currentMap == 195) {
						gp.player.p.bag.remove(Item.TEMPLE_ORB, Math.min(250, gp.player.p.bag.getCount(Item.TEMPLE_ORB)));
					}
					int[] loc = currentTask.wipe ? gp.puzzleM.FAITH_START : gp.puzzleM.LOGIC_START;
					gp.puzzleM.sendToStart(loc);
					gp.puzzleM.doReset(currentTask.wipe);
					Task.addTask(Task.TURN, gp.player, "", Task.UP);
					currentTask = null;
					break;
				case 11: // abandoned tower entrance
					gp.script.runScript(npc, 191.011);
					currentTask = null;
					break;
				case 12: // deep chasm entrance
					gp.script.runScript(npc, 197.012);
					currentTask = null;
					break;
				case 13: // go to outer space
					gp.script.runScript(npc, 152.413);
					currentTask = null;
					break;
				case 14: // go back from outer space
					gp.script.runScript(npc, 160.414);
					currentTask = null;
					break;
				case 15: // go back from mystery peak
					gp.script.runScript(npc, 208.015);
					currentTask = null;
					break;
				case 16: // fable stone
					Task.addTask(Task.FLASH_IN, "");
					Task.addTask(Task.SUMMON, "");
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.SHAKE, "", 180);
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.TEXT, "A powerful presence awaits...");
					currentTask = null;
					break;
				case 17: // go to research post C
					t = Task.addTask(Task.TELEPORT, "");
					t.counter = 38;
					t.start = 22;
					t.finish = 13;
					t.wipe = false;
					currentTask = null;
					break;
				case 18: // mining minigame
					((NPC_Mine) currentTask.e).mine(currentTask.wipe);
					currentTask = null;
					break;
				case 19: // elite four guard
					gp.challengeE4Trainers();
					gp.openE4Door();
					boolean turnLeft = gp.player.worldX >= 49 * gp.tileSize;
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, npc, "", turnLeft ? Task.LEFT : Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('x', turnLeft ? 48 * gp.tileSize : 50 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, npc, "", Task.PLAYER);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.DIALOGUE, npc, "Then go. Show them what it took to reach this peak.");
					turnLeft = gp.player.worldX >= 49 * gp.tileSize;
					if (gp.player.worldX != 49 * gp.tileSize) {
						Task.addTask(Task.SLEEP, "", 30);
						Task.addTask(Task.TURN, gp.player, "", turnLeft ? Task.LEFT : Task.RIGHT);
						Task.addTask(Task.SLEEP, "", 15);
						Task.addNPCMoveTask('x', 49 * gp.tileSize, gp.player, false, 2);
						Task.addTask(Task.SLEEP, "", 20);
					}
					Task.addTask(Task.TURN, gp.player, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 60);
					Task.addNPCMoveTask('y', 41 * gp.tileSize + gp.tileSize/2, gp.player, false, 2);
					t = Task.addTask(Task.TELEPORT, "");
					t.counter = 222;
					t.start = 50;
					t.finish = 57;
					t.wipe = false;
					currentTask = null;
					break;
				case 20: // research post C guard
					gp.player.p.flag[2][19] = true; // player attempted gauntlet
					Task.addTask(Task.DIALOGUE, npc, "Alright. Good luck in there - I mean that.");
					t = Task.addTask(Task.TELEPORT, "");
					t.counter = 229;
					t.start = 31;
					t.finish = 44;
					t.wipe = false;
					currentTask = null;
					break;
				case 21: // UP quest exit
					t = Task.addTask(Task.TELEPORT, "");
					t.counter = 228;
					t.start = 31;
					t.finish = 37;
					t.wipe = false;
					currentTask = null;
					break;
				}
			}
		}
		y += gp.tileSize;
		String no = type == 7 ? "Logic" : "No";
		g2.drawString(no, x, y);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				switch (type) {
				case 0:
					showMessage("Hurry up <@>, This is urgent!");
					tasks.clear();
					currentTask = null;
					gp.gameState = GamePanel.PLAY_STATE;
					break;
				case 2:
					showMessage("Come back when you're ready!");
					tasks.clear();
					currentTask = null;
					gp.gameState = GamePanel.PLAY_STATE;
					break;
				case 1:
					showMessage("That's okay! Take your time, I get it.");
					currentTask = null;
					gp.gameState = GamePanel.PLAY_STATE;
					break;
				case 7: // logic
					gp.player.p.flag[7][10] = true;
					gp.player.p.flag[7][9] = false;
					gp.script.runScript(gp.npc[107][13]);
					currentTask = null;
					break;
				case 18: // mining minigame
					((NPC_Mine) currentTask.e).endMine(currentTask.wipe);
					currentTask = null;
					break;
				case 19:
					Task.addTask(Task.DIALOGUE, npc, "Smart. The mountain tests strength. The League tests preparation.");
					Task.addTask(Task.DIALOGUE, npc, "Come back when you're ready.");
					currentTask = null;
					break;
				case 20:
					Task.addTask(Task.DIALOGUE, npc, "No shame in that. Door'll still be here whenever you're ready.");
					currentTask = null;
					break;
				default:
					currentTask = null;
					gp.gameState = GamePanel.PLAY_STATE;
				}
				commandNum = 0;
			}
		}
		
		boolean cancellable = type != 7 && type != 18;
		
		if (gp.keyH.sPressed && cancellable) {
			gp.keyH.sPressed = false;
			currentTask = null;
			tasks.clear();
		}
		
		if (gp.keyH.upPressed || gp.keyH.downPressed) {
			gp.keyH.upPressed = false;
			gp.keyH.downPressed = false;
			commandNum = 1 - Math.abs(commandNum);
		}
		
		drawToolTips("OK", null, cancellable ? "Back" : null, null);
	}

	private void drawFossilScreen(Bag bag) {
		int x = gp.tileSize * 2;
		int y = (int) (gp.tileSize * 4.5);
		int width = gp.tileSize * 12;
		int height = gp.tileSize * 5;
		
		drawSubWindow(x, y, width, height);
		
		boolean hasTSF = bag.contains(Item.THUNDER_SCALES_FOSSIL);
		boolean hasDSF = bag.contains(Item.DUSK_SCALES_FOSSIL);
		
		x += gp.tileSize;
		y += gp.tileSize * 1.5;
		
		int buttonWidth = gp.tileSize * 5;
		int buttonHeight = gp.tileSize * 2;
		
		Item item = Item.THUNDER_SCALES_FOSSIL;
		
		Color color = hasTSF ? item.getColor() : Color.gray;
		g2.setColor(color);
		g2.fillRoundRect(x, y, buttonWidth, buttonHeight, 10, 10);
		
		if (commandNum == 0) {
			g2.setColor(Color.RED);
			g2.drawRoundRect(x, y, buttonWidth, buttonHeight, 10, 10);
		}
		
		int startY = y;
		
		y += gp.tileSize * 0.75;
		
		g2.setColor(Color.WHITE);
		String text = item.toString();
		g2.drawString(text, getCenterAlignedTextX(text, x + buttonWidth / 2), y);
		
		y += gp.tileSize * 0.75;
		String amt = "x" + bag.count[item.getID()];
		g2.drawString(amt, getCenterAlignedTextX(amt, x + buttonWidth / 2), y);
		
		x += buttonWidth;
		x += gp.tileSize / 2;
		
		item = Item.DUSK_SCALES_FOSSIL;
		y = startY;
		
		color = hasDSF ? item.getColor() : Color.gray;
		g2.setColor(color);
		g2.fillRoundRect(x, y, buttonWidth, buttonHeight, 10, 10);
		
		if (commandNum == 1) {
			g2.setColor(Color.RED);
			g2.drawRoundRect(x, y, buttonWidth, buttonHeight, 10, 10);
		}
		
		y += gp.tileSize * 0.75;
		
		g2.setColor(Color.WHITE);
		text = item.toString();
		g2.drawString(text, getCenterAlignedTextX(text, x + buttonWidth / 2), y);
		
		y += gp.tileSize * 0.75;
		amt = "x" + bag.count[item.getID()];
		g2.drawString(amt, getCenterAlignedTextX(amt, x + buttonWidth / 2), y);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (commandNum == 0) {
				resurrectFossil(npc, bag, 211, hasTSF, Item.THUNDER_SCALES_FOSSIL);
			} else if (commandNum == 1) {
				resurrectFossil(npc, bag, 213, hasDSF, Item.DUSK_SCALES_FOSSIL);
			}
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			commandNum = 0;
			currentTask = null;
		}
		
		if (gp.keyH.leftPressed || gp.keyH.rightPressed) {
			gp.keyH.leftPressed = false;
			gp.keyH.rightPressed = false;
			commandNum = 1 - commandNum;
		}
	}
	
	private void resurrectFossil(Entity npc, Bag bag, int fossilID, boolean hasFossil, Item fossil) {
		if (hasFossil) {
			Pokemon p = null;
			if (gp.player.p.nuzlocke) {
				Task.addTask(Task.DIALOGUE, npc, "Carefully extracting DNA... transplanting into bio-incubation capsule...");
				Task.addTask(Task.DIALOGUE, npc, "Success! Now it's an egg, and it'll hatch under your care.");
				p = new Egg(fossilID);
			} else {
				String dialogue = fossil == Item.THUNDER_SCALES_FOSSIL ? "Spark levels stable..." : "Darkness levels normalized...";
				Task.addTask(Task.DIALOGUE, npc, "Activating genetic reconstruction... " + dialogue);
				Task.addTask(Task.DIALOGUE, npc, "Resurrection complete! The ancient Pokemon awakens once more!");
				p = new Pokemon(fossilID, 20, true, false);
			}
			
			Task.addTask(Task.GIFT, "", p);
			bag.remove(fossil);
			commandNum = 0;
		} else {
			Task.addTask(Task.DIALOGUE, npc, "You don't have any " + fossil.toString() + "s for me to work with!");
			Task.addTask(Task.FOSSIL, npc, currentTask.message);
		}
		currentTask = null;
	}

	private void drawHiddenPowerScreen(Pokemon[] team) {
		int x = gp.tileSize * 4;
		int y = (int) (gp.tileSize * 4.5);
		int width = gp.tileSize * 8;
		int height = gp.tileSize * 5;
		
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize / 2;
		y += gp.tileSize * 0.75 + 4;
		
		int textHeight = (int) (gp.tileSize * 0.75);
		
		for (Pokemon p : team) {
			if (p != null) {
				String message = "";
				message += p.nickname;
				//if (!p.nickname.equals(p.name())) message += (" (" + p.name() + ")");
				message += " : ";
				PType type = p.determineHPType();
				message += type;
				
				g2.drawString(message, x, y);
				g2.drawImage(type.getImage(), (int) (x + gp.tileSize * 6.5), y - gp.tileSize / 2 + 4, null);
				
				y += textHeight;
			}
		}		
		
		if (gp.keyH.wPressed || gp.keyH.sPressed) {
			gp.keyH.wPressed = false;
			gp.keyH.sPressed = false;
			currentTask = null;
		}
		
		drawToolTips("OK", null, "OK", null);
		
	}

	private void drawMoveReminder(Pokemon p) {
		int x = gp.tileSize / 2;
		int y = gp.tileSize * 2;
		int width = (int) (gp.tileSize * 6.5);
		int height = gp.tileSize * 9;
		
		int sumX = x + width - gp.tileSize;
		int sumY = (int) (gp.tileSize * 3.5);

		ArrayList<Move> forgottenMoves = new ArrayList<>();
		Node[] movebank = p.getMovebank();
		for (int i = 0; i <= p.getLevel(); i++) {
			if (i < movebank.length) {
				Node move = movebank[i];
				while (move != null) {
					if (!p.knowsMove(move.data) && !forgottenMoves.contains(move.data)) {
						forgottenMoves.add(move.data);
					}
					move = move.next;
				}
			}
		}
		if (forgottenMoves.isEmpty()) {
			Task.addTask(Task.TEXT, "This Pokemon has not forgotten any moves.");
			currentTask = null;
			partyNum = 0;
			return;
		}
		
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize;
		y += gp.tileSize / 2;
		int moveWidth = gp.tileSize * 4;
		int moveHeight = (int) (gp.tileSize * 0.75);
		
		for (int i = remindNum; i < remindNum + 9; i++) {
			g2.setColor(Color.WHITE);
			if (i == remindNum) {
				g2.drawString(">", (x - gp.tileSize / 2) - 2, y + gp.tileSize / 2);
			}
			
			if (i < forgottenMoves.size()) {
				Move move = forgottenMoves.get(i);
				g2.setColor(move.mtype.getColor());
				g2.fillRoundRect(x, y, moveWidth, moveHeight, 10, 10);
				y += gp.tileSize * 0.6;
				String moveString = move.toString();
				g2.setColor(Color.BLACK);
				g2.setFont(g2.getFont().deriveFont(getFontSize(moveString, moveWidth + 16)));
				g2.drawString(moveString, getCenterAlignedTextX(moveString, x + (moveWidth / 2)), y);
				y += gp.tileSize / 3;
			}
		}
		
		Move m = forgottenMoves.get(remindNum);
		
		drawMoveSummary(sumX, sumY, p, null, null, m);
		
		// Down Arrow
		if (remindNum + 9 < forgottenMoves.size()) {
			int x2 = sumX - 4;
			int y2 = height + gp.tileSize;
			int width2 = gp.tileSize / 2;
			int height2 = gp.tileSize / 2;
			g2.fillPolygon(new int[] {x2, (x2 + width2), (x2 + width2 / 2)}, new int[] {y2, y2, y2 + height2}, 3);
		}
		// Up Arrow
		if (remindNum != 0) {
			int x2 = sumX - 4;
			int y2 = (int) (gp.tileSize * 2.5);
			int width2 = gp.tileSize / 2;
			int height2 = gp.tileSize / 2;
			g2.fillPolygon(new int[] {x2, (x2 + width2), (x2 + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		}
		
		if (!showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				boolean learnedMove = false;
				for (int k = 0; k < 4; k++) {
					if (p.moveset[k] == null) {
						p.moveset[k] = new Moveslot(m);
						Task.addTask(Task.TEXT, p.nickname + " learned " + m + "!");
						learnedMove = true;
						break;
					}
				}
				if (!learnedMove) {
					Task t = Task.addTask(Task.MOVE, "", p);
					t.move = m;
				}
				currentTask = null;
			}
			
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				Task.addTask(Task.PARTY, "Teach # a move?", Task.REMIND);
				currentTask = null;
			}
			
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				int amt = gp.keyH.ctrlPressed ? 5 : 1;
				remindNum -= amt;
				if (remindNum < 0) {
					remindNum = 0;
				}
			}
			
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				int amt = gp.keyH.ctrlPressed ? 5 : 1;
				remindNum += amt;
				if (remindNum > forgottenMoves.size() - 1) {
					remindNum = forgottenMoves.size() - 1;
				}
			}
		}
		
		drawToolTips("OK", null, "Back", null);
	}

	private void drawPartyTask() {
		drawParty(currentTask.move, null);
		
		if (!showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				Pokemon p = gp.player.p.team[partyNum];
				if (p instanceof Egg) {
					Task.addTask(Task.TEXT, "That's an Egg!");
					currentTask = null;
					return;
				}
				boolean skip = false;
				if (currentTask.move != null) {
					int move = p.canLearnMove(currentTask.move);
					if (move == 0) {
						Task.addTask(Task.TEXT, p.nickname + " can't learn " + currentTask.move + "!");
						skip = true;
					} else if (move == 2) {
						Task.addTask(Task.TEXT, p.nickname + " already knows " + currentTask.move + "!");
						skip = true;
					} else if (move == -1) {
						Task.addTask(Task.TEXT, "Error: currentTask.move was null");
						skip = true;
					}
				}
				if (!skip) {
					String message = currentTask.message.replace("#", p.nickname).replace("$", Math.min(255, p.happiness + 100) + "");
					Task t = Task.addTask(currentTask.counter, message, p); // pass in the Task type and Message in the Task.PARTY creation
					t.setMove(currentTask.move);
					moveOption = -1;
					if (currentTask.counter == Task.HAPPINESS) commandNum = p.happiness;
				}
				remindNum = 0;
				currentTask = null;
			}
			
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				currentTask = null;
				partyNum = 0;
			}
		}
		
		drawToolTips("OK", null, "Back", null);
	}
	
	private void drawEvoInfoParty() {
		drawParty(null);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			Pokemon p = gp.player.p.team[partyNum];
			switch(p.id) {
			case 238:
			case 239: // scraggy
				Task.addTask(Task.DIALOGUE, currentTask.e, "Hmm... yes, I see...");
				int headbuttCrits = p.headbuttCrit;
				if (headbuttCrits >= 5) {
					if (p.id == 239) {
						Task.addTask(Task.DIALOGUE, currentTask.e, "Your " + p.nickname + " looks ready to evolve! "
							+ "It has crit its Headbutts " + headbuttCrits + " times!");
					} else {
						Task.addTask(Task.DIALOGUE, currentTask.e, "Your " + p.nickname + " has full potential to evolve, but it's too young right now. "
							+ "Once it becomes a Scrafty, it might evolve again!");
					}
				} else if (headbuttCrits >= 1) {
					Task.addTask(Task.DIALOGUE, currentTask.e, "You've made great progress as a trainer with you and your " + p.nickname + ". "
							+ "So far, you've crit Headbutts " + headbuttCrits + " time(s)!");
				} else {
					Task.addTask(Task.DIALOGUE, currentTask.e, "Your Pokemon will need to reach 5 Headbutt crits in Trainer battles to reach its "
							+ "full potential. Focus on that if you want your " + p.nickname + " to reach its maximum power!");
				}
				break;
			case 261: // gulpin-x
				Task.addTask(Task.DIALOGUE, currentTask.e, "Ah! A Xhenovian Gulpin, in the flesh! Can I take a look?");
				Task.addTask(Task.DIALOGUE, currentTask.e, "...");
				Task.addTask(Task.DIALOGUE, currentTask.e, "You see, these Pokemon occur here naturally to protect our region from extraterrestrial "
						+ "forces. Once they swallow enough space matter, they'll evolve!");
				if (p.spaceEat < 25) {
					Task.addTask(Task.DIALOGUE, currentTask.e, "Your " + p.nickname + " will need to eat " + (25 - p.spaceEat) + " more Galactic-type "
							+ "attack(s) in Trainer battles in order to reach its full potential.");
					Task.addTask(Task.DIALOGUE, currentTask.e, "This can be done by switching into an incoming Galactic move to take the hit, as "
							+ "all Xhenovian Gulpins' will eat it right up!");
				} else {
					Task.addTask(Task.DIALOGUE, currentTask.e, "Wow! Your " + p.nickname + " has eaten a lot of space matter! It looks ready to "
							+ "evolve!");
				}
				break;
			case 257: // seviper
				Task.addTask(Task.DIALOGUE, currentTask.e, "Ah, a Seviper! Y'know, the Professor is surprised that Seviper doesn't have a "
						+ "regional form here, just an exclusive evolution!");
				if (p.tailCrit < 5) {
					Task.addTask(Task.DIALOGUE, currentTask.e, "Although, yours will need to hit a few more Critical hits with its tail "
							+ "in order to unlock its full potential. " + (5 - p.tailCrit) + ", to be exact.");
				} else {
					Task.addTask(Task.DIALOGUE, currentTask.e, "Woah, and yours looks like its ready to evolve! Once you level it up, "
							+ "it should evolve!");
				}
				break;
			default:
				Task.addTask(Task.DIALOGUE, npc, "I'm sorry, that's not a Pokemon I specialize in.");
				Task.addTask(Task.DIALOGUE, npc, "I look for Pokemon that need to reach certain criteria in battle other than the standard level-up, "
						+ "such as Headbutt crits or Tail move crits in Trainer battles.");
				Task.addTask(Task.DIALOGUE, npc, "If you have any of those Pokemon and want to check how close they are to evolving, show them to me!");
				break;
			}
			Task.addTask(Task.EVO_INFO, currentTask.e, "");
			currentTask = null;
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			currentTask = null;
		}
		
		drawToolTips("OK", null, "Back", null);
		
	}
	
	private void drawPokedex() {
		int x = 0;
		int y = 0;
		int width = gp.tileSize * 7;
		int height = gp.tileSize * 12;
		
		drawSubWindow(x, y, width, height);
		
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		
		drawSubWindow(x, y, width, (int) (gp.tileSize * 1.25));
		y += gp.tileSize * 5 / 6;
		
		String dexTitle = gp.player.p.getDexTitle(dexType);
		g2.drawString(dexTitle, getCenterAlignedTextX(dexTitle, x + width / 2), y);
		
		g2.setFont(g2.getFont().deriveFont(24F));		
		x += gp.tileSize / 2;
		y += gp.tileSize / 2;
		int startX = x;
		int textHeight = (int) (gp.tileSize * 0.75);
		
		Pokemon[] dex = gp.player.p.getDexType(dexType);
		dex = gp.player.getPokemonOfType(dex);
		int maxShow = gp.player.p.getDexShowing(dex);
		Pokemon[] view = getDexView(dex, maxShow);
		if (view != dex) maxShow = view.length - 1;
		if (dexRestoreID >= 0) {
			for (int i = 0; i < view.length; i++) {
				if (view[i].id == dexRestoreID) {
					dexNum[dexType] = i;
					break;
				}
			}
			dexRestoreID = -1;
		}
		dexNum[dexType] = Math.max(0, Math.min(dexNum[dexType], maxShow));
		boolean menuOpen = dexSortMenu;
		for (int i = dexNum[dexType]; i < dexNum[dexType] + 11; i++) {
			int textY = y + gp.tileSize / 2;
			if (i == dexNum[dexType]) {
				g2.drawString(">", x, textY);
			}
			x += gp.tileSize / 3;
			if (i <= maxShow) {
				int mode = gp.player.p.pokedex[view[i].id];
				if (mode == 2) {
					g2.drawImage(ballIcon, x, y + 8, null);
					x += gp.tileSize / 2;
					g2.drawString(Pokemon.getFormattedDexNo(view[i].getDexNo()) + " " + Pokemon.getName(view[i].id), x, textY);
					x += gp.tileSize * 4;
					g2.drawImage(Pokemon.getType1(view[i].id).getImage(), x, y + 4, null);
					x += gp.tileSize / 2;
					if (Pokemon.getType2(view[i].id) != null) g2.drawImage(Pokemon.getType2(view[i].id).getImage(), x, y + 4, null);
				} else if (mode == 1) {
					g2.setColor(Color.DARK_GRAY);
					int circleDiameter = 16;
					g2.fillOval(x, y + 8, circleDiameter, circleDiameter);
					g2.setColor(Color.WHITE);
					x += gp.tileSize / 2;
					g2.drawString(Pokemon.getFormattedDexNo(view[i].getDexNo()) + " " + Pokemon.getName(view[i].id), x, textY);
				} else {
					x += gp.tileSize / 2;
					g2.drawString(Pokemon.getFormattedDexNo(view[i].getDexNo()) + " " + "---", x, textY);
				}
				x = startX;
				y += textHeight;
			}
		}
		
		drawScrollbar(gp.tileSize * 7 - gp.tileSize * 2 / 5, (int) (gp.tileSize * 1.6), (int) (gp.tileSize * 7.6), 11, maxShow + 1, dexNum[dexType]);
		
		int baseID = view[dexNum[dexType]].id;
		int baseMode = gp.player.p.pokedex[baseID];
		dexBaseID = baseID;
		dexBaseNo = view[dexNum[dexType]].getDexNo();
		ArrayList<Player.DexVariant> variants = baseMode >= 1 ? gp.player.p.getDexVariants(baseID) : null;
		dexVariant = variants == null ? 0 : Math.max(0, Math.min(dexVariant, variants.size() - 1));
		Player.DexVariant variant = variants == null ? new Player.DexVariant(baseID, false) : variants.get(dexVariant);
		int mode = variants == null ? baseMode : Math.max(1, gp.player.p.pokedex[variant.id]);
		ArrayList<Move> levelMoveList = new ArrayList<>();
		ArrayList<String> levelLevelList = new ArrayList<>();
		ArrayList<Item> tmList = new ArrayList<>();
		int id = variant.id;
		if (mode == 2) {
			Node[] movebank = Pokemon.getMovebank(id);
			if (movebank != null) {
				for (int i = 0; i < movebank.length; i++) {
					Node move = movebank[i];
					while (move != null) {
						levelMoveList.add(move.data);
						levelLevelList.add(i == 0 ? "Evo." : i + "");
						move = move.next;
					}
				}
			}
			
			for (int i = 93; i < 200; i++) {
				Item testItem = Item.getItem(i);
				if (testItem.getLearned(id)) {
					tmList.add(testItem);
				}
			}
		}
		drawDexSummary(variant, mode, levelMoveList, levelLevelList, tmList, variants);
		
		int abilityCount = 2;
		if (mode == 2) {
			abilityCount = Pokemon.getUniqueAbilityCount(variant.id);
		}
		
		if (!menuOpen && gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			if (dexMode == 0) {
				int amt = gp.keyH.ctrlPressed ? 5 : 1;
				dexNum[dexType] -= amt;
				if (dexNum[dexType] <= 0) dexNum[dexType] = 0;
				dexVariant = 0;
				abilityDexNum = 0;
				levelDexNum = 0;
				tmDexNum = 0;
			} else if (dexMode == 1) {
				abilityDexNum = (abilityDexNum > 0) ? abilityDexNum - 1 : abilityCount - 1;
			} else if (dexMode == 2) {
				if (levelDexNum > 0) levelDexNum--;
			} else if (dexMode == 3) {
				if (tmDexNum > 0) tmDexNum--;
			}
		}
		if (!menuOpen && gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			if (dexMode == 0) {
				int amt = gp.keyH.ctrlPressed ? 5 : 1;
				dexNum[dexType] += amt;
				if (dexNum[dexType] >= maxShow) dexNum[dexType] = maxShow;
				dexVariant = 0;
				abilityDexNum = 0;
				levelDexNum = 0;
				tmDexNum = 0;
			} else if (dexMode == 1) {
				abilityDexNum = (abilityDexNum < abilityCount - 1) ? abilityDexNum + 1 : 0;
			} else if (dexMode == 2) {
				if (levelDexNum < levelMoveList.size() - 1) levelDexNum++;
			} else if (dexMode == 3) {
				if (tmDexNum < tmList.size() - 1) tmDexNum++;
			}
		}
		if (!menuOpen && (gp.keyH.rightPressed || gp.keyH.wPressed)) {
			gp.keyH.rightPressed = false;
			gp.keyH.wPressed = false;
			if (mode == 2 && dexMode < 3 && !(dexMode == 2 && tmList.size() == 0)) dexMode++;
		}
		if (!menuOpen && (gp.keyH.leftPressed || gp.keyH.sPressed)) {
			gp.keyH.leftPressed = false;
			if (dexMode > 0) {
				dexMode--;
			} else if (gp.keyH.sPressed) {
				subState = 0;
			}
			gp.keyH.sPressed = false;
		}
		
		if (!menuOpen && gp.keyH.aPressed) {
			gp.keyH.aPressed = false;
			if (gp.keyH.ctrlPressed && dexMode == 0) { // Ctrl + A: sort menu (same as the bag)
				gp.keyH.ctrlPressed = false;
				dexSortMenu = true;
				dexSortNum = dexSort.ordinal();
			} else {
				int max = starAmt >= 5 ? 4 : gp.player.p.calculatePokedexes();
				dexType = dexType - 1;
				if (dexType < 0) dexType = max - 1;
				dexVariant = 0;
				abilityDexNum = 0;
				levelDexNum = 0;
				tmDexNum = 0;
			}
		}
		
		if (!menuOpen && gp.keyH.dPressed) {
			gp.keyH.dPressed = false;
			int max = starAmt >= 5 ? 4 : gp.player.p.calculatePokedexes();
			dexType = (dexType + 1) % max;
			dexVariant = 0;
			abilityDexNum = 0;
			levelDexNum = 0;
			tmDexNum = 0;
		}
		
		if (!menuOpen && gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			if (variants != null && variants.size() > 1) {
				dexVariant = (dexVariant + 1) % variants.size();
				abilityDexNum = 0;
				levelDexNum = 0;
				tmDexNum = 0;
				if (gp.player.p.pokedex[variants.get(dexVariant).id] != 2) dexMode = 0; // seen-only: no details pages
			}
		}
		
		int infoX = 0;
		int infoY = (int) (gp.screenHeight - gp.tileSize * 2.5);
		int infoWidth = width;
		int infoHeight = (int) (gp.tileSize * 2.5);
		
		drawSubWindow(infoX, infoY, infoWidth, infoHeight, 255);
		
		int[] amounts = gp.player.p.getDexAmounts(dex);
		int caughtAmt = amounts[1];
		int seenAmt = amounts[0] + caughtAmt;
		Pair<Integer, Boolean> shinyInfo = gp.player.p.getShinyAmount();
		int shinyAmt = shinyInfo.getFirst();
		boolean shinyComplete = shinyInfo.getSecond();
		boolean hasSort = dexSort != DexSort.DEX_NUMBER;
		boolean bottomRow = shinyAmt > 0 || hasSort; // third row only exists when there's something to put in it

		// Caught / Seen (the card keeps its original two-row look until shinies or a sort show up)
		int infoTextX = infoX + gp.tileSize / 2;
		int caughtY = infoY + (int) (gp.tileSize * (bottomRow ? 0.85 : 1.0));
		int seenY = infoY + (int) (gp.tileSize * (bottomRow ? 1.5 : 2.0));
		g2.setFont(g2.getFont().deriveFont(bottomRow ? 28F : 32F));
		String caughtString = "Caught: " + caughtAmt;
		String seenString = "Seen: " + seenAmt;
		if (caughtAmt >= dex.length) {
			g2.setPaint(new GradientPaint(infoTextX, caughtY, new Color(255, 215, 0), infoTextX + gp.tileSize, caughtY - gp.tileSize, new Color(245, 225, 210)));
		}
		g2.drawString(caughtString, infoTextX, caughtY);

		g2.setColor(Color.WHITE);
		if (seenAmt >= dex.length) {
			g2.setPaint(new GradientPaint(infoTextX, seenY, new Color(192, 192, 192), infoTextX + gp.tileSize, seenY - gp.tileSize, new Color(245, 225, 210)));
		}
		g2.drawString(seenString, infoTextX, seenY);

		// Stars: gold for dex progress, plus a hidden iridescent one for a complete shiny dex
		int starWidth = (gp.tileSize * 2 / 3) - 4;
		int starsX = infoX + (int) (gp.tileSize * 3.7) - (shinyComplete ? starWidth : 0);
		int starY = infoY + (int) (gp.tileSize * (bottomRow ? 1.4 : 1.5));
		g2.setFont(g2.getFont().deriveFont(40F));
		for (int i = 0; i < starAmt; i++) {
			// Create a GradientPaint for each star individually
			int starX = starsX + (i * starWidth);
			GradientPaint starPaint = new GradientPaint(
				starX + 6, starY - 6, new Color(255, 215, 0), // Start point and color
				starX + starWidth - 10, starY - starWidth + 10, new Color(245, 225, 210) // End point and color
					);
			g2.setPaint(starPaint);
			g2.drawString('\u2605' + "", starX, starY);
		}
		if (shinyComplete) drawDexShinyStar(starsX + starAmt * starWidth, starY, starWidth);
		g2.setColor(Color.WHITE);

		// Bottom row: shiny count (only once a shiny is registered) on the left, current sort on the right
		if (bottomRow) {
			int rowY = infoY + (int) (gp.tileSize * 2.07);
			if (shinyAmt > 0) drawDexShinyChip(infoTextX, rowY, shinyAmt, shinyComplete);
			if (hasSort) {
				g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
				g2.setColor(new Color(200, 200, 200));
				String sortText = "Sorted: " + dexSort.shortLabel;
				g2.drawString(sortText, getRightAlignedTextX(sortText, width - gp.tileSize / 2), rowY);
				g2.setColor(Color.WHITE);
			}
		}
		
		if (gp.keyH.shiftPressed && dexMode == 0 && !menuOpen) {
			ArrayList<ToolTip> dexTips = new ArrayList<>();
			dexTips.add(new ToolTip(gp, "Sort", "+", false, gp.config.ctrlKey, gp.config.aKey));
			drawToolTipBar(0, gp.tileSize * 9, dexTips);
		}
		
		String wText = null;
		switch (dexMode) {
		case 0:
			wText = mode == 2 ? "Details" : null;break;
		case 1:
			wText = "Level Moves";break;
		case 2:
			wText = "TM Moves";break;
		}
		drawToolTips(wText, "Prev", "Back", "Next", variants != null && variants.size() > 1 ? "Form" : null);
		
		if (dexSortMenu) drawDexSortOptions(baseID);
	}
	
	/** How the Pokedex list can be ordered. Ties keep dex order. Unseen entries always stay at the end. */
	private enum DexSort {
		DEX_NUMBER("Sort (Dex #)", "Dex #", 0),
		ALPHABETICAL("Sort (A-Z)", "A-Z", 1),
		REVERSE_ALPHABETICAL("Sort (Z-A)", "Z-A", 1),
		ID("Sort (ID)", "ID", 1),
		TYPE("Sort (Type)", "Type", 1),
		TOTAL("Sort (Total Stats)", "Total", 2),
		HP("Sort (HP)", "HP", 2),
		ATTACK("Sort (Attack)", "Atk", 2),
		DEFENSE("Sort (Defense)", "Def", 2),
		SP_ATTACK("Sort (Sp. Atk)", "SpA", 2),
		SP_DEFENSE("Sort (Sp. Def)", "SpD", 2),
		SPEED("Sort (Speed)", "Spe", 2),
		BACK("Back", "", 0);
		
		final String label;
		final String shortLabel;
		final int minMode; // pokedex status needed before the sort may use an entry (1 = seen, 2 = caught)
		
		DexSort(String label, String shortLabel, int minMode) {
			this.label = label;
			this.shortLabel = shortLabel;
			this.minMode = minMode;
		}
		
		Comparator<Pokemon> comparator() {
			switch (this) {
			case ALPHABETICAL:
				return Comparator.comparing((Pokemon p) -> Pokemon.getName(p.id), String.CASE_INSENSITIVE_ORDER);
			case REVERSE_ALPHABETICAL:
				return Comparator.comparing((Pokemon p) -> Pokemon.getName(p.id), String.CASE_INSENSITIVE_ORDER).reversed();
			case ID:
				return Comparator.comparingInt((Pokemon p) -> p.id);
			case TYPE:
				return Comparator.comparing((Pokemon p) -> Pokemon.getType1(p.id).toString(), String.CASE_INSENSITIVE_ORDER)
						.thenComparing((Pokemon p) -> Pokemon.getType2(p.id) == null ? "" : Pokemon.getType2(p.id).toString(), String.CASE_INSENSITIVE_ORDER);
			case TOTAL:
				return Comparator.<Pokemon>comparingInt(p -> Pokemon.getBST(p.id)).reversed();
			case HP:
			case ATTACK:
			case DEFENSE:
			case SP_ATTACK:
			case SP_DEFENSE:
			case SPEED:
				final int stat = ordinal() - HP.ordinal(); // enum order matches the stat order
				return Comparator.<Pokemon>comparingInt(p -> Pokemon.getBaseStats(p.id)[stat]).reversed();
			default:
				return null;
			}
		}
	}
	
	/**
	 * The list as it should be shown. Only entries the player has seen/caught are reordered (so sorting can't
	 * reveal anything the dex is hiding); everything else stays at the end in dex order. Returns the same array
	 * for the default order.
	 */
	private Pokemon[] getDexView(Pokemon[] dex, int maxShow) {
		Comparator<Pokemon> comparator = dexSort.comparator();
		if (comparator == null) return dex;
		int limit = Math.min(maxShow, dex.length - 1);
		ArrayList<Pokemon> known = new ArrayList<>();
		ArrayList<Pokemon> rest = new ArrayList<>();
		for (int i = 0; i <= limit; i++) {
			if (gp.player.p.pokedex[dex[i].id] >= dexSort.minMode) known.add(dex[i]);
			else rest.add(dex[i]);
		}
		known.sort(comparator);
		known.addAll(rest);
		return known.toArray(new Pokemon[0]);
	}
	
	/** Ctrl + A sort menu, modeled on the bag's. */
	private void drawDexSortOptions(int selectedID) {
		DexSort[] options = DexSort.values();
		int x = gp.tileSize * 7;
		int rowH = (int) (gp.tileSize * 0.6);
		int width = (int) (gp.tileSize * 8.5);
		int height = (int) (gp.tileSize * 2 + options.length * rowH);
		int y = (int) (gp.tileSize * 1.5);
		drawSubWindow(x, y, width, height, 255);
		
		int centerX = x + width / 2;
		y += gp.tileSize;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		String title = "Sort Pokedex?";
		g2.drawString(title, getCenterAlignedTextX(title, centerX), y);
		
		y += gp.tileSize / 4;
		g2.drawLine(x + gp.tileSize, y, x + width - gp.tileSize, y);
		
		y += (int) (gp.tileSize * 0.65);
		g2.setFont(g2.getFont().deriveFont(22F));
		for (int i = 0; i < options.length; i++) {
			// the order that's currently applied is gold
			g2.setColor(options[i] == dexSort ? new Color(255, 215, 0) : Color.WHITE);
			g2.drawString(options[i].label, getCenterAlignedTextX(options[i].label, centerX), y);
			if (i == dexSortNum) {
				g2.setColor(Color.WHITE);
				g2.drawString(">", x + gp.tileSize, y - 2);
				g2.drawString("<", x + width - gp.tileSize, y - 2);
			}
			y += rowH;
		}
		g2.setColor(Color.WHITE);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			DexSort chosen = options[dexSortNum];
			if (chosen != DexSort.BACK && chosen != dexSort) {
				dexSort = chosen;
				dexRestoreID = selectedID; // stay on the same species
				Arrays.fill(dexNum, 0);
			}
			dexSortMenu = false;
		}
		if (gp.keyH.sPressed || gp.keyH.leftPressed) {
			gp.keyH.sPressed = false;
			gp.keyH.leftPressed = false;
			dexSortMenu = false;
		}
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			if (dexSortNum > 0) dexSortNum--;
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			if (dexSortNum < options.length - 1) dexSortNum++;
		}
	}
	
	private static final Color SHINY_CYAN = new Color(120, 235, 255);
	private static final Color SHINY_PINK = new Color(255, 160, 230);
	
	/** Four-pointed sparkle centered on (cx, cy) with the given radius, filled with the current paint. */
	private void fillDexSparkle(int cx, int cy, double r) {
		double in = r * 0.22;
		int[] xs = {cx, (int) (cx + in), (int) (cx + r), (int) (cx + in), cx, (int) (cx - in), (int) (cx - r), (int) (cx - in)};
		int[] ys = {(int) (cy - r), (int) (cy - in), cy, (int) (cy + in), (int) (cy + r), (int) (cy + in), cy, (int) (cy - in)};
		g2.fillPolygon(xs, ys, 8);
	}
	
	/** The hidden 6th star (complete shiny dex): iridescent instead of gold, with a soft glow and a twinkle. */
	private void drawDexShinyStar(int x, int baseline, int pitch) {
		double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 350.0);
		g2.setFont(g2.getFont().deriveFont(40F));
		g2.setColor(new Color(130, 230, 255, (int) (45 + 55 * pulse)));
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				if (dx != 0 || dy != 0) g2.drawString('\u2605' + "", x + dx * 2, baseline + dy * 2);
			}
		}
		double phase = (System.currentTimeMillis() % 2400) / 2400.0; // slow shimmer sweeping across the star
		float sx = (float) (phase * 40 - 10);
		g2.setPaint(new LinearGradientPaint(
				new Point2D.Float(x + sx, baseline + 4), new Point2D.Float(x + sx + 26, baseline - 30),
				new float[] {0f, 0.5f, 1f}, new Color[] {SHINY_CYAN, new Color(190, 170, 255), SHINY_PINK},
				MultipleGradientPaint.CycleMethod.REFLECT));
		g2.drawString('\u2605' + "", x, baseline);
		g2.setColor(new Color(255, 255, 255, (int) (110 + 140 * pulse)));
		fillDexSparkle(x + pitch - 4, baseline - pitch + 8, 3 + 4 * pulse);
	}
	
	/** "Shiny: N" pill with a sparkle icon. Icy blue normally, iridescent once every shiny is registered. */
	private void drawDexShinyChip(int x, int baseline, int amount, boolean complete) {
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
		FontMetrics fm = g2.getFontMetrics();
		String text = "Shiny: " + amount;
		int h = (int) (gp.tileSize * 0.52);
		int icon = h / 2 - 3;
		int textX = x + 12 + icon * 2 + 6;
		int w = textX - x + fm.stringWidth(text) + 12;
		int y = baseline - h + (h - fm.getAscent()) / 2 + 2;
		
		g2.setColor(new Color(14, 48, 66));
		g2.fillRoundRect(x, y, w, h, h, h);
		g2.setStroke(new BasicStroke(2));
		g2.setPaint(complete ? new GradientPaint(x, y, SHINY_CYAN, x + w, y + h, SHINY_PINK) : new GradientPaint(x, y, new Color(120, 220, 255, 210), x + w, y, new Color(120, 220, 255, 210)));
		g2.drawRoundRect(x, y, w, h, h, h);
		
		g2.setPaint(new GradientPaint(x, y, Color.WHITE, x + icon * 2, y + h, SHINY_CYAN));
		fillDexSparkle(x + 12 + icon, y + h / 2, icon);
		
		if (complete) g2.setPaint(new GradientPaint(textX, baseline - 14, SHINY_CYAN, textX + fm.stringWidth(text), baseline, SHINY_PINK));
		else g2.setColor(new Color(170, 235, 255));
		g2.drawString(text, textX, baseline);
		g2.setColor(Color.WHITE);
	}
	
	private void drawScrollbar(int trackX, int trackY, int trackH, int visible, int total, int index) {
		if (total <= 1) return;
		int trackW = 6;
		g2.setColor(new Color(255, 255, 255, 50));
		g2.fillRoundRect(trackX, trackY, trackW, trackH, 6, 6);
		int thumbH = Math.max((int) (gp.tileSize * 0.6), (int) (trackH * Math.min(1.0, visible / (double) total)));
		double pos = index / (double) (total - 1);
		int thumbY = trackY + (int) ((trackH - thumbH) * Math.max(0.0, Math.min(1.0, pos)));
		g2.setColor(new Color(255, 255, 255, 190));
		g2.fillRoundRect(trackX, thumbY, trackW, thumbH, 6, 6);
		g2.setColor(Color.WHITE);
	}
	
	private void drawDexSpecies(int id, int x, int y) {
		String species = getDexSpeciesText(id);
		g2.setFont(g2.getFont().deriveFont(Font.ITALIC, 18F));
		g2.setColor(new Color(180, 180, 180));
		g2.drawString(species, x, y);
		g2.setColor(Color.WHITE);
	}
	
	private String getDexVariantLabel(Player.DexVariant v) {
		boolean isForm = v.id != dexBaseID;
		String name = isForm ? Pokemon.getFormLabel(v.id) : (v.shiny ? "Shiny" : "Normal");
		return v.shiny ? "\u2605 " + name : name;
	}
	
	/** Small chip showing which variant is displayed and which key cycles it. Only drawn when there's more than one. */
	private void drawDexVariantChip(ArrayList<Player.DexVariant> variants, int rightX) {
		if (variants == null || variants.size() < 2) return;
		Player.DexVariant v = variants.get(Math.min(dexVariant, variants.size() - 1));
		String text = "[" + gp.config.getKeyName(gp.config.keys[gp.config.calcKey]) + "] " + getDexVariantLabel(v)
				+ "  " + (dexVariant + 1) + "/" + variants.size();
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
		FontMetrics fm = g2.getFontMetrics();
		int w = fm.stringWidth(text) + 20;
		int h = (int) (gp.tileSize * 0.5);
		int x = rightX - w;
		int y = (int) (gp.tileSize * 0.3);
		g2.setColor(v.shiny ? new Color(90, 75, 10) : new Color(55, 55, 55));
		g2.fillRoundRect(x, y, w, h, 12, 12);
		g2.setColor(v.shiny ? new Color(255, 215, 0) : Color.WHITE);
		g2.drawString(text, x + 10, y + h - (h - fm.getAscent()) / 2 - 2);
		g2.setColor(Color.WHITE);
	}
	
	/** Draws a pixel-art sprite using integer scaling, centered in its box. */
	private void drawDexSprite(Image img, int cx, int cy) {
		if (img == null) return;
		int sw = img.getWidth(null);
		int sh = img.getHeight(null);
		if (sw <= 0 || sh <= 0) return;
		int scale = 2;
		int dw = (int) (sw * scale);
		int dh = (int) (sh * scale);
		Object oldHint = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g2.drawImage(img, cx - dw / 2, cy - dh / 2, dw, dh, null);
		if (oldHint != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
	}
	
	/** Draws a type icon scaled to the given height; returns the drawn width. */
	private int drawDexTypeIcon(Image img, int x, int y, int h) {
		if (img == null) return 0;
		int w0 = img.getWidth(null);
		int h0 = img.getHeight(null);
		if (w0 <= 0 || h0 <= 0) return 0;
		int w = (int) (w0 * (h / (double) h0));
		g2.drawImage(img, x, y, w, h, null);
		return w;
	}
	
	/** Word-wraps text to a pixel width using the current font. */
	private ArrayList<String> wrapDexText(String text, int maxWidth) {
		ArrayList<String> lines = new ArrayList<>();
		FontMetrics fm = g2.getFontMetrics();
		for (String para : text.split("\n")) {
			StringBuilder line = new StringBuilder();
			for (String word : para.split(" ")) {
				String test = line.length() == 0 ? word : line + " " + word;
				if (line.length() > 0 && fm.stringWidth(test) > maxWidth) {
					lines.add(line.toString());
					line = new StringBuilder(word);
				} else {
					line = new StringBuilder(test);
				}
			}
			lines.add(line.toString());
		}
		return lines;
	}
	
	/**
	 * Overview page, shown while browsing the list (dexMode == 0) for a caught entry:
	 * identity, sprite, types, ability names, description, stats, species info and evolution.
	 * Pressing W/Right flips to the Details page (abilities + moves) as before.
	 */
	private void drawDexOverview(Player.DexVariant variant, ArrayList<Player.DexVariant> variants) {
		int left = dexLeft();
		int right = dexRight();
		int innerW = right - left;
		
		drawDexHeader(variant, variants, gp.tileSize * 12, true);
		drawDexHero(variant, true, -1);
		
		// Description
		int descY = (int) (gp.tileSize * 6.2);
		int descH = (int) (gp.tileSize * 1.35);
		g2.setColor(new Color(255, 255, 255, 30));
		g2.fillRoundRect(left, descY, innerW, descH, 16, 16);
		String entry = Pokemon.getDexEntry(variant.id);
		if (entry != null && !entry.isEmpty()) {
			ArrayList<String> lines = null;
			int lineH = 0;
			for (float size : new float[] {18F, 16F, 14F}) {
				g2.setFont(g2.getFont().deriveFont(Font.PLAIN, size));
				lines = wrapDexText(entry, innerW - 28);
				lineH = (int) (size * 1.2);
				if (lines.size() * lineH <= descH - 10) break;
			}
			g2.setColor(Color.WHITE);
			int ly = descY + (descH - lines.size() * lineH) / 2 + (int) (lineH * 0.8);
			for (String line : lines) {
				g2.drawString(line, getCenterAlignedTextX(line, left + innerW / 2), ly);
				ly += lineH;
			}
		}
		
		// Stat bars
		int statY0 = (int) (gp.tileSize * 8.0);
		int barX = left + (int) (gp.tileSize * 0.75);
		int barW = 3 * gp.tileSize;
		int barH = gp.tileSize / 2;
		for (int i = 0; i < 6; i++) {
			int rowY = statY0 + i * (gp.tileSize / 2);
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 24F));
			g2.setColor(Color.WHITE);
			g2.drawString(Pokemon.getStatType(i, false), left, rowY);
			
			int barY = rowY - (barH - 4);
			int stat = Pokemon.getBaseStats(variant.id)[i];
			g2.setColor(Color.BLACK);
			g2.fillRect(barX, barY, barW, barH);
			g2.setColor(Color.WHITE);
			g2.fillRect(barX + 2, barY + 2, barW - 4, barH - 4);
			g2.setColor(Pokemon.getColor(stat));
			g2.fillRect(barX + 2, barY + 2, (int) ((barW - 4) * Math.min(stat / 200.0, 1.0)), barH - 4);
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
			g2.setColor(Color.BLACK);
			g2.drawString(stat + "", barX + 4, rowY);
		}
		
		// Total + species info beside the bars
		int infoX = barX + barW + (int) (gp.tileSize * 0.4);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 22F));
		g2.setColor(Color.WHITE);
		g2.drawString("Total: " + Pokemon.getBST(variant.id), infoX, statY0);
		
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
		int iy = statY0 + (int) (gp.tileSize * 0.9);
		int step = (int) (gp.tileSize * 0.35);
		g2.drawString("Weight: " + Pokemon.getWeight(variant.id) + " lbs", infoX, iy);
		iy += step;
		g2.drawString("Catch Rate: " + Pokemon.getCatchRate(variant.id), infoX, iy);
		iy += step;
		ArrayList<EggGroup> eggGroups = Pokemon.getEggGroup(variant.id);
		String eggGroupText = eggGroups.get(0).equals(eggGroups.get(1))
				? eggGroups.get(0).toString()
				: eggGroups.get(0) + ", " + eggGroups.get(1);
		g2.drawString("Egg Group(s):", infoX, iy);
		iy += step;
		g2.drawString(eggGroupText, infoX, iy);
		iy += step;
		g2.drawString("Exp Group: " + ExpGroup.getExpGroupName(Pokemon.getExpGroup(variant.id)), infoX, iy);
		iy += step;
		g2.drawString("Exp Yield: " + Pokemon.getExpYield(variant.id), infoX, iy);
		
		// Evolution (many evolutions get folded into a wrapped paragraph)
		String evolve = Pokemon.getEvolveString(variant.id);
		if (evolve == null) evolve = "Does not evolve";
		int evoY = (int) (gp.tileSize * 11.0);
		int evoBottom = (int) (gp.tileSize * 11.9);
		ArrayList<String> evoLines = new ArrayList<>(Arrays.asList(evolve.split("\n")));
		int evoLineH = gp.tileSize / 3 + 2;
		g2.setFont(g2.getFont().deriveFont(Font.ITALIC, 18F));
		if (evoY + (evoLines.size() - 1) * evoLineH > evoBottom) {
			String joined = String.join("  \u2022  ", evoLines);
			for (float size : new float[] {15F, 14F, 13F, 12F}) {
				g2.setFont(g2.getFont().deriveFont(Font.ITALIC, size));
				evoLines = wrapDexText(joined, innerW);
				evoLineH = (int) (size * 1.2);
				if (evoY + (evoLines.size() - 1) * evoLineH <= evoBottom) break;
			}
		}
		g2.setColor(new Color(180, 220, 255));
		for (String line : evoLines) {
			g2.drawString(line, left, evoY);
			evoY += evoLineH;
		}
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
	}
	
	private int dexLeft() {
		return gp.tileSize * 7 + gp.tileSize / 2;
	}
	
	private int dexRight() {
		return gp.tileSize * 16 - gp.tileSize / 2;
	}
	
	/** Window, dex number, variant chip, name and species line. Shared by every right-hand dex page. */
	private void drawDexHeader(Player.DexVariant variant, ArrayList<Player.DexVariant> variants, int panelH, boolean caught) {
		int left = dexLeft();
		drawSubWindow(gp.tileSize * 7, 0, gp.tileSize * 9, panelH);
		
		g2.setColor(Pokemon.getDexNoColor(variant.id));
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
		g2.drawString(Pokemon.getFormattedDexNo(gp.keyH.shiftPressed ? variant.id : dexBaseNo), left, (int) (gp.tileSize * 0.75));
		drawDexVariantChip(variants, dexRight());
		
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 36F));
		g2.drawString(Pokemon.getName(variant.id), left, (int) (gp.tileSize * 1.5));
		if (caught) drawDexSpecies(variant.id, left, (int) (gp.tileSize * 1.9));
	}
	
	/**
	 * Sprite box, type icons and ability chips. Identical placement on the Overview and Details pages so the
	 * sprite never jumps. selectedAbility >= 0 outlines that chip (Details page, ability focus).
	 */
	private void drawDexHero(Player.DexVariant variant, boolean caught, int selectedAbility) {
		int left = dexLeft();
		int right = dexRight();
		int boxSize = (int) (gp.tileSize * 4.0);
		int boxY = (int) (gp.tileSize * 2.1);
		
		// Sprite box tinted by the first type
		Color tc = Pokemon.getType1(variant.id).getColor();
		g2.setColor(new Color(tc.getRed(), tc.getGreen(), tc.getBlue(), 90));
		g2.fillRoundRect(left, boxY, boxSize, boxSize, 30, 30);
		g2.setColor(new Color(255, 255, 255, 160));
		g2.setStroke(new BasicStroke(3));
		g2.drawRoundRect(left, boxY, boxSize, boxSize, 30, 30);
		drawDexSprite(DocUtils.getCachedSprite(variant.id, variant.shiny), left + boxSize / 2, boxY + boxSize / 2);
		
		// Types
		int rx = left + boxSize + (int) (gp.tileSize * 0.4);
		int rw = right - rx;
		int tx = rx;
		int typeH = (int) (gp.tileSize * 0.7);
		tx += drawDexTypeIcon(Pokemon.getType1(variant.id).getImage2(), tx, boxY, typeH) + 10;
		if (Pokemon.getType2(variant.id) != null) drawDexTypeIcon(Pokemon.getType2(variant.id).getImage2(), tx, boxY, typeH);
		
		// Ability chips (descriptions are on the Details page)
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 18F));
		g2.setColor(new Color(200, 200, 200));
		g2.drawString("Abilities", rx, boxY + (int) (gp.tileSize * 1.25));
		
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
		FontMetrics fm = g2.getFontMetrics();
		int chipH = (int) (gp.tileSize * 0.5);
		int chipY = boxY + (int) (gp.tileSize * 1.4);
		if (!caught) {
			g2.setColor(new Color(55, 55, 55));
			g2.fillRoundRect(rx, chipY, rw, chipH, 12, 12);
			g2.setColor(Color.WHITE);
			g2.drawString("???", getCenterAlignedTextX("???", rx + rw / 2), chipY + chipH - (chipH - fm.getAscent()) / 2 - 2);
			return;
		}
		int abilityCount = Pokemon.getUniqueAbilityCount(variant.id);
		for (int i = 0; i < abilityCount; i++) {
			int slot = Pokemon.getUniqueAbilitySlot(variant.id, i);
			boolean hidden = slot == 2;
			String abName = Pokemon.getAbility(variant.id, slot).toString();
			g2.setColor(hidden ? new Color(90, 75, 10) : new Color(55, 55, 55));
			g2.fillRoundRect(rx, chipY, rw, chipH, 12, 12);
			g2.setColor(hidden ? new Color(255, 215, 0) : Color.WHITE);
			g2.drawString(abName, getCenterAlignedTextX(abName, rx + rw / 2), chipY + chipH - (chipH - fm.getAscent()) / 2 - 2);
			if (i == selectedAbility) {
				g2.setColor(Color.RED);
				g2.setStroke(new BasicStroke(2));
				g2.drawRoundRect(rx, chipY, rw, chipH, 12, 12);
			}
			chipY += chipH + 6;
		}
	}
	
	private void drawDexSummary(Player.DexVariant variant, int mode, ArrayList<Move> levelMoveList, ArrayList<String> levelLevelList, ArrayList<Item> tmList, ArrayList<Player.DexVariant> variants) {
		if (mode == 0) return;
		if (mode == 2 && dexMode == 0) { // browsing the list: show the Overview page
			drawDexOverview(variant, variants);
			return;
		}
		
		// Seen but not caught: same header + hero, abilities unknown
		if (mode != 2) {
			drawDexHeader(variant, variants, (int) (gp.tileSize * 6.6), false);
			drawDexHero(variant, false, -1);
			return;
		}
		
		// Details page (abilities + moves). Same header and hero as the Overview, so the sprite stays put.
		int left = dexLeft();
		int right = dexRight();
		int innerW = right - left;
		drawDexHeader(variant, variants, gp.tileSize * 12, true);
		
		int abilityListSize = Pokemon.getUniqueAbilityCount(variant.id);
		if (abilityDexNum >= abilityListSize) abilityDexNum = abilityListSize - 1;
		if (abilityDexNum < 0) abilityDexNum = 0;
		drawDexHero(variant, true, dexMode == 1 ? abilityDexNum : -1);
		
		// Selected ability: name + description
		int descY = (int) (gp.tileSize * 6.2);
		int descH = (int) (gp.tileSize * 1.6);
		g2.setColor(new Color(255, 255, 255, 30));
		g2.fillRoundRect(left, descY, innerW, descH, 16, 16);
		int selectedSlot = Pokemon.getUniqueAbilitySlot(variant.id, abilityDexNum);
		Ability selAbility = Pokemon.getAbility(variant.id, selectedSlot);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 22F));
		g2.setColor(selectedSlot == 2 ? new Color(255, 215, 0) : Color.WHITE);
		g2.drawString(selAbility.toString(), left + 14, descY + (int) (gp.tileSize * 0.45));
		int textTop = descY + (int) (gp.tileSize * 0.85);
		ArrayList<String> abLines = null;
		int abLineH = 0;
		for (float size : new float[] {16F, 15F, 14F, 13F}) {
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, size));
			abLines = wrapDexText(selAbility.desc, innerW - 28);
			abLineH = (int) (size * 1.2);
			if (textTop + (abLines.size() - 1) * abLineH + 6 <= descY + descH) break;
		}
		g2.setColor(Color.WHITE);
		int aly = textTop;
		for (String line : abLines) {
			g2.drawString(line, left + 14, aly);
			aly += abLineH;
		}
		
		// Compact stat strip
		int[] stats = Pokemon.getBaseStats(variant.id);
		int colW = innerW / 7;
		int stripY = (int) (gp.tileSize * 8.5);
		for (int i = 0; i < 7; i++) {
			int colX = left + colW * i + colW / 2;
			String label = i < 6 ? Pokemon.getStatType(i, false) : "Total";
			String value = i < 6 ? stats[i] + "" : Pokemon.getBST(variant.id) + "";
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
			g2.setColor(new Color(200, 200, 200));
			g2.drawString(label, getCenterAlignedTextX(label, colX), stripY - (int) (gp.tileSize * 0.38));
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
			g2.setColor(i < 6 ? Pokemon.getColor(stats[i]) : new Color(255, 215, 0));
			g2.drawString(value, getCenterAlignedTextX(value, colX), stripY);
		}
		
		// Move lists (5 rows each; the summary window covers everything above y = 8 tiles)
		int moveStartY = (int) (gp.tileSize * 9.0);
		int moveRowH = (int) (gp.tileSize * 0.55);
		int moveWidth = gp.tileSize * 4;
		int moveHeight = gp.tileSize / 2;
		int x = left;
		int y = moveStartY;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
		g2.drawString("Level Up Moves: ", x, y);
		y += 8;
		Move m = null;
		for (int i = levelDexNum; i < levelDexNum + 5; i++) {
			if (i >= levelMoveList.size()) break;
			if (i == levelDexNum && dexMode == 2) {
				g2.setColor(Color.RED);
				g2.drawRoundRect(x, y, moveWidth, moveHeight, 8, 8);
				m = levelMoveList.get(i);
			}
			g2.setColor(levelMoveList.get(i).mtype.getColor());
			g2.fillRoundRect(x, y, moveWidth, moveHeight, 8, 8);
			g2.setColor(Color.BLACK);
			g2.drawString(levelLevelList.get(i) + " " + levelMoveList.get(i).toString(), x + 8, y + 19);
			y += moveRowH;
		}
		
		x += gp.tileSize * 4.25;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
		y = moveStartY;
		g2.drawString("TM/HM Moves: ", x, y);
		y += 8;
		for (int i = tmDexNum; i < tmDexNum + 5; i++) {
			if (i < tmList.size()) {
				if (i == tmDexNum && dexMode == 3) {
					g2.setColor(Color.RED);
					g2.drawRoundRect(x, y, moveWidth, moveHeight, 8, 8);
					m = tmList.get(i).getMove();
				}
				g2.setColor(tmList.get(i).getMove().mtype.getColor());
				g2.fillRoundRect(x, y, moveWidth, moveHeight, 8, 8);
				g2.setColor(Color.BLACK);
				g2.drawString(tmList.get(i).toString(), x + 8, y + 19);
			}
			y += moveRowH;
		}
		
		int moveSumX = gp.tileSize * 6;
		int moveSumY = gp.tileSize * 2;
		if (dexMode > 1 && m != null) drawMoveSummary(moveSumX, moveSumY, null, null, null, m);
	}
	
	private void drawBoxScreen() {
		int cBoxIndex = gauntlet ? -1 : gp.player.p.currentBox;
		Pokemon[][] boxes = gp.player.p.boxes;
		Pokemon[] cBox = gauntlet ? gp.player.p.gauntletBox : boxes[cBoxIndex];
		Pokemon[] dBox = pSelectBox >= 0 ? boxes[pSelectBox] : gp.player.p.gauntletBox;
		
		int x = (int) (gp.tileSize * 1.75);
		int y = gp.tileSize;
		int width = (int) (gp.tileSize * 12.75);
		int height = gp.tileSize * 11;
		drawSubWindow(x, y, width, height);
		
		int headX = x;
		int headY = 0;
		int headWidth = width;
		int headHeight = gp.tileSize;
		drawSubWindow(headX, headY, headWidth, headHeight);
		
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(28F));
		int headTextY = (int) (headY + gp.tileSize * 0.75);
		if (!gauntlet) {
			g2.drawString("<", headX + gp.tileSize / 2, headTextY);
			g2.drawString(">", headWidth + headX - gp.tileSize / 2 - 8, headTextY);
		} else if (!isGauntlet) {
			int x2 = headX + gp.tileSize / 2;
			int y2 = headTextY - gp.tileSize / 2;
			int width2 = gp.tileSize / 2;
			int height2 = gp.tileSize / 2;
			g2.fillPolygon(new int[] {x2, (x2 + width2), (x2 + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);			
			x2 = headWidth + headX - gp.tileSize / 2 - gp.tileSize / 3;
			g2.fillPolygon(new int[] {x2, (x2 + width2), (x2 + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		}
		String boxText = gauntlet ? "Gauntlet Box" : gp.player.p.boxLabels[cBoxIndex];
		int centerX = headX + (headWidth / 2);
		g2.drawString(boxText, getCenterAlignedTextX(boxText, centerX), headTextY);
		int highlightWidth = gauntlet ? gp.tileSize * 2 : getHighlightWidth(boxText);
		if (boxNum < 0) {
			g2.drawRoundRect(centerX - highlightWidth, (int) (headTextY - gp.tileSize / 2), highlightWidth * 2, (int) (gp.tileSize * 0.6), 10, 10);
		}
		
		int startX = x + gp.tileSize / 2;
		int startY = y + gp.tileSize / 2;
		int spriteWidth = gp.tileSize * 2;
		int spriteHeight = spriteWidth;
		int cX = startX;
		int cY = startY;
		for (int i = 0; i < 30; i++) {
			if (i == boxSwapNum && cBoxIndex == pSelectBox) {
				g2.setColor(new Color(100, 100, 220, 200));
				g2.fillRoundRect(cX - 2, cY - 2, spriteWidth - 10, spriteHeight - 10, 10, 10);
				g2.setColor(g2.getColor().darker());
				g2.drawRoundRect(cX - 2, cY - 2, spriteWidth - 10, spriteHeight - 10, 10, 10);
			} else if (tmCheck != null && i < cBox.length && cBox[i] != null) {
				int canUse = cBox[i].canUseItem(tmCheck);
				Color backgroundColor = canUse == 0 ? new Color(210, 35, 15, 200) : canUse == 1 ? new Color(15, 210, 40, 200) : new Color(230, 220, 50, 200);
				g2.setColor(backgroundColor);
				g2.fillRoundRect(cX - 2, cY - 2, spriteWidth - 10, spriteHeight - 10, 10, 10);
				g2.setColor(g2.getColor().darker());
				g2.drawRoundRect(cX - 2, cY - 2, spriteWidth - 10, spriteHeight - 10, 10, 10);
			}
			
			if (i < cBox.length && cBox[i] != null) {
				boolean egg = cBox[i] instanceof Egg;
				g2.drawImage(cBox[i].isFainted() && !egg ? cBox[i].getFaintedSprite() : cBox[i].getSprite(), cX, cY, null);
				if (cBox[i].retired) {
					// small badge marking a Pokemon that was replaced by a shiny
					g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14F));
					g2.setColor(new Color(90, 90, 90, 220));
					g2.fillRoundRect(cX, cY, 18, 18, 6, 6);
					g2.setColor(Color.WHITE);
					g2.drawString("R", cX + 4, cY + 14);
					g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
				}
				int itemX = cX + 4;
				int itemY = cY + 56;
				if (!showBoxParty && (cBox[i] == itemSwapP || (itemSwapP != null && i == boxNum))) {
					drawItemSelectBackground(itemX - 6, itemY - 6);
				}
				if (cBox[i].item != null) {
					g2.drawImage(cBox[i].item.getOutlineImage(), itemX - 2, itemY - 2, null);
					g2.drawImage(cBox[i].item.getImage(), itemX, itemY, null);
				}
				if (cBox[i] == itemSwapP) {
					drawItemSelectBorder(itemX - 6, itemY - 6);
				}
			}
			
			// draw type icon when checking TMs for Hidden Power/Return
			if (i < cBox.length && cBox[i] != null && (tmCheck == Item.TM26 || tmCheck == Item.TM99)) {
				int iconX = cX + 56;
				int iconY = cY + 56;
				g2.drawImage(cBox[i].determineHPType().getImage(), iconX, iconY, null);
			}
			
			g2.setColor(Color.WHITE);
			if (i == boxNum) {
				g2.drawRoundRect(cX - 8, cY - 8, spriteWidth, spriteHeight, 10, 10);
			}
			
			if (i >= Player.GAUNTLET_BOX_SIZE && gauntlet) {
				g2.setColor(Color.DARK_GRAY);
				g2.fillRect(cX, cY, spriteWidth, spriteHeight);
			}
			
			if ((i + 1) % 6 == 0) {
				cX = startX;
				cY += spriteHeight;
			} else {
				cX += spriteWidth;
			}
		}
		
		if (boxSwapNum >= 0 || partySelectedNum >= 0) {
			Pokemon selected = boxSwapNum >= 0 ? dBox[boxSwapNum] : gp.player.p.team[partySelectedNum];
			int selectX = 0;
			int selectY = 0;
			int selectWidth = gp.tileSize * 2;
			int selectHeight = gp.tileSize * 2;
			
			drawSubWindow(selectX, selectY, selectWidth, selectHeight);
			
			selectX += 8;
			selectY += 8;
			selectWidth -= 16;
			selectHeight -= 16;
			
			g2.setColor(new Color(100, 100, 220, 200));
			g2.fillRoundRect(selectX, selectY, selectWidth, selectHeight, 10, 10);
			g2.setColor(g2.getColor().darker());
			g2.drawRoundRect(selectX, selectY, selectWidth, selectHeight, 10, 10);
			
			if (selected != null) {
				g2.drawImage(selected.getSprite(), selectX, selectY, null);
				if (selected.item != null) {
					g2.drawImage(selected.item.getImage(), selectX + 4, selectY + 56, null);
				}
			}
		}
		
		if (itemSwapP != null) {
			int selectX = gp.tileSize;
			int selectY = gp.tileSize * 2;
			int selectWidth = gp.tileSize;
			int selectHeight = gp.tileSize;
			
			Item item = itemSwapP.item;
			
			drawSubWindow(selectX, selectY, selectWidth, selectHeight);
			
			selectX += 8;
			selectY += 8;
			selectWidth -= 16;
			selectHeight -= 16;
			
			g2.setColor(new Color(100, 100, 220, 200));
			g2.fillRoundRect(selectX, selectY, selectWidth, selectHeight, 10, 10);
			g2.setColor(g2.getColor().darker());
			g2.drawRoundRect(selectX, selectY, selectWidth, selectHeight, 10, 10);
			
			if (item != null) {
				g2.drawImage(item.getImage(), selectX + 4, selectY + 4, null);
			}
		}
		
		if (tmCheck != null) {
			int selectX = (int) (gp.tileSize * 14.25);
			int selectY = 0;
			drawTMCheckWindow(selectX, selectY);
		}
		
		if (!showBoxSummary && !showBoxParty && !release && nicknaming < 0 && !showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (boxNum >= 0) {
					currentBoxP = cBox[boxNum];
				} else if (!gauntlet) {
					nickname = new StringBuilder(gp.player.p.boxLabels[cBoxIndex]);
					setNicknaming(true);
					return;
				}
				if (currentBoxP != null) {
					if (!gp.keyH.ctrlPressed) {
						showBoxSummary = true;
					} else {
						gp.keyH.ctrlPressed = false;
						release = true;
						commandNum = 1;
					}
				}
			}
			
			if (gp.keyH.aPressed && boxNum >= 0) {
				gp.keyH.aPressed = false;
				if (boxSwapNum == boxNum && cBoxIndex == pSelectBox) {
					// withdraw
					if (cBox[boxNum] != null) {
						int nullIndex = -1;
						for (int i = 0; i < gp.player.p.team.length; i++) {
							if (gp.player.p.team[i] == null) {
								nullIndex = i;
								break;
							}
						}
						if (nullIndex == -1) {
							partyNum = 0;
							showBoxParty = true;
							return;
						} else {
							gp.player.p.team[nullIndex] = cBox[boxNum];
							cBox[boxNum] = null;
							boxSwapNum = -1;
						}
					}
				} else if (partySelectedNum >= 0) {
					if (cBox[boxNum] == null) {
						if (partySelectedNum == 0 || gp.player.p.team[partySelectedNum - 1] != null) { // depositing lead or it's not the last pokemon in your party
							if (partySelectedNum == 0) {
								if (gp.player.p.team[partySelectedNum + 1] == null) {
									showMessage("That's your last Pokemon!");
									return;
								}
							}
							if (gp.player.p.teamWouldBeFainted(partySelectedNum)) {
								showMessage("That's your last Pokemon!");
								return;
							}
						}
					}
					if (cBox[boxNum] instanceof Egg && partySelectedNum == 0 && gp.player.p.teamWouldBeFainted(partySelectedNum)) {
						showMessage("That's your last Pokemon!");
						return;
					}
					Pokemon temp = gp.player.p.team[partySelectedNum];
					if (temp != null) {
						temp.heal();
					}
					gp.player.p.team[partySelectedNum] = cBox[boxNum];
					cBox[boxNum] = temp;
					
					if (gp.player.p.team[partySelectedNum] == null) {
						gp.player.p.shiftTeamForward(partySelectedNum);
					}
					
					if (partySelectedNum == 0) gp.player.p.setCurrent();
					
					partySelectedNum = -1;
				} else if (boxSwapNum >= 0) {
					Pokemon temp = dBox[boxSwapNum];
					dBox[boxSwapNum] = cBox[boxNum];
					cBox[boxNum] = temp;
					boxSwapNum = -1;
				} else {
					boxSwapNum = boxNum;
					pSelectBox = cBoxIndex;
				}
			}
			
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				if (boxNum >= 0) {
					boxNum -= 6;
				} else if (!isGauntlet) {
					gauntlet = !gauntlet;
				}
			}
			
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				if (gauntlet) {
					if (boxNum < 0) boxNum = 0;
				} else {
					if (boxNum < 24) {
						boxNum += 6;
					}
				}
			}
			
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				if (boxNum < 0) {
					if (!gauntlet) {
						gp.player.p.currentBox--;
						if (gp.player.p.currentBox < 0) {
							gp.player.p.currentBox = Player.MAX_BOXES - 1;
						}
					}
				} else {
					if (boxNum % 6 != 0) {
						boxNum--;
					}
				}
			}
			
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				if (boxNum < 0) {
					if (!gauntlet) {
						gp.player.p.currentBox++;
						if (gp.player.p.currentBox >= Player.MAX_BOXES) {
							gp.player.p.currentBox = 0;
						}
					}
				} else {
					if (gauntlet) {
						if (boxNum < Player.GAUNTLET_BOX_SIZE - 1) {
							boxNum++;
						}
					} else {
						if ((boxNum + 1) % 6 != 0) {
							boxNum++;
						}
					}
				}
			}
		}
		
		if (showBoxParty && !showMessage && !showBoxSummary) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				currentBoxP = gp.player.p.team[partyNum];
				if (currentBoxP != null) {
					showBoxSummary = true;
				}
			}
			
			if (gp.keyH.aPressed) {
				gp.keyH.aPressed = false;
				if (partySelectedNum == partyNum) {
					// deposit
					int index = -1;
					for (int i = 0; i < cBox.length; i++) {
						if (cBox[i] == null) {
							index = i;
							break;
						}
					}
					if (index == -1) {
						showMessage("Box is full!");
						return;
					} else if ((partyNum == 0 && gp.player.p.team[1] == null) || gp.player.p.teamWouldBeFainted(partyNum)) {
						showMessage("That's your last Pokemon!");
						return;
					} else {
						Pokemon temp = gp.player.p.team[partyNum];
						if (temp != null) {
							temp.heal();
						}
						gp.player.p.team[partyNum] = null;
						cBox[index] = temp;
						
						gp.player.p.shiftTeamForward(partyNum);
						if (gp.player.p.team[partyNum] == null) partyNum--;
					}
					partySelectedNum = -1;
				} else if (boxSwapNum >= 0) {
					if (dBox[boxSwapNum] == null) {
						if (partyNum == 0 || gp.player.p.team[partyNum - 1] != null) { // depositing lead or it's not the last pokemon in your party
							if (partyNum == 0) {
								if (gp.player.p.team[partyNum + 1] == null) {
									showMessage("That's your last Pokemon!");
									return;
								}
							}
							if (gp.player.p.teamWouldBeFainted(partyNum)) {
								showMessage("That's your last Pokemon!");
								return;
							}
						}
					}
					
					if (dBox[boxSwapNum] instanceof Egg && partyNum == 0 && gp.player.p.teamWouldBeFainted(partyNum)) {
						showMessage("That's your last Pokemon!");
						return;
					}
					
					Pokemon temp = gp.player.p.team[partyNum];
					if (temp != null) {
						temp.heal();
					}
					gp.player.p.team[partyNum] = dBox[boxSwapNum];
					dBox[boxSwapNum] = temp;
					
					if (gp.player.p.team[partyNum] == null) {
						gp.player.p.shiftTeamForward(partyNum);
					}
					
					if (partyNum == 0) gp.player.p.setCurrent();
					
					boxSwapNum = -1;
				} else if (partySelectedNum >= 0) {
					gp.player.p.swap(partySelectedNum, partyNum);
					partySelectedNum = -1;
				} else {
					partySelectedNum = partyNum;
				}
			}
		}
		
		if (release) {
			if (gp.keyH.upPressed || gp.keyH.downPressed) {
				gp.keyH.upPressed = false;
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
			
			currentDialogue = "Are you sure you want to release " + currentBoxP.nickname + "?";
			drawDialogueScreen(true);
			
			int rX = gp.tileSize * 11;
			int rY = gp.tileSize * 4;
			int rWidth = gp.tileSize * 3;
			int rHeight = (int) (gp.tileSize * 2.5);
			drawSubWindow(rX, rY, rWidth, rHeight);
			rX += gp.tileSize;
			rY += gp.tileSize;
			g2.drawString("Yes", rX, rY);
			if (commandNum == 0) {
				g2.drawString(">", rX-24, rY);
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					release = false;
					cBox[boxNum] = null;
					showMessage(currentBoxP.nickname + " was released!\nBye bye, " + currentBoxP.nickname + "!");
					commandNum = 0;
				}
			}
			rY += gp.tileSize;
			g2.drawString("No", rX, rY);
			if (commandNum == 1) {
				g2.drawString(">", rX-24, rY);
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					release = false;
					commandNum = 0;
				}
			}
			
			drawToolTips("OK", null, "Back", "Back");
		}
		
		if (gp.keyH.dPressed) {
			if (!showBoxSummary && !release && nicknaming < 0 && !showMessage) { // in idle box/party
				gp.keyH.dPressed = false;
				if (gp.keyH.ctrlPressed) {
					if (!showBoxParty) { // party is closed
						if (itemSwapP == null) { // no pokemon has been selected to swap items yet
							itemSwapP = cBox[boxNum];
						} else {
							Pokemon swap = cBox[boxNum];
							if (swap != null) {
								if (itemSwapP != swap) {
									gp.player.p.swapItem(itemSwapP, swap);
								} else {
									gp.player.p.takeItem(swap, this);
								}
								itemSwapP = null;
							}
						}
					} else { // party is open
						if (itemSwapP == null) {
							itemSwapP = gp.player.p.team[partyNum];
						} else {
							Pokemon swap = gp.player.p.team[partyNum];
							if (swap != null) {
								if (itemSwapP != swap) {
									gp.player.p.swapItem(itemSwapP, swap);
								} else {
									gp.player.p.takeItem(swap, this);
								}
								itemSwapP = null;
							}
						}
					}
				} else {
					showBoxParty = !showBoxParty;
					partyNum = 0;
				}
			}
		}
		
		if (gp.keyH.sPressed && !showMessage) {
			gp.keyH.sPressed = false;
			if (nicknaming < 0) {
				if (release) {
					release = false;
				} else if (showBoxSummary) {
					if (moveSummaryNum >= 0) {
						moveSummaryNum = -1;
						moveSwapNum = -1;
					} else {
						showBoxSummary = false;
					}
				} else if (showBoxParty) {
					if (partySelectedNum >= 0) {
						partySelectedNum = -1;
					} else if (itemSwapP != null) {
						itemSwapP = null;
					} else {
						partySelectedItem = -1;
						partyNum = 0;
						showBoxParty = false;
					}
				} else if (boxSwapNum >= 0) {
					boxSwapNum = -1;
				} else if (itemSwapP != null) {
					itemSwapP = null;
				} else {
					gp.gameState = GamePanel.PLAY_STATE;
					npc.direction = "down";
					boxNum = 0;
					partySelectedNum = -1;
					boxSwapNum = -1;
				}
			}
		}
		
		if (nicknaming >= 0 && !showBoxSummary && !gauntlet) {
			currentDialogue = "Change Box " + (cBoxIndex + 1) + "'s name?";
			drawDialogueScreen(true);
			setNickname(null, false);
			if (nicknaming == 0) {
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					String name = nickname.toString().trim();
					nickname = new StringBuilder();
					if (name == null || name.trim().isEmpty()) name = "Box " + (cBoxIndex + 1);
					gp.player.p.boxLabels[cBoxIndex] = name;
					nicknaming = -1;
				}
				drawToolTips("OK", null, null, null);
			}
		}
		
		if (nicknaming < 0 && gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(gp.player.p.getCurrent(), cBox, null, true);
		}
		
		drawBoxToolTips(false);
	}

	private void drawTMCheckWindow(int selectX, int selectY) {
		int selectWidth = (int) (gp.tileSize * 1.75);
		int selectHeight = (int) (gp.tileSize * 1.75);
		
		Item tm = tmCheck;
		
		drawSubWindow(selectX, selectY, selectWidth, selectHeight);
		
		selectX += 8;
		selectY += 8;
		selectWidth -= 16;
		selectHeight -= 16;
		
		g2.setColor(new Color(230, 220, 50, 200));
		g2.fillRoundRect(selectX, selectY, selectWidth, selectHeight, 10, 10);
		g2.setColor(g2.getColor().darker());
		g2.drawRoundRect(selectX, selectY, selectWidth, selectHeight, 10, 10);
		
		g2.drawImage(tm.getImage2(), selectX + 10, selectY - 4, null);
		selectY += gp.tileSize + 12;
		selectX += selectWidth / 2;
		String text = tm.getMove().toString();
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(Math.min(getFontSize(text, selectWidth + 15), 16)));
		g2.drawString(text, getCenterAlignedTextX(text, selectX), selectY);
	}

	private int getHighlightWidth(String boxText) {
		float fontSize = g2.getFont().getSize2D(); // Default font size

		FontMetrics metrics = g2.getFontMetrics(new Font(Font.SANS_SERIF, Font.PLAIN, (int) fontSize));
		int textWidth = metrics.stringWidth(boxText);
		
		return (int) (textWidth * 0.75);
	}

	private void taskState() {
		if (currentTask == null) {
			if (tasks.size() > 0) {
				currentTask = tasks.remove(0);
			} else if (checkTasks) {
				gp.gameState = GamePanel.PLAY_STATE;
				return;
			}
		}
		
		drawTask();
		
		if (gp.keyH.sPressed || gp.keyH.dPressed) {
			gp.keyH.sPressed = false;
			gp.keyH.dPressed = false;
			if (currentTask == null && tasks.isEmpty() && checkTasks) {
				gp.gameState = GamePanel.PLAY_STATE;
			}
		}
	}

	private void rareCandyState() {
		drawParty(null);
		drawItemUsingScreen();
		
		if (currentTask == null && tasks.size() > 0) {
			currentTask = tasks.remove(0);
		}
		
		if (currentTask == null) {
			if (currentItem == Item.RARE_CANDY && gp.player.p.bag.count[Item.RARE_CANDY.getID()] <= 0) {
				gp.gameState = GamePanel.MENU_STATE;
				currentItems = gp.player.p.getItems(currentPocket);
				bagState = 0;
				return;
			} else if (gp.keyH.wPressed && !showMessage) {
				gp.keyH.wPressed = false;
				useRareCandy(gp.player.p.team[partyNum]);
			}
			if (tasks.size() == 0) {
				drawToolTips("Use", null, "Back", "Back");
			} else {
				drawToolTips("OK", null, null, null);
			}
		} else {
			drawTask();
		}
		
		if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMoveOptions && !showMessage && (currentTask == null ||
				(currentTask.type != Task.POKEDEX && currentTask.type != Task.EVO))) {
			gp.keyH.sPressed = false;
			gp.keyH.dPressed = false;
			goBackInBag();
		}
	}
	
	private void drawDeleteMove() {
		currentPokemon = currentTask.p;
		currentHeader = "Which move to delete?";
		showMoveOptions();
		
		if (gp.keyH.sPressed && !showMessage) {
			gp.keyH.sPressed = false;
			currentTask = null;
			showMoveOptions = false;
			moveOption = -1;
		}
	}

	private void showMoveOptions() {
		if (currentMove == null) {
			drawMoveOptions(null, currentPokemon, currentHeader);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (moveOption > 0) {
					if (currentItem == Item.ELIXIR) {
						Moveslot m = currentPokemon.moveset[moveOption - 1];
						if (m.currentPP != m.maxPP) {
							m.currentPP = m.maxPP;
							showMessage(m.move.toString() + "'s PP was restored!");
							gp.player.p.bag.remove(currentItem);
							moveOption = -1;
							currentItems = gp.player.p.getItems(currentPocket);
						} else {
							showMessage("It won't have any effect.");
						}
					} else if (currentItem == Item.PP_UP || currentItem == Item.PP_MAX) {
						Moveslot m = currentPokemon.moveset[moveOption - 1];
						if (m.maxPP < (m.move.pp * 8 / 5)) {
							if (currentItem == Item.PP_UP) { // PP Up
								m.ppUp();
								showMessage(m.move.toString() + "'s PP was increased!");
							} else { // PP Max
								m.maxPP();
								showMessage(m.move.toString() + "'s PP was maxed!");
							}
							gp.player.p.bag.remove(currentItem);
							moveOption = -1;
							currentItems = gp.player.p.getItems(currentPocket);
						} else {
							showMessage("It won't have any effect.");
						}
					} else if (currentTask != null && currentTask.type == Task.DELETE_MOVE) {
						if (moveOption - 1 == 0 && currentPokemon.moveset[moveOption] == null) {
							Task.addTask(Task.TEXT, "That's " + currentPokemon.nickname + "'s last move!");
						} else {
							Task.addTask(Task.TEXT, currentPokemon.nickname + "'s " + currentPokemon.moveset[moveOption - 1].move.toString() + " was deleted!");
							currentPokemon.moveset[moveOption - 1] = null;
							currentPokemon.shiftMoveset();
						}
						currentTask = null;
					}
					showMoveOptions = false;
				}
			}
		} else {
			drawMoveOptions(currentMove, currentPokemon);
		}
		drawToolTips("OK", null, currentTask != null && currentTask.type == Task.DELETE_MOVE ? "Back" : null, null);
	}
	
	private void showIVOptions() {
		drawIVOptions(currentPokemon, currentHeader);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (currentItem == Item.BOTTLE_CAP) {
				if (moveOption >= 0) {
					if (currentPokemon.ivs[moveOption] < 31) {
						currentPokemon.ivs[moveOption] = 31;
						currentPokemon.setStats();
						showMessage(Item.breakString(currentPokemon + "'s " + Pokemon.getStatType(moveOption, true) + " IV was maxed out!", MAX_TEXTBOX));
						gp.player.p.bag.remove(currentItem);
						currentItems = gp.player.p.getItems(currentPocket);
					} else {
						showMessage("It won't have any effect.");
					}
					showIVOptions = false;
					moveOption = -1;
				}
			} else if (currentItem == Item.RUSTY_BOTTLE_CAP) {
				if (moveOption >= 0) {
					if (currentPokemon.ivs[moveOption] > 0) {
						currentPokemon.ivs[moveOption] = 0;
						currentPokemon.setStats();
						currentPokemon.verifyHP();
						showMessage(Item.breakString(currentPokemon + "'s " + Pokemon.getStatType(moveOption, true) + " IV was set to 0!", MAX_TEXTBOX));
						gp.player.p.bag.remove(currentItem);
						currentItems = gp.player.p.getItems(currentPocket);
					} else {
						showMessage("It won't have any effect.");
					}
					showIVOptions = false;
					moveOption = -1;
				}
			}
		}
		
		if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMessage) {
			gp.keyH.sPressed = false;
			gp.keyH.dPressed = false;
			showIVOptions = false;
		}
	}
	
	public void drawIVOptions(Pokemon p, String header) {
		int x = (int) (gp.tileSize * 5.5);
		int y = gp.tileSize * 2;
		int width = gp.tileSize * 5;
		int height = gp.tileSize * 8;
		drawSubWindow(x, y, width, height);
		
		int ivWidth = gp.tileSize * 4;
		int ivHeight = (int) (gp.tileSize * 7 / 8);
		
		x += gp.tileSize / 2;
		y += gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.drawString(header, x, y);
		y += gp.tileSize / 2;
		
		for (int i = 0; i < p.ivs.length; i++) {
			int iv = p.ivs[i];
			g2.setFont(g2.getFont().deriveFont(24F));
			g2.setColor(Color.LIGHT_GRAY);
			g2.fillRoundRect(x, y, ivWidth, ivHeight, 10, 10);
			g2.setColor(Color.BLACK);
			String text = Pokemon.getStatType(i, false) + ": " + iv;
			g2.drawString(text, getCenterAlignedTextX(text, x + ivWidth / 2), y + gp.tileSize / 2);
			if (moveOption == i) {
				g2.setColor(Color.RED);
				g2.drawRoundRect(x - 2, y - 2, ivWidth + 4, ivHeight + 4, 10, 10);
			}
			y += gp.tileSize;
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			moveOption--;
			if (moveOption < 0) {
				moveOption = 5;
			}
		}
		
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			moveOption++;
			if (moveOption > 5) {
				moveOption = 0;
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}
	
	private void showStatusOptions() {
		drawStatusOptions(currentPokemon, currentHeader);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (moveOption >= 0) {
				currentPokemon.status = Status.HEALTHY;
				Status status = Status.getNonVolStatuses().get(moveOption);
				switch(status) {
				case BURNED:
					if (currentPokemon.isType(PType.FIRE)) {
						showMessage("It won't have any effect.");
					} else {
						currentPokemon.burn(false, null);
						if (currentPokemon.status == status) showMessage(currentPokemon + " was burned!");
					}
					break;
				case ASLEEP:
					if (currentPokemon.isType(PType.PSYCHIC) && !gp.player.p.bag.contains(Item.TM49)) { // doesn't have rest
						showMessage("It won't have any effect.");
					} else {
						currentPokemon.sleep(false, null);
						if (currentPokemon.status == status) showMessage(currentPokemon + " was slept!");
					}
					break;
				case PARALYZED:
					if (currentPokemon.isType(PType.ELECTRIC)) {
						showMessage("It won't have any effect.");
					} else {
						currentPokemon.paralyze(false, null);
						if (currentPokemon.status == status) showMessage(currentPokemon + " was paralyzed!");
					}
					break;
				case FROSTBITE:
					if (currentPokemon.isType(PType.ICE)) {
						showMessage("It won't have any effect.");
					} else {
						currentPokemon.freeze(false, null);
						if (currentPokemon.status == status) showMessage(currentPokemon + " was frostbitten!");
					}
					break;
				case POISONED:
					if (currentPokemon.isType(PType.POISON) || currentPokemon.isType(PType.STEEL)) {
						showMessage("It won't have any effect.");
					} else {
						currentPokemon.poison(false, null);
						if (currentPokemon.status == status) showMessage(currentPokemon + " was poisoned!");
					}
					break;
				case TOXIC:
					if (currentPokemon.isType(PType.POISON) || currentPokemon.isType(PType.STEEL)) {
						showMessage("It won't have any effect.");
					} else {
						currentPokemon.toxic(false, null);
						if (currentPokemon.status == status) showMessage(currentPokemon + " was badly poisoned!");
					}
					break;
				default:
					break;
				}
				showStatusOptions = false;
				moveOption = -1;
			}
		}
	}
	
	public void drawStatusOptions(Pokemon p, String header) {
		int x = (int) (gp.tileSize * 5.5);
		int y = gp.tileSize * 2;
		int width = gp.tileSize * 5;
		int height = gp.tileSize * 8;
		drawSubWindow(x, y, width, height);
		
		int ivWidth = gp.tileSize * 4;
		int ivHeight = (int) (gp.tileSize * 7 / 8);
		
		x += gp.tileSize / 2;
		y += gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.drawString(header, x, y);
		y += gp.tileSize / 2;
		
		ArrayList<Status> statuses = Status.getNonVolStatuses();
		
		for (int i = 0; i < statuses.size(); i++) {
			Status status = statuses.get(i);
			g2.setFont(g2.getFont().deriveFont(24F));
			g2.setColor(status.getColor());
			g2.fillRoundRect(x, y, ivWidth, ivHeight, 10, 10);
			g2.setColor(status.getTextColor());
			String text = status.getName();
			g2.drawString(text, getCenterAlignedTextX(text, x + ivWidth / 2), y + gp.tileSize / 2);
			if (moveOption == i) {
				g2.setColor(Color.RED);
				g2.drawRoundRect(x - 2, y - 2, ivWidth + 4, ivHeight + 4, 10, 10);
			}
			y += gp.tileSize;
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			moveOption--;
			if (moveOption < 0) {
				moveOption = statuses.size() - 1;
			}
		}
		
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			moveOption++;
			if (moveOption >= statuses.size()) {
				moveOption = 0;
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}
	
	private void useRareCandy(Pokemon pokemon) {
		if (pokemon == null) return;
		if (pokemon.getLevel() == 100) {
			showMessage("It won't have any effect.");
			return;
		}
		if ((pokemon.id == 233 || pokemon.id == 234) && !gp.player.p.flag[7][21]) {
			showMessage(pokemon.nickname + " rejected the level!");
			return;
		}
		if (gp.player.p.nuzlocke && gp.inE4()) {
			showMessage("The Leviathan League's energy stopped the effects!");
			return;
		}
		boolean worked = gp.player.p.elevate(pokemon);
		if (!worked) {
			showMessage("It won't have any effect.");
			return;
		}
		if (currentItem == Item.RARE_CANDY) gp.player.p.bag.remove(Item.RARE_CANDY);
	}

	private void useItem() {
		drawItemUsingScreen();
		drawParty(currentItem);
		
		if (!showMessage) {
			if (gp.keyH.wPressed && !showMoveOptions && !showIVOptions && !showStatusOptions) {
				if (currentItem == Item.RARE_CANDY || currentItem == Item.RARE_CANDY_BOX) {
					gp.gameState = GamePanel.RARE_CANDY_STATE;
				} else {
					gp.keyH.wPressed = false;
					gp.player.p.useItem(gp.player.p.team[partyNum], currentItem, gp);	
				}
			}
			if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMessage) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				if (showMoveOptions || showIVOptions || showStatusOptions) {
					moveOption = -1;
					showIVOptions = false;
					showMoveOptions = false;
					showStatusOptions = false;
				} else {
					goBackInBag();
				}
			}
		}
		
		drawToolTips("Use", null, "Back", "Back");
	}
	
	public void useItem(Item item, boolean wasAPressed) {
		this.wasAPressed = wasAPressed;
		boolean inGauntlet = !gp.canFly();
		boolean inE4 = gp.inE4();
		if (item == Item.REPEL) {
			if (!gp.player.p.repel) {
				gp.player.useRepel();
			} else {
				showMessage("It won't have any effect.");
			}
			bagState = 0;
		} else if (item == Item.CALCULATOR) {
			Item.useCalc(gp.player.p.getCurrent(), null, null, true);
		} else if (item == Item.DEX_NAV) {
			encounters = Encounter.getAllEncounters(gp.player.p.banShedinja);
			gp.gameState = GamePanel.DEX_NAV_STATE;
		} else if (item == Item.FISHING_ROD) {
			int result = gp.cChecker.checkTileType(gp.player);
			List<Integer> tileList = gp.tileM.getWaterTiles();
			if (tileList.contains(result)) {
				gp.gameState = GamePanel.PLAY_STATE;
				bagState = 0;
				subState = 0;
				gp.player.startFish(PlayerCharacter.currentMapName);
			} else {
				showMessage("Can't use now!");
			}
		} else if (item == Item.VISOR) {
			if (gp.player.p.visor) {
				showMessage("You took off the visor.");
			} else {
				showMessage("You put on the visor!");
			}
			bagState = 0;
			gp.player.p.visor = !gp.player.p.visor;
			gp.player.setupPlayerImages(gp.player.p.visor);
			drawLight = gp.determineMachineLight();
		} else if (item == Item.LETTER) {
			currentFont = monsier;
			currentLetter = 0;
			gp.gameState = GamePanel.LETTER_STATE;
		} else if (item == Item.LETTER_2) {
			currentFont = kids;
			currentLetter = 1;
			gp.gameState = GamePanel.LETTER_STATE;
		} else if (item == Item.LAURYN1S_NOTES) {
			currentFont = consolas;
			currentLetter = 2;
			gp.gameState = GamePanel.LETTER_STATE;
		} else if (item == Item.HEALING_PACK) {
			if (inGauntlet || inE4) {
				boolean flag = gp.player.p.flag[1][2];
				showMessage("Can't use this " + (flag ? "now!" : "yet!"));
			} else {
				gp.player.p.heal();
				showMessage("Your Pokemon were restored to full health!");
			}
			bagState = 0;
		} else if (item == Item.POCKET_PC) {
			if (inGauntlet || inE4) {
				boolean flag = gp.player.p.flag[1][2];
				showMessage("Can't use this " + (flag ? "now!" : "yet!"));
			} else {
				bagState = 0;
				NPC_PC pc = new NPC_PC(gp);
				gp.openBox(pc);
			}
		} else if (item == Item.RARE_CANDY_BOX || item == Item.EDGE_KIT || item == Item.STATUS_KIT || item == Item.DAMAGE_KIT) {
			if (inE4) {
				showMessage("Can't use this now!");
			} else {
				currentItem = item;
				gp.gameState = GamePanel.USE_ITEM_STATE;
			}
		} else if (item == Item.INFINITE_REPEL) {
			gp.player.p.steps = gp.player.p.repel ? 1 : 5000;
			gp.player.p.repel = !gp.player.p.repel;
			String onoff = gp.player.p.repel ? "on!" : "off.";
			showMessage("Repel mode was turned " + onoff);
			bagState = 0;
		} else if (item == Item.MOVE_ENCYCLOPEDIA) {
			if (inGauntlet || inE4) {
				showMessage("Can't use this now!");
			} else {
				gp.setTaskState();
				Task.addTask(Task.PARTY, "Teach # a move?", Task.REMIND);
				bagState = 0;
			}
		} else if (item == Item.TM13 && gp.player.p.nuzlocke && gp.player.p.banBatonPass && !gp.player.p.allowDryPass) { // baton pass
			showMessage("Baton Pass is banned in your Nuzlocke rules!");
		} else if (!item.isUsable()) {
			// do nothing
		} else {
			currentItem = item;
			gp.gameState = GamePanel.USE_ITEM_STATE;
		}
	}
	
	public void goBackInBag() {
		if (wasAPressed) {
			gp.gameState = GamePanel.PLAY_STATE;
		} else {
			gp.gameState = GamePanel.MENU_STATE;
			currentItems = gp.player.p.getItems(currentPocket);
			subState = 3;
			bagState = 0;
			commandNum = 0;
			pageNum = 0;
		}
	}

	private void drawItemUsingScreen() {
		int x = gp.tileSize*3;
		int y = 0;
		int width = gp.tileSize*10;
		int height = gp.tileSize;
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize / 2;
		y += gp.tileSize * 0.75;
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.setColor(Color.WHITE);
		String option1 = currentPocket == Item.BERRY || currentPocket == Item.HELD_ITEM ? "Give " : "Use ";
		g2.drawString(option1 + currentItem.toString(), x, y);
		
		x = gp.tileSize * 12;
		y = gp.tileSize / 4;
		g2.drawImage(currentItem.getImage(), x, y, null);
	}

	public void drawMenuScreen() {
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		
		int x = (int) (gp.tileSize * 10.5);
		int y = gp.tileSize/2;
		int width = gp.tileSize * 5;
		int height = gp.tileSize * 11;
		
		if (!gp.player.p.flag[0][1]) {
			height -= gp.tileSize;
			y += gp.tileSize/2;
		}
		if (!gp.player.p.flag[0][2]) {
			height -= gp.tileSize * 2;
			y += gp.tileSize;
		}
		
		if (subState == 0) drawSubWindow(x, y, width, height);
		
		switch (subState) {
		case 0:
			optionsTop(x, y, width);
			break;
		case 1:
			drawPokedex();
			break;
		case 2:
			showParty();
			break;
		case 3:
			showBag();
			break;
		case 4:
			saveGame();
			break;
		case 5:
			showPlayer();
			break;
		case 6:
			if (worldMap == null) worldMap = new WorldMapUI(this, gp);
			worldMap.draw(g2);
			break;
		case 7:
			drawSettings();
			break;
		case 8:
			drawSummary(null);
			break;
		case 9:
			showPlayer(); // nuzlocke info
			break;
		case 10:
			exitToMainMenu();
			break;
		}
	}

	private void saveGame() {
		currentDialogue = "Would you like to save the game?";
		drawDialogueScreen(true);
		
		int x = gp.tileSize * 11;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Yes", x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				subState = 0;
				commandNum = 0;
				
				gp.saveGame(gp.player.p, true);
			}
		}
		y += gp.tileSize;
		g2.drawString("No", x, y);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 0;
				commandNum = 0;
			}
		}
		
		if (!showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				subState = 0;
				commandNum = 0;
			}
			
			if (gp.keyH.upPressed || gp.keyH.downPressed) {
				gp.keyH.upPressed = false;
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}
	
	public void drawSummary(Pokemon foe) {
		super.drawSummary(null);
		
		if (gp.keyH.sPressed && nicknaming < 0 && !showMessage) {
			gp.keyH.sPressed = false;
			if (moveSummaryNum == -1) {
				subState = 2;
			} else {
				moveSwapNum = -1;
				moveSummaryNum = -1;
			}
		}
	}
	
	@Override
	public boolean isValidOption(int option) {
		switch (option) {
		case 0: // Pokedex
			return gp.player.p.flag[0][2];
		case 1: // Party
			return gp.player.p.flag[0][1];
		case 2: // Bag
			return true;
		case 3: // Save
			return true;
		case 4: // Player
			return true;
		case 5: // Map
			return gp.player.p.flag[0][2];
		case 6: // Settings
			return true;
		case 7: // Back
			return true;
		default:
			return false;
		}
	}

	public void optionsTop(int x, int y, int width) {
		String text = "Menu";
		
		int textX = (int) (getCenterAlignedTextX(text, x + width / 2));
		int textY = y + gp.tileSize;
		g2.drawString(text, textX, textY);
		
		g2.setFont(g2.getFont().deriveFont(24F));
		textX = x + gp.tileSize * 2;
		
		// Pokedex
		if (gp.player.p.flag[0][2]) {
			text = "Pokedex";
			textY += gp.tileSize;
			g2.drawImage(menuIcons[0], textX - gp.tileSize, textY - gp.tileSize / 2, null);
			g2.drawString(text, textX, textY);
		}
		if (menuNum == 0) {
			if (gp.player.p.flag[0][2]) {
				g2.drawString(">", textX- (25 + gp.tileSize), textY);
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					subState = 1;
					starAmt = gp.player.p.calculateStars();
				}
			} else {
				menuNum++;
			}
		}
		
		// Party
		if (gp.player.p.flag[0][1]) {
			text = "Party";
			textY += gp.tileSize;
			g2.drawImage(menuIcons[1], textX - gp.tileSize, textY - gp.tileSize / 2, null);
			g2.drawString(text, textX, textY);
		}
		if (menuNum == 1) {
			if (gp.player.p.flag[0][1]) {
				g2.drawString(">", textX- (25 + gp.tileSize), textY);
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					gp.keyH.downPressed = false;
					if (gp.currentMap == 227) {
						gp.gameState = GamePanel.PLAY_STATE;
						showMessage("Can't open that right now!");
						return;
					}
					partyNum = 0;
					subState = 2;
				}
			} else {
				menuNum++;
			}
		}
		
		// Bag
		text = "Bag";
		textY += gp.tileSize;
		g2.drawImage(menuIcons[2], textX - gp.tileSize, textY - gp.tileSize / 2, null);
		g2.drawString(text, textX, textY);
		if (menuNum == 2) {
			g2.drawString(">", textX- (25 + gp.tileSize), textY);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if ((gp.player.p.flag[7][20] && !gp.player.p.flag[7][21]) || gp.currentMap == 227) {
					gp.gameState = GamePanel.PLAY_STATE;
					showMessage("Can't open that right now!");
					return;
				}
				currentItems = gp.player.p.getItems(currentPocket);
				subState = 3;
			}
		}
		
		// Save
		text = "Save";
		textY += gp.tileSize;
		g2.drawImage(menuIcons[3], textX - gp.tileSize, textY - gp.tileSize / 2, null);
		g2.drawString(text, textX, textY);
		if (menuNum == 3) {
			g2.drawString(">", textX- (25 + gp.tileSize), textY);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 4;
			}
		}
		
		// Player
		text = "Player";
		textY += gp.tileSize;
		g2.drawImage(menuIcons[4], textX - gp.tileSize, textY - gp.tileSize / 2, null);
		g2.drawString(text, textX, textY);
		if (menuNum == 4) {
			g2.drawString(">", textX- (25 + gp.tileSize), textY);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 5;
			}
		}
		
		// Map
		if (gp.player.p.flag[0][2]) {
			text = "Map";
			textY += gp.tileSize;
			g2.drawImage(menuIcons[5], textX - gp.tileSize, textY - gp.tileSize / 2, null);
			g2.drawString(text, textX, textY);
		}
		if (menuNum == 5) {
			if (gp.player.p.flag[0][2]) {
				g2.drawString(">", textX- (25 + gp.tileSize), textY);
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					subState = 6;
				}
			} else {
				menuNum++;
			}
		}
		
		// Settings
		text = "Settings";
		textY += gp.tileSize;
		g2.drawImage(menuIcons[6], textX - gp.tileSize, textY - gp.tileSize / 2, null);
		g2.drawString(text, textX, textY);
		if (menuNum == 6) {
			g2.drawString(">", textX- (25 + gp.tileSize), textY);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 7;
			}
		}
		
		// Back
		text = "Main Menu";
		textY += gp.tileSize * 2;
		g2.drawImage(menuIcons[7], textX - gp.tileSize, textY - gp.tileSize / 2, null);
		g2.drawString(text, textX, textY);
		if (menuNum == 7) {
			g2.drawString(">", textX- (25 + gp.tileSize), textY);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 10;
			}
		}
		
		if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMessage) {
			gp.keyH.sPressed = false;
			gp.keyH.dPressed = false;
			gp.gameState = GamePanel.PLAY_STATE;
		}
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			menuNum = getNextValidOption(menuNum, maxMenuNum, true);
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			menuNum = getNextValidOption(menuNum, maxMenuNum, false);
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}
	
	private void showParty() {
		drawParty(null);
		if (!showMessage) {
			if (gp.keyH.aPressed) {
				gp.keyH.aPressed = false;
				if (partySelectedNum == -1) {
					partySelectedNum = partyNum;
				} else {
					if (partySelectedNum != partyNum) {
						gp.player.p.swap(partySelectedNum, partyNum);
					}
					partySelectedNum = -1;
				}
			}
			if (gp.keyH.dPressed) {
				gp.keyH.dPressed = false;
				if (partySelectedItem == -1) {
					partySelectedItem = partyNum;
				} else {
					if (partySelectedItem != partyNum) {
						gp.player.p.swapItem(gp.player.p.team[partySelectedItem], gp.player.p.team[partyNum]);
					} else {
						gp.player.p.takeItem(gp.player.p.team[partyNum], this);
					}
					partySelectedItem = -1;
				}
			}
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 8;
			}
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				subState = 0;
				partySelectedNum = -1;
				partyNum = 0;
				commandNum = 0;
				partySelectedItem = -1;
			}
		}
		
		drawToolTips("Info", "Swap", "Back", "Item");
	}
	
	private void showBag() {
		int x = gp.tileSize * 6;
		int y = 0;
		int width = (int) (gp.tileSize * 9.25);
		int height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		int startX = x;
		int startY = y + height;
		x += 18;
		y += gp.tileSize / 3;
		for (int i = 0; i < 7; i++) {
			g2.drawImage(bagIcons[i], x, y, null);
			if (currentPocket - 1 == i) {
				g2.drawRoundRect(x, y, gp.tileSize, gp.tileSize, 10, 10);
			}
			x += gp.tileSize * 1.25;
		}
		
		x = startX;
		String pocketName = Item.getPocketName(currentPocket);
		g2.drawString(pocketName, getCenterAlignedTextX(pocketName, x + (width / 2)), (int) (y + gp.tileSize * 1.75));
		
		y = startY;
		height = (int) (gp.tileSize * 9.5);
		
		drawSubWindow(x, y, width, height);
		
		int descX = gp.tileSize / 2;
		int descY = (int) (gp.tileSize * 2.5);
		int descWidth = (int) (gp.tileSize * 5.5);
		int descHeight = gp.tileSize * 8;
		drawSubWindow(descX, descY, descWidth, descHeight);
		int textX = descX + 20;
		int textY = descY + gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(24F));
		if (!currentItems.isEmpty()) {
			if (bagNum[currentPocket - 1] >= currentItems.size()) bagNum[currentPocket - 1]--;
			String desc = currentItems.get(bagNum[currentPocket - 1]).getItem().getDesc();
			for (String line : Item.breakString(desc, 23).split("\n")) {
				g2.drawString(line, textX, textY);
				textY += 32;
			}
		}
		if (tmCheck != null) {
			int selectX = (int) (gp.tileSize * 4.25);
			int selectY = (int) (gp.tileSize * 0.75);
			drawTMCheckWindow(selectX, selectY);
		}
		
		g2.setFont(g2.getFont().deriveFont(32F));
		
		x += gp.tileSize;
		y += gp.tileSize / 2;
		for (int i = bagNum[currentPocket - 1]; i < bagNum[currentPocket - 1] + 9; i++) {
			g2.setColor(Color.WHITE);
			if (i == bagNum[currentPocket - 1]) {
				g2.drawString(">", (x - gp.tileSize / 2) - 2, y + gp.tileSize / 2);
			}
			if (i < currentItems.size()) {
				Bag.Entry current = currentItems.get(i);
				
				g2.drawImage(current.getItem().getImage(), x - 4, y, null);
				y += gp.tileSize / 2;
				String itemString = current.getItem().toString();
				if (currentPocket != Item.TMS && currentPocket != Item.KEY_ITEM) itemString += " x " + current.getCount();
				
				int keySlot = gp.player.p.getItemHotkey(current.getItem(), gp.config.hotkey1);
				if (currentPocket == Item.KEY_ITEM && keySlot >= 0) {
					int starX = (int) (x + gp.tileSize * 5.5);
					int starY = y;
					g2.setFont(g2.getFont().deriveFont(24F));
					
					Color hotkeyColor = gp.player.p.getHotkeyColor(keySlot - gp.config.hotkey1);
					String keyText = "[" + gp.config.getKeyName(gp.config.keys[keySlot]) + "]";
					
					// Draw shadow/glow effect
					g2.setColor(new Color(hotkeyColor.getRed(), hotkeyColor.getGreen(), hotkeyColor.getBlue(), 100));
					g2.drawString(keyText, starX + 2, starY);
					g2.drawString(keyText, starX - 2, starY);
					g2.drawString(keyText, starX, starY + 2);
					g2.drawString(keyText, starX, starY - 2);
					
					// Draw main text
					g2.setColor(hotkeyColor);
					g2.drawString(keyText, starX, starY - 2);
					
					g2.setFont(g2.getFont().deriveFont(32F));
					g2.setColor(Color.WHITE);
				}
				
				if (i == selectedBagNum) {
					g2.setColor(Color.BLUE.brighter());
				}
				
				g2.drawString(itemString, x + gp.tileSize / 2, y);
				y += gp.tileSize / 2;
				if (currentPocket == Item.TMS && tmCheck == current.getItem()) {
					int borderX = x - 8;
					int borderY = y - gp.tileSize - 4;
					int borderWidth = getTextWidth(itemString) + gp.tileSize *5/6;
					int borderHeight = (int) (gp.tileSize * 0.75);
					g2.setPaint(new GradientPaint(borderX,borderY,new Color(255,215,0),borderX+borderWidth,borderY+borderWidth,new Color(255,255,210)));
					g2.drawRoundRect(borderX, borderY, borderWidth, borderHeight, 25, 25);
				}
			}
		}
		
		g2.setColor(Color.WHITE);
		// Down Arrow
		if (bagNum[currentPocket - 1] + 9 < currentItems.size()) {
			int x2 = gp.tileSize * 5 + width;
			int y2 = (int) (height + (gp.tileSize * 1.5));
			int width2 = gp.tileSize / 2;
			int height2 = gp.tileSize / 2;
			g2.fillPolygon(new int[] {x2, (x2 + width2), (x2 + width2 / 2)}, new int[] {y2, y2, y2 + height2}, 3);
		}
		drawScrollbar((int) (gp.tileSize * 14.5) - 3, (int) (gp.tileSize * 3.65), (int) (gp.tileSize * 7.2), 9, currentItems.size(), bagNum[currentPocket - 1]);
		// Up Arrow
		if (bagNum[currentPocket - 1] != 0 && bagState != 2) {
			int x2 = gp.tileSize * 5 + width;
			int y2 = gp.tileSize * 3;
			int width2 = gp.tileSize / 2;
			int height2 = gp.tileSize / 2;
			g2.fillPolygon(new int[] {x2, (x2 + width2), (x2 + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		}
		// Subwindow for item options
		if (!showMoveOptions && !showMessage) {
			if (gp.keyH.aPressed) {
				gp.keyH.aPressed = false;
				if (bagState == 0 && gp.keyH.ctrlPressed) {
					gp.keyH.ctrlPressed = false;
					bagState = 4;
				} else {
					if (selectedBagNum == -1) {
						selectedBagNum = bagNum[currentPocket - 1];
					} else if (selectedBagNum == bagNum[currentPocket - 1]) {
						selectedBagNum = -1;
					} else {
						gp.player.p.moveItem(indexOf(gp.player.p.bag.itemList, currentItems.get(selectedBagNum).getItem().getID()), indexOf(gp.player.p.bag.itemList, currentItems.get(bagNum[currentPocket - 1]).getItem().getID()));
						currentItems = gp.player.p.getItems(currentPocket);
						selectedBagNum = -1;
						if (bagNum[currentPocket - 1] > 0) bagNum[currentPocket - 1]--;
					}
				}
			}
			if (bagState == 0 && !currentItems.isEmpty() && gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				bagState = 1;
			}
			if (bagState == 0 && gp.keyH.dPressed && currentPocket == Item.TMS) {
				gp.keyH.dPressed = false;
				if (!currentItems.isEmpty()) {
					Item tm = currentItems.get(bagNum[currentPocket - 1]).getItem();
					if (tmCheck == null || tmCheck != tm) {
						tmCheck = tm;
					} else {
						tmCheck = null;
					}
				}
			}
		}
		
		if (bagState == 1) {
			drawItemOptions();
		} else if (bagState == 2) {
			drawSellOptions();
		} else if (bagState == 3) {
			drawMoveSummary(gp.tileSize / 2, (int) (gp.tileSize * 6), null, null, null, currentItems.get(bagNum[currentPocket - 1]).getItem().getMove());
		} else if (bagState == 4) {
			drawSortOptions();
		} else if (bagState == 5) {
			int regX = gp.tileSize * 12;
			int regY = (int) (gp.tileSize * 2.5);
			int regWidth = gp.tileSize * 3;
			drawRegisterMenu(regX - gp.tileSize, regY, (int) (regWidth + gp.tileSize*1.25));
		} else {
			if (!showMessage) {
				if (gp.keyH.sPressed) {
					gp.keyH.sPressed = false;
					subState = 0;
					selectedBagNum = -1;
					partyNum = 0;
					commandNum = 0;
				}
				if (gp.keyH.leftPressed) {
					gp.keyH.leftPressed = false;
					currentPocket--;
					if (currentPocket < Item.MEDICINE) {
						currentPocket = Item.KEY_ITEM;
					}
					selectedBagNum = -1;
					currentItems = gp.player.p.getItems(currentPocket);
				}
				if (gp.keyH.rightPressed) {
					gp.keyH.rightPressed = false;
					currentPocket++;
					if (currentPocket > Item.KEY_ITEM) {
						currentPocket = Item.MEDICINE;
					}
					selectedBagNum = -1;
					currentItems = gp.player.p.getItems(currentPocket);
				}
			}
			if (gp.keyH.shiftPressed && bagState == 0) {
				int toolX = 0;
				int toolY = gp.tileSize * 9;
				
				ArrayList<ToolTip> bagTips = new ArrayList<>();
				bagTips.add(new ToolTip(gp, "Sort", "+", false, gp.config.ctrlKey, gp.config.aKey));

				drawToolTipBar(toolX, toolY, bagTips);
			}
		}
		
		if (!showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				bagState = 0;
				commandNum = 0;
				sellAmt = 1;
			}
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				if (bagState == 0 || bagState == 1 || bagState == 3) {
					int amt = gp.keyH.ctrlPressed ? 5 : 1;
					bagNum[currentPocket - 1] -= amt;
					if (bagNum[currentPocket - 1] <= 0) {
						bagNum[currentPocket - 1] = 0;
					}
				}
			}
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				if (bagState == 0 || bagState == 1 || bagState == 3) {
					int amt = gp.keyH.ctrlPressed ? 5 : 1;
					if (!currentItems.isEmpty()) {
						bagNum[currentPocket - 1] += amt;
						if (bagNum[currentPocket - 1] >= currentItems.size() - 1) {
							bagNum[currentPocket - 1] = currentItems.size() - 1;
						}
					}
				}
			}
		}
		
		String dText = (bagState == 0 && currentPocket == Item.TMS) ? "Check" : null;
		drawToolTips("OK", "Swap", "Back", dText);
	}

	private void showPlayer() {
		int panelWidth = gp.tileSize * 10;
		int panelHeight = gp.tileSize * 11;
		int panelX = (gp.screenWidth - panelWidth) / 2;
		int panelY = gp.tileSize / 2;

		int PLAYER_INFO = 5;
		int NUZLOCKE_INFO = 9;
		int MAX_VISIBLE_ENCOUNTERS = 6;
		int MAX_VISIBLE_REASONS = 4;

		drawPanelWithBorder(panelX, panelY, panelWidth, panelHeight, 220, textColor);

		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 36F));
		String title = subState == PLAYER_INFO ? "Player Info" : "Nuzlocke Info";
		int titleX = getCenterAlignedTextX(title, gp.screenWidth / 2);
		int titleY = panelY + gp.tileSize;
		drawOutlinedText(title, titleX, titleY, textColor, Color.BLACK);

		if (subState == PLAYER_INFO) {
			drawPlayerInfo(panelX, panelY);
		} else if (subState == NUZLOCKE_INFO) {
			drawNuzlockeInfo(panelX, panelY, panelWidth, panelHeight, MAX_VISIBLE_ENCOUNTERS, MAX_VISIBLE_REASONS);
		}

		if (cheatCodeDialog != null && cheatCodeDialog.isActive()) {
			cheatCodeDialog.draw(g2);
			cheatCodeDialog.update();
			return;
		}

		if (subState == PLAYER_INFO) {
			int maxOption = gp.player.p.nuzlocke ? 2 : 1;

			if ((gp.keyH.upPressed || gp.keyH.leftPressed) && !showMessage) {
				gp.keyH.upPressed = false;
				gp.keyH.leftPressed = false;
				gp.playSFX(Sound.S_MENU_1);
				commandNum--;
				if (commandNum < 0) commandNum = maxOption;
			}

			if ((gp.keyH.downPressed || gp.keyH.rightPressed) && !showMessage) {
				gp.keyH.downPressed = false;
				gp.keyH.rightPressed = false;
				gp.playSFX(Sound.S_MENU_1);
				commandNum++;
				if (commandNum > maxOption) commandNum = 0;
			}

			if (gp.keyH.wPressed && !showMessage) {
				gp.keyH.wPressed = false;

				if (gp.player.p.nuzlocke) {
					switch (commandNum) {
					case 0: // nuzlocke info
						gp.playSFX(Sound.S_MENU_CON);
						subState = NUZLOCKE_INFO;
						break;
					case 1: // cheat code
						gp.playSFX(Sound.S_MENU_CON);
						showCheatCodeDialog();
						break;
					case 2: // back
						gp.playSFX(Sound.S_MENU_CAN);
						subState = 0;
						commandNum = 0;
						break;
					}
				} else {
					switch (commandNum) {
					case 0: // cheat code
						gp.playSFX(Sound.S_MENU_CON);
						showCheatCodeDialog();
						break;
					case 1: // back
						gp.playSFX(Sound.S_MENU_CAN);
						subState = 0;
						commandNum = 0;
						break;
					}
				}
			}

			if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMessage) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.playSFX(Sound.S_MENU_CAN);
				subState = 0;
				commandNum = 0;
			}
		} else if (subState == NUZLOCKE_INFO) {
			if (!showMessage) {
				if (gp.keyH.upPressed) {
					gp.keyH.upPressed = false;
					if (nuzlockeSection == 0) { // encounters
						if (gp.player.p.nuzlockeEncounters != null && playerScroll[nuzlockeSection] > 0) {
							gp.playSFX(Sound.S_MENU_1);
							playerScroll[nuzlockeSection]--;
						}
					} else { // invalid reasons
						if (gp.player.p.invalidReasons != null && playerScroll[nuzlockeSection] > 0) {
							gp.playSFX(Sound.S_MENU_1);
							playerScroll[nuzlockeSection]--;
						}
					}
				}

				if (gp.keyH.downPressed) {
					gp.keyH.downPressed = false;
					if (nuzlockeSection == 0) { // encounters
						if (gp.player.p.nuzlockeEncounters != null &&
								playerScroll[nuzlockeSection] < gp.player.p.nuzlockeEncounters.size() - MAX_VISIBLE_ENCOUNTERS) {
							gp.playSFX(Sound.S_MENU_1);
							playerScroll[nuzlockeSection]++;
						}
					} else { // invalid reasons
						if (gp.player.p.invalidReasons != null &&
								playerScroll[nuzlockeSection] < gp.player.p.invalidReasons.size() - MAX_VISIBLE_REASONS) {
							gp.playSFX(Sound.S_MENU_1);
							playerScroll[nuzlockeSection]++;
						}
					}
				}
				
				if (gp.keyH.leftPressed || gp.keyH.rightPressed) {
					gp.keyH.leftPressed = false;
					gp.keyH.rightPressed = false;
					gp.playSFX(Sound.S_MENU_1);
					nuzlockeSection = 1 - nuzlockeSection;
				}

				if (gp.keyH.wPressed || gp.keyH.sPressed || gp.keyH.dPressed) {
					gp.keyH.wPressed = false;
					gp.keyH.sPressed = false;
					gp.keyH.dPressed = false;
					gp.playSFX(Sound.S_MENU_CAN);
					subState = PLAYER_INFO;
					commandNum = 0;
				}
			}
		}

		ArrayList<ToolTip> toolTips = new ArrayList<>();
		if (subState == PLAYER_INFO) {
			toolTips.add(new ToolTip(gp, "Navigate", "/", true, gp.config.upKey, gp.config.downKey));
			toolTips.add(new ToolTip(gp, "Select", "", true, gp.config.wKey));
			toolTips.add(new ToolTip(gp, "Back", "/", true, gp.config.sKey, gp.config.dKey));
		} else if (subState == NUZLOCKE_INFO) {
			if (gp.player.p.nuzlockeEncounters != null && gp.player.p.nuzlockeEncounters.size() > MAX_VISIBLE_ENCOUNTERS) {
				toolTips.add(new ToolTip(gp, "Scroll", "/", true, gp.config.upKey, gp.config.downKey));
			}
			toolTips.add(new ToolTip(gp, "Switch", "/", true, gp.config.leftKey, gp.config.rightKey));
			toolTips.add(new ToolTip(gp, "Back", "/", true, gp.config.wKey, gp.config.sKey, gp.config.dKey));
		}

		if (gp.keyH.shiftPressed && !toolTips.isEmpty()) {
			drawToolTipBar(toolTips);
		}
	}

	private void drawPlayerInfo(int panelX, int panelY) {
		Player p = gp.player.p;
		int contentX = panelX + gp.tileSize * 3 / 4;
		int contentY = panelY + gp.tileSize;
		
		// === LEFT COLUMN ===
		int leftColX = contentX;
		int leftColY = contentY;
		
		// Player sprite
		BufferedImage playerSprite = gp.player.fight;
		if (playerSprite != null) {
			g2.drawImage(playerSprite, leftColX, leftColY, 128, 128, null);
		}
		
		// Champion medal on the sprite's top-right corner
		if (p.champion) {
			drawChampionIcon(leftColX - 6, leftColY - gp.tileSize / 2 + 6, 40);
		}
		
		// Player name below sprite
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 32F));
		String playerName = gp.player.getName();
		int nameX = getCenterAlignedTextX(playerName, leftColX + 64);
		drawOutlinedText(playerName, nameX, leftColY + 140, textColor, Color.BLACK);
		
		leftColX -= gp.tileSize / 4;
		leftColY += 180; // Move down past sprite and name
		
		// Money section
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		drawOutlinedText("Money", leftColX, leftColY, new Color(200, 200, 200), Color.BLACK);
		leftColY += gp.tileSize * 0.75;
		
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 32F));
		String moneyText = "$" + p.getMoney();
		drawOutlinedText(moneyText, leftColX + gp.tileSize / 4, leftColY, textColor, Color.BLACK);
		
		leftColY += gp.tileSize;
		
		// Coins section
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		drawOutlinedText("Coins", leftColX, leftColY, new Color(200, 200, 200), Color.BLACK);
		leftColY += gp.tileSize * 0.75;
		
		g2.drawImage(Item.COIN.getImage(), leftColX + gp.tileSize / 4, leftColY - gp.tileSize / 2, null);
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 32F));
		drawOutlinedText(String.valueOf(p.coins), leftColX + gp.tileSize / 4 + gp.tileSize / 2, leftColY, textColor, Color.BLACK);
		
		leftColY += gp.tileSize;
		
		// Difficulty section
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		drawOutlinedText("Difficulty", leftColX, leftColY, new Color(200, 200, 200), Color.BLACK);
		leftColY += gp.tileSize * 0.75;
		
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 28F));
		drawOutlinedText(Player.DIFFICULTIES[p.difficulty], leftColX + gp.tileSize / 4, leftColY, Player.DIFFICULTY_COLORS[p.difficulty], Color.BLACK);
		
		// Play time
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 20F));
		FontMetrics fm = g2.getFontMetrics();
		String ptLabel = "Play Time: ";
		String ptValue = Player.formatPlayTime(p.playTimeNanos);
		int ptY = (int) (leftColY + gp.tileSize * 0.75);
		drawOutlinedText(ptLabel, leftColX, ptY, new Color(200, 200, 200), Color.BLACK);
		drawOutlinedText(ptValue, leftColX + fm.stringWidth(ptLabel), ptY, textColor, Color.BLACK);
		
		// === RIGHT COLUMN ===
		int rightColX = (int) (contentX + gp.tileSize * 3.75);
		int rightColY = contentY + gp.tileSize;
		
		// Badge display box
		int badgeBoxX = rightColX;
		int badgeBoxWidth = (int)(gp.tileSize * 4.5);
		
		// Badges section with box
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 28F));
		String badgesTitle = "Badges: " + p.badges + "/8";
		drawOutlinedText(badgesTitle, getCenterAlignedTextX(badgesTitle, badgeBoxX + badgeBoxWidth / 2), rightColY, textColor, Color.BLACK);
		
		rightColY += gp.tileSize * 0.75;
		
		int badgeBoxY = rightColY - gp.tileSize / 4;
		int badgeBoxHeight = (int)(gp.tileSize * 2.25);
		
		drawBadgesWindow(badgeBoxX, badgeBoxY, badgeBoxWidth, badgeBoxHeight, p, gp, true);
		
		rightColY += badgeBoxHeight + gp.tileSize / 4;
		
		// Nuzlocke info section (if applicable)
		if (p.nuzlocke) {
			// Nuzlocke mode indicator
			int nuzBoxX = rightColX - gp.tileSize / 4;
			int nuzBoxY = rightColY;
			int nuzBoxWidth = gp.tileSize * 5;
			int nuzBoxHeight = (int)(gp.tileSize * 2.5);
			
			drawPanelWithBorder(nuzBoxX, nuzBoxY, nuzBoxWidth, nuzBoxHeight, 70, 
				new Color(255, 100, 100));
			
			g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
			String nuzTitle = "Nuzlocke Mode";
			int nuzTitleX = getCenterAlignedTextX(nuzTitle, nuzBoxX + nuzBoxWidth / 2);
			drawOutlinedText(nuzTitle, nuzTitleX, nuzBoxY + gp.tileSize / 2, 
				new Color(255, 100, 100), Color.BLACK);
			
			// Level cap info
			int levelCap = Trainer.getLevelCap(p.badges, p);
			String capText = "Level Cap: " + levelCap;
			g2.setFont(g2.getFont().deriveFont(Font.BOLD, 28F));
			int capX = getCenterAlignedTextX(capText, nuzBoxX + nuzBoxWidth / 2);
			drawOutlinedText(capText, capX, nuzBoxY + gp.tileSize, textColor, Color.BLACK);
			
			// Bonus info (if any)
			if (p.levelCapBonus > 0) {
				String bonusText = "(+" + p.levelCapBonus + " bonus)";
				g2.setFont(g2.getFont().deriveFont(Font.ITALIC, 18F));
				int bonusX = getCenterAlignedTextX(bonusText, nuzBoxX + nuzBoxWidth / 2);
				drawOutlinedText(bonusText, bonusX, nuzBoxY + gp.tileSize * 11 / 8, 
					new Color(120, 120, 120), Color.BLACK);
			}
			
			// Status indicators
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
			int statusY = nuzBoxY + gp.tileSize * 2;
			String statusText = (p.nuzlockeStarted ? "\u2611 Started" : "\u00d7 Not Started") + 
							   "  |  " + 
							   (p.isValidNuzlocke ? "\u2611 Valid" : "\u00d7 Invalid");
			Color statusColor = p.isValidNuzlocke ? new Color(150, 255, 150) : new Color(255, 150, 150);
			int statusX = getCenterAlignedTextX(statusText, nuzBoxX + nuzBoxWidth / 2);
			drawOutlinedText(statusText, statusX, statusY, statusColor, Color.BLACK);
			
			rightColY += nuzBoxHeight + gp.tileSize;
			
			// Nuzlocke Info Button
			int buttonWidth = gp.tileSize * 4;
			int buttonHeight = (int)(gp.tileSize * 0.75);
			int buttonX = nuzBoxX + gp.tileSize / 2;
			int buttonY = rightColY - gp.tileSize / 2;
			
			boolean selected = commandNum == 0;
			if (selected) {
				drawPanelWithBorder(buttonX, buttonY, buttonWidth, buttonHeight, 
					backgroundOpacity + 50, textColor);
			} else {
				drawPanelWithBorder(buttonX, buttonY, buttonWidth, buttonHeight, 
					backgroundOpacity - 30, new Color(100, 100, 100));
			}
			
			g2.setFont(g2.getFont().deriveFont(Font.BOLD, 20F));
			String buttonText = "View Nuzlocke Info";
			int textX = getCenterAlignedTextX(buttonText, buttonX + buttonWidth / 2);
			int textY = buttonY + (int)(gp.tileSize * 0.55);
			drawOutlinedText(buttonText, textX, textY, 
				selected ? textColor : new Color(200, 200, 200), Color.BLACK);
			
			rightColY += gp.tileSize;
		}
		
		// Quality of Life items setting (nuzlocke always has it on)
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 20F));
		fm = g2.getFontMetrics();
		String qolLabel = "Quality of Life: ";
		boolean qolOn = p.nuzlocke || p.qolItems;
		int qolX = (int) (rightColX + gp.tileSize * 2.2);
		drawOutlinedText(qolLabel, qolX, ptY, new Color(200, 200, 200), Color.BLACK);
		drawOutlinedText(qolOn ? "On" : "Off", qolX + fm.stringWidth(qolLabel), ptY, qolOn ? new Color(100, 255, 100) : new Color(255, 100, 100), Color.BLACK);
		
		// === BOTTOM BUTTONS (Centered) ===
		int buttonsY = panelY + gp.tileSize * 10;
		int buttonWidth = gp.tileSize * 4;
		int buttonHeight = (int)(gp.tileSize * 0.75);
		int buttonGap = gp.tileSize / 2;
		int totalButtonsWidth = buttonWidth * 2 + buttonGap;
		int buttonsStartX = panelX + (gp.tileSize * 10 - totalButtonsWidth) / 2;
		
		// Cheat Code Button
		int cheatButtonX = buttonsStartX;
		int cheatButtonY = buttonsY;
		
		boolean cheatSelected = p.nuzlocke ? commandNum == 1 : commandNum == 0;
		if (cheatSelected) {
			drawPanelWithBorder(cheatButtonX, cheatButtonY, buttonWidth, buttonHeight, backgroundOpacity + 50, textColor);
		} else {
			drawPanelWithBorder(cheatButtonX, cheatButtonY, buttonWidth, buttonHeight, backgroundOpacity - 30, new Color(100, 100, 100));
		}
		
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 22F));
		String cheatText = "Enter Cheat Code";
		int cheatTextX = getCenterAlignedTextX(cheatText, cheatButtonX + buttonWidth / 2);
		int cheatTextY = cheatButtonY + (int)(gp.tileSize * 0.55);
		drawOutlinedText(cheatText, cheatTextX, cheatTextY, 
			cheatSelected ? textColor : new Color(200, 200, 200), Color.BLACK);
		
		// Back Button
		int backButtonX = buttonsStartX + buttonWidth + buttonGap;
		int backButtonY = buttonsY;
		
		boolean backSelected = p.nuzlocke ? commandNum == 2 : commandNum == 1;
		if (backSelected) {
			drawPanelWithBorder(backButtonX, backButtonY, buttonWidth, buttonHeight, backgroundOpacity + 50, textColor);
		} else {
			drawPanelWithBorder(backButtonX, backButtonY, buttonWidth, buttonHeight, backgroundOpacity - 30, new Color(100, 100, 100));
		}
		
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		String backText = "Back";
		int backTextX = getCenterAlignedTextX(backText, backButtonX + buttonWidth / 2);
		int backTextY = backButtonY + (int)(gp.tileSize * 0.55);
		drawOutlinedText(backText, backTextX, backTextY, 
			backSelected ? textColor : new Color(200, 200, 200), Color.BLACK);
	}

	private void drawNuzlockeInfo(int panelX, int panelY, int panelWidth, int panelHeight, int MAX_VISIBLE_ENCOUNTERS, int MAX_VISIBLE_REASONS) {
		Player p = gp.player.p;
		int contentX = panelX + gp.tileSize / 2;
		int contentY = panelY + (int)(gp.tileSize * 1.75);
		int startY = contentY;

		// status title
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		drawOutlinedText("Status:", contentX, contentY, textColor, Color.BLACK);
		contentY += (int)(gp.tileSize * 0.75);

		g2.setFont(g2.getFont().deriveFont(20F));
		int labelX = contentX + gp.tileSize / 4;

		drawOutlinedText("Started: " + (p.nuzlockeStarted ? "Yes" : "No"), labelX, contentY, new Color(200, 200, 200), Color.BLACK);
		contentY += (int)(gp.tileSize * 0.6);

		Color validColor = p.isValidNuzlocke ? new Color(100, 255, 100) : new Color(255, 100, 100);
		drawOutlinedText("Valid: " + (p.isValidNuzlocke ? "Yes" : "No"), labelX, contentY, validColor, Color.BLACK);
		contentY += (int)(gp.tileSize * 0.6);
		
		String[] shinyLabels = {"Off", "Extra Catch", "Replacement"};
		int shinyMode = Math.max(0, Math.min(p.shinyClause, shinyLabels.length - 1));
		drawOutlinedText("Shiny: " + shinyLabels[shinyMode], labelX, contentY, new Color(200, 200, 200), Color.BLACK);
		contentY += (int)(gp.tileSize * 0.4);

		// settings
		int settingsX = contentX + gp.tileSize * 3;
		labelX = settingsX + gp.tileSize / 4;
		contentY = startY;
		
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		drawOutlinedText("Settings:", settingsX, contentY, textColor, Color.BLACK);
		contentY += (int)(gp.tileSize * 0.75);
		
		g2.setFont(g2.getFont().deriveFont(20F));
		int rowH = (int)(gp.tileSize * 0.6);
		Color mainColor = new Color(200, 200, 200);
		Color subColor = new Color(180, 180, 180);
		
		drawOutlinedText("Ban Shedinja: " + (p.banShedinja ? "Yes" : "No"), labelX, contentY, mainColor, Color.BLACK);
		contentY += rowH;
		
		// Ban Baton Pass, with its sub-setting on the same row
		String batonText = "Ban Baton Pass: " + (p.banBatonPass ? "Yes" : "No");
		drawOutlinedText(batonText, labelX, contentY, mainColor, Color.BLACK);
		if (p.banBatonPass) {
			g2.setFont(g2.getFont().deriveFont(16F));
			drawOutlinedText("\u2022 Dry Pass: " + (p.allowDryPass ? "Yes" : "No"), (int) (labelX + gp.tileSize * 3.5), contentY - 1, subColor, Color.BLACK);
			g2.setFont(g2.getFont().deriveFont(20F));
		}
		contentY += rowH;
		
		// Allow Revives, with its sub-setting on the same row
		String revivesText = "Allow Revives: " + (p.allowRevives ? "Yes" : "No");
		drawOutlinedText(revivesText, labelX, contentY, mainColor, Color.BLACK);
		if (p.allowRevives) {
			g2.setFont(g2.getFont().deriveFont(16F));
			drawOutlinedText("\u2022 Buyable: " + (p.buyableRevives ? "Yes" : "No"), (int) (labelX + gp.tileSize * 3.5), contentY - 1, subColor, Color.BLACK);
			g2.setFont(g2.getFont().deriveFont(20F));
		}
		contentY += rowH;
		
		drawOutlinedText("Level Cap Bonus: +" + p.levelCapBonus, labelX, contentY, mainColor, Color.BLACK);
		
		contentY = startY + (int) (gp.tileSize * 2.75);

		// encounters
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		drawOutlinedText("Encounters (" + p.nuzlockeEncounters.size() + "):", contentX, contentY, textColor, Color.BLACK);
		contentY += gp.tileSize / 4;

		int scrollableX = contentX;
		int scrollableY = contentY + 2;
		int scrollableWidth = panelWidth - gp.tileSize;
		int scrollableHeight = gp.tileSize * 2 + 4;

		drawPanelWithBorder(scrollableX, scrollableY, scrollableWidth, scrollableHeight, 50, nuzlockeSection == 0 ? new Color(87, 230, 255) : new Color(100, 100, 100));

		g2.setClip(scrollableX, scrollableY + 2, scrollableWidth, scrollableHeight - 4);

		int encounterY = scrollableY + gp.tileSize / 3 - (playerScroll[0] * (gp.tileSize / 3));
		g2.setFont(g2.getFont().deriveFont(18F));

		for (int i = 0; i < p.nuzlockeEncounters.size(); i++) {
			String encounter = p.nuzlockeEncounters.get(i);
			Color encounterColor = (i >= playerScroll[0] && i < playerScroll[0] + MAX_VISIBLE_ENCOUNTERS) ? new Color(200, 200, 200) : new Color(120, 120, 120);
			drawOutlinedText((i+1) + ") " + encounter, scrollableX + gp.tileSize / 4, encounterY, encounterColor, Color.BLACK);
			encounterY += gp.tileSize / 3;
		}

		g2.setClip(null);

		// scrollbar
		if (p.nuzlockeEncounters.size() > MAX_VISIBLE_ENCOUNTERS) {
			int scrollbarX = scrollableX + scrollableWidth - 12;
			int scrollbarY = scrollableY + 4;
			int scrollbarWidth = 8;
			int scrollbarHeight = scrollableHeight - 8;

			g2.setColor(new Color(60, 60, 60));
			g2.fillRect(scrollbarX, scrollbarY, scrollbarWidth, scrollbarHeight);

			float thumbHeight = scrollbarHeight * ((float)MAX_VISIBLE_ENCOUNTERS / p.nuzlockeEncounters.size());
			float maxScroll = p.nuzlockeEncounters.size() - MAX_VISIBLE_ENCOUNTERS;
			float thumbY = scrollbarY + (scrollbarHeight - thumbHeight) * (playerScroll[0] / maxScroll);

			g2.setColor(textColor);
			g2.fillRect(scrollbarX, (int)thumbY, scrollbarWidth, (int)thumbHeight);
		}
		
		contentY += gp.tileSize * 2.75;
		
		// invalid reasons
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		drawOutlinedText("Invalid Reasons:", contentX, contentY, new Color(255, 100, 100), Color.BLACK);
		contentY += gp.tileSize / 4;

		scrollableX = contentX;
		scrollableY = contentY + 2;
		scrollableWidth = panelWidth - gp.tileSize;
		scrollableHeight = (int)(gp.tileSize * 1.5) + 4;

		drawPanelWithBorder(scrollableX, scrollableY, scrollableWidth, scrollableHeight, 50, nuzlockeSection == 1 ? new Color(87, 230, 255) : new Color(100, 100, 100));

		g2.setClip(scrollableX, scrollableY + 2, scrollableWidth, scrollableHeight - 4);

		int reasonY = scrollableY + gp.tileSize / 3 - (playerScroll[1] * (gp.tileSize / 3));
		g2.setFont(g2.getFont().deriveFont(16F));

		for (String reason : p.invalidReasons) {
			drawOutlinedText("• " + reason, scrollableX + gp.tileSize / 4, reasonY, new Color(255, 150, 150), Color.BLACK);
			reasonY += gp.tileSize / 3;
		}

		g2.setClip(null);
		
		// scrollbar
		if (p.invalidReasons.size() > MAX_VISIBLE_REASONS) {
			int scrollbarX = scrollableX + scrollableWidth - 12;
			int scrollbarY = scrollableY + 4;
			int scrollbarWidth = 8;
			int scrollbarHeight = scrollableHeight - 8;

			g2.setColor(new Color(60, 60, 60));
			g2.fillRect(scrollbarX, scrollbarY, scrollbarWidth, scrollbarHeight);

			float thumbHeight = scrollbarHeight * ((float)MAX_VISIBLE_REASONS / p.invalidReasons.size());
			float maxScroll = p.invalidReasons.size() - MAX_VISIBLE_REASONS;
			float thumbY = scrollbarY + (scrollbarHeight - thumbHeight) * (playerScroll[1] / maxScroll);

			g2.setColor(textColor);
			g2.fillRect(scrollbarX, (int)thumbY, scrollbarWidth, (int)thumbHeight);
		}

		// back
		int buttonWidth = gp.tileSize * 3;
		int buttonHeight = (int)(gp.tileSize * 0.75);
		int buttonX = panelX + panelWidth - buttonWidth - gp.tileSize / 2;
		int buttonY = panelY + panelHeight - buttonHeight - gp.tileSize / 2;

		boolean selected = commandNum == 0;
		if (selected) {
			drawPanelWithBorder(buttonX, buttonY, buttonWidth, buttonHeight, backgroundOpacity + 50, textColor);
		} else {
			drawPanelWithBorder(buttonX, buttonY, buttonWidth, buttonHeight, backgroundOpacity - 30, new Color(100, 100, 100));
		}

		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
		String buttonText = "Back";
		int textX = getCenterAlignedTextX(buttonText, buttonX + buttonWidth / 2);
		int textY = buttonY + (int)(gp.tileSize * 0.55);
		drawOutlinedText(buttonText, textX, textY, selected ? textColor : new Color(200, 200, 200), Color.BLACK);
	}

	private void showCheatCodeDialog() {
		UI ui = this;
		cheatCodeDialog = new TextInputDialog(gp, "Cheat Code", "", "Enter cheat code", 50, textColor);

		cheatCodeDialog.show(new TextInputDialog.InputCallback() {
			@Override
			public void onConfirm(String code) {
				gp.player.runCode(code, ui);
				cheatCodeDialog = null;
			}

			@Override
			public void onCancel() {
				cheatCodeDialog = null;
			}
		});
	}
	
	public void drawSettings() {
		super.drawSettings();
		
		if (settingsState == 0) {
			if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMessage) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.playSFX(Sound.S_MENU_CAN);
				commandNum = 0;
				settingsState = 0;
				subState = 0;
			}
		} else if (settingsState == 1) {
			if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMessage) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.playSFX(Sound.S_MENU_CAN);
				boolean changed = gp.config.setKeys();
				settingsState = 0;
				commandNum = 0;
				if (changed) showMessage("Keybinds successfully updated!");
			}
		} else if (settingsState == 2) {
			if ((gp.keyH.sPressed || gp.keyH.dPressed) && !showMessage) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.playSFX(Sound.S_MENU_CAN);
				settingsState = 0;
				commandNum = 0;
			}
		}
	}
	
	private void exitToMainMenu() {
		currentDialogue = "Are you sure you would like to exit?\nAny unsaved progress will be lost!";
		drawDialogueScreen(true);
		
		int x = gp.tileSize * 11;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Yes", x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				// end log for current save in case 
				Print.endSave();
				gp.titleScreen.previewCache.remove(gp.player.currentSave);
				gp.titleScreen.previewPlayer = null;
				gp.titleScreen.loadSaveFiles();
				gp.titleScreen.menuState = TitleScreen.MAIN_MENU;
				gp.titleScreen.menuNum = TitleScreen.MAIN_CONTINUE;
				gp.titleScreen.newGameMenuNum = TitleScreen.NG_SAVE_NAME;
				gp.titleScreen.docOptions = new boolean[8];
				gp.titleScreen.masterExcel = false;
				gp.player = new PlayerCharacter(gp);
				Xhenos.window.setTitle(Xhenos.gameTitle);
				gp.setGameState(GamePanel.TITLE_STATE);
				menuNum = 0;
				subState = 0;
				commandNum = 0;
			}
		}
		y += gp.tileSize;
		g2.drawString("No", x, y);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 0;
				commandNum = 0;
			}
		}
		
		if (!showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				subState = 0;
				commandNum = 0;
			}
			
			if (gp.keyH.upPressed || gp.keyH.downPressed) {
				gp.keyH.upPressed = false;
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}
	
	private int indexOf(int[] array, int target) {
		for (int i = 0; i < array.length; i++) {
			if (array[i] == target) {
				return i;
			}
		}
		return -1;
	}

	private void drawItemOptions() {
		int x = gp.tileSize * 12;
		int y = (int) (gp.tileSize * 2.5);
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 3.5);
		
		drawSubWindow(x, y, width, height, 255);
		
		x += gp.tileSize;
		y += gp.tileSize;
		
		Bag.Entry entryItem = currentItems.get(bagNum[currentPocket - 1]);
		
		String option1 = currentPocket == Item.BERRY || currentPocket == Item.HELD_ITEM ? "Give" : "Use";
		if (!entryItem.getItem().isUsable()) g2.setColor(Color.GRAY);
		g2.drawString(option1, x, y);
		g2.setColor(Color.WHITE);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				currentItem = entryItem.getItem();
				useItem(currentItem, false);
			}
		}
		y += gp.tileSize;
		String option2 = currentPocket == Item.TMS ? "Info" : currentPocket == Item.KEY_ITEM ? "Reg" : "Sell";
		boolean isSellable = currentPocket == Item.KEY_ITEM ? entryItem.getItem().isUsable() : entryItem.getItem().isSellable(entryItem.getCount());
		if (!isSellable) g2.setColor(Color.GRAY);
		g2.drawString(option2, x, y);
		g2.setColor(Color.WHITE);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (!isSellable) {
					// do nothing
				} else {
					if (currentPocket == Item.KEY_ITEM) {
						bagState = 5;
						commandNum = 0;
					} else {
						bagState = currentPocket == Item.TMS ? 3 : 2;
					}
				}
			}
		}
		y += gp.tileSize;
		g2.drawString("Back", x, y);
		if (commandNum == 2) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				bagState = 0;
				commandNum = 0;
			}
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			if (commandNum > 0) {
				commandNum--;
			}
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			if (commandNum < 2) {
				commandNum++;
			}
		}
	}
	
	private void drawSellOptions() {
		int x = gp.tileSize * 12;
		int y = (int) (gp.tileSize * 1.5);
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 3.5);
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize * 1.25;
		y += gp.tileSize * 2;
		g2.drawString(sellAmt + "", x, y);
		
		int y2 = y += gp.tileSize / 4;
		int width2 = gp.tileSize / 2;
		int height2 = gp.tileSize / 2;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2, y2, y2 + height2}, 3);
		
		y2 = y -= gp.tileSize * 1.5;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		
		x -= gp.tileSize;
		y += gp.tileSize * 2.5;
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.drawString("+$" + currentItems.get(bagNum[currentPocket - 1]).getItem().getSell() * sellAmt, x, y);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			showMessage("Sold " + sellAmt + " " + currentItems.get(bagNum[currentPocket - 1]).getItem().toString() + " for $" + sellAmt * currentItems.get(bagNum[currentPocket - 1]).getItem().getSell());
			gp.player.p.sellItem(currentItems.get(bagNum[currentPocket - 1]).getItem(), sellAmt);
			currentItems = gp.player.p.getItems(currentPocket);
			bagState = 0;
			commandNum = 0;
			sellAmt = 1;
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			sellAmt++;
			if (sellAmt > currentItems.get(bagNum[currentPocket - 1]).getMaxSell()) sellAmt = 1;
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			sellAmt--;
			if (sellAmt < 1) sellAmt = currentItems.get(bagNum[currentPocket - 1]).getMaxSell();
		}
		if (gp.keyH.leftPressed) {
			gp.keyH.leftPressed = false;
			int max = currentItems.get(bagNum[currentPocket - 1]).getMaxSell();
			sellAmt -= max > 10 ? 10 : 1;
			if (sellAmt < 1) sellAmt += max;
		}
		if (gp.keyH.rightPressed) {
			gp.keyH.rightPressed = false;
			int max = currentItems.get(bagNum[currentPocket - 1]).getMaxSell();
			sellAmt += max > 10 ? 10 : 1;
			if (sellAmt > max) sellAmt -= max;
		}
	}
	
	private void drawSortOptions() {
		SortType[] sortOptions = SortType.getSortOptions(currentPocket);
		int sortChoices = sortOptions.length;
		
		int x = gp.tileSize * 6;
		int y = (int) (gp.tileSize * 2.5);
		int width = (int) (gp.tileSize * 9.25);
		int height = (int) (gp.tileSize * 2 + (sortChoices * (gp.tileSize * 0.75)));
		drawSubWindow(x, y, width, height, 255);
		
		int centerX = x + (width/2);
		y += gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(32F));
		
		String title = "Sort Pocket?";
		g2.drawString(title, getCenterAlignedTextX(title, centerX), y);
		
		y += gp.tileSize / 4;
		g2.drawLine(x + gp.tileSize, y, x + width - gp.tileSize, y);
		
		y += gp.tileSize * 0.75;
		g2.setFont(g2.getFont().deriveFont(24F));
		
		for (int i = 0; i < sortChoices; i++) {
			SortType option = sortOptions[i];
			g2.drawString(option.getLabel(), getCenterAlignedTextX(option.getLabel(), centerX), y);
			if (i == commandNum) {
				g2.drawString(">", x + gp.tileSize, y - 2);
				g2.drawString("<", x + width - gp.tileSize, y - 2);
			}
			y += gp.tileSize * 0.75;
		}
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (sortOptions[commandNum] != SortType.BACK) {
				gp.player.p.bag.sortPocket(currentPocket, sortOptions[commandNum]);
				currentItems = gp.player.p.getItems(currentPocket);
			}
			selectedBagNum = -1;
			commandNum = 0;
			bagState = 0;
		}
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			if (commandNum > 0) {
				commandNum--;
			}
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			if (commandNum < SortType.getMaxSortOptions(currentPocket) - 1) {
				commandNum++;
			}
		}
	}
	
	private void drawRegisterMenu(int x, int y, int width) {
		int height = (int) (gp.tileSize * 7.5);
		drawSubWindow(x, y, width, height, 255);
		
		x += gp.tileSize / 2;
		y += gp.tileSize * 0.75;
		
		g2.setFont(g2.getFont().deriveFont(28F));
		g2.drawString("Register to:", x, y);
		
		y += gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(24F));
		
		Item item = currentItems.get(bagNum[currentPocket - 1]).getItem();
		ArrayList<ToolTip> keys = new ArrayList<>();
		
		for (int i = 0; i < Player.MAX_HOTKEYS; i++) {
			g2.setColor(Color.WHITE);
			
			Item registered = gp.player.p.getRegisteredItem(i);
			FontMetrics fontMetrics = g2.getFontMetrics();
			String registeredText = registered == null ? "(Empty)" : truncateText(registered.toString(), gp.tileSize * 2, fontMetrics);
			ToolTip toolTip = new ToolTip(gp, registered == null ? "(Empty)" : registeredText, "", true, gp.config.hotkey1 + i);
			keys.add(toolTip);
			
			if (commandNum == i) {
				g2.setColor(gp.player.p.getHotkeyColor(i));
			}
			
			g2.drawString(toolTip.toString(), x, y);
			
			y += gp.tileSize;
		}
		
		y += gp.tileSize / 4;
		g2.setColor(Color.WHITE);
		if (commandNum == Player.MAX_HOTKEYS) {
			g2.setColor(gp.player.p.getHotkeyColor(commandNum));
		}
		g2.drawString("Cancel", x, y);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (commandNum < Player.MAX_HOTKEYS) {
				if (gp.player.p.getRegisteredItem(commandNum) == item) {
					gp.player.p.unregisterItem(commandNum);
					showMessage(item.toString() + " was unregistered from " + keys.get(commandNum).key + ".");
				} else {
					gp.player.p.registerItem(item, commandNum);
					showMessage(item.toString() + " was registered to " + keys.get(commandNum).key + "!");
				}
			}
			commandNum = 0;
			bagState = 0;
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			commandNum--;
			if (commandNum < 0) commandNum = Player.MAX_HOTKEYS;
		}
		
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			commandNum++;
			if (commandNum > Player.MAX_HOTKEYS) commandNum = 0;
		}
	}
	
	private void drawCoinState() {
		final int coinWorth = 10;
		currentDialogue = "You have: " + gp.player.p.coins + " coins\nThe exchange rate is: 1 coin for $" + coinWorth;
		
		drawDialogueScreen(true);
		
		int x = gp.tileSize * 12;
		int y = (int) (gp.tileSize * 4.5);
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 3.5);
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize * 1.5;
		y += gp.tileSize * 2;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString(sellAmt + "", getCenterAlignedTextX(sellAmt + "", x), y);
		
		x -= gp.tileSize / 4;
		int y2 = y += gp.tileSize / 4;
		int width2 = gp.tileSize / 2;
		int height2 = gp.tileSize / 2;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2, y2, y2 + height2}, 3);
		
		y2 = y -= gp.tileSize * 1.5;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		
		x -= gp.tileSize;
		y += gp.tileSize * 2.5;
		g2.setFont(g2.getFont().deriveFont(24F));
		
		final int money = coinWorth * sellAmt;
		
		g2.drawString("+$" + money, x, y);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			gp.gameState = GamePanel.PLAY_STATE;
			if (sellAmt > 0) {
				showMessage("Cashed in " + sellAmt + " coins for $" + money + "!");
				gp.player.p.coins -= sellAmt;
				gp.player.p.setMoney(gp.player.p.getMoney() + money);
				sellAmt = 0;
			} else {
				showMessage("Come back soon!");
			}
		}
		if (!showMessage) {
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				sellAmt = 1;
			}
			
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				sellAmt++;
				if (sellAmt > gp.player.p.getMaxCoins()) sellAmt = 0;
			}
			
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				sellAmt--;
				if (sellAmt < 0) sellAmt = gp.player.p.getMaxCoins();
			}
			
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				int max = gp.player.p.getMaxCoins();
				sellAmt -= max > 10 ? 10 : 1;
				if (sellAmt < 0) sellAmt += max;
			}
			
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				int max = gp.player.p.getMaxCoins();
				sellAmt += max > 10 ? 10 : 1;
				if (sellAmt > max) sellAmt -= max;
			}
		}
	}
	
	public void drawTransition() {
		counter++;
		Color base = currentTask != null && currentTask.color != null ? currentTask.color : Color.BLACK;
		g2.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),counter*5));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		
		if (counter == 50) {
			counter = 0;
			int prevMap = gp.currentMap;
			if (currentTask != null && currentTask.type == Task.TELEPORT) {
				gp.gameState = GamePanel.TASK_STATE;
				gp.currentMap = currentTask.counter;
				gp.player.worldX = gp.tileSize * currentTask.start;
				gp.player.worldY = gp.tileSize * currentTask.finish;
				//gp.player.worldY -= gp.tileSize / 4;
				gp.player.spriteNum = 1;
				gp.eHandler.previousEventX = gp.player.worldX;
				gp.eHandler.previousEventY = gp.player.worldY;
				gp.player.p.currentMap = currentTask.counter;
				gp.eHandler.canTouchEvent = !currentTask.wipe;
				currentTask = null;
			} else {				
				gp.currentMap = gp.eHandler.tempMap;
				gp.player.worldX = (int) (gp.tileSize * gp.eHandler.tempCol);
				gp.player.worldY = (int) (gp.tileSize * gp.eHandler.tempRow);
				gp.player.worldY -= gp.tileSize / 4;
				gp.eHandler.previousEventX = gp.player.worldX;
				gp.eHandler.previousEventY = gp.player.worldY;
				gp.player.p.currentMap = gp.eHandler.tempMap;
				gp.eHandler.canTouchEvent = !gp.eHandler.tempCooldown;
				
			}
			if (gp.eHandler.tempDirection > 0) {
				gp.setTaskState();
				Task.addTask(Task.TURN, gp.player, "", gp.eHandler.tempDirection);
				gp.eHandler.tempDirection = -1;
			}
			warpPlayer(prevMap, gp.currentMap);
		}
	}
	
	private void warpPlayer(int prevMap, int newMap) {
		gp.player.spriteNum = 1;
		gp.offsetX = 0;
		gp.offsetY = 0;
		drawFlash = false;
		flashColor = null;
		gp.player.p.surf = false;
		gp.player.p.lavasurf = false;
		
		gp.aSetter.updateNPC(newMap);
		if (prevMap != newMap) gp.aSetter.resetNPCDirection(newMap);
		gp.aSetter.setInteractiveTile(newMap);
		
		String currentMap = PlayerCharacter.currentMapName;
		PMap.getLoc(newMap, (int) Math.round(gp.player.worldX * 1.0 / 48), (int) Math.round(gp.player.worldY * 1.0 / 48));
		Xhenos.window.setTitle(Xhenos.gameTitle + " - " + PlayerCharacter.currentMapName);
		if (!currentMap.equals(PlayerCharacter.currentMapName)) {
			showAreaName();
			gp.player.p.checkSummon(gp, newMap);
		}
		
		if (tasks.isEmpty()) {
			gp.gameState = GamePanel.PLAY_STATE;
		} else {
			gp.gameState = GamePanel.TASK_STATE;
		}
	}
	
	private void drawBattleStartTransition(boolean sim) {
		int width = gp.tileSize * 2;
		int height = gp.tileSize * 2;
		counter++;
		Graphics2D transitionGraphics = transitionBuffer.createGraphics();
		transitionGraphics.setColor(Color.BLACK);
		transitionGraphics.fillRect(btX, btY, width, height);
		transitionGraphics.dispose();

		g2.drawImage(transitionBuffer, 0, 0, null);

		btX += width;
		if (btX >= gp.screenWidth) {
			btX = 0;
			btY += height;
			if (btY >= gp.screenHeight) {
				btY = 0;
				counter = 0;
				showArea = false;
				gp.battleUI.commandNum = 0;
				if (sim) {
					gp.simBattleUI.subState = SimBattleUI.STARTING_STATE;
					gp.gameState = GamePanel.SIM_BATTLE_STATE;
				} else {
					if (!gp.battleUI.foe.trainerOwned() || gp.battleUI.staticID >= 0) {
						gp.battleUI.setupBalls();
					}
					gp.battleUI.subState = BattleUI.STARTING_STATE;
					gp.gameState = GamePanel.BATTLE_STATE;
				}
			}
		}
	}
	
	public void drawNurseScreen() {
		drawDialogueScreen(true);
		
		int x = gp.tileSize * 11;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Yes", x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				showMessage("Your Pokemon were restored\nto full health!");
				gp.player.p.heal();
				subState = 0;
				commandNum = 0;
			}
		}
		y += gp.tileSize;
		g2.drawString("No", x, y);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				showMessage("Come again soon!");
				subState = 0;
				commandNum = 0;
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
		
		gp.keyH.wPressed = false;
		
		if (!showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				subState = 0;
				commandNum = 0;
			}
			if (gp.keyH.upPressed || gp.keyH.downPressed) {
				gp.keyH.upPressed = false;
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
		}
	}
	
	public void drawShopScreen() {
		switch(subState) {
		case 0: shopSelect(); break;
		case 1: shopBuy(); break;
		}
		gp.keyH.wPressed = false;
	}
	
	public void shopSelect() {
		drawDialogueScreen(true);
		
		int x = gp.tileSize * 11;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Buy", x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 1;
			}
		}
		y += gp.tileSize;
		g2.drawString("Exit", x, y);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				showMessage("Come again soon!");
				subState = 0;
				commandNum = 0;
			}
		}
		
		if (!showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				subState = 0;
				commandNum = 0;
				slotRow = 0;
				slotCol = 0;
			}
			if (gp.keyH.upPressed || gp.keyH.downPressed) {
				gp.keyH.upPressed = false;
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}
	
	public void shopBuy() {
		drawInventory(npc.inventory, ITEMS);
		
		if (!showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				if (premier > 0) {
					gp.setTaskState();
					Task.addTask(Task.TEXT, "Thanks for being a loyal customer! Here, this is on us!");
					String itemName = premier > 1 ? "s" : "";
					Task t = Task.addTask(Task.ITEM, "You got " + premier + " " + Item.PREMIER_BALL.toString() + itemName + "!", premier);
					t.item = Item.PREMIER_BALL;
					premier = 0;
				}
				subState = 0;
				currentDialogue = npc.dialogues[0];
			}
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				if (slotRow > 0) {
					slotRow--;
				}
			}
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				if (slotRow < MAX_SHOP_ROW) {
					slotRow++;
				}
			}
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				if (slotCol > 0) {
					slotCol--;
				}
			}
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				if (slotCol < MAX_SHOP_COL - 1) {
					slotCol++;
				}
			}
		}
	}
	
	private void drawInventory(ArrayList<?> inventory, int type) {
		int x = (int) (gp.tileSize * 1.5);
		int y = gp.tileSize;
		int width = (int) (gp.tileSize * 12.75) + 5;
		int height = gp.tileSize * 6;
		
		boolean items = type == ITEMS;
		boolean prize = type >= 1 && type <= 3;
		
		drawSubWindow(x, y, width, height);
		
		final int slotXstart = x + 20;
		final int slotYstart = y + 20;
		int slotX = slotXstart;
		int slotY = slotYstart;
		int slotSize = gp.tileSize + 5;
		
		for (int i = 0; i < inventory.size(); i++) {
			@SuppressWarnings("unchecked")
			Item item = items ? (Item) inventory.get(i) : prize ? ((Pair<Item, Integer>) inventory.get(i)).getFirst() : null;
			
			g2.drawImage(item.getImage2(), slotX, slotY, null);
			
			slotX += slotSize;
			
			if ((i + 1) % MAX_SHOP_COL == 0) {
				slotX = slotXstart;
				slotY += slotSize;
			}
		}
		
		int cursorX = slotXstart + (slotSize * slotCol);
		int cursorY = slotYstart + (slotSize * slotRow);
		int cursorWidth = gp.tileSize;
		int cursorHeight = gp.tileSize;
		
		g2.setColor(Color.WHITE);
		g2.setStroke(new BasicStroke(3));
		g2.drawRoundRect(cursorX, cursorY, cursorWidth, cursorHeight, 10, 10);
		
		int dFrameX = x;
		int dFrameY = y + height;
		int dFrameWidth = width;
		int dFrameHeight = (int) (gp.tileSize * 3.5);
		
		int textX = dFrameX + 20;
		int textY = (int) (dFrameY + gp.tileSize * 0.8);
		g2.setFont(g2.getFont().deriveFont(32F));
		
		int itemIndex = getItemIndexOnSlot(MAX_SHOP_COL);
		
		if (itemIndex < inventory.size()) {
			@SuppressWarnings("unchecked")
			Item current = items ? (Item) inventory.get(itemIndex) : prize ? ((Pair<Item, Integer>) inventory.get(itemIndex)).getFirst() : null;
			drawSubWindow(dFrameX,dFrameY,dFrameWidth,dFrameHeight);
			g2.drawString(current.toString(), textX, textY);
			
			String price = "";
			if (items) {
				price = "$" + current.getCost();
			} else if (prize) {
				@SuppressWarnings("unchecked")
				Pair<Item, Integer> pair = (Pair<Item, Integer>) inventory.get(itemIndex);
				String currency = type == 1 ? " Coins" : " Total Wins";
				price = pair.getSecond() + currency;
			}
			g2.drawString(price, getRightAlignedTextX(price, dFrameX + dFrameWidth - gp.tileSize / 2), textY);
			
			
			int amtX = dFrameX + dFrameWidth - gp.tileSize * 4;
			int amtY = dFrameY + dFrameHeight;
			int amtWidth = gp.tileSize * 4;
			int amtHeight = gp.tileSize;
			
			drawSubWindow(amtX, amtY, amtWidth, amtHeight);
			int amtTextX = amtX + 20;
			int amtTextY = (int) (amtY + gp.tileSize * 0.75);
			g2.drawString("You have: " + gp.player.p.bag.count[current.getID()], amtTextX, amtTextY);
			
			textY += 38;
			g2.setFont(g2.getFont().deriveFont(24F));
			String desc = current.isTM() ? current.getMove().getDescription(gp.player.p) : current.getDesc();
			
			for (String line : Item.breakString(desc, 58).split("\n")) {
				g2.drawString(line, textX, textY);
				textY += 32;
			}
			
			if (gp.keyH.wPressed) {
				Item i = items ? current : null;
				@SuppressWarnings("unchecked")
				Pair<Item, Integer> p = prize ? (Pair<Item, Integer>) inventory.get(itemIndex) : null;
				gp.player.p.purchaseItem(this, i, p, type, npc);
			}
		}
		
		if (items) {
			drawMoneyWindow(x + width - gp.tileSize * 3, y - gp.tileSize);
			int moneyX = x + width - gp.tileSize * 3;
			int moneyY = y - gp.tileSize;
			int moneyWidth = gp.tileSize * 3;
			int moneyHeight = gp.tileSize;
			
			drawSubWindow(moneyX, moneyY, moneyWidth, moneyHeight);
			textX = moneyX + 20;
			textY = (int) (moneyY + gp.tileSize * 0.75);
			g2.setFont(g2.getFont().deriveFont(32F));
			g2.drawString("$" + gp.player.p.getMoney(), textX, textY);
		}
		
		drawToolTips("Buy", prize ? "Prev" : null, "Back", prize ? "Next" : "Back");
	}

	private void drawMoneyWindow(int x, int y) {
		int width = gp.tileSize * 3;
		int height = gp.tileSize;
		
		drawSubWindow(x, y, width, height);
		x += 20;
		y += gp.tileSize * 0.75;
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString("$" + gp.player.p.getMoney(), x, y);
		
	}

	private int getItemIndexOnSlot(int maxCol) {
		return slotCol + (slotRow*maxCol);
	}
	
	private void drawPrizeScreen(NPC_Prize_Shop ps) {
		if (subState <= 0) {
			shopSelect();
		} else if (subState < 3) {
			drawInventory(ps.getInventory(subState), subState);
			drawPrizeHeader(gp.player.p);
		} else {
			drawPokemonPrize(ps.prizePokemon);
			drawPrizeHeader(gp.player.p);
		}
		gp.keyH.wPressed = false;
		
		if (subState > 0 && !showMessage) {
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				subState = 0;
				currentDialogue = npc.dialogues[0];
			}
			if (gp.keyH.dPressed) {
				gp.keyH.dPressed = false;
				subState++;
				if (subState > 3) subState = 1;
				slotRow = 0;
				slotCol = 0;
			}
			if (gp.keyH.aPressed) {
				gp.keyH.aPressed = false;
				subState--;
				if (subState < 1) subState = 3;
				slotRow = 0;
				slotCol = 0;
			}
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				if (slotRow > 0) {
					slotRow--;
				}
			}
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				int row = subState == 3 ? 2 : MAX_SHOP_ROW;
				if (slotRow < row) {
					slotRow++;
				}
			}
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				if (slotCol > 0) {
					slotCol--;
				}
			}
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				int col = subState == 3 ? 5 : MAX_SHOP_COL - 1;
				if (slotCol < col) {
					slotCol++;
				}
			}
		}
	}
	
	private void drawPokemonPrize(ArrayList<Pair<Pokemon, Integer>> inventory) {
		int x = gp.tileSize * 2;
		int y = gp.tileSize;
		int width = gp.tileSize * 12;
		int height = gp.tileSize * 6;
		
		drawSubWindow(x, y, width, height);
		
		final int slotXstart = x + 20;
		final int slotYstart = y + 20;
		int slotX = slotXstart;
		int slotY = slotYstart;
		
		int slotSize = 88;
		
		for (int i = 0; i < inventory.size(); i++) {
			g2.drawImage(inventory.get(i).getFirst().getSprite(), slotX, slotY, null);
			
			slotX += slotSize;
			
			if ((i + 1) % 6 == 0) {
				slotX = slotXstart;
				slotY += slotSize;
			}
		}
		
		int cursorX = slotXstart + (slotSize * slotCol);
		int cursorY = slotYstart + (slotSize * slotRow);
		int cursorWidth = 82;
		int cursorHeight = 82;
		
		g2.setColor(Color.WHITE);
		g2.setStroke(new BasicStroke(3));
		g2.drawRoundRect(cursorX, cursorY, cursorWidth, cursorHeight, 10, 10);
		
		int dFrameX = x;
		int dFrameY = y + height;
		int dFrameWidth = width;
		int dFrameHeight = (int) (gp.tileSize * 3.5);
		
		int textX = dFrameX + 20;
		int textY = (int) (dFrameY + gp.tileSize * 0.8);
		g2.setFont(g2.getFont().deriveFont(32F));
		
		int itemIndex = getItemIndexOnSlot(6);
		
		if (itemIndex < inventory.size()) {
			Pair<Pokemon, Integer> current = inventory.get(itemIndex);
			Pokemon p = current.getFirst();
			drawSubWindow(dFrameX,dFrameY,dFrameWidth,dFrameHeight);
			g2.drawString(Pokemon.getFormattedDexNo(p.id) + " - " + p.name(), textX, textY);
			
			String price = current.getSecond() + " win streak";
			g2.drawString(price, getRightAlignedTextX(price, dFrameX + dFrameWidth - gp.tileSize / 2), textY);
			
			textY += gp.tileSize / 2;
			g2.drawImage(p.type1.getImage2(), textX, textY, null);
			textX += gp.tileSize * 1.5;
			if (p.type2 != null) {
				g2.drawImage(p.type2.getImage2(), textX, textY, null);
			}
			
			if (gp.keyH.wPressed) {
				if (gp.player.p.winStreak >= current.getSecond()) {
					gp.setTaskState();
					gp.player.p.catchPokemon(p);
					
					checkTasks = true;
					subState = 0;
					commandNum = 0;
					slotRow = 0;
					slotCol = 0;
					
					NPC_Prize_Shop np = (NPC_Prize_Shop) npc;
					np.prizePokemon.remove(itemIndex);
					np.prizePokemon.add(itemIndex, new Pair<Pokemon, Integer>(new Pokemon(p.id, np.getPrizeLevel(), true, false), current.getSecond()));
					gp.player.p.winStreak -= current.getSecond();
				} else {
					showMessage("Not enough wins in a row!");
				}
			}
		}
		drawToolTips("Buy", "Prev", "Back", "Next");
	}

	private void drawPrizeHeader(Player p) {
		int startX = gp.tileSize * 3;
		int startY = 0;
		int width = gp.tileSize * 3;
		int height = gp.tileSize;
		int gap = gp.tileSize / 2;
		
		String labels[] = new String[] {" Coins", " Games Won", " Win Streak"};
		
		int x = startX;
		int y = startY;
		
		for (int i = 1; i <= 3; i++) {
			drawSubWindow(x, y, width, height);
			int textX = x + 16;
			int textY = (int) (y + gp.tileSize * 0.75);
			
			int amt = 0;
			switch(i) {
			case 1:
				amt = p.coins;
				break;
			case 2:
				amt = p.gamesWon;
				break;
			case 3:
				amt = p.winStreak;
				break;
			}
			String label = amt + labels[i - 1];
			g2.setFont(g2.getFont().deriveFont(32F));
			g2.setFont(g2.getFont().deriveFont(getFontSize(label, width)));
			g2.drawString(label, textX, textY);
			
			if (i == subState) {
				g2.setColor(Color.RED);
				g2.setStroke(new BasicStroke(5));
				g2.drawRoundRect(x+5, y+5, width-10, height-10, 25, 25);
			}
			
			x += width + gap;
		}
	}
	
	private void drawMushroom(Bag bag) {
		int x = (int) (gp.tileSize * 5.5);
		int y = gp.tileSize * 5;
		int width = gp.tileSize * 5;
		int height = (int) (gp.tileSize * 6.25);
		
		int seed = gp.aSetter.generateFlagSeed(gp.player.p.getID(), currentTask.e.worldX / gp.tileSize, currentTask.e.worldY / gp.tileSize, gp.currentMap, gp.player.p.flag);
		Random random = new Random(seed);
		
		currentDialogue = currentTask.message;
		drawDialogueScreen(true);
		drawNameLabel(true);
		drawSubWindow(x, y, width, height);
		
		boolean hasTM = bag.contains(Item.TINY_MUSHROOM);
		boolean hasBM = bag.contains(Item.BIG_MUSHROOM);
		
		x += gp.tileSize / 2;
		y += gp.tileSize;
		
		int buttonWidth = gp.tileSize * 4;
		int buttonHeight = gp.tileSize * 2;
		
		Item item = Item.TINY_MUSHROOM;
		
		Color color = hasTM ? Color.white : Color.gray;
		g2.setColor(color);
		g2.fillRoundRect(x, y, buttonWidth, buttonHeight, 20, 20);
		
		if (commandNum == 0) {
			g2.setColor(Color.RED);
			g2.drawRoundRect(x, y, buttonWidth, buttonHeight, 20, 20);
		}
		
		int startX = x;
		int startY = y;
		
		x += gp.tileSize / 4;
		g2.drawImage(item.getImage2(), x, y, null);
		
		x += gp.tileSize;
		y += gp.tileSize * 0.75;
		g2.setColor(Color.BLACK);
		String text = "x " + bag.count[item.getID()];
		g2.drawString(text, x, y);
		
		y += gp.tileSize * 0.75;
		int price1 = randomPrice(random, 10, 1000);
		String amt = "+$" + price1;
		g2.drawString(amt, getCenterAlignedTextX(amt, x + buttonWidth / 2 - 8), y);
		
		item = Item.BIG_MUSHROOM;
		x = startX;
		y = startY;
		
		y += buttonHeight + gp.tileSize / 2;
		
		color = hasBM ? Color.white : Color.gray;
		g2.setColor(color);
		g2.fillRoundRect(x, y, buttonWidth, buttonHeight, 20, 20);
		
		if (commandNum == 1) {
			g2.setColor(Color.RED);
			g2.drawRoundRect(x, y, buttonWidth, buttonHeight, 20, 20);
		}
		
		x += gp.tileSize / 4;
		g2.drawImage(item.getImage2(), x, y, null);
		
		x += gp.tileSize;
		y += gp.tileSize * 0.75;
		g2.setColor(Color.BLACK);
		text = "x " + bag.count[item.getID()];
		g2.drawString(text, x, y);
		
		y += gp.tileSize * 0.75;
		int price2 = randomPrice(random, 50, 4000);
		amt = "+$" + price2;
		g2.drawString(amt, getCenterAlignedTextX(amt, x + buttonWidth / 2), y);
		
		int moneyX = gp.tileSize * 13;
		int moneyY = gp.tileSize * 11;
		int moneyWidth = gp.tileSize * 3;
		int moneyHeight = gp.tileSize;
		
		drawSubWindow(moneyX, moneyY, moneyWidth, moneyHeight);
		int textX = moneyX + 20;
		int textY = (int) (moneyY + gp.tileSize * 0.75);
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString("$" + gp.player.p.getMoney(), textX, textY);
		
		if (!showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (commandNum == 0) {
					if (hasTM) {
						bag.remove(Item.TINY_MUSHROOM);
						gp.player.p.setMoney(gp.player.p.getMoney() + price1);
					} else {
						Task.addTask(Task.DIALOGUE, currentTask.e, "You don't have any Tiny Mushrooms for your boi?!");
						Task.addTask(Task.MUSHROOM, currentTask.e, currentTask.message);
						currentTask = null;
					}
				} else if (commandNum == 1) {
					if (hasBM) {
						bag.remove(Item.BIG_MUSHROOM);
						gp.player.p.setMoney(gp.player.p.getMoney() + price2);
					} else {
						Task.addTask(Task.DIALOGUE, currentTask.e, "I NEEEED a BIG SHROOM!!");
						Task.addTask(Task.MUSHROOM, currentTask.e, currentTask.message);
						currentTask = null;
					}
				}
			}
			
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				Task.addTask(Task.DIALOGUE, currentTask.e, "You BETTER go fetch Daddy some kush!");
				commandNum = 0;
				currentTask = null;
			}
			
			if (gp.keyH.upPressed || gp.keyH.downPressed) {
				gp.keyH.upPressed = false;
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
		}
		drawToolTips("Sell", null, "Back", null);
	}
	
	public void drawStarShopScreen() {
		switch(subState) {
		case 0: starShopSelect(); break;
		case 1: drawStarShop(npc); break;
		case 2: drawStarRepair(new Item[] {Item.ABSORB_BULB, Item.CELL_BATTERY, Item.LUMINOUS_MOSS, Item.SNOWBALL}); break;
		}
		gp.keyH.wPressed = false;
		
		if (subState > 0 && !showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				subState = 0;
				currentDialogue = npc.dialogues[0];
			}
		}
	}
	
	public void starShopSelect() {
		drawDialogueScreen(true);
		
		boolean repair = ((NPC_Star) npc).repair;
		int maxCommand = repair ? 2 : 1;
		
		int x = gp.tileSize * 11;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 2.5);
		if (repair) height += gp.tileSize;
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Trade", x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				subState = 1;
				remindNum = 0;
			}
		}
		if (repair) {
			y += gp.tileSize;
			g2.drawString("Repair", x, y);
			if (commandNum == 1) {
				g2.drawString(">", x-24, y);
				if (gp.keyH.wPressed) {
					gp.keyH.wPressed = false;
					subState = 2;
					remindNum = 0;
				}
			}
		}
		y += gp.tileSize;
		g2.drawString("Exit", x, y);
		if (commandNum == maxCommand) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				showMessage("Come back when you find more Star Pieces!");
				subState = 0;
				commandNum = 0;
				remindNum = 0;
			}
		}
		
		if (!showMessage) {
			if (gp.keyH.sPressed || gp.keyH.dPressed) {
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				subState = 0;
				commandNum = 0;
			}
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				commandNum--;
				if (commandNum < 0) {
					commandNum = maxCommand;
				}
			}
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				commandNum++;
				if (commandNum > maxCommand) {
					commandNum = 0;
				}
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}
	
	private void drawStarShop(Entity e) {
		int x = gp.tileSize * 3;
		int y = (int) (gp.tileSize * 1.5);
		int width = gp.tileSize * 10;
		int height = (int) (gp.tileSize * 5.5);
		
		int maxCol = 6;
		
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize / 4;
		y += gp.tileSize / 2;
		
		int itemSize = gp.tileSize + 5;
		int gap = 20;
		
		int startX = x;
		
		for (int i = 0; i < e.inventory.size(); i++) {
			x += gap;
			int itemX = x;
			int itemY = y;
			Item item = e.inventory.get(i);
			
			if (remindNum == i) {
				g2.setColor(Color.RED);
				g2.drawRoundRect(x - 8, y - 8, itemSize + 16, itemSize + 16, 20, 20);
			}
			
			g2.drawImage(item.getImage2(), x, y, null);
			
			x += gp.tileSize * 0.75;
			y += gp.tileSize * 0.75;
			
			g2.drawImage(Item.STAR_PIECE.getImage(), x - 4, y, null);
			x += gp.tileSize * 0.4;
			y += 18;
			
			g2.setColor(Color.WHITE);
			g2.setFont(g2.getFont().deriveFont(16F));
			g2.drawString("" + item.getCost(), x - 4, y);
			
			x = itemX + itemSize;
			y = itemY;
			if ((i + 1) % maxCol == 0) {
				x = startX;
				y += itemSize + gap;
			}
		}
		
		int moneyX = gp.tileSize * 3;
		int moneyY = gp.tileSize / 2;
		int moneyWidth = gp.tileSize * 3;
		int moneyHeight = gp.tileSize;
		
		drawSubWindow(moneyX, moneyY, moneyWidth, moneyHeight);
		moneyX += 8;
		g2.drawImage(Item.STAR_PIECE.getImage2(), moneyX, moneyY, null);
		moneyX += gp.tileSize * 0.85;
		moneyY += gp.tileSize * 0.75;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString("" + gp.player.p.bag.count[Item.STAR_PIECE.getID()], moneyX, moneyY);
		
		int dFrameX = gp.tileSize * 2;
		int dFrameY = (int) (gp.tileSize * 1.5 + height);
		int dFrameWidth = gp.tileSize * 12;
		int dFrameHeight = (int) (gp.tileSize * 3.5);
		
		int textX = dFrameX + 20;
		int textY = (int) (dFrameY + gp.tileSize * 0.8);
		g2.setFont(g2.getFont().deriveFont(32F));
		
		Item current = e.inventory.get(remindNum);
		drawSubWindow(dFrameX,dFrameY,dFrameWidth,dFrameHeight);
		g2.drawString(current.toString(), textX, textY);
		
		int priceX = getRightAlignedTextX("$ ", dFrameX + dFrameWidth - gp.tileSize);
		g2.drawImage(Item.STAR_PIECE.getImage2(), priceX, (int) (textY - gp.tileSize * 0.75), null);
		String price = String.valueOf(current.getCost());
		priceX += gp.tileSize * 0.9;
		g2.drawString(price, priceX, textY);
			
		int amtX = dFrameX + dFrameWidth - gp.tileSize * 4;
		int amtY = dFrameY + dFrameHeight;
		int amtWidth = gp.tileSize * 4;
		int amtHeight = gp.tileSize;
			
		drawSubWindow(amtX, amtY, amtWidth, amtHeight);
		int amtTextX = amtX + 20;
		int amtTextY = (int) (amtY + gp.tileSize * 0.75);
		g2.drawString("You have: " + gp.player.p.bag.count[current.getID()], amtTextX, amtTextY);
			
		textY += 38;
		g2.setFont(g2.getFont().deriveFont(24F));
		String desc = current.isTM() ? current.getMove().getDescription(gp.player.p) : current.getDesc();
		
		for (String line : Item.breakString(desc, 58).split("\n")) {
			g2.drawString(line, textX, textY);
			textY += 32;
		}
		
		if (!showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (gp.player.p.bag.count[Item.STAR_PIECE.getID()] >= current.getCost()) {
					showMessage("Thank you! Here's 1 " + current.toString() + "!");
					gp.player.p.bag.add(current);
					gp.player.p.bag.remove(Item.STAR_PIECE, current.getCost());
				} else {
					showMessage("You don't have enough Star Pieces!");
				}
			}
			
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				if (remindNum - maxCol >= 0) {
					remindNum -= maxCol;
				}
			}
			if (gp.keyH.downPressed) {
				if (remindNum + maxCol < e.inventory.size()) {
					remindNum += maxCol;
				}
				gp.keyH.downPressed = false;
			}
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				if (remindNum % maxCol != 0) {
					remindNum--;
				}
			}
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				if (remindNum % maxCol + 1 != maxCol && remindNum + 1 < e.inventory.size()) {
					remindNum++;
				}
			}
		}
		
		drawToolTips("Buy", null, "Back", "Back");
	}
	
	private void drawStarRepair(Item[] inventory) {
		int x = gp.tileSize * 4;
		int y = (int) (gp.tileSize * 1.5);
		int width = gp.tileSize * 8;
		int height = (int) (gp.tileSize * 5.5);
		
		drawSubWindow(x, y, width, height);
		
		y += gp.tileSize / 2;
		
		int itemSize = gp.tileSize + 5;
		int gap = 32;
		
		for (int i = 0; i < inventory.length; i++) {
			x += gap;
			int itemX = x;
			int itemY = y;
			Item item = inventory[i];
			
			if (remindNum == i) {
				g2.setColor(Color.RED);
				g2.drawRoundRect(x - 12, y - 12, itemSize + 24, itemSize + 24, 20, 20);
			}
			
			boolean afford = gp.player.p.bag.contains(item.getID() + 45);
			g2.drawImage(afford ? item.getImage2() : item.getGreyImage2(), x, y, null);
			
			x -= 4;
			y += gp.tileSize * 0.75;
			Item costItem = Item.getItem(item.getID() + 45);
			g2.drawImage(afford ? costItem.getImage() : costItem.getGreyImage(), x, y, gp);
			x += 24;
			y += 18;
			g2.setColor(Color.WHITE);
			g2.setFont(g2.getFont().deriveFont(16F));
			g2.drawString("" + 1, x - 4, y);
			
			x += 16;
			y -= 18;
			
			g2.drawImage(Item.STAR_PIECE.getImage(), x - 4, y, null);
			x += gp.tileSize * 0.4;
			y += 18;
			
			g2.setColor(Color.WHITE);
			g2.setFont(g2.getFont().deriveFont(16F));
			g2.drawString("" + (item.getCost() - 1), x - 4, y);
			
			x = itemX + itemSize;
			y = itemY;
		}
		
		int moneyX = gp.tileSize * 4;
		int moneyY = gp.tileSize / 2;
		int moneyWidth = gp.tileSize * 3;
		int moneyHeight = gp.tileSize;
		
		drawSubWindow(moneyX, moneyY, moneyWidth, moneyHeight);
		moneyX += 8;
		g2.drawImage(Item.STAR_PIECE.getImage2(), moneyX, moneyY, null);
		moneyX += gp.tileSize * 0.85;
		moneyY += gp.tileSize * 0.75;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString("" + gp.player.p.bag.count[Item.STAR_PIECE.getID()], moneyX, moneyY);
		
		Item current = inventory[remindNum];
		int cost = current.getCost() - 1;
		Item costItem = Item.getItem(current.getID() + 45);
		
		int costMoneyX = gp.tileSize * 9;
		int costMoneyY = gp.tileSize / 4;
		int costMoneyWidth = moneyWidth;
		int costMoneyHeight = (int) (gp.tileSize * 1.25);
		
		drawSubWindow(costMoneyX, costMoneyY, costMoneyWidth, costMoneyHeight);
		costMoneyX += gp.tileSize * 2.5;
		costMoneyY += gp.tileSize * 0.9;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		String costItemAmt = String.valueOf(gp.player.p.bag.count[costItem.getID()]);
		g2.drawString(costItemAmt, getRightAlignedTextX(costItemAmt, costMoneyX), costMoneyY);
		costMoneyX -= gp.tileSize * 2.25;
		costMoneyY -= gp.tileSize * 0.75;
		g2.drawImage(costItem.getImage2(), costMoneyX, costMoneyY, null);
		
		int dFrameX = gp.tileSize * 2;
		int dFrameY = (int) (gp.tileSize * 1.5 + height);
		int dFrameWidth = gp.tileSize * 12;
		int dFrameHeight = (int) (gp.tileSize * 3.5);
		
		int textX = dFrameX + 20;
		int textY = (int) (dFrameY + gp.tileSize * 0.8);
		g2.setFont(g2.getFont().deriveFont(32F));
		
		drawSubWindow(dFrameX,dFrameY,dFrameWidth,dFrameHeight);
		g2.drawString(current.toString(), textX, textY);
		
		int priceX = getRightAlignedTextX("", dFrameX + dFrameWidth - gp.tileSize / 2) - gp.tileSize * 5 / 4;
		textY += gp.tileSize / 4;
		g2.drawImage(Item.STAR_PIECE.getImage2(), priceX, (int) (textY - gp.tileSize * 0.75), null);
		String price = String.valueOf(cost);
		priceX += gp.tileSize * 0.9;
		g2.drawString(price, priceX, textY);
		
		priceX -= gp.tileSize * 2;
		g2.drawImage(costItem.getImage2(), priceX, (int) (textY - gp.tileSize * 0.75), null);
		price = String.valueOf(1);
		priceX += gp.tileSize * 0.9;
		g2.drawString(price, priceX, textY);
		
		int amtX = dFrameX + dFrameWidth - gp.tileSize * 4;
		int amtY = dFrameY + dFrameHeight;
		int amtWidth = gp.tileSize * 4;
		int amtHeight = gp.tileSize;
			
		drawSubWindow(amtX, amtY, amtWidth, amtHeight);
		int amtTextX = amtX + 20;
		int amtTextY = (int) (amtY + gp.tileSize * 0.75);
		g2.drawString("You have: " + gp.player.p.bag.count[current.getID()], amtTextX, amtTextY);
			
		textY += 38;
		g2.setFont(g2.getFont().deriveFont(24F));
		String desc = current.isTM() ? current.getMove().getDescription(gp.player.p) : current.getDesc();
		
		for (String line : Item.breakString(desc, 58).split("\n")) {
			g2.drawString(line, textX, textY);
			textY += 32;
		}
		
		if (!showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (gp.player.p.bag.contains(costItem)) {
					if (gp.player.p.bag.count[Item.STAR_PIECE.getID()] >= cost) {
						showMessage(Item.breakString("Thank you! Here's your " + costItem.toString() + " repaired into a " + current.toString() + "!", MAX_TEXTBOX));
						gp.player.p.bag.add(current);
						gp.player.p.bag.remove(Item.STAR_PIECE, cost);
						gp.player.p.bag.remove(costItem);
					} else {
						showMessage(Item.breakString("You don't have enough Star Pieces to repair your " + costItem.toString() + "!", MAX_TEXTBOX));
					}
				} else {
					showMessage(Item.breakString("You don't have a " + costItem.toString() + " to repair!", MAX_TEXTBOX));
				}
			}
			
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
			}
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
			}
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				if (remindNum != 0) {
					remindNum--;
				}
			}
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				if (remindNum + 1 < inventory.length) {
					remindNum++;
				}
			}
		}
		
		drawToolTips("Repair", null, "Back", "Back");
	}
	
	private int randomPrice(Random random, int min, int max) {
		double ratio = Math.pow(random.nextDouble(), 2);
		return min + (int) ((max - min) * ratio);
	}

	public void drawRepelScreen() {
		currentDialogue = "Repel's effect wore off!\nWould you like to use another?";
		drawDialogueScreen(true);
		
		int x = gp.tileSize * 11;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 2.5);
		drawSubWindow(x, y, width, height);
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Yes", x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				gp.player.useRepel();
			}
		}
		y += gp.tileSize;
		g2.drawString("No", x, y);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				commandNum = 0;
			}
		}
		
		if (!showMessage) {
			if (gp.keyH.upPressed || gp.keyH.downPressed) {
				gp.keyH.upPressed = false;
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
		}
		
		drawToolTips("OK", null, "Back", "Back");
	}

	public void showAreaName() {
		showArea = true;
		areaCounter = 0;
	}
	
	private void drawAreaName() {
		areaCounter++;
		int x = 0;
		int y = 0;
		int width = gp.tileSize * 5;
		int height = (int) (gp.tileSize * 1.5);
		drawSubWindow(x, y, width, height);
		x += gp.tileSize / 2;
		y += gp.tileSize;
		String message = PlayerCharacter.currentMapName;
		if (message.length() < 15) {
			g2.setFont(g2.getFont().deriveFont(32F));
		} else if (message.length() < 18) {
			g2.setFont(g2.getFont().deriveFont(28F));
		} else {
			g2.setFont(g2.getFont().deriveFont(24F));
		}
		
		g2.drawString(PlayerCharacter.currentMapName, x, y);
		
		if (areaCounter >= 100) {
			showArea = false;
			areaCounter = 0;
		}
	}
	
	private void drawDexNav() {
		int x = gp.tileSize;
		int y = 0;
		int winX = x;
		int winY = y;
		int width = gp.tileSize * 14;
		int spriteWidth = 80;
		int spriteHeight = 80;
		int rowHeight = gp.tileSize;
		
		String[] labels = new String[] {"Standard", "Fishing", "Surfing", "Lava Surf"};
		int index = 0;
		int totalHeight = 0;
		int maxPerRow = 8;
		
		for (ArrayList<Encounter> es : encounters) {
			int size = es.size();
			if (size > 48) {
				x = 0;
				winX = x;
				width = gp.screenWidth;
				maxPerRow = 9;
				rowHeight = (int) (gp.tileSize * 0.9);
			}
			if (size > 0) {
				int height = ((((size - 1) / maxPerRow) + 1) * 2) * rowHeight;
				height += gp.tileSize / 2;
				totalHeight += height;
			}
		}
		
		if (totalHeight > 0) {
			y = (gp.screenHeight / 2) - (totalHeight / 2);
		} else {
			int height = gp.tileSize * 4;
			drawSubWindow(winX, gp.screenHeight / 2 - height / 2, width, height);
			String message = "NO ENCOUNTERS AVAILABLE";
			g2.setFont(g2.getFont().deriveFont(48F));
			g2.drawString(message, getCenterAlignedTextX(message, gp.screenWidth / 2), gp.screenHeight / 2);
		}
		
		for (ArrayList<Encounter> es : encounters) {
			boolean all = true;
			int size = es.size();
			if (size == 0) {
				index++;
				continue;
			}
			int height = ((((size - 1) / maxPerRow) + 1) * 2) * rowHeight;
			height += gp.tileSize / 2;
			drawSubWindow(winX, y, width, height);
			String label = labels[index];
			
			int labelX = winX + width / 2;
			y += 30;
			g2.setFont(g2.getFont().deriveFont(24F));
			g2.drawString(label, getCenterAlignedTextX(label, labelX), y);
			
			x = winX + gp.tileSize / 3;
			winY = y;
			
			for (int i = 0; i < es.size(); i++) {
				Encounter e = es.get(i);
				int id = e.getId();
				if (gp.player.p.nuzlocke ? gp.player.p.isDupes(id) : gp.player.p.pokedex[id] == 2) {
					g2.drawImage(DocUtils.getCachedSprite(id, false), x, y, null);
				} else {
					all = false;
					g2.drawImage(getSilhouette(id), x, y, null);
				}
				
				g2.setFont(g2.getFont().deriveFont(16F));
				drawOutlinedText(String.format("%.0f%%", e.getEncounterChance() * 100), x + 60, y + 75, Color.WHITE, Color.BLACK);
				if ((i + 1) % maxPerRow == 0) {
					x = winX + gp.tileSize / 3;
					y += spriteHeight;
				} else {
					x += spriteWidth;
				}
			}
			if (all) {
				int windowY = winY - 30;
				g2.setPaint(new GradientPaint(winX+5,windowY+5,new Color(255,215,0),winX+5+width-10,windowY+5+height-10,new Color(255,255,210)));
				g2.drawRoundRect(winX+5, windowY+5, width-10, height-10, 25, 25);
				int starX = winX + width - gp.tileSize;
				int starY = windowY + gp.tileSize;
				int starWidth = (gp.tileSize * 2 / 3) - 4;
				g2.setFont(g2.getFont().deriveFont(40F));
				GradientPaint starPaint = new GradientPaint(
					starX + 6, starY - 6, new Color(255, 215, 0), // Start point and color
					starX +  - 10, starY - starWidth + 10, new Color(245, 225, 210) // End point and color
				);
				g2.setPaint(starPaint);
				g2.drawString('\u2605' + "", starX, starY);
			}
			
			y = winY + height - gp.tileSize * 2 / 3;
			x = winX;
			index++;
		}
		
		if (gp.keyH.sPressed && !showMessage) {
			gp.keyH.sPressed = false;
			goBackInBag();
		}
		
		drawToolTips(null, null, "Back", null);
	}
	
	private BufferedImage getSilhouette(int id) {
		if (AbstractUI.silhouettes == null) silhouettes = new BufferedImage[Pokemon.MAX_POKEMON];
		if (AbstractUI.silhouettes[id - 1] != null) return silhouettes[id - 1];
		BufferedImage sprite = DocUtils.getCachedSprite(id, false);
		
		BufferedImage result = makeSilhouette(sprite);
		AbstractUI.silhouettes[id - 1] = result;
		return result;
	}

	private void drawLetterState() {
		int x = gp.tileSize * 2;
		int y = gp.tileSize / 2;
		int width = gp.screenWidth - x * 2;
		int height = gp.screenHeight - y * 2;
		
		g2.setColor(new Color(0, 0, 0, 100));
		g2.fillRoundRect(x - 4, y - 4, width + 8, height + 8, 15, 15);
		
		g2.setColor(new Color(245, 234, 221));
		g2.fillRoundRect(x, y, width, height, 15, 15);
		
		int lineX = x + gp.tileSize / 2;
		int lineY = y + gp.tileSize;
		int lineWidth = width - gp.tileSize;
		int lineHeight = (int) (gp.tileSize * 0.75);
		g2.setColor(new Color(63, 67, 114, 150));
		
		for (int i = 0; i < 13; i++) {
			g2.drawLine(lineX, lineY, lineX + lineWidth, lineY);
			lineY += lineHeight;
		}
		
		int textX = x + (int) (gp.tileSize * 0.75);
		int textY = (int) (y + gp.tileSize * 0.9);
		
		g2.setFont(currentFont);
		g2.setColor(Color.BLACK);
		
		if (currentItem == Item.LETTER && pageNum == 0) {
			g2.setFont(g2.getFont().deriveFont(24F));
			String date = "9 /29/ 41";
			int dateX = (int) (textX + width * 0.9);
			g2.drawString(date, getRightAlignedTextX(date, dateX), textY - gp.tileSize / 4);
		}
		
		g2.setFont(g2.getFont().deriveFont(30F));		
		String[] message = letter[currentLetter][pageNum];
		
		for (String s : message) {
			if (s.contains("<@>")) {
				s = s.replace("<@>", gp.player.p.getName());
			}
			g2.drawString(s, textX, textY);
			textY += lineHeight;
		}
		g2.setFont(gp.marumonica);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			pageNum++;
			if (pageNum > letter[currentLetter].length - 1) {
				pageNum = 0;
				gp.gameState = GamePanel.MENU_STATE;
			}
		}
		if (gp.keyH.sPressed && !showMessage) {
			gp.keyH.sPressed = false;
			goBackInBag();
		}
		
		drawToolTips("Next", null, "Back", null);
	}
	
	private String loadText(String path) {
		String str = "";
		StringBuffer buf = new StringBuffer();
		InputStream is = getClass().getResourceAsStream(path);
		try {
			BufferedReader reader = new BufferedReader(new InputStreamReader(is));
			while ((str = reader.readLine()) != null) {
				buf.append(str).append("\n");
			}
			is.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return buf.toString();
	}
	
	private String[] breakMessage(String[] message, int length) {
		ArrayList<String> result = new ArrayList<>();
		for (String s : message) {
			String[] m = Item.breakString(s, length).split("\n");
			result.addAll(Arrays.asList(m));
		}
		return result.toArray(new String[1]);
	}
	
	private String[][] splitMessage(String[] message) {
		int maxLine = 13;
		int numPages = (int) Math.ceil((double) message.length / maxLine);
		
		String[][] result = new String[numPages][];

		for (int i = 0; i < numPages; i++) {
			int start = i * maxLine;
			int finish = Math.min(start + maxLine, message.length);
			
			String[] page = new String[finish - start];
			System.arraycopy(message, start, page, 0, page.length);
			result[i] = page;
		}
		
		return result;
	}

	private void drawStarterState() {
		int x = gp.tileSize;
		int y = gp.tileSize * 2;
		int width = gp.tileSize * 4;
		int height = gp.tileSize * 8;
		
		int gap = gp.tileSize;
		
		if (starters == null) {
			starters = new Pokemon[] {new Pokemon(1, 5, true, false), new Pokemon(4, 5, true, false), new Pokemon(7, 5, true, false)};
			commandNum = 0;
		}
		
		for (int i = 0; i < 3; i++) {
			int startX = x;
			int startY = y;
			Pokemon p = starters[i];
			
			drawSubWindow(x, y, width, height, 240);
			
			if (starter == i) {
				g2.setColor(p.type1.getColor());
				g2.drawRoundRect(x+5, y+5, width-10, height-10, 25, 25);
			}
			
			x += gp.tileSize / 3;
			y += gp.tileSize / 3;
			g2.drawImage(p.type1.getImage2(), x, y, null);
			
			x += width - gp.tileSize * 2 / 3;
			y += gp.tileSize / 3;
			g2.setFont(g2.getFont().deriveFont(20F));
			String no = Pokemon.getFormattedDexNo(p.getDexNo());
			g2.drawString(no, getRightAlignedTextX(no, x), y);
			
			x = startX;
			y = startY;
			
			x += gp.tileSize / 2;
			
			g2.drawImage(p.getFrontSprite(), x, y, null);
			
			y += gp.tileSize * 4;
			g2.setFont(g2.getFont().deriveFont(24F));
			String label = p.getName() + " lv 5";
			g2.drawString(label, getCenterAlignedTextX(label, startX + width / 2), y);
			
			y += gp.tileSize * 0.75;
			g2.setFont(g2.getFont().deriveFont(20F));
			label = "The " + Pokemon.getCategory(p.id) + " Pokemon";
			g2.drawString(label, getCenterAlignedTextX(label, startX + width / 2), y);
			
			y += gp.tileSize / 2;
			g2.setFont(g2.getFont().deriveFont(14F));
			label = p.getDexEntry();
			String[] entryLines = Item.breakString(label, 26).split("\n");
			for (String s : entryLines) {
				g2.drawString(s, getCenterAlignedTextX(s, startX + width / 2), y);
				y += gp.tileSize / 3;
			}
			
			x = startX + width + gap;
			y = startY;
		}
		
		if (!showMessage) {
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				if (starterConfirm) {
					if (commandNum == 0) {
						gp.player.p.flag[0][1] = true;
						gp.player.p.starter = starter;
						gp.setTaskState();
						Task.addTask(Task.GIFT, "", starters[starter]);
						starterConfirm = false;
						
						int secondStarter = -1;
						do {
							secondStarter = rand.nextInt(3);
						} while (secondStarter == gp.player.p.starter);
						gp.player.p.secondStarter = secondStarter;
						
						Pokemon.updateRivals();
					} else {
						starterConfirm = false;
						commandNum = 0;
					}
				} else {
					starterConfirm = true;
				}
			}
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				if (starterConfirm) {
					starterConfirm = false;
					commandNum = 0;
				} else {
					gp.gameState = GamePanel.PLAY_STATE;
					starter = 0;
				}
			}
			
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				commandNum = 1 - commandNum;
			}
			
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				commandNum = 1 - commandNum;
			}
			
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				starter = starterConfirm ? starter : (starter + 2) % 3;
			}
			
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				starter = starterConfirm ? starter : (starter + 1) % 3;
			}
		}
		
		if (starterConfirm) {
			currentDialogue = "Are you sure you want to choose " + starters[starter] + "?";
			drawDialogueScreen(true);
			
			int x2 = gp.tileSize * 11;
			int y2 = gp.tileSize * 4;
			int width2 = gp.tileSize * 3;
			int height2 = (int) (gp.tileSize * 2.5);
			drawSubWindow(x2, y2, width2, height2);
			
			x2 += gp.tileSize;
			y2 += gp.tileSize;
			g2.drawString("Yes", x2, y2);
			if (commandNum == 0) {
				g2.drawString(">", x2-24, y2);
			}
			
			y2 += gp.tileSize;
			g2.drawString("No", x2, y2);
			if (commandNum == 1) {
				g2.drawString(">", x2-24, y2);
			}
		}
		
		drawToolTips("Pick", null, "Back", null);
	}

	private void drawBoxToolTips(boolean party) {
		if (!gp.keyH.shiftPressed || showBoxSummary || (showBoxParty && !party) || release) return;
		
		ArrayList<ToolTip> boxTips = new ArrayList<>();
		if (!party) {
			boxTips.add(new ToolTip(gp, "Release", "+", false, gp.config.ctrlKey, gp.config.wKey));
			boxTips.add(new ToolTip(gp, "Calc", "", false, gp.config.calcKey));
		}
		boxTips.add(new ToolTip(gp, "Item", "+", false, gp.config.ctrlKey, gp.config.dKey));
		
		int x = 0;
		int y = gp.tileSize * 9;
		drawToolTipBar(x, y, boxTips);
		
		if (party) return;
		
		String wText;
		if (boxNum >= 0) {
			wText = "Info";
		} else {
			wText = "Name";
		}
		
		drawToolTips(wText, "Swap", "Back", "Party");
	}
	
	private ArrayList<BufferedImage> extractFrames(String path) {
		ArrayList<BufferedImage> frames = new ArrayList<>();
		
		try {
			ImageInputStream stream = ImageIO.createImageInputStream(getClass().getResourceAsStream(path));
			
			Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
			if (readers.hasNext()) {
				ImageReader reader = readers.next();
				reader.setInput(stream);
				
				int numFrames = reader.getNumImages(true);
				
				for (int i = 0; i < numFrames; i++) {
					BufferedImage frame = reader.read(i);
					frames.add(frame);
				}
			}
			
			stream.close();
			
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return frames;
	}

	public boolean tasksContainsTask(int type) {
		if (currentTask == null && checkTasks) return false;
		if (currentTask != null && currentTask.type == type) return true;
		for (Task t : tasks) {
			if (t.type == type) return true;
		}
		return false;
	}
	
	private void drawItemSum() {
		HashMap<Item, Integer> itemCounts = new HashMap<>();
		Entity chest = currentTask.e;
		
		for (Item i : chest.inventory) {
			itemCounts.put(i, itemCounts.getOrDefault(i, 0) + 1);
		}
		
		int itemCount = itemCounts.size();
		
		int maxItemsPerColumn;
		int fontSize;
		
		if (itemCount <= 12) {
			maxItemsPerColumn = 12;
			fontSize = 32;
		} else if (itemCount <= 20) {
			maxItemsPerColumn = 20;
			fontSize = 24;
		} else {
			maxItemsPerColumn = 20;
			fontSize = 24;
		}
		
		int columns = Math.max(1, (int) Math.ceil(itemCount / (double) maxItemsPerColumn));
		int itemsPerColumn = (int) Math.ceil(itemCount / (double) columns);
		
		int baseColumnWidth = (int) (gp.tileSize * 4.5);
		int columnSpacing = gp.tileSize / 2;
		
		int width = Math.min(
			gp.screenWidth,
			(baseColumnWidth * columns) + (columnSpacing * (columns - 1)) + gp.tileSize * 3 + columnSpacing);
		
		int rowHeight = fontSize * 3/2 - gp.tileSize / 4;
		int height = (int) (itemsPerColumn * rowHeight + gp.tileSize * 2);
		
		int x = Math.max(0,
			(gp.screenWidth - width) / 2);
		int y = Math.max(0,
			(gp.screenHeight - height) / 2);
		
		drawSubWindow(x, y, width, height);
		
		int columnWidth = (width - columnSpacing * (columns - 1)) / columns;
		
		y += gp.tileSize / 4;
		g2.setFont(g2.getFont().deriveFont(48F));
		String text = "You got:";
		g2.drawString(text, getCenterAlignedTextX(text, gp.screenWidth / 2), y + gp.tileSize);
		
		g2.setFont(g2.getFont().deriveFont((float)fontSize));
		int currentColumn = 0;
		int currentRow = 0;
		
		for (Map.Entry<Item, Integer> e : itemCounts.entrySet()) {
			int columnX = x + (currentColumn * (columnWidth + (currentColumn > 0 ? 0 : columnSpacing))) + gp.tileSize / 2;
			int rowY = (int) (y + gp.tileSize * 1.25 + (currentRow * rowHeight));
			
			g2.drawImage(e.getKey().getImage(), columnX, rowY, null);

			String itemString = e.getValue() + " x " + e.getKey().toString();
			int textX = (int) (columnX + gp.tileSize * 0.75);
			g2.drawString(itemString, textX, (int) (rowY + fontSize * 0.8));
			
			currentRow++;
			if (currentRow >= itemsPerColumn) {
				currentRow = 0;
				currentColumn++;
			}
		}
		
		if (gp.keyH.sPressed && !showMessage) {
			gp.keyH.sPressed = false;
			currentTask = null;
		}
		
		drawToolTips(null, null, "Close", null);
	}
	
	private void drawSpace() {
		drawSpaceBackground();
		
		if (currentTask.start > 0) {
			Color base = currentTask.color;
			g2.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),base.getAlpha() / currentTask.counter * counter));
			g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		}
		
		if (currentTask.e != null && currentTask.message != null && !currentTask.message.isEmpty()) {
			g2.setFont(getFont(currentTask.finish));
			showMessage(Item.breakString(currentTask.message, MAX_TEXTBOX));
			above = true;
			drawNameLabel(above);
		}
		
		counter++;
		if (counter > currentTask.counter) {
			counter = 0;
			if (currentTask.start > 0 && currentTask.wipe) {
				int prevMap = gp.currentMap;
				gp.currentMap = currentTask.start;
				gp.player.worldX = currentTask.start == 160 ? 41 * gp.tileSize : currentTask.start == 152 ? 67 * gp.tileSize : currentTask.start == 208 ? 47 * gp.tileSize : 50 * gp.tileSize;
				gp.player.worldY = currentTask.start == 160 ? 15 * gp.tileSize : currentTask.start == 152 ? 75 * gp.tileSize : currentTask.start == 208 ? 65 * gp.tileSize : 50 * gp.tileSize;
				gp.player.direction = "down";
				warpPlayer(prevMap, gp.currentMap);
			}
			currentDialogue = null;
			showMessage = false;
			currentTask = null;
		}
	}
	
	private void drawSpaceBackground() {
		if (spaceFrames == null || spaceFrames.isEmpty()) return;
		
		BufferedImage currentFrame = spaceFrames.get(spaceFrameIndex);
		g2.drawImage(currentFrame, 0, 0, gp.screenWidth, gp.screenHeight, null);
		
		spaceFrameCounter++;
		if (spaceFrameCounter >= 6) {
			spaceFrameCounter = 0;
			spaceFrameIndex = (spaceFrameIndex + 1) % spaceFrames.size();
		}
	}
	
	private void drawHappinessTweaker(Pokemon p) {
		int min = 0;
		int max = Math.min(255, p.happiness + 100);
		
		int x = gp.tileSize * 12;
		int y = (int) (gp.tileSize * 4.5);
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 3.5);
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize * 1.5;
		y += gp.tileSize * 2;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString(commandNum + "", getCenterAlignedTextX(commandNum + "", x), y);
		
		x -= gp.tileSize / 4;
		int y2 = y += gp.tileSize / 4;
		int width2 = gp.tileSize / 2;
		int height2 = gp.tileSize / 2;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2, y2, y2 + height2}, 3);
		
		y2 = y -= gp.tileSize * 1.5;
		g2.fillPolygon(new int[] {x, (x + width2), (x + width2 / 2)}, new int[] {y2 + height2, y2 + height2, y2}, 3);
		
		x -= gp.tileSize;
		y += gp.tileSize * 2.5;
		g2.setFont(g2.getFont().deriveFont(24F));
		
		g2.drawString("(" + min + " - " + max + ")", x, y);

		x = gp.tileSize*2;
		y = (int) (gp.tileSize * 4.5);
		width = gp.tileSize*4;
		height = (int) (gp.tileSize * 1.5);
		
		String name = "Return BP: " + p.determineReturnBP(commandNum);
		
		drawSubWindow(x, y, width, height);
		y += gp.tileSize;
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString(name, getCenterAlignedTextX(name, x + width / 2), y);
		
		int moneyX = gp.tileSize * 2;
		int moneyY = gp.tileSize * 6;
		int moneyWidth = gp.tileSize * 3;
		int moneyHeight = gp.tileSize;
		
		drawSubWindow(moneyX, moneyY, moneyWidth, moneyHeight);
		moneyX += 8;
		g2.drawImage(Item.EUPHORIAN_GEM.getImage2(), moneyX, moneyY, null);
		moneyX += gp.tileSize;
		moneyY += gp.tileSize * 0.75;
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(32F));
		g2.drawString("" + gp.player.p.bag.count[Item.EUPHORIAN_GEM.getID()], moneyX, moneyY);
		
		if (gp.keyH.wPressed) {
			gp.keyH.wPressed = false;
			if (p.happiness != commandNum) {
				gp.gameState = GamePanel.PLAY_STATE;
				showMessage("Changed " + p.nickname + "'s friendship to " + commandNum + "!");
				p.happiness = commandNum;
				gp.player.p.bag.remove(Item.EUPHORIAN_GEM);
			} else {
				showMessage(Item.breakString("Come back if you need someone's friendship changed!", UI.MAX_TEXTBOX));
			}
			currentTask = null;
			commandNum = 0;
		}
		if (!showMessage) {
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				gp.gameState = GamePanel.PLAY_STATE;
				currentTask = null;
				commandNum = 0;
			}
			
			if (gp.keyH.upPressed) {
				gp.keyH.upPressed = false;
				commandNum++;
				if (commandNum > max) commandNum = min;
			}
			
			if (gp.keyH.downPressed) {
				gp.keyH.downPressed = false;
				commandNum--;
				if (commandNum < min) commandNum = max;
			}
			
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				commandNum -= max > 10 ? 10 : 1;
				if (commandNum < 0) commandNum += max;
			}
			
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				commandNum += max > 10 ? 10 : 1;
				if (commandNum > max) commandNum -= max;
			}
		}
	}
	
	private void drawHallOfFame() {
		// Black background
		g2.setColor(Color.BLACK);
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		
		switch (hofPhase) {
		case 0: drawHofPokemonShowcase(); break; // existing per-mon showcase
		case 1: drawHofTeamPhoto();	   break; // NEW: player + team assembling for a photo
		default: drawHofCredits();		break;
		}
	}

	/** Phase 0 - show each team member one at a time. */
	private void drawHofPokemonShowcase() {
		Pokemon[] team = gp.player.p.team;
		
		// Skip null slots to find current valid Pokémon
		while (hofPokemonIndex < team.length && team[hofPokemonIndex] == null) {
			hofPokemonIndex++;
		}
		
		// All shown → move to credits
		if (hofPokemonIndex >= team.length) {
			hofPlayTimeNanos = gp.player.p.playTimeNanos;
			hofPhase = 1;
			hofCreditsY = gp.screenHeight;
			hofCounter = 0;
			return;
		}
		
		Pokemon p = team[hofPokemonIndex];
		
		// Animated gold header
		float pulse = 0.5f + 0.5f * (float) Math.sin(pulseCounter * 0.08f);
		Color headerColor = new Color((int)(HOF_GOLD.getRed()), (int)(HOF_GOLD.getGreen() * (0.8f + 0.2f * pulse)), 0);
		
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 42F));
		String header = "★  Hall of Fame  ★";
		drawOutlinedText(header,getCenterAlignedTextX(header, gp.screenWidth / 2), gp.tileSize, headerColor, Color.BLACK);
		
		// Pokemon sprite
		BufferedImage sprite = p.getSprite();
		int spriteScale = 3;
		int spriteW = sprite.getWidth()  * spriteScale;
		int spriteH = sprite.getHeight() * spriteScale;
		int spriteX = gp.screenWidth / 2 - spriteW / 2;
		int spriteY = gp.tileSize * 2;
		g2.drawImage(sprite, spriteX, spriteY, spriteW, spriteH, null);
		
		// Info card
		int cardX = gp.tileSize;
		int cardY = spriteY + spriteH + gp.tileSize / 4;
		int cardW = gp.screenWidth - gp.tileSize * 2;
		int cardH = (int) (gp.tileSize * 4.5);
		drawSubWindow(cardX, cardY, cardW, cardH);
		
		int tx = cardX + gp.tileSize / 2;
		int ty = cardY + gp.tileSize;
		
		// Name / nickname
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 34F));
		String displayName = p.getNickname();
		if (!p.getNickname().equals(p.name())) {
			displayName = p.getNickname() + "  (" + p.name() + ")";
		}
		drawOutlinedText(displayName, tx, ty, HOF_CREAM, Color.BLACK);
		
		// Level & type
		ty += gp.tileSize * 0.85f;
		g2.setFont(g2.getFont().deriveFont(24F));
		String levelType = "Lv. " + p.level + "   " + p.type1.toString() + (p.type2 != null ? " / " + p.type2.toString() : "");
		drawOutlinedText(levelType, tx, ty, Color.WHITE, Color.BLACK);
		
		// Moves
		ty += gp.tileSize * 0.75f;
		g2.setFont(g2.getFont().deriveFont(20F));
		StringBuilder moveLine = new StringBuilder("Moves: ");
		for (int m = 0; m < p.moveset.length; m++) {
			Move mv = p.moveset[m].move;
			if (mv == null) break;
			if (m > 0) moveLine.append(" / ");
			moveLine.append(mv.toString());
		}
		drawOutlinedText(moveLine.toString(), tx, ty, new Color(200, 230, 255), Color.BLACK);
		
		// HP bar
		ty += gp.tileSize * 0.5;
		int barW = (int)(cardW * 0.5);
		int barH = gp.tileSize / 3;
		double hpRatio = p.currentHP * 1.0 / p.getStat(0);
		g2.setColor(Color.DARK_GRAY);
		g2.fillRoundRect(tx, ty, barW, barH, 8, 8);
		g2.setColor(getHPBarColor(hpRatio));
		g2.fillRoundRect(tx, ty, (int)(hpRatio * barW), barH, 8, 8);
		g2.setFont(g2.getFont().deriveFont(18F));
		String hpText = "HP  " + p.currentHP + " / " + p.getStat(0);
		drawOutlinedText(hpText, tx + barW + gp.tileSize / 4, ty + barH - 2, Color.WHITE, Color.BLACK);
		
		// Progress indicator
		int dotY = gp.screenHeight - gp.tileSize;
		int dotSpacing = gp.tileSize * 3 / 4;
		int teamCount = 0;
		for (Pokemon t : team) if (t != null) teamCount++;
		int totalDotsW = (teamCount - 1) * dotSpacing + 12;
		int dotStartX = gp.screenWidth / 2 - totalDotsW / 2;
		int shown = 0;
		for (int i = 0; i < team.length; i++) {
			if (team[i] == null) continue;
			int dotX = dotStartX + shown * dotSpacing;
			if (i == hofPokemonIndex) {
				g2.setColor(HOF_GOLD);
				g2.fillOval(dotX - 2, dotY - 2, 16, 16);
			} else if (i < hofPokemonIndex) {
				g2.setColor(new Color(180, 180, 180));
				g2.fillOval(dotX, dotY, 12, 12);
			} else {
				g2.setColor(new Color(60, 60, 60));
				g2.fillOval(dotX, dotY, 12, 12);
			}
			shown++;
		}
		
		// Advance to next Pokemon
		hofCounter++;
		boolean skipPressed = gp.keyH.wPressed || gp.keyH.sPressed || gp.keyH.dPressed;
		if (hofCounter >= HOF_POKEMON_DISPLAY_TIME || skipPressed) {
			if (skipPressed) {
				gp.keyH.wPressed = false;
				gp.keyH.sPressed = false;
				gp.keyH.dPressed = false;
			}
			hofCounter = 0;
			hofPokemonIndex++;
		}
		
		drawToolTips("Next", null, "Next", null);
	}
	
	/** Phase 1 - player and team assemble one at a time for a "team photo". */
	private void drawHofTeamPhoto() {
		Pokemon[] team = gp.player.p.team;
		int teamCount = 0;
		for (Pokemon t : team) if (t != null) teamCount++;

		// Animated gold header
		float pulse = 0.5f + 0.5f * (float) Math.sin(pulseCounter * 0.08f);
		Color headerColor = new Color(HOF_GOLD.getRed(), (int) (HOF_GOLD.getGreen() * (0.8f + 0.2f * pulse)), 0);
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 42F));
		String header = "★  Champions  ★";
		drawOutlinedText(header, getCenterAlignedTextX(header, gp.screenWidth / 2), gp.tileSize, headerColor, Color.BLACK);
		
		// Play time (frozen snapshot so screenshots are stable)
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 26F));
		String playTime = "Play Time: " + Player.formatPlayTime(hofPlayTimeNanos);
		drawOutlinedText(playTime, getCenterAlignedTextX(playTime, gp.screenWidth / 2), gp.tileSize * 2, HOF_CREAM, Color.BLACK);

		// Row layout: player, then each team member spaced evenly
		int slots = teamCount + 1;
		int rowY = (int) (gp.screenHeight * 0.72);
		int spacing = Math.min(gp.tileSize * 3, (gp.screenWidth - gp.tileSize) / Math.max(1, slots));
		int rowWidth = spacing * (slots - 1);
		int startX = gp.screenWidth / 2 - rowWidth / 2;

		// --- Player, always visible, anchoring the left side of the group ---
		BufferedImage playerSprite = gp.player.fight;
		int playerW = 128, playerH = 128;
		int playerX = startX - playerW / 2;
		int playerY = rowY - playerH;
		if (playerSprite != null) {
			g2.drawImage(playerSprite, playerX, playerY, playerW, playerH, null);
		}
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 22F));
		String playerName = gp.player.getName();
		drawOutlinedText(playerName, getCenterAlignedTextX(playerName, playerX + playerW / 2),
				playerY + playerH + 24, HOF_CREAM, Color.BLACK);

		// --- Team members, revealed one at a time ---
		int shown = 0;
		for (Pokemon p : team) {
			if (p == null) continue;
			shown++;
			if (shown > hofPhotoIndex + 1) break; // not revealed yet, stop drawing further slots

			int slotX = startX + spacing * shown;
			BufferedImage sprite = p.getSprite();
			int scale = 2;
			int spriteW = sprite.getWidth() * scale;
			int spriteH = sprite.getHeight() * scale;
			int targetY = rowY - spriteH;

			boolean isCurrent = (shown - 1 == hofPhotoIndex);
			float progress = isCurrent ? Math.min(1f, hofPhotoCounter / (float) HOF_PHOTO_SLIDE_TIME) : 1f;
			float eased = 1 - (float) Math.pow(1 - progress, 3); // ease-out cubic

			// Slide up from below the screen
			int drawY = (int) (gp.screenHeight + (targetY - gp.screenHeight) * eased);

			// Slight "pop" overshoot as it settles
			float scalePop = isCurrent ? 1f + 0.15f * (float) Math.sin(eased * Math.PI) : 1f;
			int popW = (int) (spriteW * scalePop);
			int popH = (int) (spriteH * scalePop);
			int drawX = slotX - popW / 2;

			Composite oldComposite = g2.getComposite();
			if (isCurrent && eased < 1f) {
				g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.2f, eased)));
			}
			g2.drawImage(sprite, drawX, drawY, popW, popH, null);
			g2.setComposite(oldComposite);

			// Nickname label appears once settled
			if (!isCurrent || eased >= 1f) {
				g2.setFont(g2.getFont().deriveFont(Font.BOLD, 16F));
				drawOutlinedText(p.getNickname(), getCenterAlignedTextX(p.getNickname(), slotX),
						targetY + spriteH + 20, Color.WHITE, Color.BLACK);
			}

			// Little sparkle burst the moment it lands
			if (isCurrent && progress >= 1f && hofPhotoCounter < HOF_PHOTO_SLIDE_TIME + 20) {
				drawSparkle(slotX, targetY + spriteH / 2, hofPhotoCounter - HOF_PHOTO_SLIDE_TIME);
			}
		}

		// --- Advance the reveal / hold / transition ---
		hofPhotoCounter++;
		boolean skipPressed = gp.keyH.wPressed || gp.keyH.sPressed || gp.keyH.dPressed;
		if (skipPressed) {
			gp.keyH.wPressed = false;
			gp.keyH.sPressed = false;
			gp.keyH.dPressed = false;
		}

		if (hofPhotoIndex < teamCount) {
			if (hofPhotoCounter >= HOF_PHOTO_SLIDE_TIME + HOF_PHOTO_GAP_TIME || skipPressed) {
				hofPhotoIndex++;
				hofPhotoCounter = 0;
			}
		} else {
			// Whole team is in frame - hold for a beat so it reads as a photo, then move on
			if (hofPhotoCounter >= HOF_PHOTO_HOLD_TIME || skipPressed) {
				hofPhase = 2;
				hofPokemonIndex = 0;
				hofCounter = 0;
			}
		}

		drawToolTips("Next", null, "Skip", null);
	}

	/** Small fading diamond-shaped sparkle used when a team member lands in the photo. */
	private void drawSparkle(int cx, int cy, int age) {
		if (age < 0 || age > 20) return;
		float t = age / 20f;
		int radius = (int) (6 + t * 26);
		int alpha = Math.max(0, (int) (255 * (1 - t)));
		g2.setColor(new Color(255, 255, 210, alpha));
		int[] xs = {cx, cx + radius / 3, cx, cx - radius / 3};
		int[] ys = {cy - radius, cy, cy + radius, cy};
		g2.fillPolygon(xs, ys, 4);
	}

	/** Phase 2 – scrolling credits. */
	private void drawHofCredits() {
		// Build the credits lines (done lazily so the array is always fresh)
		String[] lines = buildCreditsLines();
		
		int lineHeight = gp.tileSize * 3 / 4;
		float scrollSpeed = 1.0f;  // pixels per frame – tweak to taste
		
		// Draw each line
		for (int i = 0; i < lines.length; i++) {
			float lineY = hofCreditsY + i * lineHeight;
			if (lineY < -lineHeight || lineY > gp.screenHeight + lineHeight) continue;
			
			String line = lines[i];
			if (line == null || line.isEmpty()) continue;
			
			// Section headers start with "##"
			if (line.startsWith("##")) {
				String text = line.substring(2).trim();
				g2.setFont(g2.getFont().deriveFont(Font.BOLD, 30F));
				float pulse = 0.6f + 0.4f * (float) Math.sin(pulseCounter * 0.08f);
				Color c = new Color((int)(HOF_GOLD.getRed()), (int)(HOF_GOLD.getGreen() * pulse), 0);
				drawOutlinedText(text, getCenterAlignedTextX(text, gp.screenWidth / 2), (int) lineY, c, Color.BLACK);
			} else {
				g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 22F));
				drawOutlinedText(line, getCenterAlignedTextX(line, gp.screenWidth / 2), (int) lineY, Color.WHITE, Color.BLACK);
			}
		}

		hofCreditsY -= scrollSpeed;

		// Done when last line has fully scrolled off screen
		float lastLineY = hofCreditsY + (lines.length - 1) * lineHeight;
		if (lastLineY < 0) {
			finishHallOfFame();
		}
	}

	/** Returns the lines to display in the credits roll. */
	private String[] buildCreditsLines() {
		// Gather team nicknames for a personalised line
		StringBuilder teamNames = new StringBuilder();
		for (Pokemon p : gp.player.p.team) {
			if (p == null) break;
			if (teamNames.length() > 0) teamNames.append(" · ");
			teamNames.append(p.getNickname());
		}

		return new String[] {
				"",
				"",
				"##" + gp.player.p.getName() + " has entered the Hall of Fame!",
				"",
				"Your team:",
				teamNames.toString(),
				"",
				"",
				"",
				"##--- Credits ---",
				"",
				"##Game Design & Development",
				"Shae Kuhnke",
				"",
				"##Sound Design",
				"Connor Zemke",
				"",
				"##Sprite Art & Misc Art",
				"Alyssa \"The Yellow Dart\" Poland",
				"Mariuso",
				"",
				"##Writing & Design",
				"[RAMM] from a Parallel Universe",
				"",
				"##Theorycrafting & Balancing",
				"Elijah Martin",
				"",
				"##Additional Coding",
				"Dsajuni",
				"",
				"##Special Thanks",
				"To all our playtesters -",
				"thank you for your time and feedback!",
				"",
				"",
				"",
				"##Thank you for playing!",
				"",
				"",
				"",
		};
	}

	/** Called when credits finish – teleport the player back to the start. */
	private void finishHallOfFame() {
		// Reset HOF state for a potential future visit
		hofPhase = 0;
		hofPokemonIndex = 0;
		hofCounter = 0;
		hofPhotoIndex = 0;
		hofPhotoCounter = 0;
		
		// Leave the HOF game state, then queue a task-based teleport
		gp.setTaskState();
		Task.addTask(Task.FLASH_OUT, "");
		Task.addTask(Task.SLEEP, "", 150);
		Task.addTask(Task.TURN, gp.player, "", Task.RIGHT);
		Task.addTask(Task.DIALOGUE, gp.npc[227][0], "Right... I've gotta go return some beakers.");
		Task.addTask(Task.DIALOGUE, gp.npc[227][0], "Catch you around, champ.");
		Task.addTask(Task.SLEEP, "", 50);
		Task.addTask(Task.DIALOGUE, gp.npc[227][0], "Next time?");
		Task.addTask(Task.DIALOGUE, gp.npc[227][0], "I'm bringing something even crazier.");
		Task.addTask(Task.SLEEP, "", 20);
		Task.addTask(Task.DIALOGUE, gp.npc[227][0], "Heh... it's been an honor.");
		Task.addTask(Task.SLEEP, "", 60);
		Task t = Task.addTask(Task.TELEPORT, "");
		t.counter = Player.spawn[0][0];
		t.start = Player.spawn[0][1];
		t.finish = Player.spawn[0][2];
		t.wipe = false;
		if (gp.player.p.hofTeams == null) gp.player.p.hofTeams = new ArrayList<>();
		Pokemon[] snapshot = new Pokemon[6];
		for (int i = 0; i < gp.player.p.team.length; i++) {
			if (gp.player.p.team[i] != null) snapshot[i] = gp.player.p.team[i].clone();
		}
		Task.addTask(Task.TURN, gp.player, "", Task.DOWN);
		gp.player.p.hofTeams.add(snapshot);
		gp.player.p.champion = true;
		Task.addTask(Task.SAVE, "");
	}
	
	private void drawMineConfirm() {
		int x = gp.tileSize * 10;
		int y = gp.tileSize * 4;
		int width = gp.tileSize * 4;
		int height = (int) (gp.tileSize * 3.5);
		drawSubWindow(x, y, width, height);
		if (currentTask.e != null && currentTask.e.name != null) drawNameLabel(true);
		x += gp.tileSize;
		y += gp.tileSize;
		String yes = "Yes";
		g2.drawString(yes, x, y);
		if (commandNum == 0) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				((NPC_Mine) currentTask.e).startMine(gp.player.p);
				currentTask = null;
			}
		}
		y += gp.tileSize;
		String chances = "Chances";
		g2.drawString(chances, x, y);
		if (commandNum == 1) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				((NPC_Mine) currentTask.e).recomputeChances();
				Task.addTask(Task.MINING_CHANCES, currentTask.e, "");
				currentTask = null;
			}
		}
		
		y += gp.tileSize;
		String no = "No";
		g2.drawString(no, x, y);
		if (commandNum == 2) {
			g2.drawString(">", x-24, y);
			if (gp.keyH.wPressed) {
				gp.keyH.wPressed = false;
				currentTask = null;
				gp.gameState = GamePanel.PLAY_STATE;
				commandNum = 0;
			}
		}
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			currentTask = null;
			tasks.clear();
		}
		
		if (gp.keyH.upPressed) {
			gp.keyH.upPressed = false;
			commandNum--;
			if (commandNum < 0) commandNum = 2;
		}
		if (gp.keyH.downPressed) {
			gp.keyH.downPressed = false;
			commandNum++;
			if (commandNum > 2) commandNum = 0;
		}
		
		drawToolTips("OK", null, "Back", null);
	}
	
	private void drawMineChances() {
		NPC_Mine npc = (NPC_Mine) currentTask.e;
		npc.handleChanceViewerInput();

		LinkedHashMap<Item, Double> chances = npc.getChanceBuffer();
		double failChance = npc.getFailChance();

		List<Map.Entry<Item, Double>> sorted = new ArrayList<>(chances.entrySet());
		sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

		int itemCount = sorted.size() + 1; // +1 for the fail row

		int maxItemsPerColumn = itemCount <= 12 ? 12 : 26;
		int fontSize = itemCount <= 12 ? 32 : 20;

		int columns = Math.max(1, (int) Math.ceil(itemCount / (double) maxItemsPerColumn));
		int itemsPerColumn = (int) Math.ceil(itemCount / (double) columns);

		int baseColumnWidth = (int) (gp.tileSize * 5.5);
		int columnSpacing = gp.tileSize / 2;
		int width = Math.min(gp.screenWidth,
			(baseColumnWidth * columns) + (columnSpacing * (columns - 1)) + gp.tileSize * 3 + columnSpacing);

		int rowHeight = fontSize * 3 / 2 - gp.tileSize / 4;
		int sliderAreaHeight = gp.tileSize; // reserve a row's worth of space for the slider
		int height = (int) (itemsPerColumn * rowHeight + gp.tileSize * 2 + sliderAreaHeight);

		int x = Math.max(0, (gp.screenWidth - width) / 2);
		int y = Math.max(0, (gp.screenHeight - height) / 2);

		drawSubWindow(x, y, width, height);

		int columnWidth = (width - columnSpacing * (columns - 1)) / columns;

		y += gp.tileSize / 4;
		g2.setFont(g2.getFont().deriveFont(40F));
		String header = "Depth " + npc.getViewDepth() + "/" + NPC_Mine.getMaxViewDepth()
			+ "   |   Perilyte: " + (npc.isViewPerilyte() ? "ON" : "OFF");
		g2.drawString(header, getCenterAlignedTextX(header, gp.screenWidth / 2), y + gp.tileSize);

		// --- Depth slider ---
		int sliderX = x + gp.tileSize;
		int sliderWidth = width - gp.tileSize * 2;
		int sliderY = (int) (y + gp.tileSize * 1.4);
		int trackHeight = Math.max(6, gp.tileSize / 6);

		g2.setColor(Color.DARK_GRAY);
		g2.fillRoundRect(sliderX, sliderY, sliderWidth, trackHeight, trackHeight, trackHeight);

		float depthPct = npc.getViewDepth() / (float) NPC_Mine.getMaxViewDepth();
		int filledWidth = (int) (sliderWidth * depthPct);
		g2.setColor(Color.YELLOW);
		g2.fillRoundRect(sliderX, sliderY, filledWidth, trackHeight, trackHeight, trackHeight);

		int handleRadius = Math.max(8, gp.tileSize / 4);
		int handleX = sliderX + filledWidth - handleRadius / 2;
		int handleY = sliderY + trackHeight / 2 - handleRadius / 2;
		g2.setColor(Color.WHITE);
		g2.fillOval(handleX, handleY, handleRadius, handleRadius);
		g2.setColor(Color.BLACK);
		g2.drawOval(handleX, handleY, handleRadius, handleRadius);

		y += sliderAreaHeight / 2; // push everything below down by the slider's footprint

		g2.setFont(g2.getFont().deriveFont((float) fontSize));
		int currentColumn = 0;
		int currentRow = 0;

		// Fail chance gets its own highlighted row up top
		int rowY = (int) (y + gp.tileSize * 1.75);
		g2.setColor(Color.RED);
		g2.drawString(String.format("%.1f%% - Lose everything!", failChance * 100), x + gp.tileSize / 2, rowY);
		g2.setColor(Color.WHITE);
		currentRow++;
		if (currentRow >= itemsPerColumn) { currentRow = 0; currentColumn++; }

		for (Map.Entry<Item, Double> e : sorted) {
			int columnX = x + (currentColumn * (columnWidth + (currentColumn > 0 ? 0 : columnSpacing))) + gp.tileSize / 2;
			rowY = (int) (y + gp.tileSize * 1.75 + (currentRow * rowHeight));

			g2.drawImage(e.getKey().getImage(), columnX, rowY - fontSize, null);
			String name = truncate(e.getKey().toString(), 12);
			String line = String.format("%.1f%% %s", e.getValue() * 100, name);
			g2.drawString(line, (int) (columnX + gp.tileSize * 0.75), rowY);

			currentRow++;
			if (currentRow >= itemsPerColumn) { currentRow = 0; currentColumn++; }
		}

		if (gp.keyH.sPressed && !showMessage) {
			gp.keyH.sPressed = false;
			currentTask = null;
		}

		drawToolTips(null, "W: Perilyte   \u2190/\u2192: Depth", "Close", null);
	}

	private String truncate(String text, int maxLength) {
		if (text.length() <= maxLength) return text;
		return text.substring(0, maxLength) + "...";
	}
}