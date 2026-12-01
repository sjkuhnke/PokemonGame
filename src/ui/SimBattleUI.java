package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Map;

import overworld.GamePanel;
import pokemon.*;
import puzzle.Puzzle;
import util.Pair;
import util.Print;
import util.Task;
import util.ToolTip;

public class SimBattleUI extends BattleUI {
	
	// PARLAY STATE
	public ArrayList<Pair<Double, String>> parlaySheet;
	public Pair<Pokemon, Double> p1Moves;
	public Pair<Pokemon, Double> p2Moves;
	public Pair<Pokemon, String> p1Switch;
	public Pair<Pokemon, String> p2Switch;
	public Pokemon p1SwitchTarget, p2SwitchTarget;
	public boolean p1SwitchPivot, p2SwitchPivot;

	public static final class MoveOdds {
		public final Pokemon mon;
		public final Move chosen;
		public final Map<Move, Double> pct;

		public MoveOdds(Pokemon mon, Move chosen, Map<Move, Double> pct) {
			this.mon = mon;
			this.chosen = chosen;
			this.pct = pct;
		}
	}
	
	public MoveOdds p1MoveOdds;
	public MoveOdds p2MoveOdds;

	// AUTOPLAY STATE
	BufferedImage autoplayOff;
	BufferedImage autoplayOn;
	boolean autoplay;
	boolean startAutoplay;

	// BETTING STATE
	public int choice;
	public int[] simOdds;
	public int[] odds;
	public int betPayout;

	// PARLAY PROCESSING
	public int currentParlay = -1;
	private boolean parlayDone = true;
	private int parlayPayout = -1;
	private boolean payParlay;
	private boolean awarded;

	public SimBattleUI(GamePanel gp) {
		super(gp);
		
		autoplayOff = setup("/battle/autoplay-off", 0.75);
		autoplayOn = setup("/battle/autoplay-on", 0.75);
	}
	
	@Override
	public void showMessage(String message) {
		super.showMessage(message);
	}

	@Override
	public void draw(Graphics2D g2) {
		super.draw(g2);
		
		if (subState != INFO_STATE && !showFoeSummary && !showParlays && (currentTask == null || currentTask.type != Task.PAYOUT)) {
			if (currentAbility == null && (currentTask == null || currentTask.type != Task.PARLAY)) {
				drawAutoplayWindow();
			}
			drawBetInfo();
		}
		
		drawKeyStrokes();
	}
	
	private void drawBetInfo() {
		int x = 12;
		int y = 56;
		
		g2.setFont(g2.getFont().deriveFont(24F));
		g2.setColor(Color.BLACK);
		
		g2.drawString(getBetCurrencyName(gauntlet) + ": " + gp.player.p.getBetCurrency(gauntlet), x, y);
		y += 28;
		
		g2.drawString("Bet: " + battleBet, x, y);
		y += 28;
		
		g2.drawString("Payout: " + betPayout, x, y);
		
		y += 8;
		g2.setStroke(new BasicStroke(2));
		g2.drawLine(x - 8, y, x + gp.tileSize * 3, y);
		g2.setStroke(new BasicStroke(3));
		
		y += 26;
		
		g2.drawString("Games Won: " + gp.player.p.gamesWon, x, y);
		y += 28;
		
		g2.drawString("Win Streak: " + gp.player.p.winStreak, x, y);
		
		if (currentTask != null && currentTask.type == Task.PARLAY) return;
		
		int userOdds = user.trainer.getFlagIndex() == 1 ? odds[0] : odds[1];
		int foeOdds = foe.trainer.getFlagIndex() == 1 ? odds[0] : odds[1];
		
		g2.drawString(formatOdds(userOdds), 400, 280);
		g2.drawString(formatOdds(foeOdds), 290, 30);
	}

	@Override
	protected void endTask() {
		super.endTask();
	}
	
	@Override
	protected void cooldownState() {
		super.cooldownState();
	}
	
	@Override
	protected void taskState() {
		super.taskState();
	}
	
	@Override
	protected void startFoePrecompute() {
		// turn() decides both sides itself
	}
	
	@Override
	protected void drawAbility() {
		super.drawAbility();
	}
	
	@Override
	protected void drawTask() {
		super.drawTask();
		
		if (currentTask != null) {
			switch (currentTask.type) {
			case Task.PAYOUT:
				drawBetPayout();
				break;
			case Task.PARLAY:
				dialogueState = DIALOGUE_FREE_STATE;
				currentDialogue = "";
				drawParlayPayout();
				break;
			}
		}
	}
	
