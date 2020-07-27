package tech.jossecottenier.cotteniercraft.games;

import java.util.HashSet;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.onarandombox.MultiverseCore.MultiverseCore;
import com.onarandombox.MultiverseCore.api.MVWorldManager;
import com.onarandombox.MultiverseCore.api.MultiverseWorld;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import tech.jossecottenier.cotteniercraft.Main;
import tech.jossecottenier.cotteniercraft.games.spongewars.SpongeWars;
import tech.jossecottenier.cotteniercraft.util.WorldUtil;

class DisplayActionBar extends TimerTask {
	private Server server;
	
	DisplayActionBar(Server server) {
		this.server = server;
	}
	
	public void run() {
		String message = ChatColor.DARK_GREEN + "" + ChatColor.BOLD + Integer.toString(server.getPlayers().size()) + "/4";
		
		if (server.countingDown) {
			message += ChatColor.GRAY + " | " + ChatColor.GOLD + "" + ChatColor.BOLD + Integer.toString(server.waitingTime) + "s";
			if (server.waitingTime > 0) {
				server.waitingTime--;
			} else {
				server.startGame();
			}
		}
		
		for (UUID player : server.getPlayers()) {
			Bukkit.getPlayer(player).spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(message));
		}
	}
}

class StartGame implements Runnable {
	private Server server;
	
	StartGame(Server server) {
		this.server = server;
	}

	@Override
	public void run() {
		server.game.spawnPlayers(server);
		server.resetPlayground();
		
		if (server.spongeWars != null) {
			server.spongeWars.startGame();
		}
	}
	
}

public class Server {
	public final String gameType;
	public final String map;
	public final int id;
	private final Set<UUID> players = new HashSet<UUID>();
	public ServerState state = ServerState.PLAYGROUND;
	public int waitingTime;
	public boolean countingDown = false;
	public Timer timer;
	public Game game = null;
	public SpongeWars spongeWars = null;
	private final StartGame startGame = new StartGame(this);
	
	public Server(String gameType, String map, int id) {
		this.gameType = gameType;
		this.map = map;
		this.id = id;
	}
	
	public void startSendingActionBar() {
		timer.scheduleAtFixedRate(new DisplayActionBar(this), 0l, 1000l);
	}
	
	public void startGame() {
		state = ServerState.IN_GAME;
		
		if (gameType.equals("SpongeWars")) {
			SpongeWars spongeWarsInstance = new SpongeWars(players, getWorld());
			game = spongeWarsInstance;
			spongeWars = spongeWarsInstance;
		}
		
		Bukkit.getScheduler().runTask(Main.instance, startGame);
		
		timer.cancel();
	}
	
	public void addPlayer(Player player) {
		players.add(player.getUniqueId());
		
		switch (players.size()) {
			case 1:
				timer = new Timer();
				waitingTime = Main.instance.getDebugging() ? 1 : 15;
				countingDown = Main.instance.getDebugging();
				startSendingActionBar();
				break;
			case 2:
				countingDown = true;
				break;
			default:
				break;
		}
	}
	
	public void removePlayer(Player player) {
		players.remove(player.getUniqueId());
		
		if (players.size() == 0) {
			if (state == ServerState.PLAYGROUND) {
				resetPlayground();
				timer.cancel();
			} else if (state == ServerState.IN_GAME) {
				state = ServerState.PLAYGROUND;
				
				if (spongeWars != null) {
					spongeWars.stopGame();
				}
			}
		}
	}
	
	public World getPlayground() {
		final MVWorldManager wm = ((MultiverseCore)Bukkit.getPluginManager().getPlugin("Multiverse-Core")).getMVWorldManager();
		MultiverseWorld multiverseWorld = null;
		
		for (MultiverseWorld world : wm.getMVWorlds()) {
			if (world.getAlias().equals("Playground-" + gameType + "-" + Integer.toString(id))) {
				multiverseWorld = world;
			}
		}
		
		return multiverseWorld.getCBWorld();
	}
	
	public void resetPlayground() {
		WorldUtil.resetWorld("playground", getPlayground());
	}
	
	public World getWorld() {
		final MVWorldManager wm = ((MultiverseCore)Bukkit.getPluginManager().getPlugin("Multiverse-Core")).getMVWorldManager();
		MultiverseWorld multiverseWorld = null;
		
		for (MultiverseWorld world : wm.getMVWorlds()) {
			if (world.getAlias().equals(gameType + "-" + Integer.toString(id))) {
				multiverseWorld = world;
			}
		}
		
		return multiverseWorld.getCBWorld();
	}
	
	public Set<UUID> getPlayers() {
		return players;
	}
	
	public SpongeWars getSpongeWarsInstance() {
		return spongeWars;
	}
}
