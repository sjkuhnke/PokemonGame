package overworld;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.function.Consumer;

import docs.GiftEncounter;
import entity.*;
import pokemon.*;
import puzzle.Puzzle;
import util.Task;

public class Script {
	
	private GamePanel gp;
	private PlayerCharacter player;
	private Player p;
	private HashMap<Double, Consumer<Entity>> scriptMap;
	public static ArrayList<GiftEncounter> giftEncounters;
	
	public Script(GamePanel gp) {
		this.gp = gp;
		this.player = gp.player;
		this.p = gp.player.p;
		scriptMap = new HashMap<>();
		initializeScripts();
	}
	
	private void initializeScripts() {
		giftEncounters = new ArrayList<>();
		scriptMap.put(52.0, (npc) -> { // professor dad
			boolean askAboutShadow = true;
			if (!p.flag[0][0]) {
				p.flag[0][0] = true;
				Task.addTask(Task.DIALOGUE, npc, "Well hiya there son!");
				Task.addTask(Task.DIALOGUE, npc, "Welcome to the wonderful world of Pokemon! I'm sure you're familiar with them considering your old man is a top scientist here in Xhenos.");
				Task.addTask(Task.DIALOGUE, npc, "But, as a reminder, Pokemon are pocket monsters with unique typings and traits that coexist with us humans.");
				Task.addTask(Task.DIALOGUE, npc, "And I think it's high time you go on a Pokemon adventure of your own, get outta town, and see what this region has to offer.");
				Task.addTask(Task.DIALOGUE, npc, "You see that machine over there son? I've started a program to help new trainers, and you and two other bright young boys are to be the first participants.");
				Task.addTask(Task.DIALOGUE, npc, "Inside that machine holds three Pokemon I have chosen to be the starting options. So go pick your starter!");
			} else if (p.flag[0][0] && !p.flag[0][1]) {
				Task.addTask(Task.DIALOGUE, npc, "Go ahead, go pick your starter from my machine! The world of Xhenos awaits!");
			} else if (p.flag[0][1] && !p.flag[0][2]) {
				p.flag[0][2] = true;
				Task.addTask(Task.DIALOGUE, npc, "You picked " + p.team[0].getName() + "? Wonderful pick! It seems very eager to get out and explore, as I'm sure you are too.");
				Task.addTask(Task.DIALOGUE, npc, "But!");
				Task.addTask(Task.DIALOGUE, npc, "As your Dad, I must make sure you have adequate equipment to not get lost out there.");
				Task.addTask(Task.DIALOGUE, npc, "So first, I'm giving you this digital map, equipped with Cellular Data that will always update with where you are!");
				Task t = Task.addTask(Task.TEXT, "You got the Map!", 5);
				t.ui = Task.MENU_ICON;
				Task.addTask(Task.DIALOGUE, npc, "And as your Professor, I need your help for collecting as much data about the Pokemon inhabiting our world with us!");
				Task.addTask(Task.DIALOGUE, npc, "This little doohickey is the Neodex! In a region as unique as ours, I've had to make plenty of modifications to account for them.");
				Task.addTask(Task.DIALOGUE, npc, "It's one of my finest inventions yet, and I even got help from Professor Oak, the greatest professor of all time!");
				Task.addTask(Task.DIALOGUE, npc, "Instead of Rotom, it taps into a shared database that allows for identifying new forms for old Pokemon. Give it a whirl!");
				t = Task.addTask(Task.TEXT, "You got the Pokedex!", 0);
				t.ui = Task.MENU_ICON;
				Task.addTask(Task.DIALOGUE, npc, "Oh right! Speaking of collecting data, I made a little something to help you find as many different species as you can.");
				t = Task.addTask(Task.ITEM, "");
				t.item = Item.DEX_NAV;
				Task.addTask(Task.DIALOGUE, npc, "Just open your bag and open the \"Key Items\" pocket, you should see it there. When you're near grass, it'll show you the Pokemon there!");
				Task.addTask(Task.DIALOGUE, npc, "I would've installed it in the Neodex, but I have all of the slots reserved for special database add-ons to keep track of all the unique forms here.");
				Task.addTask(Task.DIALOGUE, npc, "Speaking of which, as you know son, my specialty as a Professor is studying Shadow Pokemon.");
				Task.addTask(Task.DIALOGUE, npc, "These Pokemon had their DNA changed long ago by the meteor in Shadow Ravine, which happens to be just north of here.");
				Task.addTask(Task.DIALOGUE, npc, "They often have taken Dark and Ghost typings, and have significant changes in mentality, similar to Xhenovian Pokemon.");
				Task.addTask(Task.DIALOGUE, npc, "Here, can I see your Pokedex for a second?");
				Task.addTask(Task.DIALOGUE, npc, "...");
				Task.addTask(Task.DIALOGUE, npc, "There, I added a 'Shadow Pokedex' section to your Neodex. That way, if you run into any Shadow forms near Shadow Ravine, you can record them!");
				Task.addTask(Task.DIALOGUE, npc, "...What's that? Oh right, I should probably explain how to use the Neodex.");
				Task.addTask(Task.DIALOGUE, npc, "You can see a Pokemon you've registered in the Neodex and their information, like their moves, abilities, typings, and much more!");
				Task.addTask(Task.DIALOGUE, npc, "If you want to toggle which section you're in, just press the 'A' key and it will cycle through all of your sections you have installed!");
				Task.addTask(Task.DIALOGUE, npc, "Oh and one more thing! Oh my Arceus, I can't believe I almost forgot to tell you about my favorite creation yet!");
				Task.addTask(Task.DIALOGUE, npc, "You've always loved battling, so I made this just for you. A state of the line BATTLECALC 3000! Or you could just call it your calculator.");
				Task.addTask(Task.DIALOGUE, npc, "It provides accurate data during or outside of a battle, just press 'C', and you can check how much damage a move can do!");
				t = Task.addTask(Task.ITEM, "");
				t.item = Item.CALCULATOR;
				Task.addTask(Task.DIALOGUE, npc, "Now go out there and make me proud - and most importantly...");
				Task.addTask(Task.DIALOGUE, npc, "COLLECT THAT DATA!");
				Task.addTask(Task.UPDATE, "");
			} else if (p.flag[8][1] && !p.flag[8][2]) { // cutscene for lava surf
				p.flag[8][2] = true;
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', gp.tileSize * 37, player, false, 4);
				Task.addTask(Task.TURN, gp.npc[52][2], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "<@>! You're back! You're in one piece!");
				Task.addTask(Task.DIALOGUE, npc, "I mean - I knew you would be, but also I didn't, and I wrote two eulogies just in case.");
				Task.addTask(Task.DIALOGUE, npc, "BUT! You're here!");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('x', gp.tileSize * 32, npc, false, 4);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[52][2], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "And you must be the girlfriend! Robin said you were -");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, gp.npc[52][2], "Nope! I'm into women. And taken, thank you very much.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPOT, npc, "");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, npc, "Ah - right, yes - modern youth -");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "- uh, wonderful! Good for you!");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('y', gp.tileSize * 34, npc, false, 4);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Anyway! You saved the planet.");
				Task.addTask(Task.SLEEP, "", 70);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('x', gp.tileSize * 31, npc, false, 2);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "From a space god.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addNPCMoveTask('y', gp.tileSize * 36, npc, false, 4);
				Task.addTask(Task.SLEEP, "", 35);
				Task.addTask(Task.DIALOGUE, npc, "That deserves more than a fruit basket.");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.HM08;
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('x', gp.tileSize * 32, npc, false, 2);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "HM08 Lava Surf. Let's you cross lava, anywhere.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addNPCMoveTask('x', gp.tileSize * 31, npc, false, 2);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "I gave it to Scott and Fred too. They've been training together. Bonding. Being not-angsty.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPOT, player, "");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPEAK, player, "Wait - Fred? You gave Fred Lava Surf?");
				Task.addTask(Task.SPEAK, player, "You mean the half-alien formerly-Eclipse Fred?!");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "The very one. Apparently all it took was a near-apocalypse to work out his trust issues.");
				Task.addTask(Task.DIALOGUE, npc, "He and Scott have been inseparable. Real 'odd couple goes lava-boarding' situation.");
				Task.addTask(Task.DIALOGUE, npc, "They're somewhere out on Route 43, trying to reach Checkpoint Charlie past the lava.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "You should head that way too - it's Elite Four territory.");
				Task.addTask(Task.DIALOGUE, npc, "If you're serious about being the best, that's your next stop.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[52][2], "I was just thinking that. And now we've got the tech to get across lava.");
				Task.addTask(Task.DIALOGUE, gp.npc[52][2], "Professor, it was great to meet you.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[52][2], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, gp.npc[52][2], "And <@> - you better not keep me waiting. I've got a score to settle.");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "Shame she only likes girls. You two would've made a power couple.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Anyway - rest up if you need to, then get out there.");
				Task.addTask(Task.DIALOGUE, npc, "Xhenos is waiting. And your friends are too.");
				askAboutShadow = false;
			} else if (p.flag[8][2] && !p.flag[8][3] && !p.flag[8][4]) { // after lava surf but before fred or scott
				Task.addTask(Task.DIALOGUE, npc, "Well hiya there son!");
				Task.addTask(Task.DIALOGUE, npc, "All rested up? Route 43 just opened up now that you've got Lava Surf.");
				Task.addTask(Task.DIALOGUE, npc, "Scott and Fred are out there, waiting...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Once you reach the end, you'll hit Checkpoint Charlie - the gate to the Leviathan League.");
				Task.addTask(Task.DIALOGUE, npc, "And don't be surprised if someone you know is waiting for you at the top.");
				Task.addTask(Task.DIALOGUE, npc, "The League has a funny way of recognizing greatness... before it's even official.");
				Task.addTask(Task.SLEEP, "", 20);
				if (!p.flag[0][21]) Task.addTask(Task.DIALOGUE, npc, "Also...");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Well hiya there son!");
				Task.addTask(Task.DIALOGUE, npc, "How's it going?");
			}
			if (p.flag[0][5] && !p.flag[0][21] && askAboutShadow) {
				Task.addTask(Task.DIALOGUE, npc, "Have you seen any new Shadow forms? Can I take a look?");
				Pokemon[] sDex = p.getDexType(1);
				int amt = 0;
				for (Pokemon po : sDex) {
					if (p.pokedex[po.id] == 2) amt++;
				}
				if (!p.flag[0][20] && amt >= 1) {
					String plural = amt > 1 ? "s!" : "!";
					Task.addTask(Task.DIALOGUE, npc, "Oh nice! You've caught " + amt + " form" + plural);
					Task.addTask(Task.DIALOGUE, npc, "Here son, take this for helping me out! You'd get better use out of it than me, anyways!");
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.AMULET_COIN;
					p.flag[0][20] = true;
				}
				if (amt >= Pokemon.POKEDEX_METEOR_SIZE) {
					Task.addTask(Task.DIALOGUE, npc, "<@>!! You did it! You finished the Shadow Pokedex I gave you!");
					Task.addTask(Task.DIALOGUE, npc, "This item is extremely rare, so please, use it wisely!");
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.MASTER_BALL;
					p.flag[0][21] = true;
				}
			}
		});
		
		scriptMap.put(51.0, (npc) -> {
			if (!p.flag[0][3]) { // dad's mom
				Task.addTask(Task.DIALOGUE, npc, "Ah, I remember my first time having a Pokemon adventure, before I had your father. I was around your age now actually. Brings back fond memories...");
				Task.addTask(Task.DIALOGUE, npc, "...Oh, you want advice? I believe being a Pokemon trainer isn't about being the strongest, or collecting them all.");
				Task.addTask(Task.DIALOGUE, npc, "It's about forming a life-long bond with your Pokemon, becoming partners. Friendship is key to becoming a better trainer, and a better person.");
				Task.addTask(Task.DIALOGUE, npc, "That's how it was with your grandfather. Back in my day, I wanted to be the best there ever was.");
				Task.addTask(Task.DIALOGUE, npc, "He helped me see the value in friendship, how Pokemon were great companions in life. He's the person who gave me Duchess' dinky old Soothe Bell.");
				Task.addTask(Task.DIALOGUE, npc, "I miss him every day, even with my Pokemon, you and your father by my side.");
				Task.addTask(Task.DIALOGUE, npc, "So, this is my parting gift to you, to show you the power of friendship. I'm so thankful to have been your grandmother.");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.SOOTHE_BELL;
				Task.addTask(Task.DIALOGUE, npc, "Go out there and make the world a better place, dear. I know you will.");
				p.flag[0][3] = true;
			}
		});
		
		scriptMap.put(3.0, (npc) -> { // avery
			Task.addTask(Task.DIALOGUE, npc, "I believe he was looking to introduce himself to you, he mentioned he was heading towards New Minnow Town.");
			Task.addTask(Task.DIALOGUE, npc, "Please do make haste, I sure hope he's okay.");
			if (!p.flag[0][4]) {
				Task.addTask(Task.DIALOGUE, npc, "Oh! And I reckon he's itching to have a Pokemon battle.");
				Task.addTask(Task.DIALOGUE, npc, "I trust you won't be underprepared, here you are, to help.");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.POKEBALL;
				t.counter = 5;
			}
			p.flag[0][4] = true;
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {47, gp.npc[47][0].worldX / gp.tileSize, gp.npc[47][0].worldY / gp.tileSize},
			GiftEncounter.GiftType.TABLE,
			new int[] {1,4,7},
			5,
			"Dupes clause applies. Comes holding corresponding type boosting item (Miracle Seed, Charcoal, Mystic Water)."
		));
		scriptMap.put(47.0, (npc) -> { // second starter
			Task.addTask(Task.DIALOGUE, npc, "Here, we breed and house rare Pokemon to fight against their extinction.");
			Task.addTask(Task.DIALOGUE, npc, "...What's that? You have a " + Pokemon.getName(((p.starter + 1) * 3) - 2) + "?? That's insanely rare. Did you get that from the professor?");
			Task.addTask(Task.DIALOGUE, npc, "Oh, you're his son, and you're helping him research? Well, in that case, take this one as well. This should help your guys' study!");
			p.flag[0][6] = true;
			Item[] items = new Item[] {Item.MIRACLE_SEED, Item.CHARCOAL, Item.MYSTIC_WATER};
			
			Pokemon result = new Pokemon(((p.secondStarter + 1) * 3) - 2, 5, true, false);
			Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
			Task t = Task.addTask(Task.GIFT, "", result);
			t.item = result.item = items[p.secondStarter];
		});
		
		scriptMap.put(4.0, (npc) -> { // tn grunt warehouse
			if (p.flag[0][11] && !p.flag[0][12]) {
				p.flag[0][12] = true;
				Task.addTask(Task.DIALOGUE, npc, "...");
				Task.addTask(Task.DIALOGUE, npc, "What, you've got a package, pipsqueak? Pfft! You can't be older than 10... Didn't know Robin stooped that low.");
				Task.addTask(Task.DIALOGUE, npc, "Last time I checked, the boss wasn't expecting any packages. You can't even get in here anyway, I JUST locked the door and I'm getting the hell outta here.");
				Task.addTask(Task.DIALOGUE, npc, "I'm running off to the woods and you'll NEVER find me in there, don't even TRY to follow me.");
				Task.addTask(Task.DIALOGUE, npc, "So yeah, big whoop. Tell that bundle of nerves - A.K.A. your boss - to deal with it. See ya idiot!");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "BEAT IT!");
			}
		});
		
		scriptMap.put(161.0, (npc) -> { // robin
			if (!p.flag[0][7]) {
				Task.addTask(Task.DIALOGUE, npc, "Sorry, I'm a little busy right now. As the only mailman in this entire region, I've been running ragged delivering letters across Xhenos.");
				Task.addTask(Task.DIALOGUE, npc, "I can't afford to waste any time, even for a gym battle.");
				Task.addTask(Task.DIALOGUE, npc, "Oh? You'll help me? Thank you, thank you, thank you! Maybe then I'll have enough time to open the gym... Here, take these!");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.PACKAGE_A;
				t = Task.addTask(Task.ITEM, "");
				t.item = Item.PACKAGE_B;
				t = Task.addTask(Task.ITEM, "");
				t.item = Item.PACKAGE_C;
				p.flag[0][7] = true;
			} else if (p.flag[0][7] && !p.flag[0][11]) {
				if (p.flag[0][8] && p.flag[0][9] && p.flag[0][10]) {
					Task.addTask(Task.DIALOGUE, npc, "Oh it's you, thanks for delivering all those packages! You're a lifesaver, and I truly thank you for being selfless.");
					Task.addTask(Task.DIALOGUE, npc, "But... there's one last package to deliver.");
					Task.addTask(Task.DIALOGUE, npc, "It's been sitting here for weeks for the warehouse, but I can't get in to the building and the owner isn't answering any of my calls.");
					Task.addTask(Task.DIALOGUE, npc, "I've been far too busy to look into it though, could you look into it for me? I've seen some pretty suspicious activity going on there.");
					Task.addTask(Task.DIALOGUE, npc, "Oh, you will? Thank you so much! Don't worry, it's just a short walk away. Once that's done, I'll have a small window where I can open the gym.");
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.PACKAGE_D;
					p.flag[0][11] = true;
					Task.addTask(Task.DIALOGUE, npc, "Welp, the clock is ticking, and I need more caffeine.");
				} else {
					Task.addTask(Task.DIALOGUE, npc, "The addresses are on the back of the boxes. You're doing me a massive favor, so once you're done I can give you that battle. So get to it!");
				}
			} else if (p.flag[0][11] && !p.flag[0][15]) {
				Task.addTask(Task.DIALOGUE, npc, "Oh, hello my helper! How's it going at the warehouse? Did you manage to get in okay?");
			} else if (p.flag[0][15]) {
				Task.addTask(Task.DIALOGUE, npc, "Oh, you've delivered my last package? I can't thank you enough, I can finally have a break from all this mail. I'll open the gym up right away, with no delay!");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				p.flag[0][16] = true;
			}
		});
		
