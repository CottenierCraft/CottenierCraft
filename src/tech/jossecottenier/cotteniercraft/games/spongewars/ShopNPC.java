package tech.jossecottenier.cotteniercraft.games.spongewars;

import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_16_R1.CraftWorld;
import org.bukkit.entity.LivingEntity;

import net.md_5.bungee.api.ChatColor;
import net.minecraft.server.v1_16_R1.ChatComponentText;
import net.minecraft.server.v1_16_R1.EntityPiglin;
import net.minecraft.server.v1_16_R1.EntityTypes;

public class ShopNPC extends EntityPiglin {
	private final Location location;
	public ShopNPC(Location location) {
		super(EntityTypes.PIGLIN, ((CraftWorld)location.getWorld()).getHandle());
		this.location = location;
		
		this.setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
		this.setCustomName(new ChatComponentText(ChatColor.GOLD + "" + ChatColor.BOLD + "Shop"));
		this.setCustomNameVisible(true);
		this.setSilent(true);
		this.setNoAI(true);
		((LivingEntity)this.getBukkitEntity()).setRemoveWhenFarAway(false);
	}
	
	@Override
	public String toString() {
		return "ShopNPC{location=" + this.location + "}";
	}
}
