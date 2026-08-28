package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;

public class WoofCommand implements CommandExecutor {
    private final SpawnArchitect plugin;
    public WoofCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        String prefix = plugin.getConfigManager().getPrefix();
        if(!(sender instanceof Player)){
            sender.sendMessage("Woof woof! (players only)");
            return true;
        }
        Player p=(Player)sender;
        Location loc=p.getLocation();
        p.sendMessage(prefix + ChatColor.GOLD + "Woof woof! 🐶 " + ChatColor.GRAY + "SpawnArchitect barks back!");
        p.playSound(loc, Sound.ENTITY_WOLF_AMBIENT, 1, 1.2f);
        try { p.playSound(loc, Sound.valueOf("ENTITY_WOLF_BARK"), 1, 1f); } catch (Exception e) { p.playSound(loc, Sound.ENTITY_WOLF_HOWL, 1, 1f); }
        p.sendTitle(ChatColor.GOLD + "Woof!", ChatColor.GRAY + "100 spawns ready to build!", 10, 40, 10);
        try {
            Wolf wolf = (Wolf) p.getWorld().spawnEntity(loc.clone().add(1,0,1), EntityType.WOLF);
            wolf.setOwner(p);
            wolf.setTamed(true);
            wolf.setCollarColor(org.bukkit.DyeColor.PINK);
            wolf.setCustomName(ChatColor.LIGHT_PURPLE + p.getName() + "'s Architect Puppy 🐾");
            wolf.setCustomNameVisible(true);
            wolf.setAdult();
            // Despawn after 30 sec
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if(wolf.isValid()) wolf.remove();
            }, 20*30);
            p.spawnParticle(org.bukkit.Particle.HEART, wolf.getLocation().clone().add(0,1,0), 5, 0.3,0.3,0.3,0);
        } catch (Exception e){
            p.spawnParticle(org.bukkit.Particle.CLOUD, loc, 20, 1,1,1,0.1);
        }
        if(args.length>0 && args[0].equalsIgnoreCase("woof")){
            p.sendMessage(ChatColor.AQUA + "Woof woof woof! 🐶🐶🐶 Triple woof combo!");
            p.playSound(loc, Sound.ENTITY_WOLF_HOWL, 1, 1f);
        }
        return true;
    }
}
