package tech.jossecottenier.cotteniercraft.util.inventories;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class SavedItem {
	private final ItemStack item;
	
	public SavedItem(ItemStack item) {
		this.item = item;
	}
	
	public static ItemStack fromString(String string) {
		final String[] parameters = string.split(",");
		
		return new ItemStack(Material.valueOf(parameters[0]), Integer.valueOf(parameters[1]));
	}
	
	@Override
	public String toString() {
		return item.getType().name() + "," + item.getAmount();
	}
}
