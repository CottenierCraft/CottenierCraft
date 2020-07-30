package tech.jossecottenier.cotteniercraft.util.inventories;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public class SavedItem {
	private final ItemStack item;
	
	public SavedItem(ItemStack item) {
		this.item = item;
	}
	
	public static ItemStack fromString(String string) {
		final String[] parameters = string.split(",");
		final Material material = Material.valueOf(parameters[0]);
		final int amount = Integer.valueOf(parameters[1]);
		final int durability = Integer.valueOf(parameters[2]);
		
		final ItemStack item = new ItemStack(material, amount);
		final ItemMeta meta = item.getItemMeta();
		
		((Damageable)meta).setDamage(durability);
		item.setItemMeta(meta);
		
		return item;
	}
	
	@Override
	public String toString() {
		final String name = item.getType().name();
		final int amount = item.getAmount();
		final int durability = ((Damageable)item.getItemMeta()).getDamage();
	
		return name + "," + amount + "," + durability;
	}
}
