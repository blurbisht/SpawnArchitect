package com.spawnarchitect.gui;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.manager.BackupManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.*;

public class HistoryGUI implements Listener {

    private final SpawnArchitect plugin;
    public HistoryGUI(SpawnArchitect plugin){ this.plugin=plugin; }

    public void open(org.bukkit.entity.Player p){
        List<BackupManager.Backup> history = new ArrayList<>(plugin.getBackupManager().getHistory());
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "Build History (" + history.size() + ")");
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm:ss");

        if (history.isEmpty()){
            ItemStack empty = new ItemStack(Material.BARRIER);
            ItemMeta m = empty.getItemMeta(); m.setDisplayName(ChatColor.RED+"No history"); m.setLore(Arrays.asList(ChatColor.GRAY+"Build something with /spawns first")); empty.setItemMeta(m);
            inv.setItem(13, empty);
        } else {
            int slot=10;
            int idx=1;
            for (BackupManager.Backup b : history){
                if(slot>16) break;
                Material mat = Material.CHEST;
                switch(b.template.toLowerCase()){
                    case "kingdom": mat=Material.GOLD_BLOCK; break;
                    case "modern": mat=Material.QUARTZ_BLOCK; break;
                    case "void": mat=Material.END_STONE; break;
                    case "sky": mat=Material.WHITE_CONCRETE; break;
                    default: mat=Material.CHEST; break;
                }
                ItemStack it = new ItemStack(mat);
                ItemMeta m = it.getItemMeta();
                m.setDisplayName(ChatColor.GOLD+"#"+idx+" "+b.template + ChatColor.GRAY+" ("+b.size+"x"+b.size+")");
                List<String> lore = new ArrayList<>();
                lore.add(ChatColor.GRAY+"World: "+b.world+" "+b.cx+","+b.cy+","+b.cz);
                lore.add(ChatColor.GRAY+"Blocks: "+b.blocks.size());
                lore.add(ChatColor.GRAY+"Time: "+sdf.format(new Date(b.time)));
                lore.add("");
                lore.add(ChatColor.YELLOW+"Left-Click: Preview ghost");
                lore.add(ChatColor.GREEN+"Right-Click: Undo this (restore)");
                lore.add(ChatColor.RED+"Shift+Click: Delete history");
                m.setLore(lore);
                it.setItemMeta(m);
                inv.setItem(slot++, it);
                idx++;
                if(slot==12) slot=13; // skip center?
                if(slot==15) slot=16;
            }
        }
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta bm=back.getItemMeta(); bm.setDisplayName(ChatColor.GRAY+"Back to /spawns"); back.setItemMeta(bm);
        inv.setItem(22, back);
        ItemStack clear = new ItemStack(Material.TNT);
        ItemMeta cm=clear.getItemMeta(); cm.setDisplayName(ChatColor.RED+"Clear History"); clear.setItemMeta(cm);
        inv.setItem(26, clear);
        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof org.bukkit.entity.Player)) return;
        org.bukkit.entity.Player p=(org.bukkit.entity.Player)e.getWhoClicked();
        String title=e.getView().getTitle();
        if(!title.startsWith(ChatColor.DARK_GRAY+"Build History")) return;
        e.setCancelled(true);
        if(e.getCurrentItem()==null || e.getCurrentItem().getType()==Material.AIR) return;
        Material type=e.getCurrentItem().getType();
        if(type==Material.ARROW){ p.closeInventory(); new SpawnGUI(plugin).openMain(p); return; }
        if(type==Material.TNT){ // clear
            plugin.getBackupManager().getHistory().clear();
            p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"History cleared.");
            p.closeInventory();
            return;
        }
        if(type==Material.BARRIER) return;
        // Get history again
        Deque<BackupManager.Backup> deque=plugin.getBackupManager().getHistory();
        List<BackupManager.Backup> list=new ArrayList<>(deque);
        int slot=e.getSlot();
        // Map slot to index
        int idx=-1;
        if(slot==10) idx=0; else if(slot==11) idx=1; else if(slot==13) idx=2; else if(slot==14) idx=3; else if(slot==16) idx=4;
        if(idx<0 || idx>=list.size()) return;
        BackupManager.Backup b=list.get(idx);
        if(e.isShiftClick()){
            deque.remove(b);
            p.sendMessage(ChatColor.YELLOW+"Removed history #"+(idx+1));
            open(p);
        } else if(e.isRightClick()){
            boolean ok=plugin.getBackupManager().undoLast(); // For simplicity undo last, not specific idx: we pop until idx
            // If we want specific, we need to remove and restore that backup only
            // For now, if idx==0, undoLast covers it. Otherwise we need to handle
            if(idx!=0){
                // Remove until idx and restore idx
                // Clear deque and restore that one? Simplified: just restore that backup manually
                // We will directly restore that backup's blocks
                try{
                    // Clear current built area then restore this backup
                    org.bukkit.World w=org.bukkit.Bukkit.getWorld(b.world);
                    if(w!=null){
                        int minY=Math.max(w.getMinHeight(), b.cy-5), maxY=Math.min(w.getMaxHeight()-1, b.cy+30);
                        int r=b.size/2;
                        for(int x=b.cx-r;x<=b.cx+r;x++) for(int z=b.cz-r;z<=b.cz+r;z++) for(int y=minY;y<=maxY;y++) w.getBlockAt(x,y,z).setType(Material.AIR,false);
                        for(BackupManager.BlockSnapshot s: b.blocks) w.getBlockAt(s.x,s.y,s.z).setBlockData(s.data,false);
                        p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"Restored #"+(idx+1)+" "+b.template);
                        deque.remove(b);
                    }
                }catch(Exception ex){ p.sendMessage(ChatColor.RED+"Restore failed: "+ex.getMessage()); }
            } else {
                p.sendMessage(plugin.getConfigManager().getPrefix()+(ok?ChatColor.GREEN+"Undone #1":ChatColor.RED+"Nothing to undo"));
            }
            p.closeInventory();
        } else {
            // Preview ghost
            p.closeInventory();
            // Use preview manager to show ghost of that backup size
            p.sendMessage(ChatColor.YELLOW+"Preview: "+b.template+" at "+b.cx+","+b.cy+","+b.cz+" size "+b.size);
            // Could show particles
            org.bukkit.Location center=new org.bukkit.Location(org.bukkit.Bukkit.getWorld(b.world), b.cx, b.cy, b.cz);
            // Spawn particles outline
            for(int i=0;i<20;i++) p.spawnParticle(org.bukkit.Particle.END_ROD, center.clone().add((Math.random()-0.5)*b.size,1,(Math.random()-0.5)*b.size),1,0,0,0,0);
        }
    }

    // Dummy wrapper to avoid import conflict
    private static class PlayerWrapper {}
}
