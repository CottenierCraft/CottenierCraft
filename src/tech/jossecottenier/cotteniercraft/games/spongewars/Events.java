package tech.jossecottenier.cotteniercraft.games.spongewars;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import tech.jossecottenier.cotteniercraft.Main;
import tech.jossecottenier.cotteniercraft.games.ServerList;
import tech.jossecottenier.cotteniercraft.util.WorldUtil;

class SetPlayerStatsSync implements Runnable {
	private final Player player;
	private final Location location;
	
	SetPlayerStatsSync(Player player, Location location) {
		this.player = player;
		this.location = location;
	}
	
	@Override
	public void run() {
		player.teleport(location);
		player.setGameMode(GameMode.SURVIVAL);
	}
}

class DoRespawnTimer extends TimerTask {
	private final Player player;
	private final Map<Player, Integer> respawnTimers;
	private final Timer timer;
	
	DoRespawnTimer(Player player, Map<Player, Integer> respawnTimers, Timer timer) {
		this.player = player;
		this.respawnTimers = respawnTimers;
		this.timer = timer;
	}
	
	@Override
	public void run() {
		if (respawnTimers.get(player) > 0) {
			player.sendTitle(ChatColor.YELLOW + "You will respawn in: " + respawnTimers.get(player), null, 10, 40, 10);
			respawnTimers.put(player, respawnTimers.get(player) - 1);
		} else {
			player.sendTitle(ChatColor.GREEN + "" + ChatColor.BOLD + "Respawned!", null, 10, 40, 10);
			
			Location[] spawns = MapList.getByWorldName(player.getWorld().getName()).spawns;
			Team playerTeam = ServerList.getSpongeWarsGameByPlayer(player).getTeamByPlayer(player);
			ChatColor[] teamsOrder = SpongeWars.teamsOrder;
			int index = -1;
			
			for (int i = 0; i < teamsOrder.length; i++) {
				if (playerTeam.getColor() == teamsOrder[i]) {
					index = i;
				}
			}
			
			Bukkit.getScheduler().runTask(Main.instance, new SetPlayerStatsSync(player, spawns[index]));
			timer.cancel();
		}
	}
}

public class Events implements Listener {
	
	private final Map<Player, Integer> respawnTimers = new HashMap<Player, Integer>();
	
	private boolean checkSpongeWars(Player player) {
		return player.getWorld().getName().contains("SpongeWars");
	}
	
	private void respawn(Player player) {
		final Timer timer = new Timer();
		respawnTimers.put(player, 3);
		
		timer.scheduleAtFixedRate(new DoRespawnTimer(player, respawnTimers, timer), 0l, 1000l);
	}
	
	@EventHandler
	public void onVoid(PlayerMoveEvent event) {
		final Player player = event.getPlayer();
		
		if (!checkSpongeWars(player)) return;
		if (player.getLocation().getBlockY() < 30) {
			player.getInventory().clear();
			player.setHealth(0);
		}
	}
	
	@EventHandler
	public void onDeath(PlayerDeathEvent event) {
		final Player player = event.getEntity();
		
		if (!checkSpongeWars(player)) return;
		
		final SpongeWars spongeWarsInstance = ServerList.getSpongeWarsGameByPlayer(player);
		final Team team = spongeWarsInstance.getTeamByPlayer(player);
		
		String deathMessage = team.getColor() + player.getName() + ChatColor.GOLD;
		
		if (player.getKiller() != null) {
			final Team killerTeam = spongeWarsInstance.getTeamByPlayer(player.getKiller());
			deathMessage += " was killed by " + killerTeam.getColor() + player.getKiller().getName();
		} else if (player.getLocation().getBlockY() < 31) {
			deathMessage += " died in the void.";
		} else {
			deathMessage += " died.";
		}
		
		event.setDeathMessage(null);
		for (UUID playerInGame : spongeWarsInstance.players) {
			Bukkit.getPlayer(playerInGame).sendMessage(deathMessage);
		}
		
		event.setKeepInventory(true);
		player.getInventory().clear();
		player.spigot().respawn();
		player.setGameMode(GameMode.SPECTATOR);
		
		if (team.checkSponge()) {
			respawn(player);
		} else {
			player.sendTitle(ChatColor.RED + "" + ChatColor.BOLD + "You are out!", null, 10, 40, 10);
			spongeWarsInstance.removeAliveTeam(spongeWarsInstance.getTeamByPlayer(player));
		}
	}
	
	@EventHandler
	public void onBlockBreak(BlockBreakEvent event) {
		if (!checkSpongeWars(event.getPlayer())) return;
		
		if (event.getBlock().getType() == Material.SPONGE) {
			event.setDropItems(false);
			
			final Player player = event.getPlayer();
			final Location spongeLocation = event.getBlock().getLocation();
			final SpongeWarsMap map = MapList.getByWorldName(event.getPlayer().getWorld().getName());
			// Find nearest spawn to determine owning team
			int index = 0;
			double distance = spongeLocation.distance(map.spawns[0]);
			
			for (int i = 1; i < map.spawns.length; i++) {
				double newDistance = spongeLocation.distance(map.spawns[i]);
				
				if (newDistance < distance) {
					index = i;
					distance = newDistance;
				}
			}
			
			final ChatColor teamColor = SpongeWars.teamsOrder[index];
			final SpongeWars spongeWarsInstance =  ServerList.getSpongeWarsGameByPlayer(player);
			final Team whichLostSponge = spongeWarsInstance.getTeamByColor(teamColor);
			final Player whoLostSponge = spongeWarsInstance.teams.get(whichLostSponge);
			
			if (whoLostSponge.equals(player)) {
				player.sendMessage(ChatColor.RED + "You cannot destroy your own sponge!");
				event.setCancelled(true);
				return;
			}
			
			player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
			whichLostSponge.destroySponge();
			whoLostSponge.sendTitle(ChatColor.RED + "" + ChatColor.BOLD + "Sponge destroyed", null, 10, 40, 10);
			whoLostSponge.playSound(whoLostSponge.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
			
			for (UUID playerInServer : ServerList.getByPlayer(player).getPlayers()) {
				Bukkit.getPlayer(playerInServer).sendMessage(
						whichLostSponge.toString() + 
						ChatColor.YELLOW + " sponge was destroyed by " + 
						spongeWarsInstance.getTeamByPlayer(player).getColor() + player.getName()
				);
			}
			
			return;
		}
		
		final SpongeWars spongeWarsGame = ServerList.getSpongeWarsGameByPlayer(event.getPlayer());
		final List<Location> placedBlocks = spongeWarsGame.getPlacedBlocks();
		
		if (!placedBlocks.contains(event.getBlock().getLocation())) {
			event.setCancelled(true);
			event.getPlayer().sendMessage(ChatColor.RED + "You can only break blocks placed during the game");
		}
	}
	
	@EventHandler
	public void onBlockPlace(BlockPlaceEvent event) {
		if (!checkSpongeWars(event.getPlayer())) return;
		
		if (event.getPlayer().getWorld().getName().contains("crimson")) {
			WorldUtil.applyWorldBorder(event, 63, 43, 100);
		}
		
		if (!event.isCancelled()) {
			ServerList.getSpongeWarsGameByPlayer(event.getPlayer()).addPlacedBlock(event.getBlock().getLocation());
		}
	}
	
	@EventHandler
	public void onShopAttacked(EntityDamageByEntityEvent event) {
		if (!(event.getDamager() instanceof Player)) return;
		if (!checkSpongeWars((Player)event.getDamager())) return;
		
		if (event.getEntity().getType() == EntityType.PIGLIN) event.setCancelled(true);
	}
}
