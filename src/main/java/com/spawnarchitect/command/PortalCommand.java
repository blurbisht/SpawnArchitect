package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.manager.SelectionManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PortalCommand implements CommandExecutor {
    private final SpawnArchitect plugin;
    public PortalCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if(!(sender instanceof Player)){ sender.sendMessage("Players only"); return true; }
        Player p=(Player)sender;
        if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
        if(args.length==0){
            p.sendMessage(ChatColor.YELLOW+"/spawnportal add <warp|world|server> <destination> - create portal from wand selection");
            p.sendMessage(ChatColor.YELLOW+"/spawnportal list");
            p.sendMessage(ChatColor.GRAY+"Example: /spawnportal add warp spawn  |  /spawnportal add server lobby2  |  /spawnportal add world world_nether");
            p.sendMessage(ChatColor.GRAY+"Select area with /spawnwand first (pos1/pos2) then add.");
            return true;
        }
        if(args[0].equalsIgnoreCase("list")){
            var portals=plugin.getPortalListener().getPortals();
            if(portals.isEmpty()) p.sendMessage(ChatColor.GRAY+"No portals.");
            else for(var portal: portals) p.sendMessage(ChatColor.GRAY+"- "+portal.type+" -> "+portal.destination+" at "+portal.pos1.getBlockX()+","+portal.pos1.getBlockY()+","+portal.pos1.getBlockZ());
            return true;
        }
        if(args[0].equalsIgnoreCase("add") && args.length>=3){
            String type=args[1]; String dest=args[2];
            SelectionManager.Selection sel=plugin.getSelectionManager().get(p);
            if(!sel.isComplete()){ p.sendMessage(ChatColor.RED+"Select portal area first! /spawnwand left/right click two corners."); return true; }
            plugin.getPortalListener().addPortal(sel.pos1, sel.pos2, dest, type);
            p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"Portal created: "+type+" -> "+dest+" ("+sel.volume()+" blocks)");
            p.sendMessage(ChatColor.GRAY+"Players stepping inside will teleport. Requires BungeeCord for SERVER type.");
            return true;
        }
        return false;
    }
}
