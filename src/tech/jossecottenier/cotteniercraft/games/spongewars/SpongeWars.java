package tech.jossecottenier.cotteniercraft.games.spongewars;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_16_R2.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import net.minecraft.server.v1_16_R2.WorldServer;
import tech.jossecottenier.cotteniercraft.Main;
import tech.jossecottenier.cotteniercraft.games.Game;
import tech.jossecottenier.cotteniercraft.util.WorldUtil;


class SpawnItem extends TimerTask {
	private final Material item;
	private final Location location;
	private final World world;
	private final int maxItems;
	
	class SpawnItemTask implements Runnable {
		@Override
		public void run() {
			final List<Entity> nearbyEntities = new ArrayList<Entity>(world.getNearbyEntities(location, 1, 1, 1));
			int droppedItems = 0;
			
			for (Entity entity : nearbyEntities) {
				if (entity.getType() == EntityType.DROPPED_ITEM) {
					droppedItems += ((Item)entity).getItemStack().getAmount();
				}
			}
			
			if (droppedItems < maxItems) {
				location.getWorld().dropItem(location, new ItemStack(item));
			}
		}
	}
	
	SpawnItem(Material item, Location location, World world, int maxItems) {
		this.item = item;
		this.location = location;
		this.world = world;
		this.maxItems = maxItems;
	}
	
	@Override
	public void run() {
		Bukkit.getScheduler().runTask(Main.instance, new SpawnItemTask());
	}
}

public class SpongeWars extends Game {
	public SpongeWarsMap spongeWarsMap;
	private final WorldServer worldServer;
	
	private Timer timer;
	public static final ChatColor[] teamsOrder = {ChatColor.GREEN, ChatColor.YELLOW, ChatColor.BLUE, ChatColor.RED};
	public final Map<Team, Player> teams = new HashMap<Team, Player>();
	private final List<Location> placedBlocks = new ArrayList<Location>();
	
	public SpongeWars(Set<UUID> players, World world) {
		super(players, world);
		
		worldServer = world == null ? null : ((CraftWorld)world).getHandle();
	}
	
	public void startGame() {
		spongeWarsMap = MapList.getByWorldName(world.getName());
		
		for (Location shopLocation : spongeWarsMap.shops) {
			ShopNPC shop = new ShopNPC(shopLocation);
			worldServer.addEntity(shop);
		}
		
		timer = new Timer();
		
		for (Location ironGen : spongeWarsMap.ironGens) {
			timer.scheduleAtFixedRate(new SpawnItem(Material.IRON_INGOT, ironGen, world, 40), 0l, 1000l);
		}
		
		for (Location goldGen : spongeWarsMap.goldGens) {
			timer.scheduleAtFixedRate(new SpawnItem(Material.GOLD_INGOT, goldGen, world, 15), 0l, 3000l);
		}
		
		for (Location diamondGen : spongeWarsMap.diamondGens) {
			timer.scheduleAtFixedRate(new SpawnItem(Material.DIAMOND, diamondGen, world, 5), 0l, 5000l);
		}
		
		int index = 0;
		for (UUID playerUUID : players) {
			Player player = Bukkit.getPlayer(playerUUID);
			teams.put(new Team(teamsOrder[index]), player);
			
			player.setDisplayName(getTeamByPlayer(player).getColor() + player.getName());
			player.setPlayerListName(getTeamByPlayer(player).getColor() + player.getName());
			index++;
		}
	};
	
	public void stopGame() {
		EntityType[] entitiesToRemoveArray = {EntityType.PIGLIN, EntityType.DROPPED_ITEM};
		List<EntityType> entitiesToRemove = new ArrayList<EntityType>(Arrays.asList(entitiesToRemoveArray));
		
		for (Entity entity : world.getEntities()) {
			if (entitiesToRemove.contains(entity.getType())) {
				entity.remove();
			}
		}
		
		for (Player player : teams.values()) {
			player.setDisplayName(ChatColor.RESET + player.getDisplayName());
		}
		
		WorldUtil.resetWorld(world.getName().replace("SpongeWars-", "").toLowerCase(), world);
		
		timer.cancel();
	}
	
	public Team getTeamByColor(ChatColor color) {
		Team team = null;
		
		for (Team possibleTeam : teams.keySet()) {
			if (possibleTeam.getColor() == color) {
				team = possibleTeam;
			}
		}
		
		return team;
	}
	
	public Team getTeamByPlayer(Player player) {
		Team team = null;
		final Player[] valueSet = teams.values().toArray(new Player[0]);
		
		for (int i = 0; i < valueSet.length; i++) {
			if (valueSet[i].equals(player)) {
				team = teams.keySet().toArray(new Team[0])[i];
			}
		}
		
		return team;
	}
	
	public void removeAliveTeam(Team teamToRemove) {
		teamToRemove.killTeam();
		
		List<Team> aliveTeams = new ArrayList<Team>();
		
		for (Team team : teams.keySet()) {
			if (team.checkAlive()) {
				aliveTeams.add(team);
			}
		}
		
		if (aliveTeams.size() == 1) {
			Team winningTeam = aliveTeams.get(0);
			Player winner = teams.get(winningTeam);
			winner.sendTitle(ChatColor.GREEN + "" + ChatColor.BOLD + "You won!", null, 10, 40, 10);
			winner.playSound(winner.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
			
			for (UUID playerUUID : players) {
				Bukkit.getPlayer(playerUUID).sendMessage(
						ChatColor.GOLD + "Team " + 
						aliveTeams.get(0).toString() + 
						ChatColor.GOLD + " (" +
						winningTeam.getColor() + winner.getName() +
						ChatColor.GOLD + ") " +
						ChatColor.GOLD + " won the game!");
			}
		}
	}
	
	public List<Location> getPlacedBlocks() {
		return placedBlocks;
	}
	
	public void addPlacedBlock(Location blockLocation) {
		placedBlocks.add(blockLocation);
	}
	
	public void removePlacedBlock(Location blockLocation) {
		boolean containsBlock = placedBlocks.remove(blockLocation);
		
		if (!containsBlock) {
			throw new IllegalStateException("List of placed blocks does not contain the removed block");
		}
	}
}
