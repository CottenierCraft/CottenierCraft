package tech.jossecottenier.cotteniercraft.util.npc;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class NPCCommands implements CommandExecutor {
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		final Player player = (Player)sender;
		
		if (args[0].equals("removeall")) {
			NPCList.removeNpcs();
			return true;
		}
		
		if (args[0].equals("add")) {
			NPCList.addNpc(new NPC(player.getLocation(), args[1], args[2], args[3]));
		}
		
		return true;
	}
}
