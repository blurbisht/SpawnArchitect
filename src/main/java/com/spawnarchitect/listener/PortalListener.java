package com.spawnarchitect.listener;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PortalListener implements Listener {

    private final SpawnArchitect plugin;
    private final Map<Location, Portal> portals = new ConcurrentHashMap<>();
    private final File file;
    private final Map<UUID, Long> cooldown = new ConcurrentHashMap<>();

    public static class Portal {
        public Location pos1, pos2;
        public String destination;
        public String type;
        // Cached bounds for fast check
        int minX, maxX, minY, maxY, minZ, maxZ;
        String worldName;
        void cache() {
            minX=Math.min(pos1.getBlockX(),pos2.getBlockX()); maxX=Math.max(pos1.getBlockX(),pos2.getBlockX());
            minY=Math.min(pos1.getBlockY(),pos2.getBlockY()); maxY=Math.max(pos1.getBlockY(),pos2.getBlockY());
            minZ=Math.min(pos1.getBlockZ(),pos2.getBlockZ()); maxZ=Math.max(pos1.getBlockZ(),pos2.getBlockZ());
            worldName=pos1.getWorld().getName();
        }
        boolean contains(Location loc) {
            if (!loc.getWorld().getName().equals(worldName)) return false;
            int x=loc.getBlockX(), y=loc.getBlockY(), z=loc.getBlockZ();
            return x>=minX&&x<=maxX&&y>=minY&&y<=maxY&&z>=minZ&&z<=maxZ;
        }
    }

    public PortalListener(SpawnArchitect plugin){
        this.plugin=plugin;
        this.file=new File(plugin.getDataFolder(),"portals.yml");
        load();
    }

    private void load(){
        if(!file.exists()) return;
        try {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            for(String key: cfg.getKeys(false)){
                try{
                    Portal p=new Portal();
                    p.destination=cfg.getString(key+".destination");
                    p.type=cfg.getString(key+".type","WARP");
                    String w=cfg.getString(key+".world");
                    World world=Bukkit.getWorld(w);
                    if(world==null) continue;
                    p.pos1=new Location(world,cfg.getInt(key+".x1"),cfg.getInt(key+".y1"),cfg.getInt(key+".z1"));
                    p.pos2=new Location(world,cfg.getInt(key+".x2"),cfg.getInt(key+".y2"),cfg.getInt(key+".z2"));
                    p.cache();
                    Location center=new Location(world,(p.pos1.getBlockX()+p.pos2.getBlockX())/2.0, (p.pos1.getBlockY()+p.pos2.getBlockY())/2.0, (p.pos1.getBlockZ()+p.pos2.getBlockZ())/2.0);
                    portals.put(center,p);
                }catch(Exception e){ plugin.getLogger().warning("Failed to load portal "+key+": "+e.getMessage()); }
            }
        } catch (Exception e) { plugin.getLogger().warning("portals.yml load failed: "+e.getMessage()); }
    }
    private void save(){
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                YamlConfiguration cfg=new YamlConfiguration();
                int i=0;
                for(Portal p: portals.values()){
                    String k="portal"+(i++);
                    cfg.set(k+".destination", p.destination);
                    cfg.set(k+".type", p.type);
                    cfg.set(k+".world", p.pos1.getWorld().getName());
                    cfg.set(k+".x1", p.pos1.getBlockX()); cfg.set(k+".y1", p.pos1.getBlockY()); cfg.set(k+".z1", p.pos1.getBlockZ());
                    cfg.set(k+".x2", p.pos2.getBlockX()); cfg.set(k+".y2", p.pos2.getBlockY()); cfg.set(k+".z2", p.pos2.getBlockZ());
                }
                cfg.save(file);
            } catch(Exception e){ plugin.getLogger().warning("Failed to save portals: "+e.getMessage()); }
        });
    }

    public void addPortal(Location pos1, Location pos2, String dest, String type){
        if (pos1 == null || pos2 == null || !pos1.getWorld().equals(pos2.getWorld())) return;
        Portal p=new Portal(); p.pos1=pos1; p.pos2=pos2; p.destination=dest; p.type=type != null ? type : "WARP"; p.cache();
        Location center=new Location(pos1.getWorld(),(pos1.getBlockX()+pos2.getBlockX())/2.0,(pos1.getBlockY()+pos2.getBlockY())/2.0,(pos1.getBlockZ()+pos2.getBlockZ())/2.0);
        portals.put(center,p); save();
    }
    public Collection<Portal> getPortals(){ return Collections.unmodifiableCollection(portals.values()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e){
        // Throttle: only on block change
        if (e.getFrom().getBlockX()==e.getTo().getBlockX() && e.getFrom().getBlockY()==e.getTo().getBlockY() && e.getFrom().getBlockZ()==e.getTo().getBlockZ()) return;
        Player p=e.getPlayer();
        // Per-player cooldown 1 sec
        long now=System.currentTimeMillis();
        Long last=cooldown.get(p.getUniqueId());
        if (last != null && now - last < 1000) return;
        Location loc=p.getLocation();
        if (loc.getWorld() == null) return;
        for(Portal portal: portals.values()){
            if(!portal.contains(loc)) continue;
            cooldown.put(p.getUniqueId(), now);
            handleTeleport(p, portal);
            break;
        }
    }

    private void handleTeleport(Player p, Portal portal){
        try {
            if(portal.type.equalsIgnoreCase("SERVER")){
                java.io.ByteArrayOutputStream b=new java.io.ByteArrayOutputStream();
                java.io.DataOutputStream out=new java.io.DataOutputStream(b);
                out.writeUTF("Connect"); out.writeUTF(portal.destination);
                p.sendPluginMessage(plugin, "BungeeCord", b.toByteArray());
                p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "Connecting to " + portal.destination + "...");
            } else if(portal.type.equalsIgnoreCase("WORLD")){
                World w=Bukkit.getWorld(portal.destination);
                if(w!=null){ p.teleport(w.getSpawnLocation()); p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "Teleported to world " + w.getName()); }
                else p.sendMessage(ChatColor.RED+"World "+portal.destination+" not found");
            } else {
                Location dest=null;
                try { dest=plugin.getSpawnManager().getSpawn(Bukkit.getWorld(portal.destination)); } catch (Exception ignored) {}
                if(dest==null) dest=plugin.getSpawnManager().getSpawn();
                if(dest!=null) p.teleport(dest);
            }
        } catch (Exception ex) {
            p.sendMessage(ChatColor.RED+"Portal error: "+ex.getMessage());
            if (plugin.getConfig().getBoolean("debug", false)) ex.printStackTrace();
        }
    }
}
