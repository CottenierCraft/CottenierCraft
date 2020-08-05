package tech.jossecottenier.cotteniercraft.util.inventories;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import tech.jossecottenier.cotteniercraft.games.islandsurvival.items.CustomItems;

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
		final String displayName = parameters[3];
		final String enchantmentsString = parameters[4];
		
		// Custom item if it is one, null if not
		ItemStack item = CustomItems.getItemByName(displayName);
		
		// If not a custom item (and thus null), assign the correct ItemStack
		if (item == null) {
			item = new ItemStack(material, amount);
		}
		
		final ItemMeta meta = item.getItemMeta();
		
		((Damageable)meta).setDamage(durability);
		if (!displayName.equals(" ")) {
			meta.setDisplayName(displayName);
		}
		
		item.setItemMeta(meta);
		
		// If no enchantments are applied, the enchantment string will be a single space
		if (!enchantmentsString.equals(" ")) {
			final String[] enchantmentStrings = enchantmentsString.split("-");
			final Map<Enchantment, Integer> enchantments = new HashMap<>();
			
			for (String keyAndLevel : enchantmentStrings) {
				final NamespacedKey key = NamespacedKey.minecraft(keyAndLevel.split(":")[0]);
				final int level = Integer.valueOf(keyAndLevel.split(":")[1]);
				
				enchantments.put(Enchantment.getByKey(key), level);
			}
			
			item.addEnchantments(enchantments);
		}
		
		return item;
	}
	
	@Override
	public String toString() {
		final ItemMeta meta = item.getItemMeta();
		
		final String name = item.getType().name();
		final int amount = item.getAmount();
		final int durability = ((Damageable)meta).getDamage();
		final String displayName = meta.getDisplayName().equals("") ? " " : meta.getDisplayName();
		final Map<Enchantment, Integer> enchantments = item.getEnchantments();
		String enchantmentString = "";
		
		for (Enchantment enchantment : enchantments.keySet()) {
			enchantmentString += "-" + enchantment.getKey().getKey() + ":" + enchantments.get(enchantment);
		}
		
		// Removing beginning minus
		if (!enchantmentString.equals("")) {
			enchantmentString = enchantmentString.substring(1);
		} else {
			enchantmentString = " ";
		}
	
		return name + "," + amount + "," + durability + "," + displayName + "," + enchantmentString;
	}
}
