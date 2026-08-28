package com.spawnarchitect.util;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.Random;

public class FunEffects {

    private static final Random R = new Random();
    private static final Particle[] PARTS = {Particle.FLAME, Particle.HEART, Particle.NOTE, Particle.VILLAGER_HAPPY, Particle.CLOUD, Particle.END_ROD, Particle.TOTEM, Particle.WAX_ON};
    private static final Sound[] SOUNDS = {Sound.BLOCK_NOTE_BLOCK_CHIME, Sound.BLOCK_NOTE_BLOCK_PLING, Sound.BLOCK_NOTE_BLOCK_BELL, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, Sound.BLOCK_STONE_PLACE};

    public static void layerEffect(Player p, Location center, int layer, int totalLayers) {
        try {
            World w = center.getWorld();
            if (w == null) return;
            double prog = (double) layer / Math.max(1, totalLayers);
            // Particle per layer
            Particle pa = PARTS[layer % PARTS.length];
            int count = 5 + (int)(prog * 10);
            Location loc = center.clone().add(0, layer, 0);
            p.spawnParticle(pa, loc, count, 3, 0.5, 3, 0.1);
            w.spawnParticle(pa, loc, count, 3, 0.5, 3, 0.1);
            // Sound
            Sound s = SOUNDS[layer % SOUNDS.length];
            float pitch = 0.5f + (float)prog * 1.5f;
            p.playSound(p.getLocation(), s, 0.6f, pitch);
            // Title every 4 layers
            if (layer % 4 == 0) {
                String title = getFunTitle(layer, totalLayers);
                p.sendTitle(title, ChatColor.GRAY + "Building... " + layer + "/" + totalLayers, 0, 20, 10);
            }
        } catch (Exception ignored) {}
    }

    public static void finishEffect(Player p, Location center, String templateName) {
        try {
            World w = center.getWorld();
            // Fireworks
            for (int i=0;i<3;i++) {
                Location loc = center.clone().add(R.nextInt(8)-4, 5+R.nextInt(5), R.nextInt(8)-4);
                Firework fw = w.spawn(loc, Firework.class);
                FireworkMeta meta = fw.getFireworkMeta();
                meta.addEffect(FireworkEffect.builder()
                        .with(FireworkEffect.Type.BURST)
                        .withColor(Color.fromRGB(R.nextInt(255), R.nextInt(255), R.nextInt(255)))
                        .withFade(Color.fromRGB(R.nextInt(255), R.nextInt(255), R.nextInt(255)))
                        .trail(true).flicker(true).build());
                meta.setPower(1);
                fw.setFireworkMeta(meta);
                fw.detonate();
            }
            // Big title
            String[] fun = {"BOOM!", "WOW!", "EPIC!", "YEAH!", "GG!", "AMAZING!"};
            String title = fun[R.nextInt(fun.length)];
            p.sendTitle(ChatColor.GOLD + "" + ChatColor.BOLD + title, ChatColor.GREEN + templateName + " is ready! Woof!", 10, 60, 20);
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1.2f);
            p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1f);
            // Particles rain
            Bukkit.getScheduler().runTaskTimer(SpawnArchitect.getInstance(), task -> {
                if (!p.isOnline()) { task.cancel(); return; }
                p.spawnParticle(Particle.TOTEM, center.clone().add(0,3,0), 30, 6, 3, 6, 0.2);
            }, 0L, 10L);
            Bukkit.getScheduler().runTaskLater(SpawnArchitect.getInstance(), () -> {}, 60L);

            // Woof easter egg
            if (R.nextInt(5)==0) {
                p.sendMessage(ChatColor.GOLD + "Woof woof! 🐶 " + ChatColor.GRAY + "Your spawn barks back!");
                p.playSound(p.getLocation(), Sound.ENTITY_WOLF_AMBIENT, 1, 1.2f);
            }

            // Ambient loop for 30 sec
            Bukkit.getScheduler().runTaskTimer(SpawnArchitect.getInstance(), new org.bukkit.scheduler.BukkitRunnable() {
                int t=0;
                @Override public void run() {
                    if (t++ > 6 || !p.isOnline()) { cancel(); return; }
                    p.spawnParticle(Particle.NOTE, center.clone().add(R.nextInt(6)-3, 2, R.nextInt(6)-3), 5, 0,0,0,1);
                }
            }, 20L, 30L);

        } catch (Exception e) {
            SpawnArchitect.getInstance().getLogger().fine("FunEffects finish failed: "+e.getMessage());
        }
    }

    private static String getFunTitle(int layer, int total) {
        double p = (double)layer/total;
        if (p < 0.2) return ChatColor.AQUA + "Laying foundation...";
        if (p < 0.4) return ChatColor.YELLOW + "Rising up!";
        if (p < 0.6) return ChatColor.GOLD + "Going up! " + (int)(p*100) + "%";
        if (p < 0.8) return ChatColor.LIGHT_PURPLE + "Almost there!";
        return ChatColor.GREEN + "Finishing touches...";
    }

    public static void previewFun(Player p, Location center) {
        try {
            p.spawnParticle(Particle.END_ROD, center, 20, 4, 2, 4, 0.05);
            p.playSound(p.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1, 1.5f);
            p.sendTitle(ChatColor.AQUA + "Preview", ChatColor.GRAY + "Ghost blocks only you see", 10, 40, 10);
        } catch (Exception ignored) {}
    }
}
