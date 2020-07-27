package tech.jossecottenier.cotteniercraft.navigation;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.onarandombox.MultiverseCore.api.MVWorldManager;

import tech.jossecottenier.cotteniercraft.games.Server;
import tech.jossecottenier.cotteniercraft.games.ServerList;
import tech.jossecottenier.cotteniercraft.games.ServerState;
import tech.jossecottenier.cotteniercraft.management.PlayerStatsManager;

public class Navigation implements CommandExecutor {
	
	private MVWorldManager wm;
	
	public Navigation(MVWorldManager wm) {
		this.wm = wm;
	}
	
	public void toPlayGround(Player player, String gameType) {
		Server server = null;
		
		for (Server potentialServer : ServerList.getServers()) {
			if (potentialServer.gameType.equals(gameType) && potentialServer.state == ServerState.PLAYGROUND && potentialServer.getPlayers().size() < 4) {
				server = potentialServer;
			}
		}
		
		if (server == null) {
			player.sendMessage(ChatColor.RED + "There are currently no servers available for this gamemode, please try again later.");
			return;
		}
		
		player.teleport(server.getPlayground().getSpawnLocation());
		
		String[] playgroundMessage = {
				ChatColor.GREEN + "Welcome to the playground of " + 
				ChatColor.GOLD + "" + ChatColor.BOLD + gameType +
				ChatColor.GREEN + ".",
				ChatColor.GREEN + "You get a couple of blocks to practice your skills until the game starts.",
				ChatColor.GREEN + "You can at any time use " +
				ChatColor.GOLD + "/hub" +
				ChatColor.GREEN + " to return to the lobby."
		};
		player.sendMessage(playgroundMessage);
		
		player.getInventory().clear();

		ItemStack axe = new ItemStack(Material.DIAMOND_AXE);
		ItemMeta meta = axe.getItemMeta();
		meta.setUnbreakable(true);
		axe.setItemMeta(meta);
		
		player.getInventory().addItem(axe);
		player.getInventory().addItem(new ItemStack(Material.OAK_PLANKS, 64));
		
		server.addPlayer(player);
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		
		if (!(sender instanceof Player)) return false;
		Player player = (Player)sender;
		
		if (label.equalsIgnoreCase("hub")) {
			player.teleport(wm.getMVWorld("Hub").getCBWorld().getSpawnLocation());
			PlayerStatsManager.onHubEnter(player);
			
			if (ServerList.getByPlayer(player) != null) {
				ServerList.getByPlayer(player).removePlayer(player);
			}
			
			return true;
		}
		
		return false;
	}
}
