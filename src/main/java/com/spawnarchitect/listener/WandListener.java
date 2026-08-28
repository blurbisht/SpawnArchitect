package com.spawnarchitect.listener;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.manager.SelectionManager;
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

public class WandListener implements Listener {

    private final SpawnArchitect plugin;
    private final SelectionManager sel;

    public WandListener(SpawnArchitect plugin, SelectionManager sel){ this.plugin=plugin; this.sel=sel; }

    public static ItemStack getWand(){
        ItemStack wand=new ItemStack(Material.GOLDEN_AXE);
        ItemMeta m=wand.getItemMeta();
        m.setDisplayName(ChatColor.GOLD + "SpawnArchitect Wand");
        m.setLore(Arrays.asList(ChatColor.GRAY + "Left-click: Set Pos1", ChatColor.GRAY + "Right-click: Set Pos2", ChatColor.DARK_GRAY + "spawnarchitect.wand"));
        wand.setItemMeta(m);
        return wand;
    }

    public static boolean isWand(ItemStack item){
        if(item==null||item.getType()!=Material.GOLDEN_AXE) return false;
        if(!item.hasItemMeta()||!item.getItemMeta().hasDisplayName()) return false;
        return ChatColor.stripColor(item.getItemMeta().getDisplayName()).equals("SpawnArchitect Wand");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e){
        Player p=e.getPlayer();
        if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")) return;
        if(!isWand(p.getInventory().getItemInMainHand())) return;
        if(e.getClickedBlock()==null) return;
        Block b=e.getClickedBlock();
        e.setCancelled(true);
        if(e.getAction()==Action.LEFT_CLICK_BLOCK){
            sel.setPos1(p,b.getLocation());
            p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "Pos1 set to " + b.getX()+","+b.getY()+","+b.getZ() + ChatColor.GRAY + " ("+sel.get(p).volume()+" blocks)");
        } else if(e.getAction()==Action.RIGHT_CLICK_BLOCK){
            sel.setPos2(p,b.getLocation());
            p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "Pos2 set to " + b.getX()+","+b.getY()+","+b.getZ() + ChatColor.GRAY + " ("+sel.get(p).volume()+" blocks)");
            long vol=sel.get(p).volume();
            if(vol>500000) p.sendMessage(ChatColor.RED+"Selection too large for save (max 500k)!");
        }
    }
}
