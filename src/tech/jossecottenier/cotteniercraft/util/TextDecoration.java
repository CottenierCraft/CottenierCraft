package tech.jossecottenier.cotteniercraft.util;

import org.bukkit.Material;

import net.md_5.bungee.api.ChatColor;

public class TextDecoration {
	public static String displayCurrency(Material currency) {
		String currencyString = "";
		
		switch (currency) {
			case IRON_INGOT:
				currencyString = ChatColor.WHITE + "Iron";
				break;
			case GOLD_INGOT:
				currencyString = ChatColor.YELLOW + "Gold";
				break;
			case DIAMOND:
				currencyString = ChatColor.AQUA + "Diamond";
				break;
			default:
				break;
		}
		
		return currencyString;
	}
}
