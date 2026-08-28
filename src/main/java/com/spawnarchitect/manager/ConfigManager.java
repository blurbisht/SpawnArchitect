package com.spawnarchitect.manager;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class ConfigManager {

    private final SpawnArchitect plugin;
    private FileConfiguration config;
    private final Map<String, YamlConfiguration> messages = new HashMap<>();

    public ConfigManager(SpawnArchitect plugin) {
        this.plugin = plugin;
        try {
            plugin.saveDefaultConfig();
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Could not save default config: " + e.getMessage());
        }
        this.config = plugin.getConfig();
        validateConfig();
        loadMessages();
    }

    private void validateConfig() {
        try {
            // Clamp critical values
            int maxSize = config.getInt("building.max-backup-size", 200);
            if (maxSize < 30 || maxSize > 500) {
                plugin.getLogger().warning("building.max-backup-size out of range (30-500), resetting to 200");
                config.set("building.max-backup-size", 200);
            }
            int cooldown = config.getInt("spawn.cooldown", 3);
            if (cooldown < 0 || cooldown > 60) config.set("spawn.cooldown", 3);
            String lang = config.getString("language", "en");
            if (lang == null || lang.length() > 5) config.set("language", "en");
            // Validate templates
            for (String id : new String[]{"kingdom","modern","medieval","fantasy","futuristic","nature","desert","winter","samurai","steampunk","underwater","void","sky","aztec","minimalist"}) {
                int size = config.getInt("templates." + id + ".size", 100);
                if (size < 20 || size > 500) {
                    plugin.getLogger().warning("Template " + id + " size out of range, clamping to 100");
                    config.set("templates." + id + ".size", 100);
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Config validation failed: " + e.getMessage());
        }
    }

    private void loadMessages() {
        try {
            saveIfNotExists("messages_en.yml");
            saveIfNotExists("messages_es.yml");
            saveIfNotExists("messages_fr.yml");
            saveIfNotExists("messages_de.yml");
            String lang = config.getString("language", "en");
            if (lang == null) lang = "en";
            loadLang(lang);
            if (!lang.equals("en")) loadLang("en");
            if (messages.isEmpty()) {
                plugin.getLogger().warning("No messages loaded, using defaults");
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to load messages: " + e.getMessage());
        }
    }

    private void saveIfNotExists(String name) {
        try {
            File f = new File(plugin.getDataFolder(), name);
            if (!f.exists()) plugin.saveResource(name, false);
        } catch (Exception e) {
            plugin.getLogger().fine("Could not save resource " + name + ": " + e.getMessage());
        }
    }

    private void loadLang(String lang) {
        try {
            if (lang == null) return;
            File f = new File(plugin.getDataFolder(), "messages_" + lang + ".yml");
            if (f.exists()) {
                YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);
                if (cfg != null) messages.put(lang, cfg);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load lang " + lang + ": " + e.getMessage());
        }
    }

    public String getMessage(String key) {
        try {
            String lang = config.getString("language", "en");
            if (lang == null) lang = "en";
            YamlConfiguration m = messages.get(lang);
            if (m != null && m.contains(key)) {
                String v = m.getString(key);
                if (v != null) return color(v);
            }
            YamlConfiguration en = messages.get("en");
            if (en != null && en.contains(key)) {
                String v = en.getString(key);
                if (v != null) return color(v);
            }
            return color("&cMissing message: " + key);
        } catch (Exception e) {
            return ChatColorFix("&cError loading message: " + key);
        }
    }

    private String ChatColorFix(String s) {
        try { return org.bukkit.ChatColor.translateAlternateColorCodes('&', s); } catch (Exception e) { return s; }
    }

    public String getMessage(String key, Map<String,String> placeholders) {
        String msg = getMessage(key);
        if (placeholders == null || placeholders.isEmpty()) return msg;
        for (Map.Entry<String,String> e : placeholders.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            msg = msg.replace("{"+e.getKey()+"}", e.getValue());
        }
        return msg;
    }

    private String color(String s) {
        if (s == null) return "";
        try { return org.bukkit.ChatColor.translateAlternateColorCodes('&', s); } catch (Exception e) { return s; }
    }

    public String getPrefix() {
        try { return color(config.getString("prefix", "&8[&6SpawnArchitect&8] ")); } catch (Exception e) { return "§8[§6SpawnArchitect§8] "; }
    }

    public FileConfiguration getConfig() { return config; }

    public void reload() {
        try {
            plugin.reloadConfig();
            this.config = plugin.getConfig();
            messages.clear();
            validateConfig();
            loadMessages();
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to reload config: " + e.getMessage());
        }
    }

    public int getTemplateSize(String template) {
        if (template == null) return 100;
        try {
            int v = config.getInt("templates." + template.toLowerCase() + ".size", 100);
            v = Math.max(20, Math.min(500, v));
            // 2GB low-ram auto-shrink
            if (config.getBoolean("building.low-ram", true)) {
                if (v >= 280) v = Math.min(v, 150); // Gigantic 300->150 (75% RAM save)
                else if (v >= 170) v = Math.min(v, 110); // Massive 180->110
            }
            return v;
        } catch (Exception e) { return 100; }
    }
    public int getTemplateHeight(String template) {
        if (template == null) return 10;
        try {
            int v = config.getInt("templates." + template.toLowerCase() + ".height", 10);
            v = Math.max(0, Math.min(100, v));
            if (config.getBoolean("building.low-ram", true) && v > 12) v = Math.min(v, 12);
            return v;
        } catch (Exception e) { return 10; }
    }

    public int getEffectiveBlocksPerTick() {
        try {
            int bpt = config.getInt("building.blocks-per-tick", 1000);
            if (config.getBoolean("building.cpu-throttle", true)) bpt = Math.min(bpt, 1000); // cap for 100% CPU
            return Math.max(100, Math.min(5000, bpt));
        } catch (Exception e) { return 1000; }
    }

    public int getMaxBlocksPerBuild() {
        try { return Math.max(50000, Math.min(1000000, config.getInt("building.max-blocks-per-build", 250000))); } catch (Exception e) { return 250000; }
    }
    public String getTerrain(String template) {
        if (template == null) return "CLEAR";
        try {
            String t = config.getString("templates." + template.toLowerCase() + ".terrain", "CLEAR");
            if (t == null) return "CLEAR";
            t = t.toUpperCase();
            if (!t.equals("CLEAR") && !t.equals("PRESERVE") && !t.equals("PLATFORM")) return "CLEAR";
            return t;
        } catch (Exception e) { return "CLEAR"; }
    }
    public boolean isTemplateEnabled(String template) {
        if (template == null) return false;
        try { return config.getBoolean("templates." + template.toLowerCase() + ".enabled", true); } catch (Exception e) { return true; }
    }
}