	private void drawParlayPayout() {
		drawParlaySheet(false);
		drawParlays();
		
		int x = gp.tileSize / 2;
		int y = gp.tileSize * 5;
		int width = (int) (gp.tileSize * 4.5);
		int height = (int) (gp.tileSize * 6.5);
		
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize / 2;
		y += gp.tileSize * 2;
		g2.setFont(g2.getFont().deriveFont(24F));
		
		int lineHeight = (int) (gp.tileSize * 0.75);
		int[] stats = Pokemon.field.getStats();
		
		for (int i = 0; i < MAX_PARLAYS; i++) {
			g2.setColor(Color.WHITE);
			g2.drawString("Line " + (i + 1) + ":", x, y);
			
			if (i > currentParlay) {
				y += lineHeight;
				continue;
			}
			
			String text;
			Color color;
			
			if (parlays[i] == 0) {
				text = "N/A";
				color = Color.GRAY;
			} else {
				boolean correct = parlays[i] > 0 ? stats[i] > parlaySheet.get(i).getFirst() : stats[i] < parlaySheet.get(i).getFirst();
				text = correct ? "Correct!" : "Incorrect";
				color = correct ? Color.GREEN : Color.RED;
			}
			
			g2.setColor(color);
			g2.drawString(text, getRightAlignedTextX(text, (int) (x + gp.tileSize * 3.5)), y);
			
			y += lineHeight;
		}
		
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(28F));
		String string1 = "Parlay Sheet";
		g2.drawString(string1, getCenterAlignedTextX(string1, (int) (gp.tileSize * 2.75)), (int) (gp.tileSize * 5.75));
		String string2 = "Payout: " + commandNum;
		g2.drawString(string2, getCenterAlignedTextX(string2, (int) (gp.tileSize * 2.75)), (int) (gp.tileSize * 6.3));
		
