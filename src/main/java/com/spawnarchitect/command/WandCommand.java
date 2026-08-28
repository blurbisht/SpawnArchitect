package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.listener.WandListener;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WandCommand implements CommandExecutor {
    private final SpawnArchitect plugin;
    public WandCommand(SpawnArchitect plugin){ this.plugin=plugin; }
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if(!(sender instanceof Player)){ sender.sendMessage("Players only"); return true; }
        Player p=(Player)sender;
        if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
        p.getInventory().addItem(WandListener.getWand());
        p.sendMessage(plugin.getConfigManager().getPrefix()+ChatColor.GREEN+"Given Selector Wand (Golden Axe). Left=Pos1 Right=Pos2");
        p.sendMessage(ChatColor.GRAY+"Then use /spawnsave <name> to save or /spawnportal add <dest>");
        return true;
    }
}
