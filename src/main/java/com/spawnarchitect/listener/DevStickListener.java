package com.spawnarchitect.listener;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class DevStickListener implements Listener {

    public static ItemStack getStick() {
        ItemStack s = new ItemStack(Material.STICK);
        ItemMeta m = s.getItemMeta();
        if (m != null) {
            m.setDisplayName(ChatColor.GOLD + "Dev Stick");
            m.setLore(Arrays.asList(ChatColor.GRAY + "Left: BlockData", ChatColor.GRAY + "Right: NBT (if any)", ChatColor.DARK_GRAY + "spawnarchitect.dev"));
            s.setItemMeta(m);
        }
        return s;
    }

    public static boolean isStick(ItemStack it) {
        if (it == null || it.getType() != Material.STICK) return false;
        if (!it.hasItemMeta() || !it.getItemMeta().hasDisplayName()) return false;
        return ChatColor.stripColor(it.getItemMeta().getDisplayName()).equals("Dev Stick");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if (!isStick(p.getInventory().getItemInMainHand())) return;
        if (e.getClickedBlock() == null) return;
        Block b = e.getClickedBlock();
        e.setCancelled(true);
        if (e.getAction() == Action.LEFT_CLICK_BLOCK) {
            p.sendMessage(ChatColor.GOLD + "Block: " + b.getType() + ChatColor.GRAY + " @ " + b.getX() + "," + b.getY() + "," + b.getZ());
            p.sendMessage(ChatColor.GRAY + "Data: " + b.getBlockData().getAsString());
            p.sendMessage(ChatColor.GRAY + "Light: " + b.getLightLevel() + " Biome: " + b.getBiome());
        } else if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            try {
                // Try to show tile entity NBT via Paper's block state
                if (b.getState() != null) {
                    p.sendMessage(ChatColor.GOLD + "State: " + b.getState().getClass().getSimpleName());
                    p.sendMessage(ChatColor.GRAY + "" + b.getState());
                }
            } catch (Exception ex) { p.sendMessage(ChatColor.RED + "NBT error: " + ex.getMessage()); }
        }
    }
}