		if (currentParlay < MAX_PARLAYS) {
			if (!parlayDone) {
				cooldownCounter++;
				if (!awarded) {
					boolean correct = parlays[currentParlay] != 0;
					correct = correct
							? parlays[currentParlay] > 0
									? stats[currentParlay] > parlaySheet.get(currentParlay).getFirst()
									: stats[currentParlay] < parlaySheet.get(currentParlay).getFirst()
							: false;
					if (correct) {
						gp.player.p.gamesWon++;
						awarded = true;
					}
				}
				if (cooldownCounter >= 15) {
					cooldownCounter = 0;
					parlayDone = true;
					awarded = false;
				}
			} else {
				cooldownCounter++;
				if (cooldownCounter >= 30) {
					cooldownCounter = 0;
					parlayDone = false;
					awarded = false;
					currentParlay++;
				}
			}
		} else if (!payParlay) {
			if (parlayPayout == -1) {
				double[] expectedValues = new double[MAX_PARLAYS];
				for (int i = 0; i < MAX_PARLAYS; i++) expectedValues[i] = parlaySheet.get(i).getFirst();
				parlayPayout = SimBattleUI.calculateParlayPayout(parlays, expectedValues, Pokemon.field.getStats(), parlayBet, -1);
				int activeBets = 0;
				for (int b : parlays) if (b != 0) activeBets++;
				parlayStake = parlayBet * activeBets;
				if (activeBets == 0) { // nothing was bet, so there's nothing to pay out or wait for
					finishParlay();
					return;
				}
			}
			boolean skip = gp.keyH.wPressed;
			if (skip) {
				gp.keyH.wPressed = false;
				commandNum = parlayPayout;
			}
			if (commandNum < parlayPayout) {
				commandNum = Math.min(parlayPayout, commandNum + Math.max(1, parlayPayout / 30));
			} else {
				cooldownCounter++;
				if (skip || cooldownCounter >= 60) {
					cooldownCounter = 0;
					payParlay = true;
				}
			}
			drawToolTips("Skip", null, null, null);
		} else {
			if (!payoutRunning) {
				int gross = parlayPayout;
				String label = gross >= parlayStake ? "PARLAY WIN!" : gross > 0 ? "PARTIAL PAYOUT" : "PARLAY LOST";
				startPayoutAnimation(gross > 0 ? gross : -parlayStake, label, "Net " + signed(gross - parlayStake), gauntlet);
				payoutRunning = true;
			}
			boolean done = tickPayout();
			commandNum = payoutAmount > 0 ? payoutAmount - displayedPayout : 0; // the sheet's "Payout:" counts down as the wallet fills
			if (done) finishParlay();
		}
	}
	
	private void finishParlay() {
		commandNum = 0;
		cooldownCounter = 0;
		currentParlay = -1;
		parlayPayout = -1;
		parlayDone = true;
		payParlay = false;
		payoutRunning = false;
		currentTask = null;
	}

	@Override
	protected void drawIdleScreen() {
		if (autoplay && startAutoplay) {
			subState = TASK_STATE;
			turn();
			return;
		}
		startAutoplay = false;
		currentDialogue = "What will\n" + user.nickname + " do?";
		drawDialogueScreen(false);
		drawCalcWindow();
		if (gp.keyH.calcPressed) {
			gp.keyH.calcPressed = false;
			Item.useCalc(user, null, foe, true);
		}
		drawActionScreen(user);
		String dText = foe.trainerOwned() ? "Foe" : null;
		if (!showFoeSummary) drawToolTips("OK", null, "Auto", dText, "Calc");
	}
	
	@Override
	protected void drawUser() {
		super.drawUser();
	}
	
	@Override
	protected void drawFoe() {
		super.drawFoe();
	}
	
	@Override
	protected void drawCaughtIndicator() {
		return;
	}
	
	@Override
	protected void drawUserParty() {
		super.drawUserParty();
	}
	
	@Override
	protected void drawFoeParty() {
		super.drawFoeParty();
	}
	
	@Override
	protected void drawStatus(Pokemon p) {
		if (p.trainer == user.trainer) { // changed p.playerOwned() to p == user
			if (userStatus != Status.HEALTHY) g2.drawImage(userStatus.getImage(), 339, 326, null);
		} else {
			if (foeStatus != Status.HEALTHY) g2.drawImage(foeStatus.getImage(), 232, 78, null);
		}
	}
	
	@Override
	protected void drawTypes(Pokemon p) {
		super.drawTypes(p);
	}
	
	@Override
	protected void drawHPImage(Pokemon p) {
		if (p.trainer == user.trainer) { // same as above
			g2.drawImage(userHPBar, 302, 280, null);
		} else {
			g2.drawImage(foeHPBar, 222, 39, null);
		}
	}
	
	@Override
	protected void drawUserHP() {
		super.drawUserHP();
		
	}
	
	@Override
	protected void drawDialogueState() {
		int x = gp.screenWidth - gp.tileSize;
		int y = gp.screenHeight - gp.tileSize;
		int width = gp.tileSize / 2;
		int height = gp.tileSize / 2;
		g2.setColor(Color.WHITE);
		g2.fillPolygon(new int[] {x, (x + width), (x + width / 2)}, new int[] {y, y, y + height}, 3);
		if (gp.keyH.wPressed || autoplay) {
			gp.keyH.wPressed = false;
			switch(subState) {
			case STARTING_STATE:
				setStartingTasks();
				subState = TASK_STATE;
				break;
			case END_STATE:
				if (gauntlet) {
					Puzzle puzzle = gp.puzzleM.getCurrentPuzzle(gp.currentMap);
					puzzle.update(gp.player.p.getBetCurrency(gauntlet));
				}
				if (tasks.isEmpty()) {
					user.setVisible(false);
					gp.saveGame(gp.player.p, true);
					Pokemon.field = new Field();
					Print.endBattleLog("Sim Battle");
					gp.gameState = GamePanel.PLAY_STATE;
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
	
	@Override
	protected void setStartingTasks() {
		field = new Field();
		user.getFieldEffects().clear();
		foe.getFieldEffects().clear();
		Pokemon.field = field;
		userHP = user.currentHP;
		maxUserHP = user.getStat(0);
		foeHP = foe.currentHP;
		maxFoeHP = foe.getStat(0);
		catchable = false;
		
		Task.addSwapInTask(foe, false);
		foeFainted = foe.trainer.getNumFainted();
		Task.addSwapInTask(user, true);
		Pokemon fasterInit = user.getFaster(foe, 0, 0, field);
		Pokemon slowerInit = fasterInit == user ? foe : user;
		fasterInit.swapIn(slowerInit, true);
		slowerInit.swapIn(fasterInit, true);
	}
	
	@Override
	protected void drawFoePokeball(boolean arriving, Item ballType) {
		super.drawFoePokeball(arriving, ballType);
	}
	
	@Override
	protected void drawFoePokeball(boolean arriving) {
		super.drawFoePokeball(arriving);
	}
	
	@Override
	protected void drawUserPokeball(boolean arriving) {
		super.drawUserPokeball(arriving);
	}
	
	@Override
	protected void drawFoeSprite(Pokemon p) {
		super.drawFoeSprite(p);
	}
	
	@Override
	protected void drawUserSprite(Pokemon p) {
		super.drawUserSprite(p);
	}
	
	@Override
	protected void drawHPBar(Pokemon p, double amt, double maxHP) {
		double hpRatio = amt / maxHP;
		g2.setColor(getHPBarColor(hpRatio));
		int x;
		int y;
		int width = amt == 0 ? 0 : Math.max((int) (hpRatio * 120), 1);
		int height = 8;
		if (p.trainer == user.trainer) { // same as above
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
	
	@Override
	protected void drawExpBar() {
		return;		
	}
	
	@Override
	protected void drawNameLabel(Pokemon p, String name, int level) {
		g2.setColor(Color.BLACK);
		g2.setFont(g2.getFont().deriveFont(24F));
		
		int x;
		int y;
		int levelX;
		int levelY;
		g2.setFont(g2.getFont().deriveFont(getFontSize(name, gp.tileSize * 2.5F)));
		
		if (p.trainer == user.trainer) { // same as above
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
	
	@Override
	protected String getStateName() {
		return super.getStateName();
	}
	
	@Override
	protected String getDialogueStateName() {
		return super.getDialogueStateName();
	}
	
	@Override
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
		g2.drawString("TURN", x + 30, y + 50);
		if (commandNum == 0) {
			g2.drawRoundRect(x, y, width, height, 10, 10);
			if (gp.keyH.wPressed && !showFoeSummary) {
				gp.keyH.wPressed = false;
				subState = TASK_STATE;
				startAutoplay = true;
				turn();
			}
		}
		
		x += width + gp.tileSize;
		g2.setColor(Color.GREEN.darker());
		g2.fillRoundRect(x, y, width, height, 10, 10);
		g2.setColor(Color.WHITE);
		g2.drawString("SWITCH", x + 30, y + 50);
		if (commandNum == 1) {
			g2.drawRoundRect(x, y, width, height, 10, 10);
			if (gp.keyH.wPressed && !showFoeSummary) {
				gp.keyH.wPressed = false;
				Pokemon tmp = user;
				user = foe;
				foe = tmp;
				
				userHP = user.currentHP;
				foeHP = foe.currentHP;
				maxUserHP = user.getStat(0);
				maxFoeHP = foe.getStat(0);
				userStatus = user.status;
				foeStatus = foe.status;
				userLevel = user.level;
				String temp = foeName;
				foeName = userName;
				userName = temp;
				PType[] typeTemp = foeType;
				foeType = userType;
				userType = typeTemp;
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
		g2.drawString("SHEET", x + 30, y + 50);
		if (commandNum == 3) {
			g2.drawRoundRect(x, y, width, height, 10, 10);
			if (gp.keyH.wPressed && !showFoeSummary) {
				gp.keyH.wPressed = false;
				showParlays = true;
			}
		}
		
		if (gp.keyH.dPressed) {
			gp.keyH.dPressed = false;
			if (foe.trainerOwned()) {
				if (foeSummary == null && !showFoeSummary) foeSummary = foe;
				if (showFoeSummary) foeSummary = null;
				moveSummaryNum = -1;
				showFoeSummary = !showFoeSummary;
			}
		}
		if (gp.keyH.upPressed) {
			if (commandNum > 1 && !showFoeSummary && !showParlays) {
				gp.keyH.upPressed = false;
				commandNum -= 2;
			}
		}
		if (gp.keyH.downPressed) {
			if (commandNum < 2 && !showFoeSummary && !showParlays) {
				gp.keyH.downPressed = false;
				commandNum += 2;
			}
		}
		if (gp.keyH.leftPressed) {
			if (!gp.simBattleUI.showFoeSummary && !gp.simBattleUI.showParlays && gp.simBattleUI.commandNum >= 0 && gp.simBattleUI.commandNum % 2 == 1) {
				gp.keyH.leftPressed = false;
				commandNum--;
			}
		}
		if (gp.keyH.rightPressed) {
			if (!gp.simBattleUI.showFoeSummary && !gp.simBattleUI.showParlays && gp.simBattleUI.commandNum >= 0 && gp.simBattleUI.commandNum % 2 == 0) {
				gp.keyH.rightPressed = false;
				commandNum++;
			}
		}
		
		if (showFoeSummary) {
			drawFoeSummaryParty();
			drawSummary(foeSummary, user);
			if (gp.keyH.sPressed) {
				gp.keyH.sPressed = false;
				if (moveSummaryNum < 0) {
					foeSummary = null;
					showFoeSummary = false;
				} else {
					moveSummaryNum = -1;
				}
			}
			if (gp.keyH.leftPressed) {
				gp.keyH.leftPressed = false;
				if (foeSummary.trainer != null && moveSummaryNum < 0) {
					int currentIndex = foeSummary.trainer.indexOf(foeSummary);
					currentIndex = (currentIndex - 1 + foeSummary.trainer.team.length) % foeSummary.trainer.team.length;
					foeSummary = foeSummary.trainer.team[currentIndex];
				}
			}
			if (gp.keyH.rightPressed) {
				gp.keyH.rightPressed = false;
				if (foeSummary.trainer != null && moveSummaryNum < 0) {
					int currentIndex = foeSummary.trainer.indexOf(foeSummary);
					currentIndex = (currentIndex + 1) % foeSummary.trainer.team.length;
					foeSummary = foeSummary.trainer.team[currentIndex];
				}
			}
		} else if (showParlays) {
			drawParlaySheet(false);
			drawParlays();
		}
	}
	
	private void drawParlays() {
		int x = gp.tileSize * 11;
		int y = gp.tileSize / 2;
		int width = gp.tileSize * 5;
		int height = (int) (gp.tileSize * 11.25);
		
		drawSubWindow(x, y, width, height);
		
		x += gp.tileSize / 3;
		y += gp.tileSize;
		
		int lineSpacing = (int) (gp.tileSize * 1.75); // Match the parlay spacing
		
		String[] labels = {"crits:", "misses:", "super effective hits:", "switches:", "knockouts:", "total turns:"};
		double[] expectedValues = {
			parlaySheet.get(0).getFirst(),
			parlaySheet.get(1).getFirst(),
			parlaySheet.get(2).getFirst(),
			parlaySheet.get(3).getFirst(),
			parlaySheet.get(4).getFirst(),
			parlaySheet.get(5).getFirst()
		};
		int[] actualValues = Pokemon.field.getStats();
		
		g2.setFont(g2.getFont().deriveFont(24F));
		
		for (int i = 0; i < labels.length; i++) {
			g2.setColor(Color.WHITE);
			g2.drawString(labels[i], x, y);

			int guess = parlays[i]; // Player's guess: 1 (over), -1 (under), 0 (no guess)
			int actual = actualValues[i];
			double expected = expectedValues[i];

			// Determine text color
			if (guess == 1) { // Player guessed "over"
				g2.setColor(actual >= expected ? Color.GREEN : Color.RED);
			} else if (guess == -1) { // Player guessed "under"
				g2.setColor(actual < expected ? Color.GREEN : Color.RED);
			} else { // No guess made
				g2.setColor(Color.GRAY);
			}

			g2.drawString(String.valueOf(actual), (int) (x + gp.tileSize * 3.85), y);
			y += lineSpacing;
		}

	}

	@Override
	protected void drawFoeSummaryParty() {
		super.drawFoeSummaryParty();
	}
	
	@Override
	protected void drawMoveSelectionScreen() {
		super.drawMoveSelectionScreen();
	}
	
	@Override
	protected void drawCalcWindow() {
		super.drawCalcWindow();
	}
	
	@Override
	protected void drawCatchWindow() {
		return;
	}
	
	protected void drawAutoplayWindow() {
		g2.setFont(g2.getFont().deriveFont(24F));
		int x = gp.screenWidth - (gp.tileSize * 4);
		int y = (int) (gp.screenHeight - (gp.tileSize * 5.5));
		int width = gp.tileSize * 2;
		int height = (int) (gp.tileSize * 1.5);
		
		drawSubWindow(x, y, width, height, 125);
		x += gp.tileSize / 4;
		y += gp.tileSize / 4;
		BufferedImage autoIcon = autoplay ? autoplayOn : autoplayOff;
		g2.drawImage(autoIcon, x, y, null);
		
		x += gp.tileSize;
		y += gp.tileSize * 0.75;
		
		ToolTip autoplayKey = new ToolTip(gp, "", "", true, gp.config.sKey);
		g2.drawString(autoplayKey.toString(), x, y);
		
		if (gp.keyH.sPressed) {
			gp.keyH.sPressed = false;
			autoplay = !autoplay;
			if (subState != IDLE_STATE) startAutoplay = true;
		}
	}
	
	@Override
	protected void drawPartySelectionScreen() {
		super.drawPartySelectionScreen();
	}
	
	@Override
	protected void drawActionBackground(Pokemon p, int x, int y, int width, int height) {
		super.drawActionBackground(p, x, y, width, height);
	}
	
	@Override
	protected void drawMoves() {
		super.drawMoves();
	}
	
	/**
	 * The reason line printed under "X withdrew Y!": the AI's recorded reason when it is withdrawing {@code p} for the mon it
	 * planned, or, when a different mon comes in (a pivot that moved second gets a free switch, chosen after the foe's move),
	 * a line naming both. Consumes {@code p}'s recorded plan, so a later swap-out of the same mon this turn gets no reason.
	 * Called from {@code Task.addSwapOutTask} with the replacement {@code Trainer.swap} is about to bring in (null if unknown).
	 */
	public String takeSwitchReason(Pokemon p, Pokemon replacement) {
		String rsn;
		Pokemon planned;
		boolean pivot;
		if (p1Switch != null && p1Switch.getFirst() == p) {
			rsn = p1Switch.getSecond();
			planned = p1SwitchTarget;
			pivot = p1SwitchPivot;
			p1Switch = null;
			p1SwitchTarget = null;
			p1SwitchPivot = false;
		} else if (p2Switch != null && p2Switch.getFirst() == p) {
			rsn = p2Switch.getSecond();
			planned = p2SwitchTarget;
			pivot = p2SwitchPivot;
			p2Switch = null;
			p2SwitchTarget = null;
			p2SwitchPivot = false;
		} else {
			return "";
		}
		if (planned == null || replacement == null || planned == replacement) return rsn;
		String why = pivot ? "it moved after the foe, so the replacement was chosen for the new board"
				: "the replacement differed from the plan";
		return Item.breakString(String.format("[Planned %s, but %s came in: %s]\n", planned, replacement, why), 63);
	}

	public void turn() {
		Pokemon p1 = user;
		Pokemon p2 = foe;
		
		p1Moves = null;
		p2Moves = null;
		p1MoveOdds = null;
		p2MoveOdds = null;
		p1Switch = null;
		p2Switch = null;
		p1SwitchTarget = null;
		p2SwitchTarget = null;
		p1SwitchPivot = false;
		p2SwitchPivot = false;
		Move uMove = p1.resolveDecision(p1.bestMove2(p2, Player.HARD));
		Move fMove = p2.resolveDecision(p2.bestMove2(p1, Player.HARD));
		
		int uP, fP;
		uP = uMove == null ? 0 : uMove.getPriority(p1);
		fP = fMove == null ? 0 : fMove.getPriority(p2);
		
		if (uMove != null && fMove != null && !p1.hasStatus(Status.SWAP)
				&& !p2.hasStatus(Status.SWAP)) {
			uP = p1.checkQuickClaw(uP);
			fP = p2.checkQuickClaw(fP);
		}
		if (uMove != null) uP = p1.checkCustap(uP, p2);
		if (fMove != null) fP = p2.checkCustap(fP, p1);
		
		Pokemon faster;
		Pokemon slower;
		
		if (uMove == null || fMove == null) {
			faster = uMove == null ? p1 : p2;
		} else {
			faster = p1.getFaster(p2, uP, fP, field);
		}
		
		slower = faster == p1 ? p2 : p1;
		
		Move fastMove = faster == p1 ? uMove : fMove;
		Move slowMove = faster == p1 ? fMove : uMove;
		
		boolean fastCanMove = true;
		boolean slowCanMove = true;
		
		int fasterSwitchSlot = faster.hasStatus(Status.SWAP) ? faster.getStatusNum(Status.SWAP) : FREE_SWITCH;
		int slowerSwitchSlot = slower.hasStatus(Status.SWAP) ? slower.getStatusNum(Status.SWAP) : FREE_SWITCH;
		
		if (fasterSwitchSlot > 0) {
			faster = faster.trainer.swapOut2(slower, fasterSwitchSlot, false, faster.trainer.hasUser(user));
			fastMove = null;
			fastCanMove = false;
		}
		
		if (slowerSwitchSlot > 0) {
			slower = slower.trainer.swapOut2(faster, slowerSwitchSlot, false, slower.trainer.hasUser(user));
			slowMove = null;
			slowCanMove = false;
		}
		
		if (fastMove == Move.SUCKER_PUNCH && (slowMove == null || slowMove.cat == 2)) fastMove = Move.FAILED_SUCKER;
		
		if (fastCanMove) {
			faster.moveInit(slower, fastMove, true);
			faster = faster.trainer.getCurrent();
			slower = slower.trainer.getCurrent();
		}
		
		// Check for swap
		if (faster.trainer.hasValidMembers(slower) && fastCanMove && !slower.trainer.wiped() && faster.hasStatus(Status.SWITCHING)) {
			faster = faster.trainer.swapOut2(slower, faster.getStatusNum(Status.SWITCHING), faster.lastMoveUsed == Move.BATON_PASS, faster.trainer.hasUser(user)); // planned slot if it pivoted first (as BattleUI / SelfPlay); 0 = free switch
		}
		// Check for swap
		if (slower.trainer.hasValidMembers(faster) && !faster.trainer.wiped() && slower.hasStatus(Status.SWITCHING)) {
			slower = slower.trainer.swapOut2(faster, FREE_SWITCH, false, slower.trainer.hasUser(user));
			slowCanMove = false;
		}
		
		// fast can switch out so the fastMove check needs to be here
		if (slowMove == Move.SUCKER_PUNCH && (fastMove == null || fastMove.cat == 2)) slowMove = Move.FAILED_SUCKER;
		
		if (slowCanMove) {
			slower.moveInit(faster, slowMove, false);
			faster = faster.trainer.getCurrent();
			slower = slower.trainer.getCurrent();
		}
		
		// Check for swap
		if (slower.trainer.hasValidMembers(faster) && slowCanMove && !faster.trainer.wiped() && slower.hasStatus(Status.SWITCHING)) {
			slower = slower.trainer.swapOut2(faster, FREE_SWITCH, slower.lastMoveUsed == Move.BATON_PASS, slower.trainer.hasUser(user));
		}
		// Check for swap
 		if (faster.trainer.hasValidMembers(slower) && !slower.trainer.wiped() && faster.hasStatus(Status.SWITCHING)) {
 			faster = faster.trainer.swapOut2(slower, FREE_SWITCH, false, faster.trainer.hasUser(user));
 		}
		
		if (fastMove != null || slowMove != null) {
			if (!faster.trainer.wiped() && !slower.trainer.wiped()) faster.endOfTurn(slower);
			if (!faster.trainer.wiped() && !slower.trainer.wiped()) slower.endOfTurn(faster);
			if (!faster.trainer.wiped() && !slower.trainer.wiped()) {
				field.endOfTurn(faster, slower);
			} else {
				field.turns++;
			}
		}
		
		for (int j = 0; j < 2; j++) {
			Pokemon p;
			if (j == 0) {
				p = faster;
			} else {
				p = slower;
			}
			Pokemon foe = p == faster ? slower : faster;
			Pokemon next = p.trainer.getCurrent();
			while (next.isFainted()) {
				if (next.trainer.hasNext()) {
					boolean userSide = next.trainer.hasUser(user);
					next = next.trainer.next(foe, userSide);
					Task.addSwapInTask(next, userSide);
					next.swapIn(foe, true);
				} else {
					break;
				}
			}
		}
		if (!faster.trainer.wiped() && slower.trainer.wiped()) {
			endSim(faster.trainer, slower.trainer);
		} else if (faster.trainer.wiped() && !slower.trainer.wiped()) {
			endSim(slower.trainer, faster.trainer);
		} else if (faster.trainer.wiped() && slower.trainer.wiped()) {
			endSim(null, null);
		}
	}
	
	private void endSim(Trainer winner, Trainer loser) {
		gp.saveGame(gp.player.p, true);
		
		boolean draw = winner == null || loser == null;
		boolean win = draw ? false : winner.getFlagIndex() == choice;
		
		int mode = win ? 1 : draw ? -1 : 0;
		
		int payout = draw ? battleBet : win ? calculatePayout(battleBet, choice - 1, simOdds) : -1;
		
		String line1 = draw ? "It's a draw: bet was returned!" : winner.getName() + " defeated " + loser.getName() + "!";
		String line2 = draw ? "" : win ? "You guessed correctly!\nWon " + payout + " coins!" : "You guessed incorrectly!\nLost " + battleBet + " coins.";
		
		Task t = Task.addTask(Task.PAYOUT, line1 + "\n" + line2);
		t.counter = payout;
		t.start = mode;
		
		Task.addTask(Task.PARLAY, "");
		
		Task.addTask(Task.END, "Thanks for playing!");
	}
	
	@Override
	protected boolean hasAlive() {
		return super.hasAlive();
	}
	
	@Override
	public void drawParty(Item item) {
		super.drawParty(item);
	}
	
	@Override
	protected void drawInfo() {
		super.drawInfo();
	}

	@Override
	protected void startingState() {
		showMessage("A battle is started between " + user.trainer.toString() + " and " + foe.trainer.toString() + "!");
		userStatus = user.status;
		foeStatus = foe.status;
		betPayout = calculatePayout(battleBet, choice - 1, simOdds);
	}

	public static int calculatePayout(int wager, int trainerGuess, int[] odds) {
		int americanOdds = UI.calculateOdds(odds, trainerGuess);
		
		if (americanOdds > 0) {
			return (int) Math.ceil(wager * (americanOdds / 100.0 + 1)); // Payout for underdogs
		} else {
			return (int) Math.ceil(wager * (100.0 / -americanOdds + 1)); // Payout for favorites
		}
	}

	public static String formatOdds(int americanOdds) {
		return String.format("Odds: %s%d", americanOdds >= 0 ? "+" : "", americanOdds);
	}
	
	public static int calculateParlayPayout(int[] parlayBets, double[] lines, int[] actualResults, int wager, int numCorrect) {
		double baseMultiplier = 1.8; // Payout for individual parlays
		double[] bonusMultipliers = {0.0, 0.0, 0.0, 0.5, 1.5, 2.0, 4.0}; // Bonus multipliers based on correct bets
		int correctBets = 0;
		int betsMade = 0;

		for (int i = 0; i < parlayBets.length; i++) {
			if (parlayBets[i] != 0) { // Player placed a bet
				betsMade++;
				if (lines == null) {
					correctBets = numCorrect > 0 ? numCorrect : 1;
					continue;
				}
				if (actualResults == null ||
						(parlayBets[i] > 0 && lines[i] < actualResults[i]) ||
						(parlayBets[i] < 0 && lines[i] > actualResults[i])) {
					correctBets++;
				}
			}
		}

		// Base payout calculation
		double payout = correctBets * baseMultiplier * wager;

		// Apply bonus if applicable
		if (betsMade > 0) {
			payout += bonusMultipliers[correctBets] * wager;
		}

		return (int) Math.ceil(payout); // Round up to the nearest whole coin
	}
	
	private static final int PAYOUT_HOLD_FRAMES = 120;
	private boolean payoutRunning;
	private int parlayStake;

	private static String signed(int n) { return (n >= 0 ? "+" : "") + n; }

	/** One frame of the shared animation: pays the wallet in step with the counter, handles skip. True when it's time to move on. */
	private boolean tickPayout() {
		int delta = updatePayoutAnimation();
		if (payoutAmount > 0) gp.player.p.addBetCurrency(gauntlet, delta);

		boolean pressed = gp.keyH.wPressed;
		if (pressed) gp.keyH.wPressed = false;
		boolean finish = false;
		if (pressed) {
			if (!payoutComplete) {
				int rest = skipPayoutAnimation();
				if (payoutAmount > 0) gp.player.p.addBetCurrency(gauntlet, rest);
			} else {
				finish = true; // second press: don't wait out the hold timer
			}
		}
		drawPayoutPanel(gp.tileSize * 5, gp.tileSize * 2);
		drawToolTips(payoutComplete ? "Continue" : "Skip", null, null, null);
		return finish || (payoutComplete && payoutCounter > PAYOUT_HOLD_FRAMES);
	}

	private void drawBetPayout() {
		currentDialogue = currentTask.message;
		int mode = currentTask.start; // 1 = win, 0 = lose, -1 = draw
		if (!payoutRunning) {
			int stake = battleBet;
			int gross = mode == 1 ? currentTask.counter : mode == -1 ? stake : 0; // what goes back into the wallet
			String label = mode == 1 ? "YOU WIN!" : mode == -1 ? "DRAW" : "YOU LOSE";
			String sub = mode == -1 ? "Bet returned" : "Net " + signed(gross - stake);
			startPayoutAnimation(gross > 0 ? gross : -stake, label, sub, gauntlet);
			if (mode == 1) {
				gp.player.p.gamesWon++;
				gp.player.p.winStreak++;
			} else if (mode == 0) {
				gp.player.p.winStreak = 0;
			}
			battleBet = 0;
			betPayout = 0;
			payoutRunning = true;
			return;
		}
		boolean done = tickPayout();
		betPayout = mode == 1 ? Math.max(0, payoutAmount - displayedPayout) : 0; // sidebar counts down as the wallet fills
		if (done) {
			payoutRunning = false;
			currentTask = null;
		}
	}

}