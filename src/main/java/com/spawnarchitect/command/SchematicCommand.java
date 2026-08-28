package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.manager.SelectionManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SchematicCommand implements CommandExecutor {

    private final SpawnArchitect plugin;
    public SchematicCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if(!(sender instanceof Player)){ sender.sendMessage("Players only"); return true; }
        Player p=(Player)sender;
        if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }

        if(args.length==0){
            p.sendMessage(ChatColor.YELLOW+"/spawnsave <name> - save wand selection");
            p.sendMessage(ChatColor.YELLOW+"/spawnsave list - list schematics");
            p.sendMessage(ChatColor.YELLOW+"/spawnsave paste <name> [rotate:0|90|180|270] [mirrorX] [mirrorZ]");
            p.sendMessage(ChatColor.GRAY+"Folder: plugins/SpawnArchitect/schematics/");
            return true;
        }
        if(args[0].equalsIgnoreCase("list")){
            var list=plugin.getSchematicManager().list();
            p.sendMessage(ChatColor.GOLD+"Schematics: "+(list.isEmpty()?ChatColor.GRAY+"none":String.join(", ", list)));
            return true;
        }
        if(args[0].equalsIgnoreCase("paste") && args.length>=2){
            String name=args[1];
            int rot=0; boolean mx=false,mz=false;
            for(String a: args) {
                if(a.startsWith("rotate:")) try{rot=Integer.parseInt(a.split(":")[1]);}catch(Exception ignored){}
                if(a.equalsIgnoreCase("mirrorX")) mx=true;
                if(a.equalsIgnoreCase("mirrorZ")) mz=true;
            }
            try{
                plugin.getSchematicManager().paste(name, p.getLocation(), rot, mx, mz);
                p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"Pasted schematic "+name+" rot="+rot+(mx?" mirrorX":"")+(mz?" mirrorZ":""));
            }catch(Exception e){ p.sendMessage(ChatColor.RED+e.getMessage()); }
            return true;
        }
        String name=args[0];
        SelectionManager.Selection sel=plugin.getSelectionManager().get(p);
        if(!sel.isComplete()){ p.sendMessage(ChatColor.RED+"Select area first! /spawnwand then left/right click blocks."); return true; }
        try{
            plugin.getSchematicManager().save(name, sel.pos1, sel.pos2);
            p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"Saved schematic '"+name+"' ("+sel.volume()+" blocks) to schematics/"+name+".yml");
            p.sendMessage(ChatColor.GRAY+"Paste with /spawnsave paste "+name+" [rotate:90]");
        }catch(Exception e){ p.sendMessage(ChatColor.RED+"Save failed: "+e.getMessage()); }
        return true;
    }
}
