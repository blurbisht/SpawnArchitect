package com.spawnarchitect.manager;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SelectionManager {

    public static class Selection {
        public volatile Location pos1, pos2;
        public boolean isComplete() {
            if (pos1 == null || pos2 == null) return false;
            if (pos1.getWorld() == null || pos2.getWorld() == null) return false;
            return pos1.getWorld().equals(pos2.getWorld());
        }
        public long volume() {
            if (!isComplete()) return 0;
            try {
                return (long)(Math.abs(pos1.getBlockX()-pos2.getBlockX())+1)*(Math.abs(pos1.getBlockY()-pos2.getBlockY())+1)*(Math.abs(pos1.getBlockZ()-pos2.getBlockZ())+1);
            } catch (Exception e) { return 0; }
        }
        public void clear() { pos1=null; pos2=null; }
    }

    private final Map<UUID, Selection> selections = new ConcurrentHashMap<>();

    public Selection get(Player p) {
        if (p == null) throw new IllegalArgumentException("Player is null");
        return selections.computeIfAbsent(p.getUniqueId(), k -> new Selection());
    }
    public void setPos1(Player p, Location loc) {
        if (p == null || loc == null || loc.getWorld() == null) return;
        get(p).pos1 = loc.clone();
    }
    public void setPos2(Player p, Location loc) {
        if (p == null || loc == null || loc.getWorld() == null) return;
        get(p).pos2 = loc.clone();
    }
    public void clear(Player p) { if (p != null) selections.remove(p.getUniqueId()); }
    public void clearAll() { selections.clear(); }
}
