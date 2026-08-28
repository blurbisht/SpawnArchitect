package com.spawnarchitect.command;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.util.SafeSpawnUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LobbyHubCommand implements CommandExecutor {

    private final SpawnArchitect plugin;
    private final Map<UUID, Long> cooldown = new HashMap<>();

    public LobbyHubCommand(SpawnArchitect plugin){ this.plugin=plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        String prefix=plugin.getConfigManager().getPrefix();
        String name=cmd.getName().toLowerCase();

        // SET commands
        if(name.equals("setlobby") || name.equals("sethub")){
            if(!(sender instanceof Player)){ sender.sendMessage(plugin.getConfigManager().getMessage("player-only")); return true; }
            Player p=(Player)sender;
            if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }
            Location loc=p.getLocation();
            if(name.equals("setlobby")) plugin.getSpawnManager().setLobby(loc);
            else plugin.getSpawnManager().setHub(loc);
            Map<String,String> ph=new HashMap<>();
            ph.put("world", loc.getWorld().getName()); ph.put("x", String.valueOf(loc.getBlockX())); ph.put("y", String.valueOf(loc.getBlockY())); ph.put("z", String.valueOf(loc.getBlockZ()));
            // reuse spawn-set message
            String msg=plugin.getConfigManager().getMessage("spawn-set", ph).replace("Spawn", name.equals("setlobby")? "Lobby" : "Hub");
            p.sendMessage(prefix+msg);
            p.sendMessage(prefix+ChatColor.GRAY+"Safe: "+ SafeSpawnUtil.getSafe(loc));
            return true;
        }

        // TELEPORT commands: /lobby, /hub, /spawn (handled elsewhere but also here)
        if(!(sender instanceof Player)){ sender.sendMessage(plugin.getConfigManager().getMessage("player-only")); return true; }
        Player p=(Player)sender;
        if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(plugin.getConfigManager().getMessage("no-permission")); return true; }

        int cd=plugin.getConfig().getInt("spawn.cooldown",3);
        long now=System.currentTimeMillis();
        if(cooldown.containsKey(p.getUniqueId()) && !p.hasPermission("spawnarchitect.bypass")){
            long left=cooldown.get(p.getUniqueId())+cd*1000L-now;
            if(left>0){ p.sendMessage(prefix+plugin.getConfigManager().getMessage("cooldown", Map.of("time", String.valueOf(left/1000+1)))); return true; }
        }

        Location dest=null;
        if(name.equals("lobby")) dest=plugin.getSpawnManager().getLobby();
        else if(name.equals("hub")) dest=plugin.getSpawnManager().getHub();
        else dest=plugin.getSpawnManager().getSpawn(p.getWorld());

        if(dest==null){ p.sendMessage(prefix+plugin.getConfigManager().getMessage("spawn-not-set")); return true; }
        // safe
        dest=SafeSpawnUtil.getSafe(dest);
        p.teleport(dest);
        cooldown.put(p.getUniqueId(), now);
        String tpMsg=plugin.getConfigManager().getMessage("spawn-teleported");
        if(name.equals("lobby")) tpMsg=ChatColor.GREEN+"Teleported to lobby!";
        if(name.equals("hub")) tpMsg=ChatColor.GREEN+"Teleported to hub!";
        p.sendMessage(prefix+tpMsg);
        try{ p.playSound(p.getLocation(), Sound.valueOf(plugin.getConfig().getString("spawn.sound","ENTITY_ENDERMAN_TELEPORT")),1,1);}catch(Exception ignored){}
        return true;
    }
}
