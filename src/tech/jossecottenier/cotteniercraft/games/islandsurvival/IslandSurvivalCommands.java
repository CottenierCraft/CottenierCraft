package tech.jossecottenier.cotteniercraft.games.islandsurvival;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;


import net.md_5.bungee.api.ChatColor;
import tech.jossecottenier.cotteniercraft.util.TextDecoration;

public class IslandSurvivalCommands implements CommandExecutor {
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!(sender instanceof Player)) return false;
		final Player player = (Player)sender;
		
		if (label.equalsIgnoreCase("dimension")) {
			if (args.length < 1) {
				return false;
			}
			
			final Dimension[] dimensions = Dimension.values();
			Dimension dimension;
			
			System.out.println(String.join("_", args).toUpperCase());
			
			try {
				dimension = Dimension.valueOf(String.join("_", args).toUpperCase());
			} catch (IllegalArgumentException exception) {
				String worldsString = "";
				
				for (int i = 0; i < dimensions.length; i++) {
					worldsString += ChatColor.GOLD + TextDecoration.displayEnumConstant(dimensions[i].name());
					
					if (i != dimensions.length - 1) {
						worldsString += ChatColor.RED + ", ";
					}
				}
				
				player.sendMessage(ChatColor.RED + "Invalid world, worlds are: " + worldsString);
				return false;
			}
			
			player.sendMessage(ChatColor.GREEN + "Teleporting...");
			player.teleport(IslandSurvival.getDimension(dimension).getSpawnLocation());
			
			return true;
		} else if (label.equalsIgnoreCase("dimensionwarper")) {
			if (player.getInventory().firstEmpty() == -1) {
				player.getWorld().dropItem(player.getLocation(), IslandSurvival.getDimensionWarper());
				return true;
			}
			
			player.getInventory().addItem(IslandSurvival.getDimensionWarper());
			return true;
		}
		
		return false;
	}
}
