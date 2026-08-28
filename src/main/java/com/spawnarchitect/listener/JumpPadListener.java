package com.spawnarchitect.listener;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class JumpPadListener implements Listener {

    private final SpawnArchitect plugin;
    private final Set<Location> pads = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Map<UUID, Long> cooldown = new ConcurrentHashMap<>();
    private final File file;

    public JumpPadListener(SpawnArchitect plugin){
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "jumppads.yml");
        load();
    }

    private void load(){
        if (!file.exists()) return;
        try {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            for (String key : cfg.getKeys(false)) {
                String world = cfg.getString(key+".world");
                if (world == null) continue;
                World w = Bukkit.getWorld(world);
                if (w==null) continue;
                int x=cfg.getInt(key+".x"), y=cfg.getInt(key+".y"), z=cfg.getInt(key+".z");
                pads.add(new Location(w,x,y,z));
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load jumppads.yml: "+e.getMessage());
        }
    }
    private void save(){
        // Async IO
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                YamlConfiguration cfg = new YamlConfiguration();
                int i=0;
                for (Location l: pads){ String k="pad"+(i++); cfg.set(k+".world", l.getWorld().getName()); cfg.set(k+".x", l.getBlockX()); cfg.set(k+".y", l.getBlockY()); cfg.set(k+".z", l.getBlockZ()); }
                cfg.save(file);
            } catch(Exception e){ plugin.getLogger().warning("Failed to save jumppads: "+e.getMessage()); }
        });
    }

    public void addPad(Location loc){
        if (loc == null || loc.getWorld() == null) return;
        pads.add(new Location(loc.getWorld(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()));
        save();
    }
    public void removePad(Location loc){
        if (loc == null || loc.getWorld() == null) return;
        pads.removeIf(p-> p.getBlockX()==loc.getBlockX()&&p.getBlockY()==loc.getBlockY()&&p.getBlockZ()==loc.getBlockZ()&&p.getWorld().equals(loc.getWorld()));
        save();
    }
    public Set<Location> getPads(){ return Collections.unmodifiableSet(pads); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e){
        // Throttle: only if block changed (not head movement)
        if (e.getFrom().getBlockX() == e.getTo().getBlockX() && e.getFrom().getBlockY() == e.getTo().getBlockY() && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) return;
        Player p = e.getPlayer();
        // Cooldown 500ms per player
        long now = System.currentTimeMillis();
        Long last = cooldown.get(p.getUniqueId());
        if (last != null && now - last < 500) return;

        Location ploc = p.getLocation();
        if (ploc.getWorld() == null) return;
        Block under;
        try { under = ploc.subtract(0,1,0).getBlock(); } catch (Exception ex) { return; }
        Location bl = new Location(under.getWorld(), under.getX(), under.getY(), under.getZ());
        if (!pads.contains(bl)) return;
        // Material check
        Material t = under.getType();
        if (t != Material.SLIME_BLOCK && t != Material.LIGHT_WEIGHTED_PRESSURE_PLATE && t != Material.HEAVY_WEIGHTED_PRESSURE_PLATE && t != Material.STONE_PRESSURE_PLATE) return;

        double power = plugin.getConfig().getDouble("jumppad.power", 1.2);
        double height = plugin.getConfig().getDouble("jumppad.height", 1.0);
        // Clamp to prevent grief
        power = Math.max(0.2, Math.min(3.0, power));
        height = Math.max(0.2, Math.min(2.0, height));

        Vector v = p.getLocation().getDirection().multiply(power);
        v.setY(height);
        // Ensure vertical
        if (v.lengthSquared() < 0.01) v.setY(height);

        p.setVelocity(v);
        cooldown.put(p.getUniqueId(), now);
        try {
            p.playSound(p.getLocation(), Sound.ENTITY_SLIME_JUMP, 1, 1.5f);
            p.playSound(p.getLocation(), Sound.BLOCK_SLIME_BLOCK_FALL, 1, 1.2f);
            p.spawnParticle(Particle.CLOUD, p.getLocation(), 15, 0.5,0.1,0.5, 0.1);
            p.spawnParticle(Particle.FIREWORKS_SPARK, p.getLocation().clone().add(0,0.5,0), 10, 0.2,0.2,0.2, 0.05);
            p.sendTitle("", ChatColor.AQUA + "Wheee!", 0, 20, 10);
        } catch (Exception ignored) {}
    }
}