		scriptMap.put(57.0, (npc) -> { // guy eddie
			if (p.flag[0][7] && !p.flag[0][9]) {
				Task.addTask(Task.DIALOGUE, npc, "Oh! That's my new frying pan! Thanks squirt, I owe you something.");
				Task.addTask(Task.DIALOGUE, npc, "I got a little trinket I've been wanting to get rid of - I mean pass off - to a worthy kiddo like you. Consider this your appetizer!");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.FLAME_ORB;
				p.bag.remove(Item.PACKAGE_B);
				p.flag[0][9] = true;
			} else if (p.flag[0][7]) {
				if (!p.flag[0][19]) {
					Task.addTask(Task.DIALOGUE, npc, "Hey, thanks for the help squirt! Listen, I have a 5-star restaraunt in Rawwar City, you should come check it out!");
				}
				Task.addTask(Task.CONFIRM, npc, "Interested in coming to Rawwar City with me?", 5);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "What...? You've never heard of me? I have the most famous restaurant in Xhenos!");
			}
		});
		
		scriptMap.put(58.0, (npc) -> { // ms plum
			if (p.flag[0][7] && !p.flag[0][17]) {
				if (!p.flag[0][8]) {
					Task.addTask(Task.DIALOGUE, npc, "...Oh, is that my package?");
					Task.addTask(Task.DIALOGUE, npc, "Thank you so much young man! Sorry for jumping at you, I'm just really unsettled right now.");
					p.bag.remove(Item.PACKAGE_A);
					p.flag[0][8] = true;
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Oh, hello there. Sorry for being alarmed, I'm just a little unsettled right now.");
				}
				Task.addTask(Task.DIALOGUE, npc, "Some rampant Pokemon sniffing out berries all burst into my house, but I was just making juice.");
				Task.addTask(Task.DIALOGUE, npc, "In the midst of all the chaos, some crook snuck in and stole my precious item right off my poor Pokemon!");
				Task.addTask(Task.DIALOGUE, npc, "Whatever will I do to find it?");
			} else if (p.flag[0][7] && p.flag[0][17]) {
				p.flag[0][18] = true;
				Task.addTask(Task.DIALOGUE, npc, "Oh, hello there. Sorry for being alarmed, I'm just a little unsettled right now.");
				Task.addTask(Task.DIALOGUE, npc, "Oh my god, my item! You found it! Wow, you really are impressive!");
				Task.addTask(Task.DIALOGUE, npc, "You know what, since you're so kind, why don't you just keep it? It'll be better off with a stronger trainer like you.");
				Task.addTask(Task.DIALOGUE, npc, "Here, take this for your troubles too. Really, it's the least I can do.");
				Task t = Task.addTask(Task.ITEM, "Obtained a Lucky Egg!");
				t.item = Item.LUCKY_EGG;
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Oh, hello there. Sorry for being alarmed, I'm just a little unsettled right now.");
				Task.addTask(Task.DIALOGUE, npc, "I just got robbed! And at the worst time too, I was expecting a new juicer I was so excited for...");
				Task.addTask(Task.DIALOGUE, npc, "And I heard a noise at my door thinking it was Robin with my package, but it was a criminal who burst right in!");
				Task.addTask(Task.DIALOGUE, npc, "It's times like this where I wish I was still married.");
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {48, gp.npc[48][0].worldX / gp.tileSize, gp.npc[48][0].worldY / gp.tileSize},
			GiftEncounter.GiftType.TABLE,
			new int[] {120,123,126},
			5,
			"Requires delivering Package C. Comes holding Silk Scarf."
		));
		scriptMap.put(48.0, (npc) -> { // pound town
			if (!p.flag[0][7]) {
				Task.addTask(Task.DIALOGUE, npc, "Feel free to look around!");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Oh, you have a package for us? Thank you so much! I'm sure Robin greatly appreciates the help!");
				Task.addTask(Task.DIALOGUE, npc, "Here, have a complimentary gift dog! No really, we insist.");
				
				Random dog = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
				int id = dog.nextInt(3);
				id = 120 + (id * 3);
				Pokemon dogP = new Pokemon(id, 5, true, false);
				Task.addTask(Task.TEXT, "You adopted a gift dog!");
				Task t = Task.addTask(Task.GIFT, "", dogP);
				t.item = Item.SILK_SCARF;
				p.bag.remove(Item.PACKAGE_C);
				p.flag[0][10] = true;
			}
		});
		
		scriptMap.put(46.0, (npc) -> {
			Task.addTask(Task.HP, "Check your team's Hidden Power types here!");
		});
		
		scriptMap.put(8.0, (npc) -> { // warehouse owner
			Task.addTask(Task.DIALOGUE, npc, "And at the worst time too, I was expecting a package all the way from Galar.");
			if (p.flag[0][14] && !p.flag[0][15]) {
				Task.addTask(Task.DIALOGUE, npc, "What's that? You have the package for me? That must be my lucky stapler! Please hand it here, young one.");
				Task.addTask(Task.DIALOGUE, npc, "Robin must be swamped if he's making you do all this delivery work. Is this his version of a gym puzzle?");
				Task.addTask(Task.DIALOGUE, npc, "Heh! I'm just messing with you, you must have volunteered. Here, for your generosity and service.");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.HM01;
				p.bag.remove(Item.PACKAGE_D);
				p.flag[0][15] = true;
			} else if (!p.flag[0][14]) {
				Task.addTask(Task.DIALOGUE, npc, "Can you please help me get rid of these criminals? I don't have any Pokemon of my own, I won't be of much help to you I'm afraid.");
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {10, 29, 38},
			GiftEncounter.GiftType.FIXED,
			new int[] {243},
			15,
			"40% chance for hidden ability. Has 3 perfect IVs. Comes holding an Air Balloon."
		));
		scriptMap.put(10.0, (npc) -> { // ryder 1
			Task.addTask(Task.DIALOGUE, npc, "That's hello where I come from. I'm Ryder, adventurer extraordinaire at the ripe old age of 16.");
			Task.addTask(Task.DIALOGUE, npc, "Say, you look like a competent Pokemon trainer. Mind taking care of something for me?");
			Pokemon abra = new Pokemon(243, 15, true, false);
			Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
			if (gift.nextDouble() < 0.4 && abra.getAbility(2) != Ability.NULL) {
				abra.abilitySlot = 2;
				abra.setAbility();
			}
			abra.setStaticIVs(true);
			Task.addTask(Task.TEXT, "You recieved " + abra.name() + "!");
			Task t = Task.addTask(Task.GIFT, "", abra);
			t.item = Item.AIR_BALLOON;
			Task.addTask(Task.DIALOGUE, npc, "Yeah, I noticed Abra seems to gain a new ability here, probably because of that new magic type I've been hearing about.");
			Task.addTask(Task.DIALOGUE, npc, "Anyways, it was pleasure doing business with you mate, I'm sure I'll see you around. I gotta see what the rest of the region has in store for me!");
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
			p.flag[1][3] = true;
		});
		
		scriptMap.put(22.0, (npc) -> { // shell bell
			Task.addTask(Task.DIALOGUE, npc, "Want to know a piece of history? This lake of lava here was formerly a beautiful blue body of water!");
			Task.addTask(Task.DIALOGUE, npc, "A long long time ago, before the volcano Mt. St. Joseph was active, this area flourished with life everywhere!");
			Task.addTask(Task.DIALOGUE, npc, "Right where I'm standing used to be a vibrant beach full of shells and coral!");
			Task.addTask(Task.DIALOGUE, npc, "In fact, if you look hard enough, you might be able to still see some fragrants!");
			Task.addTask(Task.DIALOGUE, npc, "I've spent a while collecting shell pieces to make a special item for a Pokemon to hold, called a Shell Bell!");
			Task.addTask(Task.DIALOGUE, npc, "You may have heard of the item before, but this one is special! It heals your Pokemon a whopping 25% of any damage dealt!");
			Task.addTask(Task.DIALOGUE, npc, "I'm willing to part with it, but for a price. You see, my Cleffa and Azurill will only evolve when they're happy enough...");
			Task.addTask(Task.DIALOGUE, npc, "But they're far too weak to train on their own, so I'd like to use the unique item to this region, being the Euphorian Gem!");
			Task t = Task.addTask(Task.CONFIRM, npc, "If you have 2 Euphorian Gems to give me, I'll give you this Shell Bell. Do we have a deal?", 6);
			t.ui = Task.ITEM;
			t.item = Item.EUPHORIAN_GEM;
		});
		
		scriptMap.put(11.0, (npc) -> { // fred 1
			if (!p.flag[1][0]) {
				if (npc.worldX < 39 * gp.tileSize || npc.worldY > gp.tileSize * 65) {
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					if (player.worldX < 39 * gp.tileSize) {
						Task.addTask(Task.TURN, player, "", Task.RIGHT);
					} else {
						Task.addTask(Task.TURN, player, "", Task.LEFT);
					}
					Task.addNPCMoveTask('x', 39 * gp.tileSize, player, false, 1);
					if (player.worldY < 64 * gp.tileSize) {
						Task.addTask(Task.TURN, player, "", Task.DOWN);
						Task.addNPCMoveTask('y', 64 * gp.tileSize, player, false, 1);
					}
					Task.addTask(Task.TURN, player, "", Task.LEFT);
					Task.addNPCMoveTask('x', 32 * gp.tileSize, npc, false, 6);
					Task.addTask(Task.TURN, npc, "", Task.UP);
					Task.addNPCMoveTask('y', 65 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					Task.addNPCMoveTask('x', 33 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.TURN, npc, "", Task.UP);
					Task.addNPCMoveTask('y', 64 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					Task.addNPCMoveTask('x', 34 * gp.tileSize, npc, false, 2);
					Task.addTask(Task.SLEEP, "", 60);
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.TURN, gp.npc[11][9], "", Task.UP);
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 60);
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.SPOT, npc, "");
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addNPCMoveTask('y', 66 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.TURN, player, "", Task.DOWN);
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					Task.addNPCMoveTask('x', 39 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.TURN, npc, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.INTERACTIVE, gp.iTile[11][0], "", 0);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('y', 65 * gp.tileSize, npc, false, 2);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.DIALOGUE, npc, "Heh, you must be pretty tough to make it this far, but don't get too full of yourself.");
					Task.addTask(Task.DIALOGUE, npc, "I'll gladly put an end to your winning streak right here.");
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Back for more, huh? Go back home, bud.");
				}
				Task.addTask(Task.DIALOGUE, npc, "You're just another weak trainer in my way.");
				Task.addTask(Task.BATTLE, "", 34);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Tch, I lost? How did that happen?");
				Task.addTask(Task.DIALOGUE, npc, "Wait... you know Scott? Ugh, should've figured. Maybe I should've taken you more seriously.");
				Task.addTask(Task.DIALOGUE, npc, "But I just got unlucky this time. Next time, you won't be so fortunate.");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});
		
		scriptMap.put(13.0, (npc) -> { // photon
			Task.addTask(Task.DIALOGUE, npc, "Wait, you're his kid? Oh my goodness, your father has told me all about you. Did you come here trying to challenge the gym?");
			Task.addTask(Task.DIALOGUE, npc, "...");
			Task.addTask(Task.DIALOGUE, npc, "You did? Well, that's going to be a difficult task considering the city's gone into full black-out, no power or anything.");
			Task.addTask(Task.DIALOGUE, npc, "I'd try and fix it, but the Control Center door is jammed, and that's our best shot at figuring out what's wrong.");
			Task.addTask(Task.DIALOGUE, npc, "Most of the buildings in this city have electric doors, and they all seem to not be working.");
			Task.addTask(Task.DIALOGUE, npc, "Actually, you know what we could try?");
			Task.addTask(Task.DIALOGUE, npc, "We can grab enough auxillery energy to keep the Control Center door open, and then give it a go from there.");
			Task.addTask(Task.DIALOGUE, npc, "Could you meet me there? It's located at the end of Route 45.");
			Task.addTask(Task.DIALOGUE, npc, "It's up straight North of this city, and then just a bit East.");
			Task.addTask(Task.DIALOGUE, npc, "I'll go on up ahead to set everything up, please don't keep me waiting!");
			Task.addTask(Task.DIALOGUE, npc, "I'm sure your father would be proud of you for helping out.");
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
			p.flag[1][1] = true;
		});
		
		scriptMap.put(13.1, (npc) -> { // stanford outside gym
			Task.addTask(Task.DIALOGUE, npc, "As much as I appreciate the help, don't think I'll go easy on you. Normal types really shouldn't be underestimated.");
			Task.addTask(Task.DIALOGUE, npc, "Good luck to you both, see you guys inside.");
			p.flag[1][16] = true;
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(13.2, (npc) -> { // ryder 2
			Task.addTask(Task.DIALOGUE, npc, "Wow, you beat Stanford? And you restored power to the city? You're impressive!");
			Task.addTask(Task.DIALOGUE, npc, "Say, you're helping your dad do research, right? I'm sure you've come across a couple Xhenovian forms then.");
			Task.addTask(Task.DIALOGUE, npc, "You seem like you love Pokemon so this might be obvious to you, but those Pokemon are variants of Pokemon from other regions.");
			Task.addTask(Task.DIALOGUE, npc, "My mom's friend is actually a researcher studying the forms here, and I'm sure you guys could help each other out!");
			Task.addTask(Task.DIALOGUE, npc, "She's camped out right near here, come with me, let me introduce you to her!");
			Task t = Task.addTask(Task.TELEPORT, "");
			t.counter = 13;
			t.start = 88;
			t.finish = 19;
			t.wipe = false;
			p.flag[2][1] = true;
			t = Task.addTask(Task.FLAG, "");
			t.start = 2;
			t.finish = 3;
			Task.addTask(Task.DIALOGUE, gp.npc[13][3], "Hello there Ryder! Who's this that you brought with?");
			Task.addTask(Task.DIALOGUE, gp.npc[13][3], "... Well, nice to meet you young man! What do I owe the pleasure of this visit to?");
			Task.addTask(Task.DIALOGUE, gp.npc[13][3], "...");
			Task.addTask(Task.DIALOGUE, gp.npc[13][3], "Yes, I do research Xhenovian forms! If you can bring me a regional form, I can trade you for its counterpart!");
			Task.addTask(Task.DIALOGUE, gp.npc[13][3], "First though, I'll have to upgrade your Pokedex to add a 'Variant' Pokedex for you to keep track of these forms.");
			Task.addTask(Task.DIALOGUE, gp.npc[13][3], "... And there you go! All upgraded. Come talk to me when you have a Xhenovian Pokemon to trade!");
			Task.addTask(Task.DIALOGUE, gp.npc[13][3], "Ryder, it was great to see you as always. Take care boys!");
			t = Task.addTask(Task.TURN, player, "", Task.RIGHT);
			t = Task.addTask(Task.TURN, gp.npc[13][7], "", Task.LEFT);
			t.start = 13;
			t.finish = 7;
			Task.addTask(Task.DIALOGUE, npc, "Thanks for your patience, I just figured that this little connection would help out you both mutually.");
			Task.addTask(Task.DIALOGUE, npc, "I'm gonna head out, I'll see you soon!");
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(13.3, (npc) -> { // regional trade
			if (!p.flag[2][1]) {
				Task.addTask(Task.DIALOGUE, npc, "I think you might have went the wrong way...");
				Task.addTask(Task.DIALOGUE, npc, "Are you looking for Mt. Splinkty? You have to go back to Route 26 and head North!");
			} else {
				if (!p.flag[2][15]) {
					Pokemon[] vDex = p.getDexType(3);
					int amt = 0;
					for (Pokemon po : vDex) {
						if (p.pokedex[po.id] == 2) amt++;
					}
					if (amt >= Pokemon.POKEDEX_2_SIZE) {
						Task.addTask(Task.DIALOGUE, npc, "You did it! You got me all of the Xhenovian forms!");
						Task.addTask(Task.DIALOGUE, npc, "Thank you so much for helping my research!");
						Task.addTask(Task.DIALOGUE, npc, "Here, this is for you, use it wisely!");
						Task t = Task.addTask(Task.ITEM, "");
						t.item = Item.MASTER_BALL;
						p.flag[2][15] = true;
						return;
					}
				}
				Task.addTask(Task.DIALOGUE, npc, "Got any Xhenovian forms to trade me?");
				Task.addTask(Task.REGIONAL_TRADE, "");
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {162, 31, 38},
			GiftEncounter.GiftType.TABLE,
			new int[] {48,137,181,156,265,98},
			20,
			"Has hidden ability if one exists. Dupes clause applies."
		));
		scriptMap.put(162.0, (npc) -> { // photon
			if (!p.flag[1][2]) {
				Task.addTask(Task.DIALOGUE, npc, "You're just in time, I almost have the energy prepared.");
				Task.addTask(Task.DIALOGUE, npc, "In the meantime, can we chat for a bit about what I do here?");
				Task.addTask(Task.DIALOGUE, npc, "I have this research post out here in the sticks because of the close proximity to Electric Tunnel, the birthplace of another type of Pokemon.");
				Task.addTask(Task.DIALOGUE, npc, "They're the Electric forms, and I've seen a lot of them migrating to Sicab City to feast on the power.");
				Task.addTask(Task.DIALOGUE, npc, "I suspect the power issues have been caused by them finishing off all of the energy there, causing the outage.");
				Task.addTask(Task.DIALOGUE, npc, "When we head back to try and fix it, I figure we'll probably run into some Electric forms there.");
				Task.addTask(Task.DIALOGUE, npc, "Thankfully, your dad told me to work on an extension to record all of the new forms, and I'd like to give it to you to help me document them.");
				Task.addTask(Task.DIALOGUE, npc, "So, without further ado, here's an update to your Neodex!");
				Task.addTask(Task.DIALOGUE, npc, "...");
				Task.addTask(Task.DIALOGUE, npc, "There, I added an 'Electric Pokedex' section. That way you can be prepared to take note of any new forms you see there!");
				Task.addTask(Task.DIALOGUE, npc, "...");
				Task.addTask(Task.DIALOGUE, npc, "Okay! I believe I have enough auxillary power here to open the door of the Control Center for a bit.");
				Task.addTask(Task.DIALOGUE, npc, "However, I don't think you have enough time to get back there on foot. But, who says you need to walk?");
				Task.addTask(Task.DIALOGUE, npc, "Here's a high-tech invention I've made so you can warp back! Let me upgrade your map real quick to integerate the tech.");
				Task.addTask(Task.DIALOGUE, npc, "...");
				Task.addTask(Task.DIALOGUE, npc, "Now you can teleport instantly to any town you've already been! Use it to get back to the city in time, and the doors to the center should be open.");
				Task.addTask(Task.DIALOGUE, npc, "At least if my calculations are correct.");
				if (p.nuzlocke || p.qolItems) {
					if (p.nuzlocke) {
						Task.addTask(Task.DIALOGUE, npc, "You're NUZLOCKING?!?! You must be insane.");
						Task.addTask(Task.DIALOGUE, npc, "But cool! Your Pocket PC and Healing Pack should work starting now too!");
					} else {
						Task.addTask(Task.DIALOGUE, npc, "Oh and hey! Your Pocket PC and Healing Pack should work starting now too!");
					}
				}
				Task.addTask(Task.DIALOGUE, npc, "God speed kid, and tell your dad I said hi!");
				p.flag[1][2] = true;
			} else if (!p.flag[1][19]) {
				Task.addTask(Task.DIALOGUE, npc, "Oh yes, one more thing! As thanks for helping me out here, I have a gift for you.");
				Task.addTask(Task.DIALOGUE, npc, "I have here a Pokemon that has a confirmed Electric form, but there appears to be no way to switch between forms.");
				Task.addTask(Task.DIALOGUE, npc, "It's not much use to me anymore, so I figured it should have the pleasure of going out and exploring with you!");
				p.flag[1][19] = true;
				Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
				int id = 0;
				int counter = 0;
				do {
					counter++;
					id = gift.nextInt(6); // Rocky, Magikarp, Droid, Poof, Elgyem, Flamehox
					switch (id) {
					case 0:
						id = 48;
						break;
					case 1:
						id = 137;
						break;
					case 2:
						id = 181;
						break;
					case 3:
						id = 156;
						break;
					case 4:
						id = 265;
						break;
					case 5:
						id = 98;
						break;
					}
				} while (p.isDupes(id) && counter < 100);
				Pokemon result = new Pokemon(id, 20, true, false);
				if (result.getAbility(2) != Ability.NULL) {
					result.abilitySlot = 2;
					result.setAbility();
				}
				Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
				Task.addTask(Task.GIFT, "", result);
			} else if (p.flag[1][2] && !p.flag[1][16]) {
				Task.addTask(Task.DIALOGUE, npc, "The energy levels are getting low at the Control Center?");
				Task.addTask(Task.DIALOGUE, npc, "Hold on, I can get them up for a little longer.");
				Task.addTask(Task.DIALOGUE, npc, "...");
				Task.addTask(Task.DIALOGUE, npc, "Alright, keep at it champ.");
			} else if (!p.flag[1][22]) {
				Task.addTask(Task.DIALOGUE, npc, "Have you seen any new Electric forms? Can I take a look?");
				Pokemon[] eDex = p.getDexType(2);
				int amt = 0;
				for (Pokemon po : eDex) {
					if (p.pokedex[po.id] == 2) amt++;
				}
				if (!p.flag[1][21] && amt >= 3) {
					String plural = amt > 1 ? "s!" : "!";
					Task.addTask(Task.DIALOGUE, npc, "Wow! You've already caught " + amt + " form" + plural);
					Task.addTask(Task.DIALOGUE, npc, "Here, I have a special Electric-type move as a gift for helping me out!");
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.TM32;
					p.flag[1][21] = true;
				}
				if (amt >= Pokemon.POKEDEX_METEOR_SIZE) {
					Task.addTask(Task.DIALOGUE, npc, "...Oh my god! You did it! You completed the Electric form Pokedex!");
					Task.addTask(Task.DIALOGUE, npc, "I have here an extremely rare item, use it wisely!");
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.MASTER_BALL;
					p.flag[1][22] = true;
				}
			} else {
				Task.addTask(Task.DIALOGUE, npc, "How's life, <@>? You see your father recently?");
			}
		});
		
		scriptMap.put(32.0, (npc) -> { // fisherman
			p.flag[1][17] = true;
			Task.addTask(Task.DIALOGUE, npc, "Say, you look like you'd be great at fishing. Here, take this spare I got lying around. Maybe you'll fish up a Durfish!");
			Task t = Task.addTask(Task.ITEM, "");
			t.item = Item.FISHING_ROD;
			Task.addTask(Task.DIALOGUE, npc, "Look at water and use the Fishing Rod in your bag to fish!");
		});
		
		scriptMap.put(16.0, (npc) -> { // stanford in power plant
			if (!p.flag[1][7]) {
				Task.addTask(Task.DIALOGUE, npc, "Name's Stanford, the leader of this here town, though I haven't done much work here. At least not recently.");
				Task.addTask(Task.DIALOGUE, npc, "Honestly, this town is pretty neglected and has gone to shit recently. You're like the first person I've met that's given a fuck.");
				Task.addTask(Task.DIALOGUE, npc, "This stupid electric ghost is running through my team, and I'm running out of options.");
				Task.addTask(Task.DIALOGUE, npc, "I'm a Normal-type gym leader for fuck's sake! It doesn't get affected by most of my attacks!");
			} else if (p.flag[1][7] && !p.flag[1][8]) {
				Task.addTask(Task.DIALOGUE, npc, "Oh, the ghost is gone. Good job kiddo.");
				Task.addTask(Task.DIALOGUE, npc, "The fuse box might be usable now, could you try turning it on?");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Thanks for the hand squirt, though don't doubt Normal types because of this, they can still be very strong.");
				Task.addTask(Task.DIALOGUE, npc, "Just not against supernatural shit, fuck whatever that was. Those ones seemed extra powerful too.");
				Task.addTask(Task.DIALOGUE, npc, "Did you notice that they all had their hidden abilities? Those are special abilities only accessible through a special item.");
				Task.addTask(Task.DIALOGUE, npc, "Tell you what, as thanks for helping, I'd like to give you this. Try it out to get a special ability of your own!");
				p.flag[1][9] = true;
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.ABILITY_PATCH;
				Task.addTask(Task.DIALOGUE, npc, "That fuse box should've opened a gate in the Control Center, you should check out the situation there.");
				if (!p.flag[1][12]) {
					Task.addTask(Task.DIALOGUE, npc, "The energy field still seems to not be fully fixed yet though, and I noticed some commotion at the office.");
				}
				Task.addTask(Task.DIALOGUE, npc, "But, you know what, I'm heading to the bar or something. See ya kid.");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});
		
		scriptMap.put(18.0, (npc) -> { // scott office
			if (!p.flag[1][11]) {
				Task.addTask(Task.DIALOGUE, npc, "Not... strong... enough...");
			} else if (p.flag[1][11] && !p.flag[1][12]) {
				Task.addTask(Task.DIALOGUE, npc, "None of my usual tricks were getting to it, and I was on the ropes... So thanks for the hand...");
				Task.addTask(Task.DIALOGUE, npc, "Anyways, I think now that you deal with... whatever Electric Pokemon that was... that the fuse box is working. Try turning it on real quick, my head is buzzing...");
			} else if (p.flag[1][12] && !p.flag[1][13]) {
				p.flag[1][13] = true;
				Task.addTask(Task.DIALOGUE, npc, "None of my usual tricks were getting to it, and I was on the ropes... So thanks for the hand...");
				Task.addTask(Task.DIALOGUE, npc, "Oh, by the way, I found something here that might be useful. Consider it as a token of appreciation...");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.HM02;
				Task.addTask(Task.DIALOGUE, npc, "It's a magic trick that makes rocks disappear! Anyways, I should get back to the gym to see if the gym leader finally came back. Presto!");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {18, gp.npc[18][4].worldX / gp.tileSize, gp.npc[18][4].worldY / gp.tileSize},
			GiftEncounter.GiftType.TABLE,
			new int[] {61,106,143,150,177,184,276,47},
			15,
			"Has hidden ability if one exists. Dupes clause applies."
		));
		scriptMap.put(18.1, (npc) -> { // gift magic
			p.flag[2][2] = true;
			Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
			int id = 0;
			int counter = 0;
			do {
				counter++;
				id = gift.nextInt(8); // Cervora, Sparkdust, Posho, Kissyfishy, Minishoo, Tinkie, Bronzor-X, Willolagos
				switch (id) {
				case 0:
					id = 61;
					break;
				case 1:
					id = 106;
					break;
				case 2:
					id = 143;
					break;
				case 3:
					id = 150;
					break;
				case 4:
					id = 177;
					break;
				case 5:
					id = 184;
					break;
				case 6:
					id = 276;
					break;
				case 7:
					id = 47;
					break;
				}
			} while (p.isDupes(id) && counter < 100);
			Pokemon result = new Pokemon(id, 15, true, false);
			if (result.getAbility(2) != Ability.NULL) {
				result.abilitySlot = 2;
				result.setAbility();
			}
			Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
			Task.addTask(Task.GIFT, "", result);
		});
		
		scriptMap.put(18.2, (npc) -> { // endure move tutor
			if (!p.flag[1][23]) {
				Task.addTask(Task.TEXT, "Phew... I thought I was fried circuits for sure.");
				Task.addTask(Task.TEXT, "Those Team Eclipse thugs and the wild Electric forms really pushed us to the brink.");
				Task.addTask(Task.TEXT, "Still, we held on, and here we are - standing. That's the secret, y'know?");
				Task.addTask(Task.TEXT, "Endure long enough, and you'll always find another turn.");
				Task.addTask(Task.TEXT, "I can teach your Pokemon that same survival instinct.");
				p.flag[1][23] = true;
			}
			Task.addTask(Task.TEXT, "Want me to show one of them how to Endure?");
			Task t = Task.addTask(Task.PARTY, "", Task.MOVE);
			t.setMove(Move.ENDURE);
		});
		
		scriptMap.put(18.3, (npc) -> {
			if (!p.flag[1][24]) {
				p.flag[1][24] = true;
				Task.addTask(Task.TEXT, "This office has seen its fair share of... messes. Power surges, Eclipse grunts, broken coffee machines.");
				Task.addTask(Task.TEXT, "But I specialize in cleaing up a different kind of mess - bad moves.");
				Task.addTask(Task.TEXT, "If your Pokemon is stuck with a move you don't want, I can help it forget. Clean slate, fresh start.");
			}
			Task.addTask(Task.TEXT, "So... want me to tidy up a moveset for you?");
			Task.addTask(Task.PARTY, "", Task.DELETE_MOVE);
		});
		
		scriptMap.put(28.0, (npc) -> { // millie 1 and 2
			Task.addTask(Task.DIALOGUE, npc, "I'm Millie, kind of a big deal here. I've starred in several movies and TV stuff!");
			Task.addTask(Task.DIALOGUE, npc, "You've probably heard of Magikarp Jump: The Motion Picture, and Mystery Doors of the Magical Land: The Animated Series.");
			Task.addTask(Task.DIALOGUE, npc, "Anyways, yeah this isn't a shoot or scene, the trainers here are possessed or something! They just attack anything that try to enter the town.");
			Task.addTask(Task.DIALOGUE, npc, "You're going to have to fend them off back to back, and from what I've seen most of the town is infected! I'm not one to be in horror movies...");
			Task.addTask(Task.DIALOGUE, npc, "There won't be any breaks in between once we go in, so you're gonna need some strong Pokemon.");
			Task.addTask(Task.DIALOGUE, npc, "I saw those evil guys by the cell tower. They messed with the PC's signal somehow, and now you can only use Pokemon in the Gauntlet Box!");
			Task.addTask(Task.DIALOGUE, npc, "You might wanna put some Pokemon in there, preferably 4. If you don't have a full Gauntlet Box as well as a full team, you'll have a huge disadvantage!");
			int selected = p.getAmountSelected();
			String message = "Are you ready to fight once you come with me? We need to defend our town and there's no going back!";
			if (selected < Player.GAUNTLET_BOX_SIZE) { // Not enough selected
				message = "You don't have 4 Pokemon selected to bring in the Gauntlet Box! You'll be at a huge disadvantage!\nYou can choose what Pokemon to bring using the Gauntlet Box in this PC (press [\u2191] when selecting a box).\n" + message;
			}
			for (String s : message.split("\n")) {
				Task.addTask(Task.DIALOGUE, npc, s);
			}
			Task.addTask(Task.DIALOGUE, npc, "Trust me, I had to fight off some of them, they hit hard. Especially the stunt doubles...");
			gp.ui.commandNum = 1;
			Task.addTask(Task.CONFIRM, npc, "There won't be any leaving until it's clear! Are you SURE you're ready?", 2);
			// Millie 2
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.DIALOGUE, npc, "There's this weird kid that's been in a trance blocking the way to the tower. He hasn't moved an inch, almost like he's guarding the place.");
			Task.addTask(Task.DIALOGUE, npc, "I've heard him mutter a few things. \"Toxic\", \"Get decked\", it's off-putting.");
			Task t = Task.addTask(Task.TURN, gp.npc[28][1], "", Task.RIGHT);
			t.start = 28;
			t.finish = 1;
			Task.addTask(Task.DIALOGUE, npc, "Wait, that's your rival? Maybe he'll recognize you, try saying something that'll, I don't know, make him angry!");
			Task.addTask(Task.DIALOGUE, npc, "Y'know, like in method acting! Give it a shot.");
			Task.addTask(Task.TURN, player, "", Task.UP);
			t = Task.addTask(Task.TURN, gp.npc[28][1], "", Task.UP);
			t.start = 28;
			t.finish = 1;
			Task.addTask(Task.DIALOGUE, npc, "...");
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.DIALOGUE, npc, "AHHH! HE'S DEFINITELY AWAKE NOW! JEEZ, WHAT DID YOU EVEN SAY!?");
			Task.addTask(Task.TURN, player, "", Task.UP);
			t = Task.addTask(Task.FLAG, "");
			t.start = 2;
			t.finish = 5;
		});
		
		scriptMap.put(28.1, (npc) -> { // millie 3
			if (npc.direction.equals("down")) { // player wiped: talked to her from the bottom
				Task.addTask(Task.DIALOGUE, npc, "Oh, there you are. What happened?");
				Task.addTask(Task.DIALOGUE, npc, "They must have beaten you up... You're definitely a tough kid, but I need you back in there. Maybe be extra careful this time.");
				Task t = Task.addTask(Task.TELEPORT, "");
				t.counter = 28;
				t.start = 82;
				t.finish = 36;
				t.wipe = false;
			} else {
				if (!p.flag[2][7]) {
					Task.addTask(Task.DIALOGUE, npc, "It's definitely too dangerous to go back to the town, at least for now. You need to scout the area to find the source of these strange radio waves...");
					Task.addTask(Task.DIALOGUE, npc, "Let me know if you figure out what's going on! Please... I'm scared...");
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Thank Arceus you're back... I was so petrified in fear.");
					Task.addTask(Task.DIALOGUE, npc, "What did you find out? ... Oh, ... Oh my. What?!?!?");
					Task.addTask(Task.DIALOGUE, npc, "There's a poor Pokemon chained up to the tower?? That is so cruel! Ack! That makes me so sick.");
					Task.addTask(Task.DIALOGUE, npc, "It has to be a pretty powerful Pokemon to be able to transmit such strong radio waves to possess all of these people.");
					Task.addTask(Task.DIALOGUE, npc, "Did you happen to notice what Pokemon it was?");
					Task.addTask(Task.DIALOGUE, npc, "A... what? An alien spider? What??");
					Task.addTask(Task.DIALOGUE, npc, "I have no idea what you're talking about, I've never heard of anything like that in my life.");
					Task.addTask(Task.DIALOGUE, npc, "If it's a spider though, I'm sure we can be great friends. I love bugs!");
					Task.addTask(Task.DIALOGUE, npc, "Alien bugs might take a bit more to get used to. I wonder where it came from?");
					Task.addTask(Task.DIALOGUE, npc, "And I can't believe it's chained up! We have to set it free! I bet it was those space goons.");
					Task.addTask(Task.DIALOGUE, npc, "Come to think of it, I did notice an evil grunt run off towards Mt. Splinkty. Maybe we can stop him?");
					Task.addTask(Task.DIALOGUE, npc, "Go check out the Mountain and see if you can find the grunt, I'll stand guard here!");
					p.flag[2][8] = true;
					Task.addTask(Task.FLASH_IN, "");
					Task.addTask(Task.UPDATE, "");
					Task.addTask(Task.FLASH_OUT, "");
				}
			}
		});

		scriptMap.put(28.2, (npc) -> { // millie 4
			Task.addTask(Task.DIALOGUE, npc, "OHHH! YOU! I'm so sorry, that was a reflex, there's so many of them.");
			if (!p.flag[2][9]) {
				Task.addTask(Task.DIALOGUE, npc, "Any luck finding the grunt? ..I've been holding them off okay.");
				Task.addTask(Task.DIALOGUE, npc, "Like I said, before, I believe that there's a secret room that you can access from the 2nd floor of the mountain, check that out if you haven't yet.");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "You found him? How'd it go? Are you and your Pokemon okay?");
				Task.addTask(Task.DIALOGUE, npc, "You got wire cutters? Quick, let's try and cut that creature free and stop this madness!");
				Task.addTask(Task.DIALOGUE, npc, "I'll try and make sure the possessed people are okay. Good luck!");
				p.flag[2][10] = true;
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});
		
		scriptMap.put(28.3, (npc) -> { // xurkitree
			if (!p.flag[2][11]) {
				Task.addTask(Task.TEXT, "(The mysterious Pokemon seems to be alive, though it's unable to move because it's chained up.)");
				if (!p.flag[2][9]) {
					p.flag[2][7] = true;
				} else {
					p.bag.remove(Item.WIRE_CUTTERS);
					Task.addTask(Task.TEXT, "You used the wire cutters to set it free!");
					Task.addTask(Task.FLASH_IN, "");
					Task.addTask(Task.UPDATE, "");
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.DIALOGUE, npc, "Bzzz....Zzzzttt..... ZUZUZUURRKIII!!!");
					Task.addTask(Task.TEXT, "(The mysterious creature seems shell-shocked, and is now lashing out at everything around it!)");
					Task t = Task.addTask(Task.FLAG, "");
					t.start = 2;
					t.finish = 11;
					t = Task.addTask(Task.BATTLE, "", 387);
					t.start = 284;
				}	
			}
		});
		
		scriptMap.put(28.4, (npc) -> { // millie 5
			p.flag[2][13] = true;
			Task.addTask(Task.DIALOGUE, npc, "Even though bug Pokemon aren't as flimsy and weak as they seem, I still have a feeling that you'll be able to defeat me.");
			Task.addTask(Task.DIALOGUE, npc, "I mean, you were literally able to fend off a huge alien bug and save me and my town!");
			Task.addTask(Task.DIALOGUE, npc, "Have you noticed the big openings in the Earth around this area? There's lots more around this region.");
			Task.addTask(Task.DIALOGUE, npc, "There's a pretty interesting myth that my mom would tell me stories of when I was younger.");
			Task.addTask(Task.DIALOGUE, npc, "She said that the terrain wasn't always so rough, that it's actually the result of an ancient war that happened.");
			Task.addTask(Task.DIALOGUE, npc, "According to the myth, there used to be a cult-like following of an all-powerful diety that apparently created the Pokemon and people living here!");
			Task.addTask(Task.DIALOGUE, npc, "But once people discovered the existance of alien Pokemon and the Galactic type, their religion was proven obsolete by the athiests.");
			Task.addTask(Task.DIALOGUE, npc, "Or at least the athiests tried to disprove it that way. As you can imagine, it didn't go over too well with the believers, erupting in the massive conflict.");
			Task.addTask(Task.DIALOGUE, npc, "Apparently the destruction of the terrain was actually caused by the leaders of each group fighting, who are rumored to both be powerful Pokemon.");
			Task.addTask(Task.DIALOGUE, npc, "But, as one of my favorite creators would say, that's \"just a theory\", after all.");
			Task.addTask(Task.DIALOGUE, npc, "I do like thinking about it though, it's pretty interesting, wouldn't you agree?");
			Task.addTask(Task.DIALOGUE, npc, "..What's that? Oh right! Silly me, I was going to give you a technique to help traverse the gaps!");
			Task.addTask(Task.DIALOGUE, npc, "I just got side-tracked thinking about all of the cool films that could be made about that myth. It's a pretty popular one around here!");
			Task.addTask(Task.DIALOGUE, npc, "Anyways, I'm only giving you this technique because even though you can't use it until you beat me, I know you have the skills to do it.");
			Task t = Task.addTask(Task.ITEM, "");
			t.item = Item.HM03;
			Task.addTask(Task.DIALOGUE, npc, "Come fight me inside when you're ready, I know it'll be an amazing battle. Maybe even one we'll turn into a film when you're a world-famous trainer someday!");
			Task.addTask(Task.DIALOGUE, npc, "Good luck, my friend. You're going to need it! EEK I'm so excited!!");
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(28.5, (npc) -> { // investigator lauryn
			if (p.bag.contains(Item.ETERNAL_RELIC)) {
				if (!p.flag[2][18]) {
					Task.addTask(Task.DIALOGUE, npc, "You're back - wait.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.SPOT, npc, "");
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.DIALOGUE, npc, "Is that - that's it. That's actually it.");
					Task.addTask(Task.SLEEP, "", 40);
					Task.addTask(Task.DIALOGUE, npc, "I need to sit down. No - no, I need to call my team. No - okay, both, I need to do both.");
					Task.addTask(Task.DIALOGUE, npc, "Do you have any idea how long we've - sorry. Sorry, I'm spiraling, give me a second.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "Okay. Here's the thing. I asked you to bring this to me because I needed proof it was real.");
					Task.addTask(Task.DIALOGUE, npc, "But now that it's actually in front of me, I've got a much bigger problem.");
					Task.addTask(Task.DIALOGUE, npc, "Which is that I have absolutely no intention of being the one who raises whatever comes out of this.");
					Task.addTask(Task.DIALOGUE, npc, "I do research. I do not do \"hand-rearing an alien apex predator.\"");
					Task.addTask(Task.DIALOGUE, npc, "That's not - that's not my skill set, and frankly it shouldn't be anyone's skill set who hasn't already walked up to a chained god and set it loose.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "So. My team has a facility. It's not much to look at, but we've been preparing for this exact scenario for longer than I'd like to admit.");
					Task.addTask(Task.DIALOGUE, npc, "If you're willing, I want you to come with me, and I want you to be the one who does this.");
					Task.addTask(Task.DIALOGUE, npc, "But I'm not going to pretend it's simple. Whatever we summon isn't just going to walk into a Poke Ball because we asked nicely.");
					Task.addTask(Task.DIALOGUE, npc, "We need to know you can actually handle it.");
					Task.addTask(Task.DIALOGUE, npc, "My team has a way of testing that.");
					Task.addTask(Task.DIALOGUE, npc, "It is not gentle.");
					Task.addTask(Task.DIALOGUE, npc, "All I'll say for now is that it costs something. Every serious thing does.");
					Task.addTask(Task.DIALOGUE, npc, "You'll understand once you're there - I'd rather my colleagues explain the specifics, they built the thing, not me.");
					p.flag[2][18] = true;
				}
				Task.addTask(Task.CONFIRM, npc, "So - are you coming?", 17);
				gp.ui.commandNum = 1;
			} else {
				if (!p.flag[2][16]) { // meeting for the first time
					Entity unknown = new Entity(gp, "???");
					Task.addTask(Task.DIALOGUE, unknown, "Oh - sorry, didn't mean to loom I just needed a minute to think without my equipment beeping at me.");
					Task.addTask(Task.DIALOGUE, unknown, "You're the one who was here, aren't you? With the... thing. The chained one.");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, unknown, "I've been camped near this tower for three days trying to get readings off the residual energy signature...");
					Task.addTask(Task.DIALOGUE, unknown, "...and then you just walk up and solve my entire case study in an afternoon.");
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.DIALOGUE, npc, "Name's Lauryn. Independent researcher - well, independent's generous.");
					Task.addTask(Task.DIALOGUE, npc, "I've got a small team and a very patient landlord.");
					Task.addTask(Task.DIALOGUE, npc, "I study Ultra Paradox phenomena. That's what you freed, in case nobody told you: an Ultra Paradox Pokemon.");
					Task.addTask(Task.DIALOGUE, npc, "What are they? Short version, they're not from here. Not from this world, and maybe not from this reality period.");
					Task.addTask(Task.DIALOGUE, npc, "They resemble Pokemon we already know, sometimes down to the bone structure, but something about them is just... wrong.");
					Task.addTask(Task.DIALOGUE, npc, "Bigger. Older. Angrier.");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, npc, "As far as I can tell there are six of them total. I've only ever seen two, and one of those was through a telescope four miles away.");
					Task.addTask(Task.DIALOGUE, npc, "What I actually want - what my whole team wants - is to get our hands on a young one. Something small enough to study without it flattening the lab.");
					Task.addTask(Task.DIALOGUE, npc, "Raise it, watch how it develops, figure out where in the world - or off it - these things actually come from.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "Which brings me to my problem. I know how to summon one. I don't have what I need to do it.");
					p.flag[2][16] = true;
				} else {
					if (p.flag[2][17]) { // has already talked to Shae
						if (!p.bag.contains(Item.LAURYN1S_NOTES)) {
							Task.addTask(Task.DIALOGUE, npc, "Talked to the tower, did you? Good - that's a promising sign. He's normally impossible to get a straight answer out of.");
							Task.addTask(Task.DIALOGUE, npc, "Here.");
							Task t = Task.addTask(Task.ITEM, "");
							t.item = Item.LAURYN1S_NOTES;
							Task.addTask(Task.DIALOGUE, npc, "These are my observation logs.");
						} else {
							Task.addTask(Task.DIALOGUE, npc, "I gave you my observation logs.");
						}
						Task.addTask(Task.DIALOGUE, npc, "Six confirmed sightings, six creatures, and I've cross-referenced their energy signatures against known typing charts.");
						Task.addTask(Task.DIALOGUE, npc, "Should be everything you need to pass whatever test he's cooked up.");
					} else {
						Task.addTask(Task.DIALOGUE, npc, "There's an item. My team traced old records back generations and the story's always the same - something called the Eternal Relic.");
						Task.addTask(Task.DIALOGUE, npc, "Every myth about these creatures circles back to it like a compass needle.");
						Task.addTask(Task.DIALOGUE, npc, "I don't know exactly what it is. A fragment, a fossil, a focusing lens, take your pick, the sources disagree.");
						Task.addTask(Task.DIALOGUE, npc, "But whatever it is, it's supposedly tied to the source of all this. Something old. Something big.");
						Task.addTask(Task.DIALOGUE, npc, "I don't have a name for it and honestly I'm not sure I want one yet.");
						Task.addTask(Task.SLEEP, "", 20);
						Task.addTask(Task.DIALOGUE, npc, "All I know is the last confirmed lead on its location was Rawwar City.");
						Task.addTask(Task.DIALOGUE, npc, "Past that I've got nothing - the trail just goes cold on my end.");
						Task.addTask(Task.DIALOGUE, npc, "If you happen to find it... come find me first. Please. I've sunk years into this.");
					}
				}
			}
		});
		
		scriptMap.put(136.0, (npc) -> { // shae rawwar city
			if (!p.bag.contains(Item.ETERNAL_RELIC)) {
				if (!p.flag[2][17]) {
					Task.addTask(Task.DIALOGUE, npc, "Took you long enough. I heard someone freed a caged god two towns over.");
					Task.addTask(Task.DIALOGUE, npc, "Figured you'd wander up here eventually - they always do.");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, npc, "Relax, I'm not with whoever's chaining Ultra Paradox mons to cell towers, if that's the face you're making.");
					Task.addTask(Task.DIALOGUE, npc, "I just... keep an eye on things. Somebody has to.");
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.SPEAK, player, "Who are you?");
					Task.addTask(Task.SLEEP, "", 25);
					Task.addTask(Task.DIALOGUE, npc, "Somebody who's been around longer than you'd guess.");
					Task.addTask(Task.DIALOGUE, npc, "Let's leave it there for now - titles get complicated, and I don't think you're here for my resume.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "You're here about the relic. I can tell because you've got that look - half determined, half completely out of your depth.");
					Task.addTask(Task.DIALOGUE, npc, "It's a good look on people who end up actually getting somewhere.");
					Task.addTask(Task.DIALOGUE, npc, "I've got it, for what it's worth. Been sitting on it a long time. Longer than I'd like to explain right now.");
					Task.addTask(Task.DIALOGUE, npc, "But I'm not just handing a piece of something that powerful to whoever walks up a flight of stairs.");
					Task.addTask(Task.DIALOGUE, npc, "You want it, you prove to me you understand what you're asking for.");
					Task.addTask(Task.SLEEP, "", 10);
				}
				Task.addTask(Task.DIALOGUE, npc, "Here's the deal. Six creatures, six proofs. Bring me a team - six Pokemon, one slot per proof, in the right order.");
				Task.addTask(Task.DIALOGUE, npc, "Show me you've actually done the homework on what's out there instead of just running in swinging.");
				Task.addTask(Task.DIALOGUE, npc, "I'm not telling you the order. If you've been talking to that researcher by the cell tower, you already have everything you need to figure it out.");
				if (!p.flag[2][17]) {
					Task.addTask(Task.DIALOGUE, npc, "Go build your team, then come back.");
					p.flag[2][17] = true;
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Let me take a look...");
					Task.addTask(Task.SLEEP, "", 60);
					int slot = -1;
					for (int i = 0; i < p.team.length; i++) {
						if (slot >= 0 || p.team[i] == null) {
							break;
						}
						if (!p.team[i].isType(Pokemon.getType1(i + 284)) && !p.team[i].isType(Pokemon.getType2(i + 284))) {
							slot = i;
						}
					}
					int correctSlot = -1;
					if (slot > 0) {
						correctSlot = new Random().nextInt(0, slot);
						Task.addTask(Task.DIALOGUE, npc, "Close, but no. Slot [" + (slot+1) + "] doesn't line up.");
					}
					if (slot >= 0) {
						Task.addTask(Task.DIALOGUE, npc, "Go take another look at what you're working with.");
						if (correctSlot >= 0) {
							Task.addTask(Task.DIALOGUE, npc, "I'm not gonna spell out exactly what's wrong - that'd defeat the point.");
							Task.addTask(Task.DIALOGUE, npc, "But it's not slot [" + (correctSlot+1) + "], that one's solid.");
						} else {
							if (!p.bag.contains(Item.LAURYN1S_NOTES)) {
								Task.addTask(Task.DIALOGUE, npc, "Maybe go check with your researcher friend and see if she has any help for you.");
							}
						}
					} else {
						Task.addTask(Task.DIALOGUE, npc, "Huh. Okay. I'll admit, I didn't expect anyone to actually nail this.");
						Task.addTask(Task.SLEEP, "", 30);
						Task.addTask(Task.DIALOGUE, npc, "Alright. You've done the reading, you've done the legwork.");
						Task.addTask(Task.DIALOGUE, npc, "And you've got a team that says you actually respect these things instead of just wanting a shiny new box on your dex.");
						Task.addTask(Task.DIALOGUE, npc, "This isn't a gift, by the way. It's a loan, as far as I'm concerned. What you do with it after this is on you.");
						Task t = Task.addTask(Task.ITEM, "");
						t.item = Item.ETERNAL_RELIC;
						Task.addTask(Task.DIALOGUE, npc, "Take it back to your researcher friend. I'd imagine she's about to have the best day of her professional life.");
						Task.addTask(Task.SLEEP, "", 20);
						Task.addTask(Task.DIALOGUE, npc, "One more thing. Whatever's next - and there will be a \"next\", trust me - it's not going to be easy, and it's not going to be safe.");
						Task.addTask(Task.DIALOGUE, npc, "If you're not sure you're ready, this is the part where you turn around.");
						Task.addTask(Task.DIALOGUE, npc, "But something tells me you're not the turning-around type.");
					}
					
				}
			} else if (!p.flag[2][21]) { // haven't attempted UP test
				Task.addTask(Task.DIALOGUE, npc, "Go on, she's waiting. I'll be here. I'm always here.");
			} else { // already attempted UP test
				Task.addTask(Task.DIALOGUE, npc, "I'll be here. I'm always here.");
			}
		});
		
		scriptMap.put(228.0, (npc) -> { // lauryn research C
			if (p.flag[2][20]) { // player attempted gauntlet & succeeded
				Task.addTask(Task.DIALOGUE, npc, "Hey! There you are. I keep expecting you to just vanish back into whatever you were doing before I hijacked you with all this.");
				Task.addTask(Task.DIALOGUE, npc, "How's it doing? Settling in alright? I know it can't have been an easy transition for it - from wherever it was, straight into your party.");
				Task.addTask(Task.SPEAK, player, "It's doing well.");
				Task.addTask(Task.DIALOGUE, npc, "Good. Good, that's - actually that's a relief to hear, I wasn't sure what to expect honestly.");
				Task.addTask(Task.DIALOGUE, npc, "You're doing exactly what I hoped someone would do with it.");
				Task.addTask(Task.DIALOGUE, npc, "Anyway - don't let me keep you. Just wanted to see your face and confirm to myself this actually happened.");
				Task.addTask(Task.DIALOGUE, npc, "Some mornings I still second-guess it.");
			} else if (p.flag[7][21]) { // covers both never attempted and attempted but lost
				boolean met = p.flag[2][16];
				Entity e = p.flag[2][16] ? npc : new Entity(gp, "???");
				Task.addTask(Task.DIALOGUE, e, "It's over now, isn't it. I felt it, actually - like something enormous just stopped holding its breath.");
				Task.addTask(Task.DIALOGUE, e, "I don't think I need the relic anymore. Not for what I originally wanted it for, anyway.");
				Task.addTask(Task.DIALOGUE, e, "Strange, letting go of something you spent years chasing.");
				if (met) Task.addTask(Task.DIALOGUE, e, "Thank you for everything up to this point. I mean that.");
			} else if (p.flag[2][19]) { // attempted gauntlet
				Task.addTask(Task.DIALOGUE, npc, "Hey. I know.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "I want you to know I don't regret asking you to try.");
				Task.addTask(Task.DIALOGUE, npc, "Someone has to, eventually, and you got farther than anyone else who's offered.");
				Task.addTask(Task.DIALOGUE, npc, "I'm still going to be out here doing this work. Maybe the next lead treats us kinder.");
				Task.addTask(Task.DIALOGUE, npc, "Take care of yourself, alright?");
			} else { // never attempted, dragowrath not beaten - explain the rules
				Task.addTask(Task.DIALOGUE, npc, "This is it. Not glamorous, I know - we spent the budget on containment, not carpet.");
				Task.addTask(Task.DIALOGUE, npc, "I have three scientists in the back rooms who are the best battlers on my team.");
				Task.addTask(Task.DIALOGUE, npc, "Don't let the lab coats fool you - it's a genuinely terrifying sentence.");
				Task.addTask(Task.DIALOGUE, npc, "You'll face them one at a time, and the fights get harder as you go.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Here's the part I need you to actually listen to.");
				Task.addTask(Task.DIALOGUE, npc, "You go in with four Pokemon. Every fight, one of them has to fall.");
				Task.addTask(Task.DIALOGUE, npc, "Not zero. Not two. Exactly one.");
				Task.addTask(Task.SPEAK, player, "Why does one have to faint?");
				Task.addTask(Task.DIALOGUE, npc, "I don't fully know, if I'm honest. It's in every account we've ever cross-referenced - a cost, every time, always paid the same way.");
				Task.addTask(Task.DIALOGUE, npc, "Whatever's on the other end of that relic isn't interest in taking something for nothing.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "I hate this part of my job, for what it's worth.");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "One more thing, since you seem like the type who'd want to know before you commit to it, not after -");
				Task.addTask(Task.DIALOGUE, npc, "What you sacrifice isn't just a cost. Near as we can tell, it matters which Pokemon you let go of.");
				Task.addTask(Task.SPEAK, player, "What do you mean?");
				Task.addTask(Task.DIALOGUE, npc, "Whatever Pokemon types are given up seems to attract a similar Ultra Paradox Pokemon with those types when summoned.");
				Task.addTask(Task.DIALOGUE, npc, "Not perfectly, not predictably, but it's not nothing either.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "I can't tell you the exact odds, I don't have enough data points to be that precise.");
				Task.addTask(Task.DIALOGUE, npc, "But if I were building a team for this, I wouldn't just think about what wins the fights.");
				Task.addTask(Task.DIALOGUE, npc, "I'd think about what I'm willing to lose, too - and what I want to come out the other side of that.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Three fights. Four Pokemon, then three, then two.");
				Task.addTask(Task.DIALOGUE, npc, "If you make it through all three with exactly one left standing, that's when we call down whatever's coming.");
				Task.addTask(Task.DIALOGUE, npc, "And I need to be completely straight with you:");
				Task.addTask(Task.DIALOGUE, npc, "You get one attempt.");
				Task.addTask(Task.DIALOGUE, npc, "If you lose a battle, if the numbers don't line up right, if anything goes wrong - that's it.");
				Task.addTask(Task.DIALOGUE, npc, "There's no reset on this. So if you need to walk out and prepare more first, do that now. Nobody will think less of you for it.");
				Task.addTask(Task.DIALOGUE, npc, "The scientist by the door in each room can let you forefit the challenge at any point.");
				Task.addTask(Task.DIALOGUE, npc, "Just know, when you talk to the guard, you either come out victorious or lose. There's no retrying.");
			}
		});
		
		scriptMap.put(228.1, (npc) -> { // generic scientist
			if (!p.flag[2][18]) { // haven't brought eternal relic to lauryn
				Task.addTask(Task.DIALOGUE, npc, "Can't talk long, we're mid-calibration. Whatever you need, it's probably Lauryn you're after.");
			} else {
				if (!p.flag[2][19]) { // haven't attempted gauntlet
					Task.addTask(Task.DIALOGUE, npc, "You're the one Lauryn brough in? Word travels fast around here - small building, lot of nervous energy.");
					Task.addTask(Task.DIALOGUE, npc, "I'll be honest, most of us didn't think she'd actually find someone willing to try this. No offense.");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, npc, "If you're still deciding - take the time.");
					Task.addTask(Task.DIALOGUE, npc, "Nobody in this building think less of a person for being careful about something like this.");
				} else if (!p.flag[2][20]) { // attempted and lost
					Task.addTask(Task.DIALOGUE, npc, "Heard about your run. That's - that's a hard way for it to go, especially that close to the end.");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, npc, "For what it's worth, nobody here thinks you did anything wrong. The margins on this were never fair to begin with.");
					Task.addTask(Task.DIALOGUE, npc, "We knew that going in and asked you to try anyway.");
					Task.addTask(Task.DIALOGUE, npc, "We're always here if you're ever just passing through. Doesn't have to be about the relic.");
				} else { // attempted and won
					Task.addTask(Task.DIALOGUE, npc, "There they are. The one who actually pulled it off.");
					Task.addTask(Task.DIALOGUE, npc, "I watched the readouts during your third fight - thought for a second the numbers weren't going to line up.");
					Task.addTask(Task.DIALOGUE, npc, "Glad I was wrong.");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, npc, "Lauryn hasn't stopped talking about it since. You'd think she caught the thing herself.");
					Task.addTask(Task.DIALOGUE, npc, "Take care of it out there. We'll be here if you ever need anything cross-referenced - least we can do.");
				}
			}
		});
		
		scriptMap.put(228.2, (npc) -> { // battle test guard
			if (p.flag[2][20]) { // beat gauntlet
				Task.addTask(Task.DIALOGUE, npc, "You're the one who went through already, right? I'd recognize that look anywhere.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Door's not going anywhere, but there's nothing left in there for you.");
				Task.addTask(Task.DIALOGUE, npc, "Whatever came through with you is proof enough.");
				Task.addTask(Task.DIALOGUE, npc, "Go on, check on it. That's the part that actually matters now.");
			} else if (p.flag[2][19]) { // attempted and lost
				Task.addTask(Task.DIALOGUE, npc, "I know why you're standing here, and I'm sorry, but the answer's still no.");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "One attempt. That was the deal going in, and I don't get to make exceptions, not even for someone who came as close as you did.");
				Task.addTask(Task.DIALOGUE, npc, "The door stays shut. I'm sorry.");
			} else if (!p.bag.contains(Item.ETERNAL_RELIC)) {
				Task.addTask(Task.DIALOGUE, npc, "Behind this door is a very difficult test to try and find a trainer worthy of raising a rare Pokemon.");
				Task.addTask(Task.DIALOGUE, npc, "We need a rare item in order to summon it though, so no point in letting anyone in now.");
			} else { // recap and offer entry
				Task.addTask(Task.DIALOGUE, npc, "This is the door. Once you're through it, you're through it - no turning back partway.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Quick refresher, since Lauryn probably threw a lot at you at once: three rooms, three of our best, one after another.");
				Task.addTask(Task.DIALOGUE, npc, "Four Pokemon in the first room, three in the second, two in the third. Each fight, exactly one of yours has to fall.");
				Task.addTask(Task.DIALOGUE, npc, "Not zero, not more than one.");
				Task.addTask(Task.DIALOGUE, npc, "Clear all three with the numbers right, and the fourth room is where we find out what you've earned.");
				Task.addTask(Task.SLEEP, "", 35);
				Task.addTask(Task.DIALOGUE, npc, "Miss a fight, miss the count, anything - you talk to whoever's guarding the exit in that room and you're done.");
				Task.addTask(Task.DIALOGUE, npc, "No second trip through this door.");
				Task.addTask(Task.SLEEP, "", 45);
				int count = 0;
				for (int i = 0; i < p.team.length; i++) {
					Pokemon po = p.team[i];
					if (po != null && !po.isFainted()) {
						count++;
					}
				}
				if (count == 4) {
					Task.addTask(Task.CONFIRM, npc, "So. You still want in?", 20);
					gp.ui.commandNum = 1;
				} else {
					Task.addTask(Task.DIALOGUE, npc, "You don't have four healthy Pokemon with you.");
					Task.addTask(Task.DIALOGUE, npc, "Come back with a team of exactly four, non-fainted Pokemon.");
				}
			}
		});
		
		scriptMap.put(229.0, (npc) -> { // scientist 1
			int trainerIndex = 547;
			int count = 0;
			for (int i = 0; i < p.team.length; i++) {
				Pokemon po = p.team[i];
				if (po != null && !po.isFainted()) {
					count++;
				}
			}
			if (p.trainersBeat[trainerIndex]) {
				Task.addTask(Task.DIALOGUE, npc, "Not bad. Let's see the damage.");
				Task.addTask(Task.SLEEP, "", 30);
				if (count == 3) {
					Task.addTask(Task.DIALOGUE, npc, "One down. That's the price, paid in full.");
					Task.addTask(Task.DIALOGUE, npc, "Go on to the next room.");
					Task t = Task.addTask(Task.TELEPORT, "");
					t.counter = 230;
					t.start = 31;
					t.finish = 44;
					t.wipe = false;
				} else if (count < 3) {
					Task.addTask(Task.DIALOGUE, npc, "That's - that's too many. This isn't about how hard you fought, it's about the count being exact.");
					Task.addTask(Task.DIALOGUE, npc, "I don't make the rules, I just enforce them.");
					Task.addTask(Task.DIALOGUE, npc, "I'm sorry. Go talk to the door.");
				} else {
					Task.addTask(Task.DIALOGUE, npc, "...Nobody fell. That's not how this works - I told you, exactly one.");
					Task.addTask(Task.DIALOGUE, npc, "I can't let you go on like this.");
					Task.addTask(Task.DIALOGUE, npc, "I'm sorry. I really am. Go talk to the door.");
				}
			} else {
				if (count == 4) {
					updateUPGauntletTrainer(trainerIndex);
					Task.addTask(Task.DIALOGUE, npc, "Four in your party, good, you were listening.");
					Task.addTask(Task.DIALOGUE, npc, "Let's see what you got.");
					Task.addTask(Task.BATTLE, "", trainerIndex);
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Hold on - you've got " + (count > 4 ? "more" : "fewer") + " than four with you. That's not how this works.");
					Task.addTask(Task.DIALOGUE, npc, "Go sort your team out, or talk to my colleague by the door if you're stepping back.");
				}
			}
		});
		
		scriptMap.put(229.1, (npc) -> { // exit scientist
			addUPGauntletExitTasks(npc);
		});
		
		scriptMap.put(230.0, (npc) -> { // scientist 2
			int trainerIndex = 548;
			int count = 0;
			for (int i = 0; i < p.team.length; i++) {
				Pokemon po = p.team[i];
				if (po != null && !po.isFainted()) {
					count++;
				}
			}
			if (p.trainersBeat[trainerIndex]) {
				Task.addTask(Task.DIALOGUE, npc, "Good work. Let's see how you did.");
				Task.addTask(Task.SLEEP, "", 15);
				if (count == 2) {
					Task.addTask(Task.DIALOGUE, npc, "Two paid now. You're not flinching.");
					Task.addTask(Task.DIALOGUE, npc, "I respect that more than I expected to.");
					Task.addTask(Task.DIALOGUE, npc, "You may go on to the next room.");
					Task t = Task.addTask(Task.TELEPORT, "");
					t.counter = 231;
					t.start = 31;
					t.finish = 44;
					t.wipe = false;
				} else {
					Task.addTask(Task.DIALOGUE, npc, "The number's off. I wish I could bend on this. I can't.");
				}
			} else {
				if (count == 3) {
					updateUPGauntletTrainer(trainerIndex);
					Task.addTask(Task.DIALOGUE, npc, "Three left, huh. Lauryn said you might actually make it this far.");
					Task.addTask(Task.DIALOGUE, npc, "I wasn't sure I believed her.");
					Task.addTask(Task.DIALOGUE, npc, "No hard feelings about what's coming. Well - some hard feelings. Occupational hazard.");
					Task.addTask(Task.BATTLE, "", trainerIndex);
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Hold on - you've got " + (count > 3 ? "more" : "fewer") + " than four with you. That's not how this works.");
					Task.addTask(Task.DIALOGUE, npc, "Go sort your team out, or talk to my colleague by the door if you're stepping back.");
				}
			}
		});
		
		scriptMap.put(230.1, (npc) -> { // exit scientist
			addUPGauntletExitTasks(npc);
		});
		
		scriptMap.put(231.0, (npc) -> { // scientist 3
			int trainerIndex = 549;
			int count = 0;
			for (int i = 0; i < p.team.length; i++) {
				Pokemon po = p.team[i];
				if (po != null && !po.isFainted()) {
					count++;
				}
			}
			if (p.trainersBeat[trainerIndex]) {
				if (count == 1) {
					Task.addTask(Task.DIALOGUE, npc, "One left. Exactly one. You did it - you actually did it.");
					Task.addTask(Task.SLEEP, "", 25);
					Task.addTask(Task.DIALOGUE, npc, "Lauryn! Get in here!");
					Task.addTask(Task.SLEEP, "", 5);
					Task.addTask(Task.TURN, player, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.FLASH_IN, "");
					Task.addNPCMoveTask('y', 44 * gp.tileSize, gp.npc[231][2], false, 2640);
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('y', 43 * gp.tileSize, gp.npc[231][2], false, 4);
					Task.addTask(Task.SLEEP, "", 10);
					Task.addTask(Task.DIALOGUE, gp.npc[231][2], "You're - you actually did it. All three. Exactly right.");
					Task.addTask(Task.SLEEP, "", 40);
					Task.addTask(Task.DIALOGUE, gp.npc[231][2], "Okay. Okay, no time to be stunned about it.");
					Task.addTask(Task.DIALOGUE, gp.npc[231][2], "Let's move, the window doesn't stay open long once the relic's primed.");
					Task.addTask(Task.SLEEP, "", 20);
					Task t = Task.addTask(Task.TELEPORT, "");
					t.counter = 232;
					t.start = 30;
					t.finish = 45;
					t.wipe = false;
					
					Task.addTask(Task.TURN, player, "", Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 60);
					t = Task.addTask(Task.FLASH_IN, "");
					t.color = new Color(0, 0, 0, 100);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, player, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 40);
					Task.addTask(Task.SHAKE, "", 100);
					Task.addTask(Task.SLEEP, "", 15);
					
					t = Task.addTask(Task.FLASH_IN, "");
					t.color = Color.WHITE;
					ArrayList<PType> types = new ArrayList<>();
					for (Pokemon po : p.team) {
						if (po != null && po.isFainted() && !(po instanceof Egg)) {
							types.add(po.type1);
							if (po.type2 != null) types.add(po.type2);
						}
					}
					t = Task.addTask(Task.SUMMON, "");
					t.types = types.toArray(new PType[0]);
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.SHAKE, "", 150);
					Task.addTask(Task.SLEEP, "", 35);
					Task.addTask(Task.DIALOGUE, gp.npc[232][1], "There it is. There it - that's really one of them.");
					Task.addTask(Task.SLEEP, "", 45);
					Task.addTask(Task.TURN, gp.npc[232][1], "", Task.LEFT);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, player, "", Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 10);
					Task.addTask(Task.DIALOGUE, gp.npc[232][1], "Here - give me the Eternal Relic. I'll focus on making sure you're safe, you focus on catching the thing.");
					Task.addTask(Task.DIALOGUE, gp.npc[232][1], "This should help. It's our only one we've been able to get a hold of so far.");
					t = Task.addTask(Task.ITEM, "");
					t.item = Item.BEAST_BALL;
					p.bag.remove(Item.ETERNAL_RELIC);
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.TURN, player, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, gp.npc[232][1], "Good luck, <@>.");
					Task.addTask(Task.TURN, gp.npc[232][1], "", Task.UP);
					Task.addTask(Task.SLEEP, "", 10);
				} else {
					Task.addTask(Task.DIALOGUE, npc, "So close, and the numbers still don't hold. I'm sorry - truly. This is the part of the job I hate most.");
				}
			} else {
				if (count == 2) {
					updateUPGauntletTrainer(trainerIndex);
					Task.addTask(Task.DIALOGUE, npc, "Two Pokemon. Last stretch. I'm not going to lie to you and say this one's easier than the last two.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "Whatever happens in here, you should know - every single one of us on this team believes in what we're doing.");
					Task.addTask(Task.DIALOGUE, npc, "I hope you do too by the end of it.");
					Task.addTask(Task.BATTLE, "", trainerIndex);
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Hold on - you've got " + (count > 2 ? "more" : "fewer") + " than four with you. That's not how this works.");
					Task.addTask(Task.DIALOGUE, npc, "Go sort your team out, or talk to my colleague by the door if you're stepping back.");
				}
			}
		});
		
		scriptMap.put(231.1, (npc) -> { // exit scientist
			addUPGauntletExitTasks(npc);
		});
		
		scriptMap.put(232.0, (npc) -> { // lauryn UP room
			if (gp.npc[232][0] == null) {
				if (p.flag[2][20]) { // player captured UP
					Task.addTask(Task.DIALOGUE, npc, "You did it. You actually - I need to sit down again, this is becoming a pattern with me today.");
					Task.addTask(Task.DIALOGUE, npc, "Listen. This isn't the end of what we know, it's the start.");
					Task.addTask(Task.DIALOGUE, npc, "You raise that thing right, and you and I are going to learn more about where these creatures come from than anyone alive.");
					Task.addTask(Task.DIALOGUE, npc, "Go easy on it at first. It's not a Pokemon like any other you've got, but it still needs someone who's patient with it.");
					Task.addTask(Task.DIALOGUE, npc, "I think you can manage that. You've shown me that much already.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "Thank you. Genuinely. I mean that.");
				} else {
					Task.addTask(Task.DIALOGUE, npc, "It's gone. It just - it's gone, and I don't know if it'll ever come back this close again.");
					Task.addTask(Task.DIALOGUE, npc, "That's not on you. I should have prepared better. I'm sorry you paid what you paid for this.");
				}
				Task.addTask(Task.SLEEP, "", 20);
				Task t = Task.addTask(Task.TELEPORT, "");
				t.counter = 38;
				t.start = 22;
				t.finish = 13;
				t.wipe = false;
			} else {
				Task.addTask(Task.DIALOGUE, npc, "I can't believe that's really one of them.");
				Task.addTask(Task.DIALOGUE, npc, "Good luck, <@>.");
			}
		});
		
		
		giftEncounters.add(new GiftEncounter(
			new int[] {49, gp.npc[49][0].worldX / gp.tileSize, gp.npc[49][0].worldY / gp.tileSize},
			GiftEncounter.GiftType.TABLE,
			new int[] {55,57,66,211,213},
			25,
			"Has hidden ability if one exists. Dupes clause applies."
		));
		scriptMap.put(49.0, (npc) -> { // strong deep pokemon
			p.flag[2][14] = true;
			Task.addTask(Task.DIALOGUE, npc, "I encountered this very strong Pokemon, and I don't think I'm strong enough to train it. Here!");
			Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
			int id;
			int counter = 0;
			do {
				counter++;
				id = gift.nextInt(5); // Pebblepup, Fightorex, Tricerpup, Shockfang, Nightrex
				switch (id) {
				case 0:
					id = 55;
					break;
				case 1:
					id = 57;
					break;
				case 2:
					id = 66;
					break;
				case 3:
					id = 211;
					break;
				case 4:
					id = 213;
					break;
				}
			} while (p.isDupes(id) && counter < 50);
			Pokemon result = new Pokemon(id, 25, true, false);
			if (result.getAbility(2) != Ability.NULL) {
				result.abilitySlot = 2;
				result.setAbility();
			}
			Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
			Task.addTask(Task.GIFT, "", result);
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {50, gp.npc[50][0].worldX / gp.tileSize, gp.npc[50][0].worldY / gp.tileSize},
			GiftEncounter.GiftType.TABLE,
			new int[] {78,80,92,108,190},
			30,
			"Picks one of the first 3, and if you already have that species registered, then picks one of the last 2. 40% chance for hidden ability."
		));
		scriptMap.put(50.0, (npc) -> { // gift "starter"
			p.flag[3][9] = true;
			Task.addTask(Task.DIALOGUE, npc, "Great choice young cracka!!!!");
			Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
			int id = gift.nextInt(3); // Otterpor, Florline, Flameruff
			switch (id) {
			case 0:
				id = 78;
				break;
			case 1:
				id = 80;
				break;
			case 2:
				id = 92;
				break;
			}
			if (p.isDupes(id)) {
				Task.addTask(Task.DIALOGUE, npc, "Wait..... you have that one?!?!? Shit. Well, take this one instead bozo.");
				boolean sparkitten = gift.nextBoolean();
				if (sparkitten) {
					id = 108;
				} else {
					id = 190;
				}
			}
			Pokemon result = new Pokemon(id, 30, true, false);
			if (gift.nextDouble() < 0.4 && result.getAbility(2) != Ability.NULL) {
				result.abilitySlot = 2;
				result.setAbility();
			}
			Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
			Task.addTask(Task.GIFT, "", result);
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {39, 28, 41},
			GiftEncounter.GiftType.FIXED,
			new int[] {246},
			35,
			"40% chance for hidden ability. Has 3 perfect IVs. Comes holding a Yache Berry."
		));
		scriptMap.put(39.0, (npc) -> { // ryder 3
			p.flag[3][0] = true;
			Task.addTask(Task.DIALOGUE, npc, "Well, I say it's weather, more like the atmospheric nonsense going outside.");
			Task.addTask(Task.DIALOGUE, npc, "Jeez it's so bright, worse than the time I stared directly at the sun.");
			Task.addTask(Task.DIALOGUE, npc, "But hey Alakazam, you live and you learn. Thankfully I brought these awesome Pit Sevipers!");
			Task.addTask(Task.DIALOGUE, npc, "These suckers block out all kinds of rays, heat rays, UV rays, even Confuse Rays!");
			Task.addTask(Task.DIALOGUE, npc, "You look quite strained, I'll let you borrow these since I wasn't planning on sticking around long anyways.");
			Task t = Task.addTask(Task.ITEM, "");
			t.item = Item.VISOR;
			Task.addTask(Task.DIALOGUE, npc, "If you put those on you should be able to see a lot better outside, it's crazy out there.");
			Task.addTask(Task.DIALOGUE, npc, "To be honest with you dude, I'm not even sure why it's so darn bright... and the local school is in a full blown panic about it.");
			Task.addTask(Task.DIALOGUE, npc, "The classrooms are all locked and there's no sign of the teachers... come to think of it, that should probably be looked at.");
			Task.addTask(Task.DIALOGUE, npc, "Just don't think I'll be doing too much of the \"looking\", because you have my one and only pair of shades.");
			Task.addTask(Task.DIALOGUE, npc, "Oh, one more thing before I leave you to save the town alone! There's a lot of Ice-type Pokemon in this area...");
			Task.addTask(Task.DIALOGUE, npc, "So I'm entrusting you with one of my favorite Pokemon!");
			Task.addTask(Task.DIALOGUE, npc, "I brought a couple Flamigo as travel buddies from my home region, and I'm entrusting one to help you out with the Ice-types!");
			Task.addTask(Task.TEXT, "You received Flamigo!");
			Pokemon p = new Pokemon(246, 35, true, false);
			Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
			if (gift.nextDouble() < 0.4) {
				p.abilitySlot = 2;
				p.setAbility();
			}
			p.setStaticIVs(true);
			t = Task.addTask(Task.GIFT, "", p);
			t.item = Item.YACHE_BERRY;
			Task.addTask(Task.DIALOGUE, npc, "...Just probably don't let it get hit by an Ice move. Anyways, toodles, and good luck kid!");
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(65.0, npc -> { // happiness tweaker
			if (gp.player.p.bag.count[Item.EUPHORIAN_GEM.getID()] >= 1) {
				Task.addTask(Task.PARTY, "Edit #'s friendship (0 - $)?\nCosts 1 Euphorian Gem", Task.HAPPINESS);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "You don't have any Euphorian Gems!");
			}
		});
		
		scriptMap.put(38.0, (npc) -> { // ice master
			Task.addTask(Task.DIALOGUE, npc, "It may help you in your journey, maybe even in ways you don't expect. Consider it a token of my thanks for your help with the school.");
			p.flag[3][10] = true;
			Task t = Task.addTask(Task.ITEM, "");
			t.item = Item.PETTICOAT_GEM;
		});
		
		scriptMap.put(38.1, (npc) -> { // robin cutscene
			Task.addTask(Task.DIALOGUE, npc, "*pant* I even had to jam your portal system just so I could track you down.");
			Task.addTask(Task.DIALOGUE, npc, "I've got an urgent letter from your mom. Don't know what's in it, but she said it was really important.");
			Task t = Task.addTask(Task.ITEM, "");
			t.item = Item.LETTER;
			Task.addTask(Task.DIALOGUE, npc, "She was pretty insistent I get this to you right away. You might want to open it as soon as you can.");
			Task.addTask(Task.DIALOGUE, npc, "Anyway, I'm just glad I finally found you. Take care of yourself, alright?");
			p.flag[4][0] = true;
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(43.0, (npc) -> {
			Task.addTask(Task.DIALOGUE, npc, "It's rare, even among explorers. Use it wisely - it could be the edge you need.");
			p.flag[3][11] = true;
			Task t = Task.addTask(Task.ITEM, "");
			t.item = Item.VALIANT_GEM;
			Task.addTask(Task.DIALOGUE, npc, "That gem was unearthed during a deep excavation, and I was saving it for someone special. Looks like that's you.");
		});
		
		scriptMap.put(165.0, (npc) -> { // principal
			Task.addTask(Task.DIALOGUE, npc, "I don't have any Pokemon, so I wasn't sure what to do! But now that I see you're here to help... maybe there's hope.");
			if (!p.flag[3][1] && !p.flag[3][2]) { // haven't found either ground or ice master
				Task.addTask(Task.DIALOGUE, npc, "Listen, this whole situation is a mess! Those Grunts have taken over the classrooms, and I can't do anything to stop them.");
				Task.addTask(Task.DIALOGUE, npc, "The teachers - Ice Master and Ground Master - might be able to help, but I haven't seen them in a while.");
				Task.addTask(Task.DIALOGUE, npc, "I think Ice Master is somewhere in the fields north of town, and Ground Master... I believe he's hiding out in the city.");
				Task.addTask(Task.DIALOGUE, npc, "Find them, please!");
			} else if ((p.flag[3][1] || p.flag[3][2]) && !p.flag[3][3] && !p.flag[3][4]) { // got at least one of the keys but hasn't unlocked the classrooms yet
				String teacher = "";
				if (p.flag[3][1] && !p.flag[3][2]) teacher = "Ice Master's";
				if (p.flag[3][2] && !p.flag[3][1]) teacher = "Ground Master's";
				if (p.flag[3][1] && p.flag[3][2]) teacher = "both of their";
				Task.addTask(Task.DIALOGUE, npc, "You've got " + teacher + " keys? That's amazing!");
				Task.addTask(Task.DIALOGUE, npc, "Now you can get into the classrooms and see what those Team Eclipse Grunts are up to.");
				Task.addTask(Task.DIALOGUE, npc, "I wish I could do more, but... I don't have any Pokemon, and I - I just can't face them.");
				Task.addTask(Task.DIALOGUE, npc, "Please, go and clear them out! I'll do whatever I can to help once they're gone.");
			} else if ((p.flag[3][3] || p.flag[3][4]) && (!p.flag[3][5] || !p.flag[3][6])) {
				Task.addTask(Task.DIALOGUE, npc, "You've unlocked a classroom, right? Go check inside! There are Grunts taking over the school, and it's a disaster.");
				Task.addTask(Task.DIALOGUE, npc, "I know I should be the one handling this, but without Pokemon, I'm helpless! Please, clear out those rooms!");
			} else if (p.flag[3][5] && p.flag[3][6]) {
				Task.addTask(Task.DIALOGUE, npc, "You did it! You cleared both classrooms! I - I don't know how to thank you enough.");
				Task.addTask(Task.DIALOGUE, npc, "I may not be able to help in battle, but I can give you something that will aid you on your journey.");
				Task.addTask(Task.DIALOGUE, npc, "Here - take this, it's the HM for Surf. I know you'll make great use of it.");
				p.flag[3][7] = true;
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.HM04;
				if (!p.flag[3][8]) {
					Task.addTask(Task.DIALOGUE, npc, "Now, go find the cause of the extreme light outside with your new tools and put a stop to it!");
				}
			}
		});

		scriptMap.put(44.0, (npc) -> { // gym leader block
			Task.addTask(Task.DIALOGUE, npc, "Leader Glacius said no battles until we can get things under control in the city.");
			if (!p.flag[3][5] || !p.flag[3][6]) {
				Task.addTask(Task.DIALOGUE, npc, "You're wondering why the gym's closed, right? Well, it's not just the gym - there's trouble over at the school too.");
				Task.addTask(Task.DIALOGUE, npc, "The gym's been shut down ever since the school got overrun by those Team Eclipse guys.");
				Task.addTask(Task.DIALOGUE, npc, "If you're looking to challenge Glacius, you'll need to sort out what's happening at the school first.");
			} else if (p.flag[3][5] && p.flag[3][6] && !p.flag[3][7]) {
				Task.addTask(Task.DIALOGUE, npc, "I heard you cleared the whole school out of those goons! The principal mentioned he wants to thank you for everything you've done.");
				Task.addTask(Task.DIALOGUE, npc, "Might be a good idea to visit him before you come back here. He should be in his office in the school.");
			} else if (p.flag[3][7] && !p.flag[3][8]) {
				Task.addTask(Task.DIALOGUE, npc, "You did great clearing the school of those Grunts, but that bright light's still making things difficult.");
				Task.addTask(Task.DIALOGUE, npc, "Leader Glacius won't accept challengers until the light's sorted out. Maybe you can do something about it?");
			}
		});
		
		scriptMap.put(88.0, (npc) -> { // grandpa frenco
			if (!p.flag[4][2]) {
				p.flag[4][2] = true;
				Task.addTask(Task.DIALOGUE, npc, "Oh... thank Arceus you're here. I was afraid I wouldn't make it through this.");
				Task.addTask(Task.DIALOGUE, npc, "Those thugs - Team Eclipse - stormed in, demanding something that I don't fully understand.");
				Task.addTask(Task.DIALOGUE, npc, "You beat them, right? Why are they still here? Can you do anything?");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.SPEAK, player, "Get out, you creeps! Leave us alone. I already destroyed your flimsy Pokemon, you want some more?");
				Task.addTask(Task.SPEAK, player, "Didn't think so. Then, GET!");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Thank you <@>, I don't know what I would've done without you.");
				Task.addTask(Task.DIALOGUE, npc, "They said something about summoning an Ultra Paradox Pokemon... I think it's some dangerous creature they're after.");
				Task.addTask(Task.DIALOGUE, npc, "I heard they were headed for Peaceful Park next, something about unleashing that alien there, probably.");
				Task.addTask(Task.DIALOGUE, npc, "You might want to stop them before they cause more chaos.");
				Task.addTask(Task.DIALOGUE, npc, "Oh! But before you go, I have a gift for you.");
				Task.addTask(Task.DIALOGUE, npc, "Take this, it's the HM for Slow Fall. It should help you out exploring Xhenos once you take down Mindy.");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.HM05;
				Task.addTask(Task.DIALOGUE, npc, "Be careful out there. These aren't just ordinary trainers - they're after something far more dangerous than I've ever seen.");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Still here, eh? You'd better hurry to Peaceful Park before those Team Eclipse thugs cause even more trouble.");
				Task.addTask(Task.DIALOGUE, npc, "They were talking about summoning an Ultra Paradox Pokemon, some terrible creature. The park's just south of Kleine Village - head there quickly!");
				Task.addTask(Task.DIALOGUE, npc, "Be careful, that thing's dangerous. I know you can handle it, but don't take it lightly.");
			}
		});
		
		scriptMap.put(93.0, (npc) -> { // move reminder
			if ((p.nuzlocke || p.qolItems) && !p.flag[4][7]) {
				Task.addTask(Task.TEXT, "Hello there! I'm the move reminder, I can teach any Pokemon a move they've forgotten!");
				Task.addTask(Task.TEXT, "I know that having to come to me every time isn't always convenient, so here, I made this item for use on-the-go!");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.MOVE_ENCYCLOPEDIA;
				p.flag[4][7] = true;
			} else {
				Task.addTask(Task.TEXT, "Would you like to remember a move? Which Pokemon should remember?");
				Task.addTask(Task.PARTY, "Teach # a move?", Task.REMIND);
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {94, gp.npc[94][0].worldX / gp.tileSize, gp.npc[94][0].worldY / gp.tileSize},
			GiftEncounter.GiftType.TABLE,
			new int[] {197, 199, 202, 205, 209, 267, 215, 217, 220, 223, 226, 281},
			30,
			"Has hidden ability if one exists. Dupes clause applies."
		));
		scriptMap.put(94.0, (npc) -> { // gift e/s
			p.flag[4][4] = true;
			Task.addTask(Task.TEXT, "They struck like lightning and silence - two meteorites, one from brilliance, one from void.");
			Task.addTask(Task.TEXT, "The Heart of the Electric Tunnel crackles with restless current. Pokemon near it began to change...");
			Task.addTask(Task.TEXT, "And deep within the Shadow Ravine, something darker took root. Pokemon warpedin ways no scientist can explain.");
			Task.addTask(Task.TEXT, "They say the energy isn't from this world. Or myabe it is... just a part we were never meant to touch.");
			Task.addTask(Task.TEXT, "Here. One of the altered Pokemon found its way to me. It feels wrong to keep it hidden.");
			
			int[] ids = new int[] {197, 199, 202, 205, 209, 215, 217, 220, 223, 226, 267, 281};
			Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
			int index = -1;
			int counter = 0;
			do {
				counter++;
				index = gift.nextInt(ids.length);
			} while (p.isDupes(ids[index]) && counter < 100);
			
			Pokemon result = new Pokemon(ids[index], 30, true, false);
			if (result.getAbility(2) != Ability.NULL) {
				result.abilitySlot = 2;
				result.setAbility();
			}
			Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
			Task.addTask(Task.GIFT, "", result);
		});
		
		scriptMap.put(107.0, (npc) -> { // arthra ghostly woods
			if (!p.flag[5][0]) {
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SPOT, npc, "");
				Task.addTask(Task.DIALOGUE, npc, "Oh, didn't expect company out here. You must be here for the same reason, yeah? You've noticed these ghosts swarming the woods?");
				Task.addTask(Task.DIALOGUE, npc, "Name's Arthra, by the way. Merlin's my grandfather; you'll meet him someday if you get that far. Right now, I'm trying to figure out what's causing this mess.");
				Task.addTask(Task.DIALOGUE, npc, "These ghosts are sneaky, but I've got them down. They're phasing in and out like something's messing with their energy.");
				Task.addTask(Task.DIALOGUE, npc, "And I'm willing to bet it's no accident.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 91 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "But if you're serious about this, let's see if you can keep up. I don't have time to drag around dead weight.");
				Task.addTask(Task.BATTLE, "", 392);
			} else {
				p.flag[5][1] = true;
				Task.addTask(Task.DIALOGUE, npc, "But don't get too comfortable with that win. I'll make sure you regret it next time we battle.");
				Task.addTask(Task.DIALOGUE, npc, "You want to play hero here? Be my guest! If you're so great, then take care of those ghosts yourself. I've got better things to do.");
				Task.addTask(Task.DIALOGUE, npc, "Oh, and here you go, hero! You can probably make far better use of this than I ever could!");
				Task t = Task.addTask(Task.ITEM, "");
				t.item = Item.ABILITY_PATCH;
				Task.addTask(Task.DIALOGUE, npc, "I really hate your hero attitude. You don't know shit. But like I said, have at it here.");
				Task.addTask(Task.DIALOGUE, npc, "Just don't mess it up. And keep an eye out - these ghosts aren't the only threat around here.");
				Task.addTask(Task.DIALOGUE, npc, "There's something bigger going on, and I'll figure it out - no thanks to you. See you around, hero.");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});

		scriptMap.put(107.1, (npc) -> { // rick ghostly woods
			Task.addNPCMoveTask('y', 55 * gp.tileSize, npc, false, 96);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addNPCMoveTask('y', 56 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, npc, "", Task.LEFT);
			Task.addNPCMoveTask('x', 46 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addNPCMoveTask('x', 46 * gp.tileSize, player, false, 1);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addNPCMoveTask('y', 58 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "Well, well. Look who decided to show up - the meddling pest who can't keep their nose out of Eclipse's business.");
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addNPCMoveTask('y', 64 * gp.tileSize, player, false, 1);
			Task.addNPCMoveTask('y', 61 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "Do you have any idea what you've done? Those ghosts were just the beginning!");
			Task.addTask(Task.DIALOGUE, npc, "You may have beaten a few, but I can summon hundreds more if I want. Once I'm done with you, Ghostly Woods will be overrun!");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addNPCMoveTask('y', 63 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Once we're done here, not even the bravest of trainers will stand in Team Eclipse's way.");
			Task.addTask(Task.BATTLE, "", 234);
		});
		
		scriptMap.put(103.0, (npc) -> { // maxwell 1
			if (!p.flag[5][4]) {
				Task.addTask(Task.DIALOGUE, npc, "Thra'knash koru'dan Gzhaz... Zhar'mir vakta da'tor!");
				Task.addTask(Task.DIALOGUE, npc, "Vahl'orim Dragowrath! Zhar'kor-Gzazha... vass'dar athra!");
				Task.addTask(Task.DIALOGUE, npc, "Zharkh'nir da'kash! Gzazha, ir'thar vak'tai khar... rise'thil an'dor!");
				Task.addTask(Task.DIALOGUE, npc, "Vahl'krim da'sharak... rise! KHAR DA'ZHAR GZAZHA!");
				Task.addTask(Task.SHAKE, "BOOOOOOOOOOOOOOOOOOOOOM!", 300);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SPOT, npc, "");
				Task.addTask(Task.DIALOGUE, npc, "BWAHAHAHAH! The pest finally arrives! Did you really think you could follow us all the way down here and stop what's already in motion? How amusingly naive.");
				Task.addTask(Task.DIALOGUE, npc, "You see, child, I am far more than just a 'trainer'. I am the vanguard of an empire - we are here to prepare this world for something beyond your comprehension.");
				Task.addTask(Task.DIALOGUE, npc, "My master, Dragowrath, watches from the stars. Earth is merely the first of many worlds he'll claim, and when the Sorcerer rises, this land will be ours.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', gp.tileSize * 36, npc, false, 4);
				Task.addTask(Task.DIALOGUE, npc, "But enough talk. You've come this far, so let's end this with a little... demonstration of power. Prepare yourself - my Pokemon and I will not hold back.");
				Task.addTask(Task.BATTLE, "", 217);
			} else if (!p.flag[5][9]) {
				p.flag[5][9] = true;
				Task.addTask(Task.DIALOGUE, npc, "Impressive... but don't think this victory means anything. The master plan is already in place, and there's nothing you can do to stop us.");
				Task.addTask(Task.DIALOGUE, npc, "Enjoy your hollow victory while it lasts. Soon, this world will be torn apart, and you'll see just how powerless you truly are.");
				Task.addTask(Task.DIALOGUE, npc, "Farewell... and enjoy what little time your precious world has left.");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SHAKE, "", 100);
				
				Task.addCameraMoveTask('y', -500, 2);
				
				Task.addTask(Task.SHAKE, "", 50);
				
				Task.addTask(Task.SLEEP, "", 30);
				
				Task.addNPCMoveTask('y', 45 * gp.tileSize, gp.npc[103][1], true, 2);
				
				Task.addTask(Task.TURN, gp.npc[103][1], "", Task.RIGHT);
				
				Task.addNPCMoveTask('x', 51 * gp.tileSize, gp.npc[103][1], true, 2);
				
				Task.addTask(Task.TURN, gp.npc[103][1], "", Task.UP);
				
				Task.addNPCMoveTask('y', 41 * gp.tileSize, gp.npc[103][1], true, 2);
				
				Task t = Task.addTask(Task.TURN, gp.npc[103][1], "", Task.DOWN);
				t.wipe = true;
				
				Task.addTask(Task.SLEEP, "", 30);
				
				Task.addDiagCameraMoveTask(0, 0, 45);
				
				Task.addTask(Task.SLEEP, "", 30);
				
				Task.addTask(Task.TEXT, "A powerful presence awaits...");
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {109, gp.npc[109][4].worldX / gp.tileSize, gp.npc[109][4].worldY / gp.tileSize},
			GiftEncounter.GiftType.TABLE,
			new int[] {179, 98, 238, 254, 257, 261, 292},
			1,
			"Given as an Egg. Has hidden ability if one exists."
		));
		scriptMap.put(109.0, (npc) -> { // breeder
			p.flag[5][7] = true;
			Task.addTask(Task.DIALOGUE, npc, "It was just sitting there in the dirt... no nest, no parents, nothing.");
			Task.addTask(Task.DIALOGUE, npc, "It's warm though. Still alive. Still waiting.");
			Task.addTask(Task.DIALOGUE, npc, "I'd take it with me, but I don't have the supplies - and my own team's too shaken to travel back.");
			Task.addTask(Task.DIALOGUE, npc, "Could you... raise it instead? Give it a home?");
			
			Random gift = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
			int[] ids = new int[] {179, 98, 238, 254, 257, 261, 292}; // zorua, flamehox, scraggy, solosis-x, seviper, gulpin-x, azurill
			int index = -1;
			int counter = 0;
			do {
				counter++;
				index = gift.nextInt(ids.length);
			} while (p.isDupes(ids[index]) && counter < 100);
			
			Egg result = new Egg(ids[index]);
			if (result.getAbility(2) != Ability.NULL) {
				result.abilitySlot = 2;
				result.setAbility();
			}
			Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
			Task.addTask(Task.GIFT, "", result);
		});
		
		scriptMap.put(109.1, (npc) -> { // scott cutscene
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addNPCMoveTask('y', 40 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addNPCMoveTask('y', 42 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addNPCMoveTask('x', 11 * gp.tileSize, npc, false, 3);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addNPCMoveTask('y', 2052, gp.npc[109][5], false, 3);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addNPCMoveTask('x', 14 * gp.tileSize, npc, false, 4);
			
			Task.addTask(Task.DIALOGUE, npc, "You beat Rayna?! Me too! But that's not important right now. You need to listen to me, something HUGE is going on!");
			Task.addTask(Task.DIALOGUE, npc, "It's... it's Mt. St. Joseph! Something's about to happen - an eruption, but not just any eruption!");
			Task.addTask(Task.DIALOGUE, npc, "There's some kind of supernatural force messing with the volcano. It's all connected to Team Eclipse.");
			Task.addTask(Task.DIALOGUE, npc, "I don't know the exact details, but...");
			Task.addTask(Task.DIALOGUE, npc, "Well, I don't know how to tell you this, because I know you're friends with him too, but...");
			Task.addTask(Task.SPEAK, player, "What? What happened? Who are you talking about?");
			Task.addTask(Task.DIALOGUE, npc, "I just ran into Fred, and he told me Eclipse is trying to cause a catastrophe there - and he's part of it!");
			Task.addTask(Task.DIALOGUE, npc, "Can you believe that Farfetch'd nonsense? Fred... joined them!");
			Task.addTask(Task.SPEAK, player, "...");
			Task.addTask(Task.SPEAK, player, "Yeah... Scott, I already knew. I fought him in Shadow Path and bested him there.");
			Task.addTask(Task.DIALOGUE, npc, "WHAT?! Ugh, of course you did... you probably know EVERYTHING by now.");
			Task.addTask(Task.DIALOGUE, npc, "Anyway, I guess that's not the biggest news. The real problem is Mt. St. Joseph - that's where they're going to make their move.");
			Task.addTask(Task.DIALOGUE, npc, "If we don't stop them, we could be looking at a real disaster.");
			Task.addTask(Task.SPEAK, player, "Fred told you their plans? Why?");
			Task.addTask(Task.DIALOGUE, npc, "Well, I don't think he's happy with what they're doing, but he's too far gone to stop them. He said they're planning something big at the volcano.");
			Task.addTask(Task.DIALOGUE, npc, "And I - I think he knew how they're going to do it. I think they're summoning an Ultra Paradox Pokemon to cause an eruption.");
			Task.addTask(Task.DIALOGUE, npc, "It's going to be a strong enough natural disaster to destroy everything in Xhenos. I... I'm not sure how, but I...");
			Task.addTask(Task.DIALOGUE, npc, "...");
			Task.addTask(Task.SPEAK, player, "What, Scott? Spit it out!");
			Task.addTask(Task.DIALOGUE, npc, "I think I have a feeling why they want to wipe out the whole region.");
			Task.addTask(Task.DIALOGUE, npc, "...");
			Task.addTask(Task.DIALOGUE, npc, "I think they have an alien leader... and I think it wants to colonize this planet.");
			Task.addTask(Task.SPEAK, player, "WHAT?! They want to... take over all of us??");
			Task.addTask(Task.SPEAK, player, "Oh God, Scott! How do we stop them?!");
			Task.addTask(Task.DIALOGUE, npc, "I don't know, <@>! It's going to be very dangerous. You'll need to go South through Gelb Forest to Rawwar City.");
			Task.addTask(Task.DIALOGUE, npc, "But there's a big problem, you will need to cross an intense vortex of water with Whirlpool.");
			if (p.bag.contains(Item.HM06)) {
				Task.addTask(Task.SPEAK, player, "I got the Whirlpool HM, I should be fine. Thanks Scott.");
			} else {
				Task.addTask(Task.SPEAK, player, "How can I cross it?");
				Task.addTask(Task.DIALOGUE, npc, "You can cross it with the Hidden Machine Whirlpool.");
				Task.addTask(Task.DIALOGUE, npc, "Fred... Fred actually told me where it is - right next to Team Eclipse's underground base...");
				Task.addTask(Task.DIALOGUE, npc, "At the bottom of Shadow Ravine, by where that Ultra Paradox Pokemon you fought was.");
				Task.addTask(Task.SPEAK, player, "I must've missed it. Thanks for letting me know.");
			}
			Task.addTask(Task.DIALOGUE, npc, "Just... just be careful, alright? I didn't get all the details from Fred, but by the way he was talking...");
			Task.addTask(Task.DIALOGUE, npc, "Things are much worse than we realize. Please, <@>... I can't lose another friend to Eclipse.");
			Task.addTask(Task.SPEAK, player, "Don't worry, Scott. I'll stop them. You just stay safe.");
			Task.addTask(Task.DIALOGUE, npc, "Thanks, <@>... I know you can do it. Good luck.");
			Task.addTask(Task.DIALOGUE, npc, "Now, go and stop them before it's too late.");
			p.flag[6][0] = true;
		});
		
		scriptMap.put(118.0, (npc) -> { // fossil
			if (p.nuzlocke) {
				Task.addTask(Task.DIALOGUE, npc, "Normally, we'd use advanced machinery to reconstitute ancient Pokemon from fossilized cells...");
				Task.addTask(Task.DIALOGUE, npc, "But those methods are too unstable right now.");
				Task.addTask(Task.DIALOGUE, npc, "Instead, we've developed an incubation technique inspired by real-world surrogacy models!");
				Task.addTask(Task.DIALOGUE, npc, "Give me your fossil, and I'll extract the embryo... the rest is up to you.");
				Task.addTask(Task.FOSSIL, npc, "Are you ready to hatch history in your own hands?");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "We extract genetic code from fossilized scales, then reconstruct the organism using modern cloning tech.");
				Task.addTask(Task.DIALOGUE, npc, "It's science, sure - but there's a bit of magic to seeing ancient life stir again.");
				Task.addTask(Task.FOSSIL, npc, "Got a fossil? Let's revive something long thought lost!");
			}
		});

		scriptMap.put(127.0, (npc) -> { // blackjack
			Task.addTask(Task.CONFIRM, npc, "Would you like to play Blackjack?\n(Warning: Will Auto-Save)", 3);
		});
		
		scriptMap.put(127.1, (npc) -> { // battle bet
			if (p.coins > 0) {
				Task.addTask(Task.CONFIRM, npc, "Would you like to Battle Bet?\n(Warning: Will Auto-Save)", 4);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "I'm sorry, you don't have any coins to bet with! Come back later!");
			}
		});
		
		scriptMap.put(129.0, (npc) -> { // coin guy prize shop
			if (!p.flag[6][1]) {
				Task.addTask(Task.DIALOGUE, npc, "Oh, you haven't gotten any coins yet?");
				Task.addTask(Task.DIALOGUE, npc, "Here, it's on the house!");
				Task.addTask(Task.DIALOGUE, npc, "You received 100 Coins!");
				Task.addTask(Task.DIALOGUE, npc, "Yes, now don't go spend them all in one place. Or do! I don't care!");
				Task.addTask(Task.DIALOGUE, npc, "But come back when you get more badges. Perhaps I'll have a reward for you!");
				p.coins += 100;
				p.flag[6][1] = true;
			} else {
				if (p.bag.contains(Item.TEMPLE_ORB)) {
					Task t = Task.addTask(Task.DIALOGUE, npc, "Ooh, you have some shiny Temple Orbs for me? That's awesome!");
					t.ui = Task.ITEM;
					t.item = Item.TEMPLE_ORB;
					Task.addTask(Task.DIALOGUE, npc, "Those are really rare, and I'm a collector. I'll give you 100 coins for each!");
					int coins = p.bag.getCount(Item.TEMPLE_ORB) * 100;
					p.coins += coins;
					p.bag.removeAll(Item.TEMPLE_ORB);
					Task.addTask(Task.TEXT, "Traded in your Temple Orbs and got " + coins + " coins!");
				} else {
					boolean newBadges = false;
					for (int i = 0; i < p.badges; i++) {
						if (!p.coinBadges[i]) {
							newBadges = true;
							break;
						}
					}
					if (newBadges) {
						Task.addTask(Task.DIALOGUE, npc, "Hey hey hey, what do we have here?");
						Task.addTask(Task.DIALOGUE, npc, "Got some new badges, eh? Let me take a look!");
						String[] messages = new String[] {
							"Bested Robin in Poppy Grove! Lemme see your case real quick.",
							"Beat Stanford, huh? I got a shiny reward for you, kid!",
							"Ah, a shiny new badge! Made quick work of Millie, I see! Guess that calls for a bonus, bub.",
							"4 badges, huh?  You're halfway through the gyms, and that's no easy feat. Here's a little something for your troubles.",
							"Bested Millie's own mom too? You took down that family no trouble! Pass me your case!",
							"What's that? You beat both Maxwell and Rayna? Wow, I really underestimated you! Here!",
							"Defeated our resident gambler Merlin? Heck yeah, I never trusted him anyways, heard he always cheated at Blackjack.",
							"Wow, all 8 badges! Can't believe you struck down the gyms! I got just the reward for a champion in the making like youse!"
						};
						for (int i = 0; i < p.badges; i++) {
							if (!p.coinBadges[i]) {
								Task.addTask(Task.DIALOGUE, npc, messages[i]);
								int coins = i > 4 ? 250 : i > 2 ? 200 : i > 0 ? 100 : 50;
								Task.addTask(Task.TEXT, "You received " + coins + " coins!");
								p.coinBadges[i] = true;
								p.coins += coins;
							}
						}
					} else {
						if (p.coins > 0) {
							gp.ui.sellAmt = 0;
							Task t = Task.addTask(Task.GAME_STATE, "");
							t.counter = GamePanel.COIN_STATE;
						} else {
							Task.addTask(Task.DIALOGUE, npc, "Looks like your stash just ran dry, so I can't exchange air for anything. Come back when you're... a little richer.");
						}
						
					}
				}	
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {130, gp.npc[130][0].worldX / gp.tileSize, gp.npc[130][0].worldY / gp.tileSize},
			GiftEncounter.GiftType.FIXED,
			new int[] {97},
			50,
			""
		));
		scriptMap.put(130.0, (npc) -> { // guy eddie in restaurant
			if (p.flag[5][8] && !p.flag[6][3]) {
				p.flag[6][3] = true;
				Task.addTask(Task.DIALOGUE, npc, "Oh hey squirt! You finally got strong enough to make it here on your own!");
				Task.addTask(Task.DIALOGUE, npc, "Here, take this rare Pokemon!");
				Pokemon result = new Pokemon(97, 50, true, false);
				Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
				Task.addTask(Task.GIFT, "", result);
			}
			Task.addTask(Task.DIALOGUE, npc, "Here, grab a seat! You and your Pokemon look like you want some SPICE!");
			for (Pokemon p : p.team) {
				if (p != null && !p.isFainted() && p.type1 != PType.FIRE && p.type2 != PType.FIRE) {
					p.status = Status.BURNED;
				}
			}
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.DIALOGUE, npc, "Haha! You guys look like you really enjoyed that!");
			if (p.flag[5][8]) {
				Task.addTask(Task.DIALOGUE, npc, "Come back anytime, squirt!");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Looks like that might've been too spicy for you. C'mon, let's get you back home.");
				Task t = Task.addTask(Task.TELEPORT, "");
				t.counter = 4;
				t.start = 68;
				t.finish = 63;
				
			}
		});
		
		scriptMap.put(168.0, (npc) -> { // shroom guy
			Task.addTask(Task.MUSHROOM, npc, "Gimmie, gimmie, GIMMIE!");
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[]{178, gp.npc[178][0].worldX / gp.tileSize, gp.npc[178][0].worldY / gp.tileSize},
		    GiftEncounter.GiftType.UNREGISTERED_BASE,
		    new int[]{},
		    1,
		    "Given as an Egg. Has hidden ability if one exists."
		));
		scriptMap.put(178.0, (npc) -> { // research a
			Task.addTask(Task.DIALOGUE, npc, "I specialize in checking those strange evolution methods for your Pokemon.");
			if (!p.flag[1][20]) {
				p.flag[1][20] = true;
				Task.addTask(Task.DIALOGUE, npc, "Wait a minute... we haven't met yet, have we?");
				Task.addTask(Task.DIALOGUE, npc, "You're the Professor's kid, right? Here, he asked me to give you this if you ever passed by.");
				Random random = new Random(gp.aSetter.generateSeed(p.getID(), npc.worldX / gp.tileSize, npc.worldY / gp.tileSize, gp.currentMap));
				int id = getUnregisteredBasePokemon(random);
				Egg egg = new Egg(id);
				if (egg.getAbility(2) != Ability.NULL) {
					egg.abilitySlot = 2;
					egg.setAbility();
				}
				Task.addTask(Task.GIFT, "", egg);
				Task.addTask(Task.DIALOGUE, npc, "Let me know if you want to check any strange evolution progress!");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Have any to show me?");
				Task.addTask(Task.EVO_INFO, npc, "");
			}
		});

		scriptMap.put(124.0, (npc) -> { // merlin outside gym
			p.flag[6][5] = true;
			Task.addTask(Task.DIALOGUE, npc, "The fever's fading, the mountain's quiet... Seems you handled things nicely. A true magician knows when to step in and when to let the show play out on its own.");
			Task.addTask(Task.DIALOGUE, npc, "Ah, where are my manners? The name's Merlin, Gym Leader of Rawwar City. If you've met my granddaughter, I imagine she had some... strong opinions about you.");
			Task.addTask(Task.DIALOGUE, npc, "She sees the world in black and white. Heroes and villains, tricks and truths. But magic, real magic, lies in the in-between.");
			Task.addTask(Task.DIALOGUE, npc, "You, though... You're full of surprises. And I do love a good surprise.");
			Task.addTask(Task.DIALOGUE, npc, "Here, consider this a reward for your performance.");
			Task t = Task.addTask(Task.ITEM, "");
			t.item = Item.HM07;
			Task.addTask(Task.DIALOGUE, npc, "You'll need this if you want to keep climbing higher once you defeat me. Just don't let the heights get to your head.");
			Task.addTask(Task.DIALOGUE, npc, "Now then, you've come all this way. Might as well see if your magic can match mine.");
			Task.addTask(Task.DIALOGUE, npc, "Step inside when you're ready. But be warned - my tricks aren't just for show.");
			
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, npc, "", Task.UP);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, npc, "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 10);
			
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(124.1, (npc) -> { // arthra cutscene
			p.flag[7][1] = true;
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addNPCMoveTask('y', 84 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, npc, "", Task.LEFT);
			Task.addNPCMoveTask('x', 27 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addNPCMoveTask('x', 25 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, npc, "", Task.UP);
			
			Task.addTask(Task.DIALOGUE, npc, "A massive beam of light just shot up from Mt. Splinkty! The whole sky lit up like a spotlight, and not the fun kind.");
			Task.addTask(Task.DIALOGUE, npc, "I don't know what Team Eclipse is doing up there, but it's big. Bigger than the mountain, even.");
			Task.addTask(Task.DIALOGUE, gp.npc[124][22], "..Arthra? Is that you?");
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addNPCMoveTask('x', 26 * gp.tileSize, player, false, 4);
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addTask(Task.DIALOGUE, npc, "Grandpa! It's so good to see you.");
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.DIALOGUE, gp.npc[124][22], "Arthra! I felt the shift all the way inside the Gym. It was like the air itself cracked open.");
			Task.addTask(Task.DIALOGUE, gp.npc[124][22], "If Team Eclipse is behind this, then we can't waste any more time. Mt. Splinkty won't wait for us.");
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addTask(Task.DIALOGUE, npc, "Glad you're here, Grandpa. I was just about to head out myself.");
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.DIALOGUE, gp.npc[124][22], "Then let's not waste another heartbeat. We'll meet you at the summit, <@>.");
			Task t = Task.addTask(Task.FLAG, "");
			t.start = 7;
			t.finish = 0;
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
			
		});

		scriptMap.put(146.0, (npc) -> { // arthra top of splinkty gauntlet
			if (!p.flag[7][6]) {
				Task.addTask(Task.DIALOGUE, npc, "Took you long enough. What, did you have to hike back down for trail mix?");
				Task.addTask(Task.DIALOGUE, npc, "Anyway, this is it. Inside, they've corrupted the PC, only letting you access your Gauntlet Box.");
				Task.addTask(Task.DIALOGUE, npc, "You've used one before I'm sure, so I'll keep this short.");
				Task.addTask(Task.DIALOGUE, npc, "Once you're inside, you're locked in with your party and up to four extra Pokemon you place in the Gauntlet Box.");
				Task.addTask(Task.DIALOGUE, npc, "No PC access. No going back. Once you go in, that's all you've got.");
				Task.addTask(Task.DIALOGUE, npc, "So prep wisely. We'll handle anything and anyone that tries to come up after you.");
				int selected = p.getAmountSelected();
				if (selected < Player.GAUNTLET_BOX_SIZE) { // Not enough selected
					String message = "Hey dumbass, you don't have 4 Pokemon selected to bring in the Gauntlet Box.\nYou can choose what Pokemon to bring using the Gauntlet Box in this PC (press [\u2191] when selecting a box).";
					for (String s : message.split("\n")) {
						Task.addTask(Task.DIALOGUE, npc, s);
					}
				}
				gp.ui.commandNum = 1;
				Task.addTask(Task.CONFIRM, npc, "Are you ready to battle as soon as you enter? There's no going back once I let you in.", 0);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Merlin's pushing himself too hard, as usual. I'm making sure he doesn't keel over before the real fight starts.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Don't worry about us. We'll catch up when the time's right.");
				Task.addTask(Task.DIALOGUE, npc, "But you - you've got to move. Head straight into Ghostly Woods.");
				Task.addTask(Task.DIALOGUE, npc, "The heart of the forest - where all the possessed Pokemon were acting weird - that's where that Eclipse machine is.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "I don't like it... I feel like something worse than Eclipse is guarding it. Stay sharp, okay?");
			}
		});
		
		scriptMap.put(146.1, (npc) -> { // merlin top of splinkty
			if (!p.flag[7][6]) {
				Task.addTask(Task.DIALOGUE, npc, "You've come a long way, <@>. Arthra may not say it, but she's impressed.");
				Task.addTask(Task.DIALOGUE, npc, "I'll be right here. Go on - show them why the mountain trembled.");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Hff... This old vessel's not what it used to be. The protection spell took more out of me than I thought.");
				Task.addTask(Task.DIALOGUE, npc, "I'm afraid I'll be of little use in battle for now. Arthra's insisted I stay here until I recover a sliver of strength.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "But you - you're still strong. You have to head to the heart of Ghostly Woods.");
				Task.addTask(Task.DIALOGUE, npc, "That cursed machine Team Eclipse built - it's the nexus of all this madness.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "If you can destroy it, we may still have a chance to stop Dragowrath from gaining more power.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "And... be careful. Something alien stirs in that forest. Something just as bad as even Dragowrath's wrath.");
			}
		});
		
		scriptMap.put(149.0, (npc) -> { // rick 3 cutscene
			Task.addNPCMoveTask('y', 64 * gp.tileSize, player, false, 4);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "Well, look who's back to play hero again.");
			Task.addNPCMoveTask('y', 62 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.DIALOGUE, npc, "You just keep crawling into places you don't belong. I told you before - we're summoning forces way beyond your comprehension.");
			Task.addTask(Task.DIALOGUE, npc, "The machine behind me? It's the real deal. You won't be walking out of here once it's finished.");
			Task.addNPCMoveTask('y', 63 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.DIALOGUE, npc, "But I'm not letting you even get that far. Let's see if your luck's finally run out.");
			Task.addTask(Task.BATTLE, "", 343);
		});
		
		scriptMap.put(149.1, (npc) -> { // fred 4 cutscene
			Task.addNPCMoveTask('y', 58 * gp.tileSize, player, false, 4);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "You again.");
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "You just couldn't leave it alone, huh? I gave you a chance back at Shadow Path, but now you're charging into the heart of everything?");
			Task.addNPCMoveTask('y', 57 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.DIALOGUE, npc, "This isn't just another mission, <@>. Maxwell's about to rewrite everything. And I'm not letting you stop that.");
			Task.addTask(Task.DIALOGUE, npc, "You'll have to go through me. And this time? I'm not holding back.");
			Task.addTask(Task.BATTLE, "", 344);
		});
		
		scriptMap.put(149.2, (npc) -> { // maxwell 2 cutscene
			if (!p.flag[7][4]) {
				Task.addNPCMoveTask('y', 51 * gp.tileSize, player, false, 4);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "So... you've arrived. The little pest that keeps gnawing at the edges of greatness.");
				Task.addTask(Task.DIALOGUE, npc, "Did you enjoy the show so far? The lights, the shadows, the chaos?");
				Task.addTask(Task.DIALOGUE, npc, "Come, <@>. Don't be afraid.");
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addNPCMoveTask('x', 50 * gp.tileSize, player, false, 4);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.DIALOGUE, npc, "Stand beside me. Just for a moment.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addNPCMoveTask('y', 49 * gp.tileSize, player, false, 4);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addCameraMoveTask('y', 200, 4);
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.DIALOGUE, npc, "Look at what we've built. The culmination of years... decades of silence, research, and sacrifice.");
				Task.addTask(Task.SLEEP, "", 120);
				Task.addTask(Task.DIALOGUE, npc, "This machine - this Earth Core Gauntlet - will reshape everything. Not with noise or fire... but with memory.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addCameraMoveTask('y', 0, 4);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.LEFT);
				Task.addTask(Task.DIALOGUE, npc, "The Earth remembers, <@>. I've given it a voice. A will. A weapon.");
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, npc, "And you, the one who's clawed your way through shadows and rubble... you want to silence it?");
				Task.addTask(Task.DIALOGUE, npc, "Then go on. Let's see what you've learned after all this time.");
				Task.addTask(Task.BATTLE, "", 345);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "No... no, this can't be. You were just... noise. An obstacle.");
				Task.addTask(Task.DIALOGUE, npc, "You've undone everything... again...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "*sigh* Very well...");
				Task.addTask(Task.DIALOGUE, npc, "It's over. Team Eclipse... is finished.");
				Task.addTask(Task.DIALOGUE, npc, "You've broken our machine. Or perhaps I should say... I have.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.SHAKE, "", 100);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.LEFT);
				Task.addTask(Task.DIALOGUE, npc, "But even now... it's too late.");
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, npc, "You felt it, didn't you? That rumble beneath your feet. That shift in the air.");
				Task.addTask(Task.DIALOGUE, npc, "The Earth has already answered. The summoning is complete.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Whatever happens next... is no longer in my hands. Or yours.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, npc, "So take your little victory, <@>. You earned it.");
				Task.addTask(Task.DIALOGUE, npc, "But remember this - the Earth doesn't forget. And neither do I...");
				Task t = Task.addTask(Task.FLAG, "");
				t.start = 7;
				t.finish = 5;
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});
		
		scriptMap.put(146.2, (npc) -> { // dragowrath cutscene
			p.flag[7][6] = true;
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "<@>! Finally! Are you okay -");
			Task.addTask(Task.SPOT, gp.npc[146][1], "");
			Task.addTask(Task.SHAKE, "", 200);
			Task.addTask(Task.DIALOGUE, npc, "...Pathetic. Every last one of them - pawns, weaklings, hollow shells.", 1);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addTask(Task.SPOT, player, "");
			Task.addNPCMoveTask('y', 24 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.SPEAK, npc, "Minions? Bah! They were never worthy to begin with.", 1);
			Task.addTask(Task.SPEAK, npc, "The universe... the stars... the endless reaches of power... and I'm expected to leave it in the hands of insects?", 1);
			Task.addTask(Task.SPEAK, npc, "No. No more games. No more middlemen. I will take this world myself. Tear it free from the crust. Mold it anew.", 1);
			Task.addTask(Task.SPEAK, npc, "And when the last mind bends to my will... when every heart forgets its former self... then, and only then, will this wretched sphere know its place.", 1);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.SPEAK, npc, "I am its beginning. I am its end.", 1);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.SPEAK, npc, "Hide if you wish. Struggle if you dare. But know this - your fates are already mine.", 1);
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
			
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Ancient flame, ancient mind - Form the circle, hold the line!");
			Task.addParticleTask(gp.npc[146][2], "smoke", new Color(237, 19, 223), 100);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Hff... That should hold for a little while. Mind protection spell - basic, but enough to stop him from sinking his teeth into your heads... for now.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "I'm... not what I used to be. Magic runs thinner in these old veins.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "But it will buy us a sliver of time to think. And we need it, desperately.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "That thing... It wasn't just flexing. It meant every word. It's already moving - trying to take over everything, everywhere.");
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "What the hell do we even do against that?");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "...There was a time... before all this, before the stars cracked open and spat out creatures like him, that we believed in something greater.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "A higher order. A power beyond understanding. We called it the 'First Light' - the source of all magic, all life.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "We built temples. Sang songs to the heavens. We believed the universe cared.");
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "But when Dragowrath's kind arrived... when they descended from their broken worlds to colonize ours... we saw the truth.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "There was no First Light. No higher power waiting to save us. Just parasites with sharper claws.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "...That was the end of the old religion?");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Yes. It crumbled. Just stories and dust now... But...");
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "...Not everything was a lie.");
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "I heard a legend once. Grandfather used to tell it when I was little - like a scary bedtime story.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "About Dragowrath... and his offspring.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "Two of them. One born from Faith, the other from Logic.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "They were supposed to be even stronger than him, if they ever woke up.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Not just a legend.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Real.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "But hidden. Buried. Forgotten on purpose.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "The offspring - twin entities. One embodies pure faith, the blind leap into the unknown.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "The other, cold, relentless logic, the drive to understand and conquer.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Both... necessary... yet both far too dangerous for this world.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "If either were to awaken fully without balance, they would overwhelm everything - humanity, Pokemon, all life.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "...So where are they? What keeps them asleep?");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Meteorite energy.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Pure meteorite energy, unfiltered by human hands. It acts as both lock and key. Without it, their spirits remain dormant, sleeping beneath the earth.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "And lately... there's been no shortage of fallen stars crashing into this region.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "...Wait. The Electric and Shadow meteorites. The ones mutating Pokemon near their impact sites?");
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "You're saying those things - they carry enough energy to wake the offspring?!");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Not just wake them. Shape them. Twist them, if misused.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "I imagine Team Eclipse wasn't harvesting that meteorite energy just to fuel that machine of theirs in Ghostly Woods.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "They were trying to prime the land. Disturb the balance. Create footholds for possession.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "That's why the Pokemon in Ghostly Woods started going berserk. It wasn't random. They were experimenting.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "Testing if they could possess Pokemon - before moving onto... people.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "And now that Eclipse is gone, Dragowrath has no leash. No patience left.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "He'll go after the meteorite energy himself.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "And if he manages to fuse that power into himself - or worse, awaken his offspring - there will be no saving this region.");
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "We are out of time.");
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "We must find the meteorite cores before he does.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "We must prevent the awakening.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[146][1], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[146][1], "Then what are we waiting for? Let's go dragon hunting.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "Easy to say. Not so easy to do.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "But... I think with your strength, <@>, and your stubbornness, Arthra...");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[146][2], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[146][2], "...we might just stand a chance yet.");
		});
		
		scriptMap.put(107.2, (npc) -> { // arthra in ghostly woods heart
			if (!p.flag[7][9] && !p.flag[7][10]) {
				Task.addNPCMoveTask('y', 59 * gp.tileSize, player, false, 2);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SPOT, player, "");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.DIALOGUE, npc, "<@>! There you are!");
				Task.addNPCMoveTask('y', 63 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.INTERACTIVE, gp.iTile[107][0], "", 0);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addNPCMoveTask('y', 61 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "C'mon Grandpa, hurry!");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "Hff... Hff...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 63 * gp.tileSize, gp.npc[107][14], false, 2);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.LEFT);
				Task.addNPCMoveTask('x', 50 * gp.tileSize, gp.npc[107][14], false, 2);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.UP);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addNPCMoveTask('y', 60 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addNPCMoveTask('x', 51 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addNPCMoveTask('y', 61 * gp.tileSize, gp.npc[107][14], false, 4);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addNPCMoveTask('y', 60 * gp.tileSize, gp.npc[107][14], false, 4);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "Hff... You did it... the machine is down...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "But the damage... it's already soaked into the land. The corruption won't fade so easily.");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 10);
				if (player.worldX > 50 * gp.tileSize) {
					Task.addTask(Task.TURN, player, "", Task.RIGHT);
					Task.addNPCMoveTask('x', 50 * gp.tileSize, player, false, 2);
				}
				Task.addNPCMoveTask('y', 59 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "Hold up... look!");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('x', 49 * gp.tileSize, player, false, 2);
				Task.addNPCMoveTask('x', 50 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.SPOT, npc, "");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "...Meteorite cores. Two of them.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "One radiates Faith... unwavering belief, hope against the darkness.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "The other, pure Logic... cold calculation, the unshakable pursuit of truth.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addNPCMoveTask('x', 49 * gp.tileSize, gp.npc[107][14], false, 2);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "Both are powerful. Both could be the key to stopping Dragowrath.");
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "But only one can be awakened.");
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "Tell me, <@>. Which do you believe will triumph against the coming storm?");
				Task.addTask(Task.SLEEP, "", 10);
				gp.ui.commandNum = -1; // set to -1 so the player has to arrow key first
				Task.addTask(Task.CONFIRM, gp.npc[107][14], "Faith... or Logic?", 7);
			} else {
				boolean faith = p.flag[7][9];
				if (faith) {
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.FAITH_CORE;
				} else {
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.LOGIC_CORE;
				}
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "So... You've made your choice...");
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "I had a feeling you would choose that path.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				String[] dialogues = faith
					? new String[] {
						"Seriously?! Faith?!",
						"Hope and prayers won't stop that monster. We need to think, plan, understand what we're up against!",
						"...Whatever. Guess we'll see who's right.",
						"Then we go to the Abandoned Tower.",
						"The last sanctuary of the old faith - where the Spirit of Faith slumbers still."
					}
					: new String[] {
						"Seriously?! Logic?!",
						"You think you can out-think a monster like that?! It's bigger than reason! We need faith to beat it!",
						"...Whatever. Guess we'll see who's right.",
						"Then we seek the Deep Chasm.",
						"Where the mind sharpens against the void - where the Spirit of Logic lies waiting."
					}
				;
				
				Task.addTask(Task.DIALOGUE, npc, dialogues[0]);
				Task.addTask(Task.DIALOGUE, npc, dialogues[1]);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, dialogues[2]);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[107][14], "", faith ? Task.RIGHT : Task.LEFT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], dialogues[3]);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], dialogues[4]);
				
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "So that's it, huh?");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addNPCMoveTask('y', 60 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, npc, "You go chasing your dreams... and I'm supposed to just stand here and let it happen?");
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "No.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "You have your own path to walk, Arthra.");
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "One not bound to <@>'s choice... but born from your own spirit.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "...You really think I can do this?");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Alone?");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "You're stronger than you know.");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "And stubborn enough to change fate itself if you put your mind to it.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "Alright.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "You and <@> go your way.");
				Task.addTask(Task.DIALOGUE, npc, "I'll figure out mine.");
				if (faith) { // move towards abandoned tower
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('y', 62 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.TURN, gp.npc[107][14], "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 60);
					Task.addTask(Task.TURN, npc, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.DIALOGUE, npc, "I'm not just going to sit around waiting to be saved. If I can make a difference... then I will.");
					Task.addTask(Task.SLEEP, "", 10);
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 5);
					Task.addNPCMoveTask('y', 64 * gp.tileSize, npc, false, 4);
				} else { // go towards exit
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('x', 52 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.SLEEP, "", 60);
					Task.addTask(Task.TURN, npc, "", Task.LEFT);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.DIALOGUE, npc, "I'm not just going to sit around waiting to be saved. If I can make a difference... then I will.");
					Task.addTask(Task.SLEEP, "", 10);
					Task.addTask(Task.TURN, npc, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 5);
					Task.addNPCMoveTask('y', 59 * gp.tileSize, npc, false, 4);
				}
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "Then it's decided.");
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "I'll walk with you, <@> - to the end of whatever road you have chosen.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[107][14], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[107][14], "Whether it leads us to salvation... or ruin.");
			}
		});
		
		scriptMap.put(107.3, (npc) -> { // merlin in ghostly woods heart after logic/faith scene
			p.flag[7][11] = true;
			boolean faith = p.flag[7][9];
			if (faith) {
				Task.addTask(Task.DIALOGUE, npc, "The road of faith lies ahead, <@>.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Seed the Abandoned Tower - a relic of the old world, steeped in the hopes and prayers of those who came before us.");
				Task.addTask(Task.DIALOGUE, npc, "There, your chosen path will be tested.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "I'll await you near its gates.");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "You have chosen the path of logic, <@>.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Head toward the Deep Chasm - a place where thought alone clings to the edges of existence.");
				Task.addTask(Task.DIALOGUE, npc, "There, reason must prove itself against the void.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "I'll meet you near the entrance.");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});
		
		scriptMap.put(190.0, (npc) -> { // merlin guide faith route
			Task.addTask(Task.DIALOGUE, npc, "This is the last shrine to the First Light.");
			Task.addTask(Task.DIALOGUE, npc, "Long ago, those who believed built this tower to reach toward the heavens... to hold faith even when the skies fell silent.");
			Task.addTask(Task.DIALOGUE, npc, "The guardians within will not yield easily.");
			Task.addTask(Task.DIALOGUE, npc, "They will test the strength of your heart - and the purity of your conviction.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Remember... true faith does not mean blind hope.");
			Task.addTask(Task.DIALOGUE, npc, "It means standing firm even when all else falls away.");
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.DIALOGUE, npc, "I cannot walk this trial for you, <@>.");
			Task.addTask(Task.DIALOGUE, npc, "But I will walk beside you... to the end.");
		});
		
		scriptMap.put(144.0, (npc) -> { // merlin guide logic route
			Task.addTask(Task.DIALOGUE, npc, "Beyond here lies the Deep Chasm.");
			Task.addTask(Task.DIALOGUE, npc, "When the First Light faltered, those who doubted carved this place - not with belief, but with understanding.");
			Task.addTask(Task.DIALOGUE, npc, "The guardians within were born from pure thought - shaped by knowledge... and fear.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Logic will guide you, but it will also challenge you.");
			Task.addTask(Task.DIALOGUE, npc, "Beware: reason without compassion can be as deadly as ignorance.");
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.DIALOGUE, npc, "This is your trial to bear, <@>.");
			Task.addTask(Task.DIALOGUE, npc, "I will follow where you lead... whatever end awaits.");
		});
		
		scriptMap.put(191.0, (npc) -> { // tower guard faith route
			if (p.flag[7][9] && !p.flag[7][15]) { // finn has faith and needs to attempt the gauntlet
				Task.addTask(Task.DIALOGUE, npc, "Traveler of faith...");
				Task.addTask(Task.DIALOGUE, npc, "Beyond these doors lies the trial of the soul.");
				Task.addTask(Task.DIALOGUE, npc, "This tower was raised by those who clung to hope even when the heavens fell silent.");
				Task.addTask(Task.DIALOGUE, npc, "Their prayers built these walls. Their dreams carved these stones.");
				Task.addTask(Task.DIALOGUE, npc, "Within, you will find no exit until your spirit proves worthy.");
				Task.addTask(Task.DIALOGUE, npc, "You must bring 10 Pokemon total, no more - and no less.");
				
				if (!p.hasFullPartyAndGauntletBox()) { // Not enough selected
					Task.addTask(Task.DIALOGUE, npc, "...");
					Task.addTask(Task.DIALOGUE, npc, "You do not have 10 Pokemon selected to bring.");
					Task.addTask(Task.DIALOGUE, npc, "You can choose what Pokemon to bring using the Gauntlet Box in the PC here (press [\u2191] when selecting a box at the top).");
					Task.addTask(Task.DIALOGUE, npc, "Please ensure that your party is full of 6 Pokemon and your Gauntlet Box is full of 4 extra Pokemon.");
				} else {
					gp.ui.commandNum = 1;
					Task.addTask(Task.CONFIRM, npc, "Are you prepared to stake your soul upon your faith?", 11);
				}
			} else {
				Task.addTask(Task.DIALOGUE, npc, "You... don't have faith... be gone...");
			}
		});
		scriptMap.put(191.011, (npc) -> {
			if (!gp.player.p.flag[7][12]) { // player hasn't done the cutscene with Merlin yet
				gp.player.p.flag[7][12] = true;
				gp.npc[191][1].worldY = 83 * gp.tileSize;
				gp.npc[191][1].direction = "up";
				Task.addTask(Task.TURN, gp.player, "", Task.DOWN);
				Task.addNPCMoveTask('y', 77 * gp.tileSize, gp.npc[191][1], false, 4);
				Task.addTask(Task.DIALOGUE, gp.npc[191][1], "This is where your path truly begins, <@>.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.player, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('x', 51 * gp.tileSize, gp.player, false, 2);
				Task.addTask(Task.TURN, gp.player, "", Task.DOWN);
				Task.addNPCMoveTask('y', (int) (73.75 * gp.tileSize), gp.npc[191][1], false, 2);
				Task.addTask(Task.TURN, gp.player, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[191][1], "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, gp.npc[191][1], "You and I, we're in this together.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[191][1], "But remember: Faith is not blind. It is a choice - made again and again, even in the darkness.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[191][1], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[191][1], "Let's do this.");
			}
			Task t = Task.addTask(Task.TELEPORT, "");
			t.counter = 191;
			t.start = 49;
			t.finish = 47;
			gp.puzzleM.doReset(true);
		});
		
		scriptMap.put(191.1, (npc) -> { // merlin in AT 1B
			p.heal();
			Task.addTask(Task.DIALOGUE, npc, "I've got your team all healed up. You have to be prepared for these guards.");
			Task.addTask(Task.DIALOGUE, npc, "These spirits... the Disciples... they whisper things. Fragments. A letter here, a silence there.");
			Task.addTask(Task.DIALOGUE, npc, "Pieces of something... familiar. A name? A word? Hm...");
			Task.addTask(Task.DIALOGUE, npc, "And those paintings on the walls... one of them must be right. But which?");
			Task.addTask(Task.DIALOGUE, npc, "They're like reflections in a broken mirror - colors all blurred, meanings scattered.");
			Task.addTask(Task.DIALOGUE, npc, "If I were to guess - and guessing is half of wisdom - I'd say... each phantom offers you a part of the answer.");
			Task.addTask(Task.DIALOGUE, npc, "Speak to them. Gather their hints. Listen closely.");
			Task.addTask(Task.DIALOGUE, npc, "When you pick your painting, bring your answer to him - the one who waits in the grand painting. Only then will we see if you've stirred his memory...");
			Task.addTask(Task.DIALOGUE, npc, "...Oh, and if you lose your way... there's a blank canvas here.");
			Task.addTask(Task.DIALOGUE, npc, "It might help... or maybe it just reflects your own uncertainty. Hahh... hard to tell with these things.");
			Task.addTask(Task.DIALOGUE, npc, "I'll wait here, I'm too weak holding this mind-control spell from gnawing at our minds to battle anyone. We'll reconnect once you make it to the top.");
		});
		
		scriptMap.put(193.0, (npc) -> { // temple ball guy in AT 3A
			if (!p.bag.contains(Item.TEMPLE_BALL)) {
				Puzzle currentPuzzle = gp.puzzleM.getCurrentPuzzle(gp.currentMap);
				if (currentPuzzle.isLocked()) {
					Task.addTask(Task.DIALOGUE, npc, "You used my Temple Ball...?");
					Task.addTask(Task.DIALOGUE, npc, "You must pray that its the species he required.");
					Task.addTask(Task.DIALOGUE, npc, "I can't give you another until you cast the reset spell on this place.");
					Task.addTask(Task.DIALOGUE, npc, "Find the empty painting to try again.");
					return;
				} else {
					Task.addTask(Task.DIALOGUE, npc, "You'll need this.");
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.TEMPLE_BALL;
					Task.addTask(Task.DIALOGUE, npc, "The Temple Ball will catch any Pokemon here without fail.");
				}
			}
			Task.addTask(Task.DIALOGUE, npc, "Catch the correct Pokemon in the Temple Ball and show him.");
			Task.addTask(Task.DIALOGUE, npc, "If you're unsure which... talk to the spirits. They will give you objective hints on the Pokemon's aspects...");
			Task.addTask(Task.DIALOGUE, npc, "There are 4 hints that apply to the Pokemon's typing in some way, 3 that apply to their moves, 2 for their stats, and 1 miscellaneous hint.");
			Task.addTask(Task.DIALOGUE, npc, "Also, critically, each individual hint applies to more than one Pokemon, at the least.");
		});
		
		scriptMap.put(195.0, (npc) -> { // temple orb guy in AT 5A
			Puzzle currentPuzzle = gp.puzzleM.getCurrentPuzzle(gp.currentMap);
			if (!currentPuzzle.isLocked()) {
				Task.addTask(Task.DIALOGUE, npc, "You'll need these orbs to reach master.");
				Task t = Task.addTask(Task.ITEM, "You got 250 Temple Orbs!");
				t.item = Item.TEMPLE_ORB;
				t.counter = 250;
				Task.addTask(Task.DIALOGUE, npc, "But that won't be enough. You need to prove you have faith - faith in the odds.");
				currentPuzzle.setLocked(true);
			} else {
				if (currentPuzzle.isLost()) {
					Task.addTask(Task.DIALOGUE, npc, "But you're out of orbs...?");
					Task.addTask(Task.DIALOGUE, npc, "I pray for you. You aren't strong enough to meet him.");
					Task.addTask(Task.DIALOGUE, npc, "I can't give you any more until you cast the reset spell on this place.");
					Task.addTask(Task.DIALOGUE, npc, "Find the empty painting to try again.");
					return;
				}
			}
			Task.addTask(Task.DIALOGUE, npc, "Gamble against master using his paintings until you have 1000 or more orbs. He's testing your will...");
		});
		
		scriptMap.put(196.0, (npc) -> { // faith dragon in 6A
			if (!p.flag[7][13]) {
				p.flag[7][25] = true; // so merlin can be placed correctly
				Task.addTask(Task.TEXT, "The ancient being is in a deep slumber... its body radiates a warm, sacred aura.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SPOT, player, "");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "So it wasn't just a legend... it truly is Relopamil. The dragon of faith.");
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "I've never seen it with my own eyes until now... but I can feel it. The divine presence.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 49 * gp.tileSize, gp.npc[196][1], false, 2);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "You've brought the Faith Core, yes? Then we mustn't delay. Dragowrath's power grows by the minute...");
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "Let's awaken Relopamil, before it's too late.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "By the sacred breath... awaken, Relopamil. The world needs you once more.");
				Task t = Task.addTask(Task.FLAG, ""); // add awake flag like this so the above update call doesn't awake him early
				t.start = 7;
				t.finish = 13;
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.AWAKE, npc, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPOT, gp.npc[196][1], "");
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "It's awake...!");
		        Task.addTask(Task.SLEEP, "", 10);
		        Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 5);
		        Task.addTask(Task.DIALOGUE, gp.npc[196][1], "Here, quick! Take this - it's a Temple Ball. Forged long ago by the founders of the old faith.");
		        Task.addTask(Task.DIALOGUE, gp.npc[196][1], "It will ensure Relopamil joins you, without resistance!");
		        t = Task.addTask(Task.ITEM, "");
		        t.item = Item.TEMPLE_BALL;
		        Task.addTask(Task.SLEEP, "", 15);
		        Task.addTask(Task.TURN, player, "", Task.UP);
		        Task.addTask(Task.SLEEP, "", 15);
			}
			Task.addTask(Task.DIALOGUE, npc, "DRAAAGH!");
			Task t = Task.addTask(Task.BATTLE, "", 405);
			t.start = 234;
		});
		
		scriptMap.put(196.1, (npc) -> { // dragowrath AT
			if (!p.flag[7][16]) {
				p.flag[7][16] = true;
				Task.addTask(Task.SPOT, gp.npc[196][1], "");
				Task.addTask(Task.SPOT, player, "");
				Task.addNPCMoveTask('y', 46 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.SPEAK, npc, "You dare...", 1);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "Dragowrath! No - this place is sacred!");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPEAK, npc, "You awaken my child... as if it belongs to you. As if your brittle faith is worthy of such power.", 1);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPEAK, npc, "Relopamil was born of me. Molded from me. Do you think your trembling hope can sever my bloodline?", 1);
				Task.addTask(Task.SPEAK, npc, "Let me show you what true will looks like.", 1);
				Task t = Task.addTask(Task.BATTLE, "", 406);
				t.start = 235;
			} else {
				p.current.fainted = false;
				p.heal();
				Pokemon[] tempTeam = p.team;
				p.team = p.tempTeam;
				p.setCurrent();
				p.tempTeam = tempTeam; // preserve the legendary dragon here
				Task.addTask(Task.SPEAK, npc, "So... this is the fruit of your faith. Weak. Broken. Not enough.", 1);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPEAK, npc, "You believed it would be enough. Just as she did.", 1);
				Task.addTask(Task.SPEAK, npc, "Arthra, too, raised her voice to the skies. She, too thought belief alone could change the world.", 1);
				Task.addTask(Task.SPEAK, npc, "She was wrong. And now, she suffers for it.", 1);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPEAK, player, "(What...?)");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.SPEAK, npc, "You still don't understand, do you.", 1);
				Task.addTask(Task.SPEAK, npc, "You were born in a world that clings to stories. But stories don't win wars.", 1);
				Task.addTask(Task.SPEAK, npc, "I will show you a world that no longer needs you... or them.", 1);
				Task.addTask(Task.SLEEP, "", 15);
		        Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "Ngh - no... not yet...!");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addParticleTask(gp.npc[196][1], "totem", new Color(66, 252, 231), 100);
				int diff = 52 * gp.tileSize - player.worldX;
				Task.addNPCMoveTask('x', 52 * gp.tileSize, player, false, diff / 2);
				Task.addTask(Task.TURN, player, "", Task.LEFT);
				Task.addNPCMoveTask('y', 48 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.SPEAK, npc, "Your time is over, Merlin. You placed your faith in the wrong vessel.", 1);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "Hrk - Nngh... G-Get... get them out of here!");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, gp.npc[196][1], "Sanctum Arum... Portalis Verum...!");
				Task t = Task.addTask(Task.TELEPORT, "");
				t.counter = 186;
				t.start = 33;
				t.finish = 42;
				t.color = Color.WHITE;
				Task.addTask(Task.TURN, player, "", Task.DOWN);
			}
		});
		
		scriptMap.put(196.2, (npc) -> { // merlin 6A AT
			if (p.bag.contains(Item.TEMPLE_BALL)) {
				Task.addTask(Task.DIALOGUE, npc, "Try and capture the ancient beast with the special ball I gave you!");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Here, take this and capture the beast! Quick!");
				Task t = Task.addTask(Task.ITEM, "");
		        t.item = Item.TEMPLE_BALL;
			}
		});
		
		scriptMap.put(197.0, (npc) -> { // chasm guard logic route
			if (p.flag[7][10]) { // finn has logic and needs to attempt the gauntlet
				Task.addTask(Task.DIALOGUE, npc, "Seeker of logic...");
				Task.addTask(Task.DIALOGUE, npc, "Before you lies the Chasm - a wound carved by thought itself.");
				Task.addTask(Task.DIALOGUE, npc, "Here, those who abandoned faith sought to survive through reason alone.");
				Task.addTask(Task.DIALOGUE, npc, "They built nothing. They prayed to nothing. Only understanding held them back from the void.");
				Task.addTask(Task.DIALOGUE, npc, "Inside, you will find no mercy. No second chances.");
				Task.addTask(Task.DIALOGUE, npc, "You must bring 10 Pokemon total, no more - and no less.");
				
				if (!p.hasFullPartyAndGauntletBox()) { // Not enough selected
					Task.addTask(Task.DIALOGUE, npc, "...");
					Task.addTask(Task.DIALOGUE, npc, "You do not have 10 Pokemon selected to bring.");
					Task.addTask(Task.DIALOGUE, npc, "You can choose what Pokemon to bring using the Gauntlet Box in the PC here (press [\u2191] when selecting a box at the top).");
					Task.addTask(Task.DIALOGUE, npc, "Please ensure that your party is full of 6 Pokemon and your Gauntlet Box is full of 4 extra Pokemon.");
				} else {
					gp.ui.commandNum = 1;
					Task.addTask(Task.CONFIRM, npc, "Are you prepared to face the void armed only with logic?", 12);
				}
			} else {
				Task.addTask(Task.DIALOGUE, npc, "You... aren't worthy... be gone...");
			}
		});
		scriptMap.put(197.012, (npc) -> {
			if (!p.flag[7][12]) { // player hasn't done the cutscene with Merlin yet
				p.flag[7][12] = true;
				gp.npc[197][1].worldY = 82 * gp.tileSize;
				gp.npc[197][1].direction = "up";
				Task.addTask(Task.TURN, gp.player, "", Task.LEFT);
				Task.addNPCMoveTask('y', 77 * gp.tileSize, gp.npc[197][1], false, 4);
				Task.addTask(Task.TURN, gp.npc[197][1], "", Task.RIGHT);
				Task.addNPCMoveTask('x', 47 * gp.tileSize, gp.npc[197][1], false, 4);
				Task.addTask(Task.DIALOGUE, gp.npc[197][1], "This is where your path truly begins, <@>.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.player, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('x', 51 * gp.tileSize, gp.player, false, 2);
				Task.addTask(Task.TURN, gp.player, "", Task.LEFT);
				Task.addNPCMoveTask('x', 48 * gp.tileSize, gp.npc[197][1], false, 4);
				Task.addTask(Task.TURN, gp.npc[197][1], "", Task.UP);
				Task.addNPCMoveTask('y', (int) (75.75 * gp.tileSize), gp.npc[197][1], false, 4);
				Task.addTask(Task.TURN, gp.npc[197][1], "", Task.RIGHT);
				Task.addNPCMoveTask('x', 50 * gp.tileSize, gp.npc[197][1], false, 2);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[197][1], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[197][1], "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, gp.npc[197][1], "You and I, we're in this together.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[197][1], "The mind can be a weapon... or a prison, <@>. Trust in your wit - but trust in yourself more.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[197][1], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[197][1], "Let's do this.");
			}
			Task t = Task.addTask(Task.TELEPORT, "");
			t.counter = 197;
			t.start = 51;
			t.finish = 63;
			gp.puzzleM.doReset(false);
		});
		
		scriptMap.put(197.1, (npc) -> { // merlin in Deep Chasm 0B
			p.heal();
			Task.addTask(Task.DIALOGUE, npc, "Your team's healed up. I've done what I can to shield us from the noise - the static, the pressure... you feel it too, don't you?");
			Task.addTask(Task.DIALOGUE, npc, "This place... it's not like the tower where Arthra is. No whispers. Just cold, unrelenting silence. A silence that thinks.");
			Task.addTask(Task.DIALOGUE, npc, "The Wardens here don't test your spirit - they dissect your logic. Strip away impulse. Demand pure, mechanical thought.");
			Task.addTask(Task.DIALOGUE, npc, "First, here, a maze. Winding, shifting. Simple on the surface, but every wrong step adds up. Errors compound.");
			Task.addTask(Task.DIALOGUE, npc, "Then ice blocks... thin, cracking. The puzzle breaks under miscalculation. Every move a variable. Misplace one and-back you go.");
			Task.addTask(Task.DIALOGUE, npc, "After that, the trap tightens. Battles. Rapid. Relentless. One after another. No room for breath - just sequence.");
			Task.addTask(Task.DIALOGUE, npc, "Next, a grid of logic gates, hidden as ice and spikes. Press one switch, another reacts. Cause and effect. Plan or perish.");
			Task.addTask(Task.DIALOGUE, npc, "And finally... a puzzle of deduction. One correct form among many. Clues scattered like fragments of an algorithm.");
			Task.addTask(Task.DIALOGUE, npc, "The Wardens... they don't *say* much. But they *think*. And they want *you* to think, too. No faith. No feeling. Just precision.");
			Task.addTask(Task.DIALOGUE, npc, "I'll stay here, focus on holding the line against the mental pull. I can't fight - not while keeping the static out of our heads.");
			Task.addTask(Task.DIALOGUE, npc, "So go. Keep your thoughts clear. Analyze, adapt, and above all - don't act without reason.");
		});
		
		scriptMap.put(201.0, (npc) -> { // temple ball guy in Chasm -4A
			if (!p.bag.contains(Item.TEMPLE_BALL)) {
				Puzzle currentPuzzle = gp.puzzleM.getCurrentPuzzle(gp.currentMap);
				if (currentPuzzle.isLocked()) {
					Task.addTask(Task.DIALOGUE, npc, "You used my Temple Ball...?");
					Task.addTask(Task.DIALOGUE, npc, "You must pray that its the species he required.");
					Task.addTask(Task.DIALOGUE, npc, "I can't give you another until you cast the reset spell on this place.");
					Task.addTask(Task.DIALOGUE, npc, "Find the empty statue pedestal to try again.");
					return;
				} else {
					Task.addTask(Task.DIALOGUE, npc, "You'll need this.");
					Task t = Task.addTask(Task.ITEM, "");
					t.item = Item.TEMPLE_BALL;
					Task.addTask(Task.DIALOGUE, npc, "The Temple Ball will catch any Pokemon here without fail.");
				}
			}
			Task.addTask(Task.DIALOGUE, npc, "Catch the correct Pokemon in the Temple Ball and show him.");
			Task.addTask(Task.DIALOGUE, npc, "If you're unsure which... talk to the spirits. They will give you objective hints on the Pokemon's aspects...");
			Task.addTask(Task.DIALOGUE, npc, "There are 4 hints that apply to the Pokemon's typing in some way, 3 that apply to their moves, 2 for their stats, and 1 miscellaneous hint.");
			Task.addTask(Task.DIALOGUE, npc, "Also, critically, each individual hint applies to more than one Pokemon, at the least.");
		});
		
		scriptMap.put(202.0, (npc) -> { // logic dragon in -5A
			if (!p.flag[7][13]) {
				p.flag[7][25] = true; // so merlin can be placed correctly
				Task.addTask(Task.TEXT, "The ancient being lies dormant... its mind is unreachable, like a locked door behind glass.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SPOT, player, "");
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "So this is it. Relomidel, the Logic Dragon.");
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "All calculations led here. Yet now that I stand before it... even I feel... small.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 49 * gp.tileSize, gp.npc[202][1], false, 2);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "You've brought the Logic Core, didn't you? Then there's no time to hesitate.");
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "Dragowrath's presence grows - the framework is unraveling. We need Relomidel.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "Code of the First Mind... awaken now. Logic eternal, emerge.");
				Task t = Task.addTask(Task.FLAG, ""); // add awake flag like this so the above update call doesn't awake him early
				t.start = 7;
				t.finish = 13;
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.AWAKE, npc, "");
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPOT, gp.npc[202][1], "");
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "It's awake...!");
		        Task.addTask(Task.SLEEP, "", 10);
		        Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 5);
		        Task.addTask(Task.DIALOGUE, gp.npc[202][1], "Here, quick! Take this - it's a Temple Ball. Forged long ago by the founders of the First Light.");
		        Task.addTask(Task.DIALOGUE, gp.npc[202][1], "It will ensure Relomidel joins you, without resistance!");
		        t = Task.addTask(Task.ITEM, "");
		        t.item = Item.TEMPLE_BALL;
		        Task.addTask(Task.SLEEP, "", 15);
		        Task.addTask(Task.TURN, player, "", Task.UP);
		        Task.addTask(Task.SLEEP, "", 15);
			}
			Task.addTask(Task.DIALOGUE, npc, "DRAAAGH!");
			Task t = Task.addTask(Task.BATTLE, "", 404);
			t.start = 233;
		});
		
		scriptMap.put(202.1, (npc) -> { // dragowrath Deep Chasm
			if (!p.flag[7][16]) {
				p.flag[7][16] = true;
				Task.addTask(Task.SPOT, gp.npc[202][1], "");
				Task.addTask(Task.SPOT, player, "");
				Task.addNPCMoveTask('y', 46 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.SPEAK, npc, "So. You found it. My child.", 1);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "Dragowrath?! Here?! No - this place is shielded - !");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPEAK, npc, "Shielded by what? Knowledge? You think wisdom can bar my path?", 1);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPEAK, npc, "You awaken Relomidel as if it is your servant. As if it has not tasted my breath before.", 1);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPEAK, npc, "That Dragon is of me. Every thought, every pattern... spun from my design.", 1);
				Task.addTask(Task.SPEAK, npc, "And now you claim it - like a formula you've proven. Let me show you what you've miscalculated.", 1);
				Task t = Task.addTask(Task.BATTLE, "", 406);
				t.start = 235;
			} else {
				p.current.fainted = false;
				p.heal();
				Pokemon[] tempTeam = p.team;
				p.team = p.tempTeam;
				p.setCurrent();
				p.tempTeam = tempTeam; // preserve the legendary dragon here
				Task.addTask(Task.SPEAK, npc, "This is logic? This is your answer?", 1);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPEAK, npc, "Like her - so sure the mind alone could save her people.", 1);
				Task.addTask(Task.SPEAK, npc, "Arthra. She followed the same flawed algorithm.", 1);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPEAK, player, "(What...?)");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.SPEAK, npc, "You cling to systems. Patterns. Structures.", 1);
				Task.addTask(Task.SPEAK, npc, "But the universe is not a theorem. It is a will. And mine is supreme.", 1);
				Task.addTask(Task.SPEAK, npc, "I will erase your scaffolds. Tear down your frameworks. The age of thought is over.", 1);
				Task.addTask(Task.SLEEP, "", 15);
		        Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "Nngh - we're not done yet...!");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addParticleTask(gp.npc[202][1], "totem", new Color(66, 252, 231), 100);
				int diff = 52 * gp.tileSize - player.worldX;
				Task.addNPCMoveTask('x', 52 * gp.tileSize, player, false, diff / 2);
				Task.addTask(Task.TURN, player, "", Task.LEFT);
				Task.addNPCMoveTask('y', 48 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.SPEAK, npc, "You spent your life chasing knowledge, old man. And still... you understand nothing.", 1);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "Hrk - Nngh... G-Get... get them out of here!");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, gp.npc[202][1], "Veritas fractum... Apertus nexum...!");
				Task t = Task.addTask(Task.TELEPORT, "");
				t.counter = 186;
				t.start = 33;
				t.finish = 42;
				t.color = Color.WHITE;
				Task.addTask(Task.TURN, player, "", Task.DOWN);
			}
		});
		
		scriptMap.put(202.2, (npc) -> { // merlin 6A AT
			if (p.bag.contains(Item.TEMPLE_BALL)) {
				Task.addTask(Task.DIALOGUE, npc, "Try and capture the ancient beast with the special ball I gave you!");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Here, take this and capture the beast! Quick!");
				Task t = Task.addTask(Task.ITEM, "");
		        t.item = Item.TEMPLE_BALL;
			}
		});
		
		scriptMap.put(186.0, (npc) -> { // arthra after getting wiped by dragowrath
			if (!p.flag[7][17]) {
				p.flag[7][17] = true;
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SPOT, npc, "");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, npc, "<@>! You're okay!");
				Task.addTask(Task.DIALOGUE, npc, "I - I wasn't sure if you'd made it...!");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "I heard Merlin's voice... in my head.");
				Task.addTask(Task.DIALOGUE, npc, "It was like a whisper carried on the wind. Casting a spell.");
				Task.addTask(Task.DIALOGUE, npc, "I captured the Legendary Dragon, but Dragowrath destroyed me and it both.");
				Task.addTask(Task.DIALOGUE, npc, "Then everything went white.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, npc, "You were with him. What happened?");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPEAK, player, "He... saved us. He used the last of his power to teleport us away.");
				Task.addTask(Task.SPEAK, player, "Dragowrath tried to take him. End him. I think it worked.");
				Task.addTask(Task.SPEAK, player, "But he fought it off long enough to protect us.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "No... Merlin...");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.SPEAK, player, "We need to do something. We need to avenge him - and save the world from Dragowrath's grasp.");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.SPEAK, player, "But I don't know what. Your belief wasn't right. My belief wasn't right. Everything is wrong, everything is hopeless.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "All this time, I was so sure I was right.");
				if (p.flag[7][10]) {
					Task.addTask(Task.DIALOGUE, npc, "That faith was the only path forward.");
					Task.addTask(Task.DIALOGUE, npc, "But you made it just as far believing in logic. In your own way. We both did.");
				} else if (p.flag[7][9]) {
					Task.addTask(Task.DIALOGUE, npc, "That logic was the only path forward.");
					Task.addTask(Task.DIALOGUE, npc, "But you made it just as far believing in faith. In your own way. We both did.");
				}
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.DIALOGUE, npc, "Maybe... maybe it's not about one or the other.");
				Task.addTask(Task.DIALOGUE, npc, "Maybe true strength is in knowing when to believe... and when to think.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "Balance. That's what we were missing.");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "I thought I had to do this all on my own. That being worthy meant proving myself...");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, npc, "But the truth is... I need you. I can't do this without you.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.SPEAK, player, "...");
				Task.addTask(Task.SPEAK, player, "You're right, Arthra. I need you too. We need each other.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Dragowrath's still out there. And it's stronger than ever.");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "But remember what it said before leaving - \"This world is mine, and the stars will follow.\"");
				Task.addTask(Task.TURN, player, "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, npc, "It's not here anymore. It's in space.");
				Task.addTask(Task.DIALOGUE, npc, "And there's only one space station left with a working launch... Iron Town.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "We have to go. For Merlin. For the world.");
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Dragowrath's still out there. And it's stronger than ever.");
				Task.addTask(Task.DIALOGUE, npc, "But remember what it said before leaving - \"This world is mine, and the stars will follow.\"");
				Task.addTask(Task.DIALOGUE, npc, "It's not here anymore. It's in space.");
				Task.addTask(Task.DIALOGUE, npc, "And there's only one space station left with a working launch... Iron Town.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "We have to go. For Merlin. For the world.");
				Task.addTask(Task.DIALOGUE, npc, "Head south from this city. It's a treacherous route, so be prepared.");
				Task.addTask(Task.DIALOGUE, npc, "I'll follow suit soon - I just need a second to prepare myself.");
			}
		});
		
		scriptMap.put(152.0, (npc) -> { // nursery outside
			if (p.flag[7][22]) {
				if (p.nursery == null) {
					Task.addTask(Task.DIALOGUE, npc, "Hey there - I don't believe we've met! Welcome to Xhenos's quaint little Pokemon nursery!");
					Task.addTask(Task.DIALOGUE, npc, "Head inside and talk to my daughter to get started!");
				} else {
					p.nursery.interactOutside(npc);
				}
			} else {
				Entity question = new Entity(gp, "???");
				Task.addTask(Task.DIALOGUE, question, "...");
			}
		});
		
		scriptMap.put(204.0, (npc) -> { // nursery inside
			if (p.flag[7][22]) {
				if (p.nursery == null) {
					Task.addTask(Task.DIALOGUE, npc, "Hi, nice to meet you. Welcome to our Pokemon nursery.");
					p.nursery = new Nursery();
					Task.addTask(Task.DIALOGUE, npc, "We can hold up to 2 Pokemon to keep here and play.");
					Task.addTask(Task.DIALOGUE, npc, "Would you like to deposit any Pokemon?");
					Task.addTask(Task.NURSERY_DEPOSIT, "");
				} else {
					p.nursery.interactInside(npc);
				}
			} else {
				Entity question = new Entity(gp, "???");
				Task.addTask(Task.DIALOGUE, question, "...");
			}
		});
		
		scriptMap.put(152.1, (npc) -> { // alakazam outside shack
			Task.addTask(Task.TEXT, "Alakazam is standing firm. It won't let you pass.");
			Task.addTask(Task.TEXT, "Maybe someone important is inside the shack nearby...");
		});
		
		scriptMap.put(205.0, (npc) -> { // ryder inside shack
			p.flag[7][18] = true;
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addTask(Task.SPOT, npc, "");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addNPCMoveTask('x', 30 * gp.tileSize, player, false, 4);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.FLASH_IN, "");
			Task.addNPCMoveTask('y', 45 * gp.tileSize, gp.npc[205][1], false, 2592);
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.TURN, gp.npc[205][1], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Oh! Uh... finally. Someone not wearing sunglasses and lookin' like a zombie...");
			Task.addTask(Task.SLEEP, "", 5);
			Task.addNPCMoveTask('x', 30 * gp.tileSize, npc, false, 4);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addTask(Task.TURN, gp.npc[205][1], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "I've been holed up here all night. I thought it was just the paparazzi chasin' me again.");
			Task.addTask(Task.DIALOGUE, npc, "My whole team and I had to fight 'em off - 'cept Alakazam. He's been standing guard.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('y', 43 * gp.tileSize, gp.npc[205][1], false, 4);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[205][1], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[205][1], "You really thought they were chasing you for autographs?!");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[205][1], "Ryder, all of Xhenos is under control. Dragowrath's doing. It's not fans dude, it's... possession.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Wait, what? You're saying the glowing-eyed mob and the sky laser are connected??");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[205][1], "Yes, Ryder. And look, we need you here. There's a space station in Iron Town. It might be the only way to reach Dragowrath.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "...We're going to space now?");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "...Guess it's not the weirdest thing that's happened this week.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.FLASH_IN, "");
			Task.addNPCMoveTask('y', 43 * gp.tileSize, gp.npc[205][2], false, 2688);
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.TURN, npc, "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[205][2], "Vxxxvhh...");
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "...There he is. Finally. He's been weirdly quiet.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "Well, you guys ready? Let's do this thing. To Iron Town we go!");
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(152.2, (npc) -> { // ryder/arthra at iron town entrance
			p.flag[7][19] = true;
			Task.addCameraMoveTask('y', -120, 2);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "Ugh... My head... it's like static, but... inside.");
			Task.addTask(Task.DIALOGUE, npc, "I can hear voices that aren't mine. They're... loud. Angry. Calculating.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "Sus, dili ba sila makapakalma? Ang kalibutan na gani ang nakataya diri!");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Ugh, it's messing with my brain! I... I... Ni hindi ko na nga maintindihan ang sarili ko!");
			Task.addTask(Task.DIALOGUE, npc, "Parang pinipiga at dinudurog ang mga iniisip ko laban sa mga pader ng sarili kong bungo...");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addCameraMoveTask('y', 0, 4);
			Task.addNPCMoveTask('y', 57 * gp.tileSize, player, false, 4);
			Task.addTask(Task.TURN, gp.npc[152][3], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[152][3], "He's feeling the pull. Dragowrath's possession. Same as the others.");
			Task.addTask(Task.DIALOGUE, gp.npc[152][3], "It's starting to dig into his thoughts... rewriting them.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[152][3], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('y', 59 * gp.tileSize, player, false, 4);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.DIALOGUE, npc, "I thought I could resist it. Thought I was strong. But this thing - it doesn't break you... it rewires you.");
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.DIALOGUE, npc, "I can feel it trying to overwrite who I am.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[152][3], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[152][3], "We need to move - fast. Before it finishes its grip.");
			Task.addTask(Task.DIALOGUE, gp.npc[152][3], "Alakazam's the only thing keeping him grounded right now...");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.TURN, gp.npc[152][3], "", Task.LEFT);
			Task.addCameraMoveTask('x', 60, 2);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[152][4], "Vxxxvhh...");
			Task.addTask(Task.SLEEP, "", 40);
			Task.addCameraMoveTask('x', 0, 3);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[152][3], "", Task.UP);
			Task.addTask(Task.DIALOGUE, gp.npc[152][3], "...And I don't think that's going to last much longer.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][3], "We need to get him to the space center.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[152][3], "Now.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.TURN, gp.npc[152][3], "", Task.LEFT);
			Task.addTask(Task.DIALOGUE, gp.npc[152][4], "Vxxxvhh...");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "Alakazam... thank you.");
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(152.3, (npc) -> { // ryder/arthra before spaceship
			p.flag[7][20] = true;
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "Agh - it's happening-! I can't stop it... I can't-!");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][7], "Vxxxvhh!");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addParticleTask(gp.npc[152][7], "smoke", new Color(252, 142, 140), 100);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[152][7], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[152][6], "...Alakazam...?");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.TURN, gp.npc[152][6], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, gp.npc[152][6], "...No. Ryder's gone. Alakazam's taken control of his body. He's piloting it like a shell.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[152][6], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "...Systems stable. Manual override engaged. Emotional core suppressed.", 2);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "I will fly the vessel. It is... the only logical solution.", 2);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.TURN, gp.npc[152][6], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][6], "He's not himself - but this might be the only way to get off the planet.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[152][6], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addCameraMoveTask('y', 150, 2);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "Board now. The window for orbital alignment is short. We must depart.", 2);
			Task t = Task.addTask(Task.TELEPORT, "");
			t.counter = gp.currentMap;
			t.start = player.worldX / gp.tileSize;
			t.finish = player.worldY / gp.tileSize;
			t.color = Color.BLACK;
			Task.addTask(Task.SPACE, "", 432);
			Task.addTask(Task.SPACE, gp.npc[152][6], "...This is really happening.", 200);
			Task.addTask(Task.SPACE, "", 50);
			Task.addTask(Task.SPACE, gp.npc[152][6], "We're in space.", 200);
			Task.addTask(Task.SPACE, "", 25);
			Task.addTask(Task.SPACE, gp.npc[152][6], "Fighting a space demon god thing.", 200);
			Task.addTask(Task.SPACE, "", 75);
			Task.addTask(Task.SPACE, gp.npc[152][6], "This is my destiny. This is me. This is us.", 200);
			Task.addTask(Task.SPACE, "", 100);
			t = Task.addTask(Task.SPACE, npc, "Trajectory stable. Combat probabilities... uncertain.", 200);
			t.finish = 2;
			Task.addTask(Task.SPACE, "", 50);
			Task.addTask(Task.SPACE, gp.npc[152][6], "...Thanks for the vote of confidence, Alakazam.", 150);
			Task.addTask(Task.SPACE, "", 300);
			t = Task.addTask(Task.SPACE, "", 50);
			t.start = 160;
			t.color = Color.BLACK;
			t.wipe = true;
			
			Task.addTask(Task.SLEEP, "", 90);
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "We're really here... in orbit. Above everything we've ever known.");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "Dragowrath's near. You feel that?");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "He's like a gravitational pull. Warping thoughts. Crushing willpower.");
			Task.addTask(Task.SLEEP, "", 40);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "You and I both tried. Alone, we failed. But maybe together...");
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "The dragons - Faith and Logic - they're not enemies. They're parts of a whole.");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "Let them fight together. Use both in tandem. They were born for this.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 75);
			Task.addTask(Task.SPOT, gp.npc[160][0], "");
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "Oh - one more thing. Don't bother giving them items. Something about this place... they just vanish.");
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "It's like space rejects them. You'll have to rely on their moves and your skill - as a trainer.");
			Task.addTask(Task.DIALOGUE, gp.npc[160][0], "You got this, <@>. And remember what Merlin taught us: belief only matters when it's paired with action.");
			Pokemon[] tempTeam = p.team;
			p.team = p.tempTeam;
			p.tempTeam = tempTeam;
			int trainerIndex = p.flag[7][14] ? 405 : 404;
			p.team[1] = Trainer.trainers[trainerIndex].getCurrent();
			p.team[0].fainted = false;
			p.team[0].script = true;
			p.team[1].fainted = false;
			p.team[1].script = true;
			p.team[1].setSprites();
			p.team[1].ball = Item.TEMPLE_BALL;
			p.team[1].trainer = p;
			p.heal();
			p.setCurrent();
		});
		
		scriptMap.put(160.0, npc -> { // alakazam move reminder
			Task.addTask(Task.TEXT, "Alakazam seems like it's trying to help your Pokemon remember ancient moves...");
			Task.addTask(Task.PARTY, "Teach # a move?", Task.REMIND);
		});
		
		scriptMap.put(160.1, npc -> { // dragowrath final battle
			if (!p.flag[7][21]) {
				Task.addTask(Task.DIALOGUE, npc, "You claw your way to the heavens... and still think you can defy me?", 1);
				Task.addTask(Task.DIALOGUE, npc, "Fools born of stardust. Worshipping balance. Bound by frail logic and faith.", 1);
				Task.addTask(Task.DIALOGUE, npc, "My children turned from me. And now you wield them as weapons?", 1);
				Task.addTask(Task.DIALOGUE, npc, "Let this cosmos be your grave. Perish along with the rest of your species and planet. Let silence claim your rebellion.", 1);
				Task t = Task.addTask(Task.BATTLE, "", 489);
				t.start = 235;
			} else {
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.DIALOGUE, npc, "So... this is what it means... to lose.", 1);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "Faith... and Logic... bound together. Not dominance... but unity.", 1);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "...Xhenos resists.", 1);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "...You resist.", 1);
				Task.addTask(Task.SLEEP, "", 120);
				Task.addTask(Task.DIALOGUE, npc, "You have earned back your world.", 1);
				Task.addTask(Task.DIALOGUE, npc, "The broadcast will end.", 1);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addParticleTask(npc, "smoke", new Color(5, 5, 20), 50);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, npc, "My reach... severs.", 1);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "But I remain.", 1);
				Task.addTask(Task.SLEEP, "", 50);
				Task.addTask(Task.DIALOGUE, npc, "One day... you will seek me.", 1);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "A place where stars spiral backwards, where thought folds in on itself.", 1);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "There... I wait.", 1);
				Task.addTask(Task.SLEEP, "", 20);
				
				p.team[0].fainted = false;
				p.team[0].script = false;
				p.team[1].fainted = false;
				p.team[1].script = false;
				p.heal();
				int id = p.flag[7][14] ? 234 : 233;
				int removeIndex = p.team[0].id == id ? 0 : p.team[1].id == id ? 1 : -1;
				if (removeIndex >= 0) {
					p.team[removeIndex] = null;
					p.shiftTeamForward(removeIndex);
				}
				Pokemon[] tempTeam = p.team;
				p.team = p.tempTeam;
				p.tempTeam = tempTeam;
				p.setCurrent();
				
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
				
				gp.npc[160][0].worldX = 44 * gp.tileSize;
				gp.npc[160][0].worldY = 17 * gp.tileSize;
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addNPCMoveTask('y', 14 * gp.tileSize, player, false, 4);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.RIGHT);
				Task.addNPCMoveTask('x', 50 * gp.tileSize, gp.npc[160][0], false, 4);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.UP);
				Task.addNPCMoveTask('y', 16 * gp.tileSize, gp.npc[160][0], false, 4);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.RIGHT);
				Task.addNPCMoveTask('x', 54 * gp.tileSize, gp.npc[160][0], false, 4);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "...Did we really just do that?");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "I can't believe it. We actually won.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.TURN, player, "", Task.LEFT);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
				Task.addTask(Task.FLASH_IN, "");
				// ryder
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.RIGHT);
				Task.addNPCMoveTask('x', 52 * gp.tileSize, gp.npc[160][3], false, 720); // 720
				Task.addNPCMoveTask('y', 15 * gp.tileSize, gp.npc[160][3], false, 96); // 96
				// alakazam
				Task.addTask(Task.TURN, gp.npc[160][1], "", Task.RIGHT);
				Task.addNPCMoveTask('x', 52 * gp.tileSize, gp.npc[160][1], false, 672);
				Task.addNPCMoveTask('y', 14 * gp.tileSize, gp.npc[160][1], false, 144);
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "I feel like I was a USB stick and someone just pulled me out without ejecting...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "But... I'm me again. That voice inside my head - it's gone.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[160][1], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.UP);
				Task.addTask(Task.DIALOGUE, gp.npc[160][1], "Vxxxvhh...");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[160][1], "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "...He still talks weird though.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "Dragowrath's gone. But... we're still in orbit.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "And last I checked, none of us are certified to pilot a ship back to Earth.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, player, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "Wait - so we're stuck here? Like... space pirates now?!");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "That's kinda based actually.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, gp.npc[160][1], "Vxxxvhh...");
				Task.addTask(Task.SLEEP, "", 35);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "He's right. There's a cave system just south of here. Artificial. Looks... inhabited.");
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.UP);
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.RIGHT);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "Let's start there. Someone must know something.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
				Task.addTask(Task.TURN, player, "", Task.LEFT);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "I'll check out the ship. Maybe fix comms. Or at least figure out how to cook with zero gravity.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "...Please don't leave me alone with Alakazam too long.");
				Task.addTask(Task.TURN, gp.npc[160][3], "", Task.UP);
				Task.addTask(Task.TURN, gp.npc[160][1], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.DIALOGUE, gp.npc[160][1], "Vxxxvhh...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[160][3], "NOPE. I'm out.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.TURN, gp.npc[160][0], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "I'm going to search the land west of here. You try to head east.");
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "If we split up, we'll cover more ground.");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, gp.npc[160][0], "Until we meet again, <@>.");
				Task.addTask(Task.SLEEP, "", 30);
				Task t = Task.addTask(Task.FLAG, "");
				t.start = 7;
				t.finish = 22;
				Task.addTask(Task.FLASH_IN, "");
				Task.addTask(Task.UPDATE, "");
				Task.addTask(Task.FLASH_OUT, "");
			}
		});
		
		scriptMap.put(160.2, (npc) -> { // nova outside gym
			p.flag[7][23] = true;
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addCameraMoveTask('y', -300, 2);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.DIALOGUE, npc, "...Huh. So you made it down here. Color me surprised.");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, npc, "Most folks wouldn't last two seconds face-to-face with Dragowrath.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Let alone take him down.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "But here you are, all flesh-and-blood and attitude.");
			Task.addTask(Task.SLEEP, "", 90);
			Task.addTask(Task.TURN, npc, "", Task.UP);
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.DIALOGUE, npc, "I was his second-in-command, you know. The voice behind the eye. A loyal spark in the great celestial flame.");
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.TURN, npc, "", Task.UP);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "But now... well, seems the fire's out.");
			Task.addTask(Task.SLEEP, "", 120);
			Task.addTask(Task.DIALOGUE, npc, "And you're stuck. Earth out of reach, friends scattered, and no ride home.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, npc, "Convenient that you found me, huh?");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, npc, "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addNPCMoveTask('x', 67 * gp.tileSize, npc, true, 2);
			Task.addTask(Task.SLEEP, "", 90);
			Task.addTask(Task.DIALOGUE, npc, "I can get you back. But power like that doesn't come free. You want to go back to Earth?");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, npc, "Then prove you're not just some cosmic fluke with a lucky pair of dragons.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addNPCMoveTask('x', 66 * gp.tileSize, npc, true, 1);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addTask(Task.DIALOGUE, npc, "Come inside, <@>. Let's see if you've got more than just storybook luck.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, npc, "", Task.UP);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addNPCMoveTask('y', (int) (59 * gp.tileSize + gp.tileSize * 0.75), npc, true, 4);
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addDiagCameraMoveTask(0, 0, 45);
		});
		
		scriptMap.put(160.3, (npc) -> { // everyone going back to earth
			p.flag[8][0] = true;
			Task.addTask(Task.SLEEP, "", 30);
			Task.addDiagCameraMoveTask(-200, 220, 120);
			Task.addTask(Task.SLEEP, "", 90);
			Task.addNPCMoveTask('y', npc.worldY + 4, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 120);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 75);
			Task.addTask(Task.DIALOGUE, gp.npc[160][6], "Alright, looks like this hunk o' junk might actually fly.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, gp.npc[160][6], "Nova, that cockpit better have lumbar support.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addNPCMoveTask('y', npc.worldY - 4, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, npc, "It's got thrusters, stabilizers, and a shot at getting us home.");
			Task.addTask(Task.DIALOGUE, npc, "I think we can survive the lack of a seat cushion.");
			Task.addTask(Task.SLEEP, "", 90);
			Task.addDiagCameraMoveTask(0, 0, 100);
			Task.addTask(Task.SLEEP, "", 40);
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.TURN, player, "", Task.DOWN);
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addNPCMoveTask('y', 20 * gp.tileSize, gp.npc[160][8], false, 4);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, npc, "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.DOWN);
			Task.addTask(Task.TURN, gp.npc[160][7], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.DIALOGUE, gp.npc[160][8], "There you are!");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addNPCMoveTask('x', 37 * gp.tileSize, player, false, 2);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.RIGHT);
			Task.addNPCMoveTask('x', 38 * gp.tileSize, gp.npc[160][8], false, 4);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.UP);
			Task.addNPCMoveTask('y', 16 * gp.tileSize, gp.npc[160][8], false, 4);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.RIGHT);
			Task.addNPCMoveTask('x', 41 * gp.tileSize, gp.npc[160][8], false, 4);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[160][8], "I've been dodging meteor junk and ghost rocks for ten minutes...");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addNPCMoveTask('y', 16 * gp.tileSize, player, false, 4);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addNPCMoveTask('x', 39 * gp.tileSize, player, false, 4);
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.DIALOGUE, gp.npc[160][8], "...What's the status?");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.DIALOGUE, npc, "Ship's boosted. Flight path locked. Was just waiting on you and <@> -");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, npc, "...Hold on.");
			Task.addTask(Task.SLEEP, "", 45);
			Task t = Task.addTask(Task.FLASH_IN, "");
			t.color = new Color(0,0,0,100);
			Task.addTask(Task.SLEEP, "", 80);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.LEFT);
			Task.addTask(Task.TURN, npc, "", Task.UP);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[160][7], "Vxxxvhh...");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.TURN, gp.npc[160][7], "", Task.UP);
			Task.addTask(Task.SPOT, gp.npc[160][7], "");
			Task.addTask(Task.SHAKE, "", 60);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.UP);
			Task.addTask(Task.SPOT, gp.npc[160][6], "");
			Task.addTask(Task.SPOT, player, "");
			Task.addNPCMoveTask('y', 9 * gp.tileSize, gp.npc[160][9], false, 96);
			Task.addTask(Task.SPOT, gp.npc[160][8], "");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addDiagCameraMoveTask(48, 336, 120);
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.SHAKE, "", 80);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addNPCMoveTask('y', 11 * gp.tileSize, gp.npc[160][9], true, 2);
			Task.addTask(Task.SLEEP, "", 75);
			Task.addNPCMoveTask('y', npc.worldY + 8, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, npc, "...That's not Dragowrath. That's something worse.");
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, gp.npc[160][8], "What is that then-?! Another of Dragowrath's kind...?");
			Task.addTask(Task.SLEEP, "", 75);
			Task.addTask(Task.DIALOGUE, gp.npc[160][7], "No. Older. Hungrier.", 2);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.SHAKE, "", 90);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addNPCMoveTask('y', npc.worldY + 4, npc, false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, npc, "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "We're not gonna make it off the ground like this!");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addNPCMoveTask('y', gp.tileSize * 14, gp.npc[160][6], false, 4);
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 75);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addNPCMoveTask('x', gp.tileSize * 39, gp.npc[160][6], false, 4);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, gp.npc[160][6], "...Well. Guess it's time I finally do something smart.");
			Task.addTask(Task.SLEEP, "", 50);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.TURN, gp.npc[160][7], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[160][6], "You always kept me safe, buddy. This time - I'm keeping you safe.");
			Task.addTask(Task.SLEEP, "", 40);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 25);
			Task.addNPCMoveTask('x', gp.tileSize * 38, gp.npc[160][6], false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('y', gp.tileSize * 14, gp.npc[160][7], false, 4);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[160][7], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, gp.npc[160][6], "Hey! Living lightbulb! Over here!");
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[160][7], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('y', gp.tileSize * 12, gp.npc[160][9], false, 8);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('y', gp.npc[160][6].worldY + 4, gp.npc[160][6], false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[160][6], "You want some light to eat? Take mine.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.SHAKE, "", 120);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('x', gp.tileSize * 42, gp.npc[160][8], false, 4);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addNPCMoveTask('y', gp.tileSize * 14, gp.npc[160][8], false, 4);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('x', gp.tileSize * 42, player, false, 4);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addNPCMoveTask('y', gp.tileSize * 15, player, false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.DIALOGUE, gp.npc[160][6], "Tell Earth I said hi.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[160][6], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.SHAKE, gp.npc[160][9], "Grrorghuuuagh!", 150);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, npc, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, gp.npc[160][8], "", Task.UP);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('y', gp.tileSize * 14 - 8, gp.npc[160][8], false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addNPCMoveTask('y', gp.tileSize * 1, gp.npc[160][8], false, 616);
			Task.addTask(Task.TURN, player, "", Task.UP);
			Task.addNPCMoveTask('y', gp.tileSize * 14 - 8, player, false, 4);
			
			t = Task.addTask(Task.TELEPORT, "");
			t.counter = gp.currentMap;
			t.start = player.worldX / gp.tileSize;
			t.finish = player.worldY / gp.tileSize;
			t.color = Color.BLACK;
			Task.addTask(Task.SPACE, "", 60);
			t = Task.addTask(Task.SPACE, "", 60);
			t.start = 1;
			t.color = new Color(255, 50, 35, 200);
			Task.addTask(Task.SPACE, "", 120);
			t = Task.addTask(Task.SPACE, "", 60);
			t.start = 1;
			t.color = new Color(255, 50, 35, 200);
			Task.addTask(Task.SPACE, npc, "Brace yourselves! Artificial gravity's fried, and that black hole of a freakshow is NOT giving up!", 120);
			t = Task.addTask(Task.SPACE, "", 60);
			t.start = 1;
			t.color = new Color(255, 50, 35, 200);
			Task.addTask(Task.SPACE, gp.npc[160][8], "Is Ryder-?", 120);
			t = Task.addTask(Task.SPACE, "", 60);
			t.start = 1;
			t.color = new Color(255, 50, 35, 200);
			Task.addTask(Task.SPACE, "", 120);
			t = Task.addTask(Task.SPACE, "", 60);
			t.start = 1;
			t.color = new Color(255, 50, 35, 200);
			Task.addTask(Task.SPACE, npc, "He gave us a shot. I'm not wasting it.", 120);
			t = Task.addTask(Task.SPACE, npc, "Strap in, shut up, and don't puke on my dashboard!", 60);
			t.start = 1;
			t.color = new Color(255, 50, 35, 200);
			Task.addTask(Task.SPACE, "", 600);
			Task.addTask(Task.SPACE, npc, "...Trajectory stable. Earthfall in twenty-seven minutes.", 200);
			Task.addTask(Task.SPACE, "", 75);
			Task.addTask(Task.SPACE, npc, "Assuming no more cosmic nightmares show up.", 150);
			Task.addTask(Task.SPACE, "", 300);
			Task.addTask(Task.SPACE, gp.npc[160][8], "...He saved us.", 180);
			Task.addTask(Task.SPACE, "", 250);
			t = Task.addTask(Task.SPACE, gp.npc[160][7], "He is not gone. Not yet.", 150);
			t.finish = 2;
			Task.addTask(Task.SPACE, "", 300);
			Task.addTask(Task.SPACE, npc, "...One in a billion, that guy.", 240);
			Task.addTask(Task.SPACE, "", 600);
			t = Task.addTask(Task.SPACE, "", 50);
			t.start = 152;
			t.color = Color.BLACK;
			t.wipe = true;
			
			Task.addTask(Task.SLEEP, "", 90);
			Task.addTask(Task.TURN, gp.npc[152][8], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[152][8], "Alright. Still breathing. No cosmic curses.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[152][8], "And I didn't even crash.");
			Task.addTask(Task.SLEEP, "", 40);
			Task.addTask(Task.TURN, gp.npc[152][8], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[152][8], "You're welcome.");
			Task.addTask(Task.SLEEP, "", 120);
			Task.addNPCMoveTask('y', gp.tileSize * 75 + 8, gp.npc[152][9], false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][9], "...It's quiet. Like... really quiet. Guess the mind-control fog really is gone.");
			Task.addTask(Task.SLEEP, "", 90);
			Task.addTask(Task.FLASH_IN, "");
			Task.addNPCMoveTask('y', 78 * gp.tileSize, gp.npc[152][11], false, 1008);
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "FINN! FINN!! You made it! You really made it back alive!");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "I mean - I knew you were alive, but also? You DEFINITELY exploded.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addNPCMoveTask('y', 75 * gp.tileSize + 8, gp.npc[152][8], false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][8], "Robin, we did not explode.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addNPCMoveTask('y', 77 * gp.tileSize, gp.npc[152][11], false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "You emotionally exploded! That counts.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addNPCMoveTask('y', 76 * gp.tileSize, gp.npc[152][11], false, 4);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "Oh, by the way! Your dad gave me this like... two hours after you left for orbit.");
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "Talk about timing, huh?");
			t = Task.addTask(Task.ITEM, "");
			t.item = Item.LETTER_2;
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "He told me to give it to you the second you touched dirt again.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "Also... he said something about a gift. And to bring your cute mint-haired friend along.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addNPCMoveTask('y', 75 * gp.tileSize + 8, gp.npc[152][9], false, 4);
			Task.addTask(Task.DIALOGUE, gp.npc[152][9], "Wait. What.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][11], "His words, not mine. Anyway - go see him. He's at the lab, freaking out in a very dadly way.");
			Task.addTask(Task.SLEEP, "", 30);
			t = Task.addTask(Task.FLAG, "");
			t.start = 8;
			t.finish = 1;
			Task.addTask(Task.FLASH_IN, "");
			Task.addNPCMoveTask('y', 99 * gp.tileSize, gp.npc[152][11], false, 1104);
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.TURN, gp.npc[152][8], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 5);
			Task.addTask(Task.TURN, gp.npc[152][9], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[152][9], "...'cute mint-haired friend'? Really? Your dad thinks we're dating, doesn't he.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][9], "You know what? Fine. Let's go prove him wrong. Loudly. With receipts.");
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[152][8], "Yeah, I'm gonna opt out of that awkward family drama. I've got my own chaos to chase.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[152][8], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[152][10], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[152][8], "Come on, spacetime whisperer. Let's go find out if the atmosphere still likes psychic types.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.DIALOGUE, gp.npc[152][10], "Vxxxvhh...");
			Task.addTask(Task.SLEEP, "", 40);
			Task.addTask(Task.TURN, gp.npc[152][8], "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, gp.npc[152][8], "Stay weird, <@>.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.FLASH_IN, "");
			Task.addNPCMoveTask('y', 99 * gp.tileSize, gp.npc[152][8], false, 1144);
			Task.addNPCMoveTask('y', 99 * gp.tileSize, gp.npc[152][10], false, 1152);
			Task.addTask(Task.FLASH_OUT, "");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.TURN, gp.npc[152][9], "", Task.DOWN);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, gp.npc[152][9], "Mint-haired. Ugh.");
			Task.addTask(Task.SLEEP, "", 60);
			Task.addTask(Task.TURN, gp.npc[152][9], "", Task.LEFT);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, gp.npc[152][9], "Let's go shut your dad down before he starts planning a wedding.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.FLASH_IN, "");
			Task.addTask(Task.UPDATE, "");
			Task.addTask(Task.FLASH_OUT, "");
		});
		
		scriptMap.put(152.4, (npc) -> { // astronaut going to space
			if (p.getMoney() >= 500) {
				Task t = Task.addTask(Task.CONFIRM, npc, "Pay $500 and go to space?", 13);
				t.ui = Task.MONEY;
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Oh, I'm sorry, you don't have enough money for me to take you!");
			}
		});
		scriptMap.put(152.413, (npc) -> {
			p.setMoney(p.getMoney() - 500);
			Task.addTask(Task.DIALOGUE, npc, "Great! Let's go!");
			Task t = Task.addTask(Task.TELEPORT, "");
			t.counter = gp.currentMap;
			t.start = player.worldX / gp.tileSize;
			t.finish = player.worldY / gp.tileSize;
			t.color = Color.BLACK;
			Task.addTask(Task.SPACE, npc, "Strap in! We'll be there in no time!", 150);
			Task.addTask(Task.SPACE, "", 120);
			t = Task.addTask(Task.SPACE, "", 50);
			t.start = 160;
			t.color = Color.BLACK;
			t.wipe = true;
		});
		
		scriptMap.put(160.4, (npc) -> { // astronaut going back to earth
			Task.addTask(Task.CONFIRM, npc, "Are you ready to head back to Earth?\n(Warning: Will save the game!)", 14);
		});
		scriptMap.put(160.414, (npc) -> { // confirm
			p.setPosX(67 * gp.tileSize);
        	p.setPosY(75 * gp.tileSize);
        	p.currentMap = 152;
			gp.saveGame(p, false);
			Random random = new Random();
			boolean mystery = random.nextDouble() < 0.05;
			if (!p.flag[8][12] && random.nextDouble() < 0.33) { // 1/3 chance to replay the cutscene
				p.flag[8][11] = false;
			}
			Task.addTask(Task.DIALOGUE, npc, "Okay! I'll start up the ship, let's go!");
			Task t = Task.addTask(Task.TELEPORT, "");
			t.counter = gp.currentMap;
			t.start = player.worldX / gp.tileSize;
			t.finish = player.worldY / gp.tileSize;
			t.color = Color.BLACK;
			Task.addTask(Task.SPACE, npc, "Strap in tight - we'll be touching down soon!", 150);
			Task.addTask(Task.SPACE, "", 100);
			if (!mystery) {
				if (!p.flag[8][11]) {
					Task.addTask(Task.SPACE, npc, "You know... there's this old rumor among pilots.", 150);
					Task.addTask(Task.SPACE, "", 60);
					Task.addTask(Task.SPACE, npc, "They say sometimes ships don't land at the station at all...", 150);
					Task.addTask(Task.SPACE, "", 60);
					Task.addTask(Task.SPACE, npc, "Instead, they end up at some weird mountain that doesn't exist on any maps. Mystery Peak, they call it.", 150);
					Task.addTask(Task.SPACE, "", 60);
					Task.addTask(Task.SPACE, npc, "Never happened to me, though. Just a spooky story we tell to rookies.", 150);
					Task.addTask(Task.SPACE, "", 120);
					Task.addTask(Task.SPACE, npc, "Anyway - we're back safe on Earth. Enjoy the gravity!", 150);
					Task.addTask(Task.SPACE, "", 60);
				} else {
					Task.addTask(Task.SPACE, "", 100);
					Task.addTask(Task.SPACE, npc, "Alright, we're back on Earth. Enjoy the gravity!", 150);
					Task.addTask(Task.SPACE, "", 60);
				}
				t = Task.addTask(Task.SPACE, "", 50);
				t.start = 152;
				t.color = Color.BLACK;
				t.wipe = true;
			} else {
				t = Task.addTask(Task.SPACE, "", 60);
				t.start = 1;
				t.color = new Color(255, 50, 35, 200);
				
				Task.addTask(Task.SPACE, npc, "...Wait. Instruments are going haywire!", 60);
				t = Task.addTask(Task.SPACE, npc, "...Wait. Instruments are going haywire!", 60);
				t.start = 1;
				t.color = new Color(255, 50, 35, 200);
				
				Task.addTask(Task.SPACE, npc, "", 60);
				t = Task.addTask(Task.SPACE, "", 60);
				t.start = 1;
				t.color = new Color(255, 50, 35, 200);
				
				Task.addTask(Task.SPACE, npc, "This... this isn't right. The navigation system's locked onto something!", 60);
				t = Task.addTask(Task.SPACE, npc, "This... this isn't right. The navigation system's locked onto something!", 60);
				t.start = 1;
				t.color = new Color(255, 50, 35, 200);
				
				Task.addTask(Task.SPACE, npc, "", 60);
				t = Task.addTask(Task.SPACE, "", 60);
				t.start = 1;
				t.color = new Color(255, 50, 35, 200);
				
				if (!p.flag[8][12]) {
					Task.addTask(Task.SPACE, npc, "No way... Mystery Peak?! That was supposed to just be a legend!", 60);
					t = Task.addTask(Task.SPACE, npc, "No way... Mystery Peak?! That was supposed to just be a legend!", 60);
					t.start = 1;
					t.color = new Color(255, 50, 35, 200);
					
					Task.addTask(Task.SPACE, npc, "", 60);
					t = Task.addTask(Task.SPACE, "", 60);
					t.start = 1;
					t.color = new Color(255, 50, 35, 200);
				}
				
				Task.addTask(Task.SPACE, npc, "Hold on - we're not heading back to the station. Something's dragging us in!!", 60);
				t = Task.addTask(Task.SPACE, npc, "Hold on - we're not heading back to the station. Something's dragging us in!!", 60);
				t.start = 1;
				t.color = new Color(255, 50, 35, 200);
				
				Task.addTask(Task.SPACE, npc, "", 60);
				t = Task.addTask(Task.SPACE, "", 60);
				t.start = 1;
				t.color = new Color(255, 50, 35, 200);
				
				Task.addTask(Task.SPACE, npc, "", 60);
				t = Task.addTask(Task.SPACE, "", 50);
				t.start = 208;
				t.color = Color.BLACK;
				t.wipe = true;
				p.flag[8][12] = true;
			}
			p.flag[8][11] = true;
		});
		
		scriptMap.put(208.0, (npc) -> { // astronaut on mystery peak
			Task.addTask(Task.CONFIRM, npc, "It's so strange here... ready to head home?", 15);
		});
		scriptMap.put(208.015, (npc) -> {
			Task t = Task.addTask(Task.TELEPORT, "");
			t.counter = gp.currentMap;
			t.start = player.worldX / gp.tileSize;
			t.finish = player.worldY / gp.tileSize;
			t.color = Color.BLACK;
			Task.addTask(Task.SPACE, npc, "Alright then, buckle in. The stars may have shown you what's possible, but the ground is where you'll stand tall.", 150);
			Task.addTask(Task.SPACE, "", 60);
			Task.addTask(Task.SPACE, npc, "Trajectory locked, next stop: home finally!", 150);
			Task.addTask(Task.SPACE, "", 60);
			
			t = Task.addTask(Task.SPACE, "", 50);
			t.start = 152;
			t.color = Color.BLACK;
			t.wipe = true;
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {215,49,83},
			GiftEncounter.GiftType.FIXED,
			new int[] {1,4,7},
			1,
			"Only given if Scott has the last starter species you're missing. Given as an Egg."
		));
		scriptMap.put(215.0, (npc) -> { // scott 5
			Task.addTask(Task.DIALOGUE, npc, "...I lost. Again.");
			Task.addTask(Task.DIALOGUE, npc, "And it's okay. It really is.");
			Task.addTask(Task.DIALOGUE, npc, "Because unlike every other time, this loss doesn't feel like proof that I'm behind you.");
			Task.addTask(Task.DIALOGUE, npc, "It feels like proof that I've grown.");
			Task.addTask(Task.DIALOGUE, npc, "My team fought their hearts out. I fought my heart out. And you still won.");
			Task.addTask(Task.DIALOGUE, npc, "That just means there's still more for me to learn - and honestly?");
			Task.addTask(Task.DIALOGUE, npc, "I'm excited for that.");
			Task.addTask(Task.DIALOGUE, npc, "And <@>? No matter what happens next... I'm rooting for you.");
			Task.addTask(Task.DIALOGUE, npc, "I think you're going to change the world. More than you already have.");
			
			int third = 3 - p.starter - p.secondStarter;
			boolean givesEgg = third == ((p.starter + 2) % 3);
			
			if (!p.flag[8][14] && givesEgg) {
				Task.addTask(Task.DIALOGUE, npc, "Oh - before you go. I've been taking care of this Egg.");
				Task.addTask(Task.DIALOGUE, npc, "The Pokemon inside... I think it's meant for you.");
				Pokemon result = new Egg(((third + 1) * 3) - 2);
				Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
				Task.addTask(Task.GIFT, "", result);
				p.flag[8][14] = true;
			}
		});
		
		giftEncounters.add(new GiftEncounter(
			new int[] {215,53,83},
			GiftEncounter.GiftType.FIXED,
			new int[] {1,4,7},
			1,
			"Only given if Fred has the last starter species you're missing. Given as an Egg."
		));
		scriptMap.put(215.1, (npc) -> { // fred 5
			Task.addTask(Task.DIALOGUE, npc, "...You win. Again.");
			Task.addTask(Task.DIALOGUE, npc, "Funny thing is... this loss doesn't bother me. Not even a little.");
			Task.addTask(Task.DIALOGUE, npc, "Because for the first time, I feel like I'm standing in the right place.");
			Task.addTask(Task.DIALOGUE, npc, "Not behind you.");
			Task.addTask(Task.DIALOGUE, npc, "Not against you.");
			Task.addTask(Task.DIALOGUE, npc, "Just... next to you.");
			
			Task.addTask(Task.DIALOGUE, npc, "We're heading into the League together after this. And someday... we'll all battle again.");
			Task.addTask(Task.DIALOGUE, npc, "As equals.");
			Task.addTask(Task.DIALOGUE, npc, "Go on, <@>. Your road's still rising. Ours starts right behind you.");
			Task.addTask(Task.DIALOGUE, npc, "And hey... don't lose before we get our rematch.");
			
			int third = 3 - p.starter - p.secondStarter;
			boolean givesEgg = third == ((p.starter + 1) % 3);
			
			if (!p.flag[8][14] && givesEgg) {
				Task.addTask(Task.DIALOGUE, npc, "Oh - and take this.");
				Task.addTask(Task.DIALOGUE, npc, "I don't know why... but something tells me this Pokemon belongs with you.");
				Pokemon result = new Egg(((third + 1) * 3) - 2);
				Task.addTask(Task.TEXT, "You recieved " + result.name() + "!");
				Task.addTask(Task.GIFT, "", result);
				p.flag[8][14] = true;
			}
		});
		
		scriptMap.put(221.0, (npc) -> { // elite four guard
			if (npc.worldX != 49 * gp.tileSize) {
				Task.addTask(Task.DIALOGUE, npc, "Stay sharp in there. You got this. Focus.");
			} else {
				if (p.champion) {
					Task.addTask(Task.DIALOGUE, npc, "The ability to rematch the league is coming soon! Stay tuned!");
				} else {
					Task.addTask(Task.DIALOGUE, npc, "Hold it right there, challenger.");
					Task.addTask(Task.DIALOGUE, npc, "Beyond this door lies the Leviathan League.");
					Task.addTask(Task.DIALOGUE, npc, "Once you enter, there's no turning back until you either claim victory... or black out.");
					Task.addTask(Task.DIALOGUE, npc, "The Elite Four fight one after another, no healing trips or shopping breaks allowed.");
					if (p.nuzlocke) {
						if (p.hasPokemonOverLevelCap()) {
							Task.addTask(Task.DIALOGUE, npc, "Wait - hold it!");
							Task.addTask(Task.DIALOGUE, npc, "You have at least 1 Pokemon over the level cap of " + Player.getLevelCap(p.badges, p) + ".");
							Task.addTask(Task.DIALOGUE, npc, "I can't let you in until all of your Pokemon are within the cap!");
							return;
						}
						Task.addTask(Task.DIALOGUE, npc, "And since you're competing under Nuzlocke rules...");
						Task.addTask(Task.DIALOGUE, npc, "Your convenience items will NOT function inside.");
						Task.addTask(Task.DIALOGUE, npc, "Your Healing Pack, Pocket PC, everything are all disabled.");
					}
					Task.addTask(Task.DIALOGUE, npc, "Once I step aside... the climb ends, and the real battle begins.");
					
					gp.ui.commandNum = 1;
					Task.addTask(Task.CONFIRM, npc, "Are you ready to challenge the Leviathan League?", 19);
				}
			}
		});
		
		scriptMap.put(222.0, (npc) -> { // e4 whiskeroar
			if (!p.flag[8][5]) {
				p.heal();
				addE4CutsceneTasks();
				Task.addTask(Task.DIALOGUE, npc, "What a wondrous day!");
				Task.addTask(Task.DIALOGUE, npc, "For my challenger to be the hero of Xhenos, who led Zlichaste and Emonaste to usurp their father and restore peace of the region...");
				Task.addTask(Task.DIALOGUE, npc, "...is a great honor.");
				Task.addNPCMoveTask('y', gp.tileSize * 40, gp.npc[222][1], false, 48);
				Task.addTask(Task.DIALOGUE, npc, "Oh, do not think your good deeds went unpunished all this time! My peers from the temples have weaved great tales about you and Artrha...");
				Task.addTask(Task.DIALOGUE, npc, "Yes, I commend for your tenacity and strength in such times.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "But... I am not the person you seek. For you do not seek a person at all.");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "<@>, it has been decades since I was in my prime, and I would be a disservice to both of us if I tried to face you now.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Fido! You have a challenger!");
				Task.addNPCMoveTask('y', gp.tileSize * 48, gp.npc[222][1], false, 16);
				Task.addTask(Task.SHAKE, "", 100);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.DIALOGUE, npc, "Behold, my most loyal disciple. He has been with me through thick and thin, honed by years of training and battle...");
				Task.addTask(Task.DIALOGUE, npc, "And he shall be your first opponent in these hallowed halls.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[222][1], "Grroaaaghh!!");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 50);
				Task.addNPCMoveTask('x', gp.tileSize * 48, npc, false, 2);
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addNPCMoveTask('y', gp.tileSize * 49, gp.npc[222][1], false, 4);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 70);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 50);
				Task.addTask(Task.DIALOGUE, npc, "May both of you learn something from one another, and let the battle commence!");
				Task.addTask(Task.BATTLE, "", 535);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Heh, I see those stories aren't fairy tales after all. Fate holds no power over you, or your Pokemon.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[222][1], "Yelp...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Do not worry yourself, old friend. Victory and defeat are merely different sides of the same mountain, and we still have to climb nonetheless.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Yet to spar with such skill against a human... Fido, you have proven your strength and skill a thousandfold, and I am honored to be your master.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.TURN, npc, "", player.getDirectionToFace());
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "As for you, trainer of hope... go, and etch your name in the annals of history. We await your success.");
			}
		});
		
		scriptMap.put(223.0, (npc) -> { // e4 chlorie
			if (!p.flag[8][6]) {
				p.heal();
				addE4CutsceneTasks();
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Right, leave those beakers on my desk, I need to clean them after this match, thanks!");
				Task.addTask(Task.SLEEP, "", 50);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPOT, npc, "");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Wait, you're not...");
				Task.addTask(Task.DIALOGUE, npc, "OH! Uh, hello challenger!");
				Task.addTask(Task.DIALOGUE, npc, "You dare enter this perilous lab and face me, the chief scientific officer of this League?");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "Ah, who am I kidding... I've lost all my aura, haven't I.");
				Task.addTask(Task.DIALOGUE, npc, "Well, a certain someone taught me to make the best from my worst. Let's see if you'll make a good reactant in my formula!");
				Task.addTask(Task.BATTLE, "", 536);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Foiled again... but I can tell that you've got the grit of a true precipitate.");
				Task.addTask(Task.DIALOGUE, npc, "Takes a real scientist to try over and over again... y'know?");
				Task.addTask(Task.DIALOGUE, npc, "Oh... you just remind me of...");
				Task.addTask(Task.DIALOGUE, npc, "...never mind. Well, what are you waiting for? You've got all the elements of success, so go out there and make your destiny.");
			}
		});
		
		scriptMap.put(224.0, (npc) -> { // e4 astrid
			if (!p.flag[8][7]) {
				p.heal();
				addE4CutsceneTasks();
				Task.addTask(Task.DIALOGUE, npc, "So... what I wrote has come to pass.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Despite everything that has happened between me and your father, I wanted to make sure that you were ready for the trials to come.");
				Task.addTask(Task.DIALOGUE, npc, "As my son... I warn you that I won't be holding back. Though, I don't believe that will be an issue for the likes of you.");
				Task.addTask(Task.DIALOGUE, npc, "Ready yourself, trainer, and dive into the earth's core!");
				Task.addTask(Task.BATTLE, "", 537);
			} else {
				Task.addTask(Task.DIALOGUE, npc, "I... you've bested me. I've always hoped for this moment... but I... I...");
				Task.addTask(Task.DIALOGUE, npc, "I'm so proud of you, son. And from the depths of my soul, I know that your fathers, new and old, share my sentiment.");
				Task.addTask(Task.DIALOGUE, npc, "Even if we are apart now... you have always been our greatest accomplishment.");
				Task.addTask(Task.DIALOGUE, npc, "Now go. As the earth spins, so do the winds of time. Go and face your destiny.");
			}
		});
		
		scriptMap.put(225.0, (npc) -> { // e4 arthra
			String herLegend = p.flag[7][9] ? Pokemon.getName(233) : Pokemon.getName(234);
			String herAdjective = p.flag[7][9] ? "Logic" : "Faith";
			String yourLegend = p.flag[7][9] ? Pokemon.getName(234) : Pokemon.getName(233);
			if (!p.flag[8][8]) {
				p.heal();
				addE4CutsceneTasks();
				Task.addTask(Task.DIALOGUE, npc, "Well... it's just me and you, yeah?");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, npc, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "You know, when we first met back in those woods, I thought you were just playing hero.");
				Task.addTask(Task.DIALOGUE, npc, "Well, I guess you weren't playing at all...");
				Task.addTask(Task.SLEEP, "", 50);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "...and neither was I.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Heh, between all the ghosts, grunts, and even gods... lesser trainers would have tucked tail and ran.");
				Task.addTask(Task.DIALOGUE, npc, "Yet, we're still here. Why do you think that's the case?");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.SPEAK, player, "...Magic?");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "No, you absolute dolt. Sure, my grandpa talked a big game about spellbooks and wands and what not, but the real magic is inside us all along.");
				Task.addTask(Task.DIALOGUE, npc, "Like a well-worn suit of armor, we did not falter to the dangers of the world, but kept others safe from harm.");
				Task.addTask(Task.DIALOGUE, npc, "And like the sharpest sword, we... well mostly me, will cut through anything that stands in my way...");
				if (!p.flag[8][9]) Task.addTask(Task.DIALOGUE, npc, "And now " + herLegend + " stands by my side, ready to continue the fight once more.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "So ready yourself, <@>... and test your mettle against Arthra, last of the Elite Four, blade of " + herAdjective + "!");
				Task.addTask(Task.BATTLE, "", 538);
			} else {
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "Heh... guess I finally found my limit.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "All that talk about strength... about balance...");
				Task.addTask(Task.DIALOGUE, npc, "And your dumbass still came out on top.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.DIALOGUE, npc, "...");
				if (!p.flag[8][9]) {
					Task.addTask(Task.DIALOGUE, npc, "You remember what happened, right?");
					Task.addTask(Task.DIALOGUE, npc, "Logic. Faith. Two sides of the same coin... and we both got crushed trying to prove we were right.");
					Task.addTask(Task.SLEEP, "", 40);
					Task.addTask(Task.DIALOGUE, npc, "But standing here now... I get it.");
					Task.addTask(Task.DIALOGUE, npc, "It was never about choosing one.");
					Task.addTask(Task.DIALOGUE, npc, "It was about having the strength to carry both.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.TURN, npc, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 40);
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, npc, "Which is exactly why...");
					Task.addTask(Task.DIALOGUE, npc, "I can't keep this thing anymore.");
					Task.addTask(Task.SLEEP, "", 45);
					Task.addTask(Task.FLASH_IN, "");
					Task.addTask(Task.UPDATE, "");
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.TURN, npc, "", Task.LEFT);
					Task.addTask(Task.SLEEP, "", 50);
					Task.addTask(Task.DIALOGUE, npc, "... you're free.");
					Task.addTask(Task.SLEEP, "", 80);
					Task.addTask(Task.DIALOGUE, npc, "No god deserves to be chained to someone still figuring themselves out.");
					Task.addTask(Task.DIALOGUE, npc, "Not even me.");
					Task.addTask(Task.SLEEP, "", 60);
					Task t = Task.addTask(Task.FLAG, ""); // flag for the cutscene
					t.start = 8;
					t.finish = 9;
					t = Task.addTask(Task.FLASH_IN, "");
					t.color = p.flag[7][9] ? new Color(114, 201, 224) : new Color(232, 111, 212);
					Task.addTask(Task.UPDATE, "");
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.SLEEP, "", 50);
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "You still holding onto " + yourLegend + ", huh?");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, npc, "Heh. Figures.");
					Task.addTask(Task.DIALOGUE, npc, "I'm not gonna pretend I like it...");
					Task.addTask(Task.DIALOGUE, npc, "But if it chose you? Then that's that.");
					Task.addTask(Task.SLEEP, "", 60);
					Task.addTask(Task.DIALOGUE, npc, "If you're serious about that whole 'balance' thing...");
					Task.addTask(Task.DIALOGUE, npc, "Then there's something you should know.");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.DIALOGUE, npc, "When my grandpa... when Merlin fell...");
					Task.addTask(Task.DIALOGUE, npc, "He didn't just disappear.");
					Task.addTask(Task.DIALOGUE, npc, "His staff - his wand - it should still be back where it happened. At the temple where you guys awakened your legend.");
					Task.addTask(Task.SLEEP, "", 50);
					Task.addTask(Task.DIALOGUE, npc, "That thing isn't just some old relic. It's the key to walking both paths.");
					Task.addTask(Task.SLEEP, "", 40);
					t = Task.addTask(Task.ITEM, "");
					t.item = p.flag[7][9] ? Item.LOGIC_CORE : Item.FAITH_CORE;
					Task.addTask(Task.SLEEP, "", 55);
					Task.addTask(Task.DIALOGUE, npc, "With both cores... and Merlin's staff... you might actually be able to reach it.");
					Task.addTask(Task.DIALOGUE, npc, "Find my legend. And prove that balance isn't just something we say.");
					Task.addTask(Task.SLEEP, "", 60);
					Task.addTask(Task.DIALOGUE, npc, "But hey... that's after this, yeah?");
					Task.addTask(Task.DIALOGUE, npc, "You didn't climb all the way up here just to play errand boy.");
					t = Task.addTask(Task.FLAG, ""); // opposite faith/logic flag
					t.start = 7;
					t.finish = p.flag[7][9] ? 10 : 9;
				}
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Champion's through that door. Don't keep them waiting.");
				if (!p.flag[8][15]) {
					Task.addTask(Task.SLEEP, "", 60);
					Task.addTask(Task.FLASH_IN, "");
					Task.addNPCMoveTask('y', 57 * gp.tileSize, gp.npc[225][2], false, 2016);
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.DIALOGUE, gp.npc[225][2], "Hold it.");
					Task.addTask(Task.SLEEP, "", 10);
					Task.addTask(Task.TURN, player, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 5);
					Task.addTask(Task.SPOT, player, "");
					Task.addTask(Task.SPOT, npc, "");
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('y', 53 * gp.tileSize, gp.npc[225][2], false, 4);
					Task.addTask(Task.SLEEP, "", 10);
					Task.addTask(Task.DIALOGUE, npc, "I owe you both more than I can say.");
					Task.addTask(Task.DIALOGUE, npc, "You freed me. Freed all of us.");
					Task.addTask(Task.SLEEP, "", 40);
					Task.addTask(Task.DIALOGUE, npc, "So I'm not letting you walk in there blind.");
					Task.addTask(Task.DIALOGUE, npc, "Come on. I'll take you to the Champion myself.");
					Task.addTask(Task.SLEEP, "", 20);
					Task.addTask(Task.TURN, npc, "", Task.UP);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('y', 47 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.SLEEP, "", 5);
					Task.addTask(Task.TURN, npc, "", Task.LEFT);
					Task.addTask(Task.SLEEP, "", 10);
					Task.addNPCMoveTask('x', 49 * gp.tileSize, npc, false, 4);
					Task.addTask(Task.SLEEP, "", 5);
					Task.addTask(Task.TURN, npc, "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 10);
					Task.addTask(Task.TURN, gp.npc[225][2], "", Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addNPCMoveTask('x', 51 * gp.tileSize, gp.npc[225][2], false, 4);
					Task.addTask(Task.SLEEP, "", 5);
					Task.addTask(Task.TURN, gp.npc[225][2], "", Task.UP);
					Task.addTask(Task.SLEEP, "", 10);
					Task.addNPCMoveTask('y', 51 * gp.tileSize, gp.npc[225][2], false, 4);
					Task.addTask(Task.TURN, player, "", Task.RIGHT);
					Task.addNPCMoveTask('y', 49 * gp.tileSize, gp.npc[225][2], false, 4);
					Task.addTask(Task.TURN, player, "", Task.UP);
					Task.addNPCMoveTask('y', 47 * gp.tileSize, gp.npc[225][2], false, 4);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, gp.npc[225][2], "", Task.DOWN);
					Task.addTask(Task.SLEEP, "", 20);
					Task.addNPCMoveTask('y', 48 * gp.tileSize, player, false, 4);
					Task.addTask(Task.SLEEP, "", 30);
					Task.addTask(Task.TURN, gp.npc[225][2], "", Task.LEFT);
					Task.addTask(Task.SLEEP, "", 5);
					Task.addTask(Task.TURN, npc, "", Task.RIGHT);
					Task.addTask(Task.SLEEP, "", 10);
					Task.addNPCMoveTask('x', 50 * gp.tileSize, gp.npc[225][2], false, 4);
					Task.addTask(Task.SLEEP, "", 15);
					Task.addTask(Task.TURN, gp.npc[225][2], "", Task.UP);
					Task.addTask(Task.SLEEP, "", 20);
					Task.addNPCMoveTask('y', 46 * gp.tileSize + gp.tileSize/2, gp.npc[225][2], false, 2);
					Task.addTask(Task.FLASH_IN, "");
					Task.addNPCMoveTask('y', 1 * gp.tileSize, gp.npc[225][2], false, 2184);
					Task.addTask(Task.FLASH_OUT, "");
					Task.addTask(Task.SLEEP, "", 30);
					Task.addNPCMoveTask('y', 46 * gp.tileSize + gp.tileSize/2, player, false, 2);
					Task t = Task.addTask(Task.TELEPORT, "");
					t.counter = 226;
					t.start = 50;
					t.finish = 57;
					t.wipe = false;
				}
			}
		});
		
		scriptMap.put(226.0, (npc) -> { // e4 ryder
			if (!p.flag[8][10]) {
				p.heal();
				Task.addTask(Task.TURN, gp.npc[226][1], "", Task.DOWN);
				Task.addTask(Task.TURN, gp.npc[226][2], "", Task.UP);
				Task.addTask(Task.TURN, gp.npc[226][3], "", Task.UP);
				Task.addTask(Task.TURN, gp.npc[226][4], "", player.getDirectionToFace());
				Task.addTask(Task.TURN, gp.npc[226][5], "", player.getDirectionToFace());
				Task.addTask(Task.DIALOGUE, npc, "Heh...");
				Task.addTask(Task.DIALOGUE, npc, "Let's go out with a BIG BANG!");
				Task.addTask(Task.BATTLE, "", 539);
			} else {
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.DIALOGUE, npc, "Hehehe... HAHAHAHAHAHA!!");
				Task.addTask(Task.DIALOGUE, npc, "Now THAT... was a battle!");
				Task.addTask(Task.DIALOGUE, npc, "The stakes, the moves, the sheer skill!");
				Task.addTask(Task.DIALOGUE, npc, "I haven't been pushed to my limits since... well, this league ain't my first rodeo.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "But no doubt about it... you're the real deal.");
				Task.addTask(Task.DIALOGUE, npc, "Champion level. Built from the ground up.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.DIALOGUE, npc, "Congratulations, kid. You've earned this.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.SHAKE, gp.npc[226][5], "Grrrrghhh...", 60);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "Easy there.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.FLASH_IN, "");
				Task.addNPCMoveTask('x', gp.tileSize * 47, gp.npc[226][4], false, 192);
				Task.addTask(Task.TURN, gp.npc[226][4], "", Task.RIGHT);
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, gp.npc[226][4], "*pat*");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[226][5], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.FLASH_IN, "");
				Task.addNPCMoveTask('x', gp.tileSize * 51, gp.npc[226][4], false, 192);
				Task.addTask(Task.TURN, gp.npc[226][4], "", player.getDirectionToFace());
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.TURN, gp.npc[226][5], "", player.getDirectionToFace());
				Task.addTask(Task.SLEEP, "", 35);
				Task.addTask(Task.TURN, npc, "", player.getDirectionToFace());
				Task.addTask(Task.SLEEP, "", 120);
				Task.addTask(Task.DIALOGUE, npc, "Y'know, before Necrozma, I never got people who wanted to catch legendary Pokemon.");
				Task.addTask(Task.DIALOGUE, npc, "It was always the evil team, or some narcissistic psychopath who wanted to achieve divinity...");
				Task.addTask(Task.DIALOGUE, npc, "But seeing how you and Arthra handled those dragons... I might hold onto this prismatic lug for a bit.");
				Task.addTask(Task.DIALOGUE, npc, "Considering what it did in Alola, I'm doing a favor for those islands.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.DIALOGUE, npc, "Well, a fitting end to this story.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "C'mon.");
				Task.addTask(Task.DIALOGUE, npc, "Let's make it official.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.FLASH_IN, "");
				Task.addNPCMoveTask('y', gp.tileSize, npc, false, 2448);
				Task.addNPCMoveTask('y', gp.tileSize, gp.npc[226][4], false, 2448);
				Task.addNPCMoveTask('y', gp.tileSize, gp.npc[226][5], false, 2448);
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.TURN, player, "", player.worldX > 50 * gp.tileSize ? Task.LEFT : player.worldX < 50 * gp.tileSize ? Task.RIGHT : Task.UP);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('x', 50 * gp.tileSize, player, false, 2);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 47 * gp.tileSize + gp.tileSize/4, player, false, 2);
				Task t = Task.addTask(Task.TELEPORT, "");
				t.counter = 227;
				t.start = 50;
				t.finish = 62;
				t.wipe = false;
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 54 * gp.tileSize, player, false, 2);
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.DIALOGUE, gp.npc[227][0], "This is it.");
				Task.addTask(Task.DIALOGUE, gp.npc[227][0], "Every champion ends up here eventually.");
				Task.addTask(Task.SLEEP, "", 90);
				Task.addNPCMoveTask('y', 52 * gp.tileSize + gp.tileSize/4, gp.npc[227][3], false, 4);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[227][3], "...Heh.");
				Task.addTask(Task.DIALOGUE, gp.npc[227][3], "Guess I really did bet on the right person.");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addNPCMoveTask('y', 51 * gp.tileSize + gp.tileSize/4, gp.npc[227][2], false, 4);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[227][2], "You didn't just win... you saved everything.");
				Task.addTask(Task.SLEEP, "", 120);
				Task.addNPCMoveTask('y', 52 * gp.tileSize + gp.tileSize/4, gp.npc[227][4], false, 4);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[227][4], "I always knew you'd make it.");
				Task.addTask(Task.SLEEP, "", 150);
				Task.addNPCMoveTask('y', 50 * gp.tileSize + gp.tileSize*2/3, player, false, 2);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, gp.npc[227][0], "", Task.LEFT);
				Task.addTask(Task.TURN, gp.npc[227][1], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[227][2], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, gp.npc[227][3], "", Task.RIGHT);
				Task.addTask(Task.TURN, gp.npc[227][4], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 30);
				for (int i = 0; i < p.team.length; i++) {
					if (p.team[i] != null) {
						t = Task.addTask(Task.LOAD, "");
						t.start = 227;
						t.finish = 0;
						Task.addTask(Task.SLEEP, "", 45);
					}
				}
				Task.addTask(Task.SLEEP, "", 60);
				Task.addParticleTask(gp.npc[227][1], "smoke", PType.PSYCHIC.getColor(), 50);
				Task.addTask(Task.SLEEP, "", 75);
				Task.addTask(Task.DIALOGUE, gp.npc[227][1], "Let the record be written.", 2);
				Task.addTask(Task.DIALOGUE, gp.npc[227][1], "<@>...", 2);
				Task.addTask(Task.DIALOGUE, gp.npc[227][1], "Champion of Xhenos!", 2);
				Task.addTask(Task.SLEEP, "", 120);
				t = Task.addTask(Task.FLASH_IN, "");
				t.color = Color.BLACK;
				Task.addTask(Task.GAME_STATE, "", 24);
			}
		});
		
		scriptMap.put(226.1, (npc) -> { // e4 previous champion
			if (!p.flag[8][15]) {
				Task.addTask(Task.SLEEP, "", 45);
				Task.addNPCMoveTask('y', 56 * gp.tileSize, player, false, 4);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, player, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.FLASH_IN, "");
				Task.addNPCMoveTask('y', 57 * gp.tileSize, gp.npc[226][3], false, 2016);
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[226][3], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('x', 51 * gp.tileSize, gp.npc[226][3], false, 4);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[226][3], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.TURN, gp.npc[226][2], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.TURN, player, "", Task.UP);
				Task.addTask(Task.SLEEP, "", 50);
				Task.addNPCMoveTask('y', 53 * gp.tileSize + gp.tileSize / 2, player, false, 2);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "...I lost.");
				Task.addTask(Task.DIALOGUE, npc, "After all this time... someone finally surpassed me.");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, npc, "The title of Champion... it belongs to you now -");
				Task.addTask(Task.TURN, gp.npc[226][4], "", Task.DOWN);
				Task.addTask(Task.SPOT, gp.npc[226][4], "");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.SPOT, gp.npc[226][0], "");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Well... well... you made it.");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Told you I'd see how this story ends.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 54 * gp.tileSize, gp.npc[226][3], false, 4);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addNPCMoveTask('y', 51 * gp.tileSize + gp.tileSize / 2, gp.npc[226][0], false, 2);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "And I was right to trust you with those friends of mine.");
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('y', 54 * gp.tileSize, gp.npc[226][2], false, 4);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][2], "You... I... I watched you explode!");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[226][3], "...No way.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Yeah, well -");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "My death was... greatly exaggerated.");
				Task.addTask(Task.SLEEP, "", 60);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Still... standing here like this... feels right.");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "You ever get that feeling?");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Like every step you took - every battle, every loss - was leading to one exact moment?");
				Task.addTask(Task.SLEEP, "", 50);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Yeah. This is mine.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[226][4], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[226][4], "Kaff! Kaff!", 2);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Again.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.RIGHT);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Geez, you sure love your technicalities, bud.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.TURN, gp.npc[226][4], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Anyways, so before you go taking that title...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('y', 52 * gp.tileSize, gp.npc[226][0], false, 4);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "You're gonna have to get through me.");
				Task.addTask(Task.SLEEP, "", 45);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Because I already did.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "...It's true.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.UP);
				Task.addTask(Task.TURN, gp.npc[226][4], "", Task.UP);
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, npc, "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addNPCMoveTask('x', 49 * gp.tileSize, npc, false, 2);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, npc, "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 25);
				Task.addNPCMoveTask('y', 51 * gp.tileSize, npc, false, 2);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.LEFT);
				Task.addTask(Task.TURN, gp.npc[226][4], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "He defeated me.");
				Task.addTask(Task.DIALOGUE, npc, "The throne already has a new king.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.TURN, gp.npc[226][4], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "And yeah... I didn't do it alone.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.SHAKE, "", 120);
				Task.addNPCMoveTask('y', 50 * gp.tileSize, npc, false, 4);
				Task.addTask(Task.FLASH_IN, "");
				Task.addNPCMoveTask('x', 48 * gp.tileSize + gp.tileSize/2, gp.npc[226][5], false, 2280);
				Task.addTask(Task.FLASH_OUT, "");
				Task.addTask(Task.SHAKE, "", 70);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addNPCMoveTask('y', 54 * gp.tileSize + gp.tileSize/2, gp.npc[226][2], false, 4);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][2], "That thing again?!");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addNPCMoveTask('y', 54 * gp.tileSize + gp.tileSize/2, gp.npc[226][3], false, 4);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][3], "So that's what survived out there.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Necrozma.");
				Task.addTask(Task.SLEEP, "", 10);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.LEFT);
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Ancient. Starving. Angry as hell.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.TURN, gp.npc[226][0], "", Task.DOWN);
				Task.addTask(Task.SLEEP, "", 5);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "When it went after me... I didn't run.");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "I fought it.");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "And just like you... I didn't back down from something bigger than me.");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "So yeah. It stuck around.");
				Task.addTask(Task.SLEEP, "", 40);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "But don't get it twisted.");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "I didn't come here to monologue.");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "I came here for one last real fight.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "You've beaten legends.");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "You've saved the world.");
				Task.addTask(Task.DIALOGUE, gp.npc[226][0], "Now prove you can beat ME: because I've already done that and more!");
				Task t = Task.addTask(Task.FLAG, "");
				t.start = 8;
				t.finish = 15;
			} else {
				Task.addTask(Task.DIALOGUE, npc, "Funny, isn't it?");
				Task.addTask(Task.DIALOGUE, npc, "For years, I stood in the heart of this mountain convinced no one could reach me.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Then you did.");
				Task.addTask(Task.DIALOGUE, npc, "And before I could even hand you the crown... Ryder took it first.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "I should be bitter. But honestly? I'm relieved.");
				Task.addTask(Task.DIALOGUE, npc, "A Champion who fears being surpassed was never worthy of the title to begin with.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "Ryder fights like a man who's already died once and decided that wasn't enough.");
				Task.addTask(Task.DIALOGUE, npc, "And you... you fight like someone with an entire world behind them.");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "That makes this battle important.");
				Task.addTask(Task.DIALOGUE, npc, "Not for the title. Titles are temporary.");
				Task.addTask(Task.DIALOGUE, npc, "For proof.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "Proof that this region really is safe in your hands.");
				Task.addTask(Task.SLEEP, "", 30);
				Task.addTask(Task.DIALOGUE, npc, "So go.");
				Task.addTask(Task.DIALOGUE, npc, "Defeat him.");
				Task.addTask(Task.DIALOGUE, npc, "Become the Champion Xhenos deserves.");
				Task.addTask(Task.SLEEP, "", 25);
				Task.addTask(Task.DIALOGUE, npc, "And after that...");
				Task.addTask(Task.SLEEP, "", 15);
				Task.addTask(Task.DIALOGUE, npc, "Come find me.");
				Task.addTask(Task.DIALOGUE, npc, "A throne may be temporary...");
				Task.addTask(Task.DIALOGUE, npc, "...but strength never retires.");
				Task.addTask(Task.SLEEP, "", 20);
				Task.addTask(Task.DIALOGUE, npc, "When that day comes, I won't be holding back.");
			}
		});
		
		scriptMap.put(226.2, (npc) -> { // nova champ room
			Task.addTask(Task.DIALOGUE, npc, "I still cannot believe he survived that.");
			Task.addTask(Task.DIALOGUE, npc, "You humans are either incredibly resilient... or incredibly stupid.");
			Task.addTask(Task.SLEEP, "", 10);
			Task.addTask(Task.DIALOGUE, npc, "Probably both.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, npc, "Still... if Ryder trusts you enough to stand here, then I do too.");
			Task.addTask(Task.DIALOGUE, npc, "Beat him.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "Also, if Necrozma starts glowing?");
			Task.addTask(Task.DIALOGUE, npc, "That is very bad. Please do not die.");
		});
		
		scriptMap.put(226.3, (npc) -> { // arthra champ room
			Task.addTask(Task.DIALOGUE, npc, "Well, look at us.");
			Task.addTask(Task.DIALOGUE, npc, "From Ghostly Woods to the Champion room.");
			Task.addTask(Task.DIALOGUE, npc, "Honestly? I thought one of us would've died way earlier.");
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.DIALOGUE, npc, "Probably you.");
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "But you're still here.");
			Task.addTask(Task.DIALOGUE, npc, "And if anyone's gonna beat that washed-up space cowboy, it should be you.");
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, npc, "Don't embarrass me.");
			Task.addTask(Task.DIALOGUE, npc, "Because if you lose, I have to pretend I like Ryder more than you.");
		});
		
		scriptMap.put(226.4, (npc) -> { // alakazam champ room
			Task.addTask(Task.DIALOGUE, npc, "Vxxxvhh...");
			Task.addTask(Task.SLEEP, "", 25);
			Task.addTask(Task.DIALOGUE, npc, "His mind is clear. His resolve is absolute.", 2);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, npc, "This battle matters to him. Not for glory. Not for power.", 2);
			Task.addTask(Task.DIALOGUE, npc, "For closure.", 2);
			Task.addTask(Task.SLEEP, "", 20);
			Task.addTask(Task.DIALOGUE, npc, "Give him the battle he seeks.", 2);
			Task.addTask(Task.SLEEP, "", 15);
			Task.addTask(Task.DIALOGUE, npc, "And do not underestimate me.", 2);
			Task.addTask(Task.DIALOGUE, npc, "I have grown rather fond of winning.", 2);
		});
		
		scriptMap.put(226.5, (npc) -> { // necrozma champ room
			Task.addTask(Task.SHAKE, npc, "Grrrraaaahhh...!", 90);
			Task.addTask(Task.SLEEP, "", 45);
			Task.addTask(Task.TEXT, "The prism beast stares through you.");
			Task.addTask(Task.SLEEP, "", 30);
			Task.addTask(Task.SHAKE, npc, "Kshhhrrr... VROOOHHH!", 120);
		});
	}
	
	private void addUPGauntletExitTasks(Entity npc) {
		Task.addTask(Task.DIALOGUE, npc, "You want to exit the challenge?");
		Task.addTask(Task.DIALOGUE, npc, "There's no trying again - this is your one and only attempt.");
		Task.addTask(Task.CONFIRM, npc, "Are you positive you want to forfeit?", 21);
		gp.ui.commandNum = 1;
	}

	private void updateUPGauntletTrainer(int i) {
		if (p.badges > 7) return; // should never happen
		Trainer t = Trainer.trainers[i];
		int newLength = 3;
		int index = newLength * (p.badges-2);
		
		Pokemon[] team = new Pokemon[newLength];
		
		for (int j = 0; j < newLength; j++) {
			team[j] = t.team[index++];
		}
		t.team = team;
		t.current = t.team[0];
		t.setSlots();
	}

	private void addE4CutsceneTasks() {
		boolean pause = false;
		if (player.worldX < 50 * gp.tileSize) {
			Task.addTask(Task.TURN, player, "", Task.RIGHT);
			pause = true;
		} else if (player.worldX > 50 * gp.tileSize) {
			Task.addTask(Task.TURN, player, "", Task.LEFT);
			pause = true;
		}
		Task.addNPCMoveTask('x', gp.tileSize * 50, player, false, 4);
		if (pause) Task.addTask(Task.SLEEP, "", 20);
		Task.addTask(Task.TURN, player, "", Task.UP);
		if (pause) Task.addTask(Task.SLEEP, "", 30);
		Task.addNPCMoveTask('y', gp.tileSize * 51, player, false, 4);
		Task.addTask(Task.SLEEP, "", 45);
	}

	public int getUnregisteredBasePokemon(Random random) {
		int id = 0;
		int counter = 0;
		do {
			id = Pokemon.getRandomBasePokemon(random);
			counter++;
		} while (p.isDupes(id) && counter < 100);
		
		return id;
	}
	
	public void runScript(Entity npc) {
		runScript(npc, npc.scriptIndex);
	}

	public void runScript(Entity npc, double key) {
		boolean error = false;
		if (key < 0) return;
		if (!error && scriptMap.containsKey(key)) {
			scriptMap.get(key).accept(npc);
		} else {
			error = true;
		}
		if (error) {
			System.err.println("An error occured: NPC's scriptKey was " + key + ", and scriptMap doesn't contain that key.");
		}
	}
}
