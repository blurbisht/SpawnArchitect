package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class JumpPadCommand implements CommandExecutor {
    private final SpawnArchitect plugin;
    public JumpPadCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if(!(sender instanceof Player)){ sender.sendMessage("Players only"); return true; }
        Player p=(Player)sender;
        if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
        if(args.length==0){
            p.sendMessage(ChatColor.YELLOW+"/jumppad add - add pad at your feet (use SLIME_BLOCK)");
            p.sendMessage(ChatColor.YELLOW+"/jumppad remove - remove pad at feet");
            p.sendMessage(ChatColor.YELLOW+"/jumppad list - list pads");
            p.sendMessage(ChatColor.GRAY+"Stand on SLIME_BLOCK or HEAVY_WEIGHTED_PRESSURE_PLATE");
            return true;
        }
        if(args[0].equalsIgnoreCase("add")){
            Block b=p.getLocation().subtract(0,1,0).getBlock();
            if(b.getType()!=Material.SLIME_BLOCK && b.getType()!=Material.HEAVY_WEIGHTED_PRESSURE_PLATE && b.getType()!=Material.LIGHT_WEIGHTED_PRESSURE_PLATE){
                b.setType(Material.SLIME_BLOCK);
            }
            plugin.getJumpPadListener().addPad(b.getLocation());
            p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"JumpPad added at "+b.getX()+","+b.getY()+","+b.getZ()+" (step to launch)");
            p.sendMessage(ChatColor.GRAY+"Power: "+plugin.getConfig().getDouble("jumppad.power",1.2)+" Height: "+plugin.getConfig().getDouble("jumppad.height",1.0)+" (config.yml)");
            return true;
        }
        if(args[0].equalsIgnoreCase("remove")){
            Block b=p.getLocation().subtract(0,1,0).getBlock();
            plugin.getJumpPadListener().removePad(b.getLocation());
            p.sendMessage(ChatColor.GREEN+"JumpPad removed if existed.");
            return true;
        }
        if(args[0].equalsIgnoreCase("list")){
            var pads=plugin.getJumpPadListener().getPads();
            if(pads.isEmpty()) p.sendMessage(ChatColor.GRAY+"No jump pads.");
            else for(Location l: pads) p.sendMessage(ChatColor.GRAY+"- "+l.getWorld().getName()+" "+l.getBlockX()+","+l.getBlockY()+","+l.getBlockZ());
            return true;
        }
        return false;
    }
}
