package com.spawnarchitect.gui;

import com.spawnarchitect.SpawnArchitect;
import com.spawnarchitect.template.SpawnTemplate;
import com.spawnarchitect.template.TemplateRegistry;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SpawnGUI implements Listener {

    private final SpawnArchitect plugin;
    private final Map<UUID, PendingBuild> pending = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> pageMap = new ConcurrentHashMap<>();

    public static class PendingBuild {
        String template;
        boolean animated;
        String terrain;
        Location loc;
    }

    public SpawnGUI(SpawnArchitect plugin) { this.plugin = plugin; }

    public void openMain(Player p) { openMain(p, 0); }

    public void openMain(Player p, int page) {
        if (p == null || !p.isOnline()) return;
        try {
            List<SpawnTemplate> all = new ArrayList<>();
            for (SpawnTemplate t : TemplateRegistry.getAll()) {
                if (t == null || t.getId() == null) continue;
                if (!plugin.getConfigManager().isTemplateEnabled(t.getId())) continue;
                all.add(t);
            }
            // Sort: Low -> Massive -> Gigantic -> others
            all.sort(Comparator.comparing(SpawnTemplate::getId));

            int rows = plugin.getConfigManager().getConfig().getInt("gui.rows", 6);
            rows = Math.max(3, Math.min(6, rows));
            int size = rows * 9;
            int perPage = size - 9; // reserve bottom row for controls
            int totalPages = (int) Math.ceil(all.size() / (double) perPage);
            if (page < 0) page = 0;
            if (page >= totalPages) page = totalPages - 1;
            pageMap.put(p.getUniqueId(), page);

            String rawTitle = plugin.getConfigManager().getConfig().getString("gui.title", "&6&lSpawn Templates &8(&7100&8)");
            rawTitle = rawTitle.replace("100", String.valueOf(all.size()));
            String title = ChatColor.translateAlternateColorCodes('&', rawTitle);
            // Add page info
            String pageTitle = title + " §8[" + (page+1) + "/" + totalPages + "]";
            if (pageTitle.length() > 32) pageTitle = ChatColor.translateAlternateColorCodes('&', "&6&lSpawns §8[" + (page+1) + "/" + totalPages + "]");
            Inventory inv = Bukkit.createInventory(null, size, pageTitle);

            int start = page * perPage;
            int end = Math.min(start + perPage, all.size());
            int slot = 0;
            for (int i = start; i < end; i++) {
                SpawnTemplate t = all.get(i);
                try {
                    Material mat = t.getIcon() != null && t.getIcon().mat != null ? t.getIcon().mat : Material.CHEST;
                    ItemStack item = new ItemStack(mat);
                    ItemMeta meta = item.getItemMeta();
                    if (meta == null) continue;
                    meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', t.getDisplayName() != null ? t.getDisplayName() : t.getId()));
                    List<String> lore = new ArrayList<>();
                    if (t.getIcon() != null && t.getIcon().lore != null) {
                        for (String l : t.getIcon().lore) if (l != null) lore.add(ChatColor.translateAlternateColorCodes('&', l));
                    }
                    lore.add("");
                    lore.add(ChatColor.YELLOW + "Click: Animated layer-by-layer");
                    lore.add(ChatColor.GRAY + "(not instant, 2GB safe)");
                    lore.add(ChatColor.GRAY + "Shift+Right: Options");
                    lore.add(ChatColor.GRAY + "Use /spawnbuild <id> instant for instant");
                    lore.add(ChatColor.DARK_GRAY + t.getId().toLowerCase());
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                    inv.setItem(slot++, item);
                } catch (Exception e) {
                    plugin.getLogger().warning("Failed to create GUI item for " + t.getId() + ": " + e.getMessage());
                }
            }

            // Controls bottom row
            int base = size - 9;
            // Prev
            if (page > 0) {
                ItemStack prev = new ItemStack(Material.ARROW);
                ItemMeta m = prev.getItemMeta();
                if (m != null) { m.setDisplayName(ChatColor.GREEN + "Previous Page (" + page + "/" + totalPages + ")"); prev.setItemMeta(m); inv.setItem(base, prev); }
            } else {
                ItemStack close = new ItemStack(Material.BARRIER);
                ItemMeta m = close.getItemMeta();
                if (m != null) { m.setDisplayName(ChatColor.RED + "Close"); close.setItemMeta(m); inv.setItem(base, close); }
            }
            // Undo
            ItemStack undo = new ItemStack(Material.BARRIER);
            ItemMeta um = undo.getItemMeta();
            if (um != null) {
                um.setDisplayName(ChatColor.RED + "Undo Last Build");
                um.setLore(Arrays.asList(ChatColor.GRAY + "Revert last spawn build"));
                undo.setItemMeta(um);
                inv.setItem(base+1, undo);
            }
            // Info
            ItemStack info = new ItemStack(Material.BOOK);
            ItemMeta im = info.getItemMeta();
            if (im != null) {
                im.setDisplayName(ChatColor.GOLD + "Page " + (page+1) + "/" + totalPages);
                im.setLore(Arrays.asList(ChatColor.GRAY + String.valueOf(all.size()) + " templates", ChatColor.GRAY + "Low=Small Massive=Large Gigantic=300"));
                info.setItemMeta(im);
                inv.setItem(base+4, info);
            }
            // Next
            if (page < totalPages - 1) {
                ItemStack next = new ItemStack(Material.ARROW);
                ItemMeta m = next.getItemMeta();
                if (m != null) { m.setDisplayName(ChatColor.GREEN + "Next Page (" + (page+2) + "/" + totalPages + ")"); next.setItemMeta(m); inv.setItem(base+8, next); }
            } else {
                ItemStack close = new ItemStack(Material.BARRIER);
                ItemMeta m = close.getItemMeta();
                if (m != null) { m.setDisplayName(ChatColor.RED + "Close"); close.setItemMeta(m); inv.setItem(base+8, close); }
            }

            p.openInventory(inv);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to open GUI for " + p.getName() + ": " + e.getMessage());
            p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.RED + "GUI error: " + e.getMessage());
        }
    }

    private void openConfirm(Player p, String templateId, boolean animated) {
        if (p == null || templateId == null) return;
        try {
            SpawnTemplate t = TemplateRegistry.get(templateId);
            if (t == null) {
                p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.RED + "Template not found: " + templateId);
                return;
            }
            String terrain = plugin.getConfigManager().getTerrain(templateId);
            int size = plugin.getConfigManager().getTemplateSize(templateId);
            String title = ChatColor.translateAlternateColorCodes('&', "&6Confirm: " + t.getDisplayName());
            if (title.length() > 32) title = title.substring(0, 32);
            Inventory inv = Bukkit.createInventory(null, 27, title);
            ItemStack yes = new ItemStack(Material.GREEN_CONCRETE);
            ItemMeta ym = yes.getItemMeta();
            if (ym != null) {
                ym.setDisplayName(ChatColor.GREEN + "CONFIRM BUILD");
                ym.setLore(Arrays.asList(
                        ChatColor.GRAY + "Template: " + templateId,
                        ChatColor.GRAY + "Size: " + size,
                        ChatColor.GRAY + "Mode: " + (animated ? "ANIMATED" : "INSTANT"),
                        ChatColor.GRAY + "Terrain: " + terrain,
                        "",
                        ChatColor.GREEN + "Click to build!"));
                yes.setItemMeta(ym);
                inv.setItem(11, yes);
            }
            ItemStack no = new ItemStack(Material.RED_CONCRETE);
            ItemMeta nm = no.getItemMeta();
            if (nm != null) {
                nm.setDisplayName(ChatColor.RED + "CANCEL");
                no.setItemMeta(nm);
                inv.setItem(15, no);
            }
            ItemStack info = new ItemStack(Material.PAPER);
            ItemMeta im = info.getItemMeta();
            if (im != null) {
                im.setDisplayName(ChatColor.YELLOW + templateId);
                im.setLore(Arrays.asList(ChatColor.GRAY + "Backup will be created", ChatColor.GRAY + "Use /spawn undo to revert"));
                info.setItemMeta(im);
                inv.setItem(13, info);
            }
            PendingBuild pb = new PendingBuild();
            pb.template = templateId; pb.animated = animated; pb.terrain = terrain; pb.loc = p.getLocation().clone();
            pending.put(p.getUniqueId(), pb);
            p.openInventory(inv);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to open confirm GUI: " + e.getMessage());
        }
    }

    private void openOptions(Player p, String templateId) {
        if (p == null || templateId == null) return;
        try {
            String rawTitle = ChatColor.GRAY + "Options: " + templateId;
            if (rawTitle.length() > 32) rawTitle = rawTitle.substring(0, 32);
            Inventory inv = Bukkit.createInventory(null, 27, rawTitle);
            String terrain = plugin.getConfigManager().getTerrain(templateId);
            for (String t : Arrays.asList("CLEAR","PRESERVE","PLATFORM")) {
                Material mat = terrain.equals(t) ? Material.LIME_CONCRETE : Material.GRAY_CONCRETE;
                ItemStack it = new ItemStack(mat);
                ItemMeta m = it.getItemMeta();
                if (m != null) {
                    m.setDisplayName((terrain.equals(t) ? ChatColor.GREEN : ChatColor.GRAY) + t);
                    m.setLore(Arrays.asList(ChatColor.GRAY + "Click to select terrain mode"));
                    it.setItemMeta(m);
                    int slot = t.equals("CLEAR") ? 11 : t.equals("PRESERVE") ? 13 : 15;
                    inv.setItem(slot, it);
                }
            }
            ItemStack back = new ItemStack(Material.ARROW);
            ItemMeta bm = back.getItemMeta();
            if (bm != null) { bm.setDisplayName(ChatColor.GRAY + "Back"); back.setItemMeta(bm); inv.setItem(22, back); }
            p.openInventory(inv);
            PendingBuild pb = pending.getOrDefault(p.getUniqueId(), new PendingBuild());
            pb.template = templateId; pending.put(p.getUniqueId(), pb);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to open options GUI: " + e.getMessage());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        try {
            if (e.getView() == null || e.getView().getTitle() == null) return;
            String title = e.getView().getTitle();
            boolean isOur = title.contains("Spawn Templates") || title.contains("Spawns") || title.contains("Confirm:") || title.contains("Options:");
            if (!isOur) return;
            e.setCancelled(true);
            if (e.getCurrentItem() == null || e.getCurrentItem().getType() == Material.AIR) return;
            ItemStack item = e.getCurrentItem();
            if (item.getType() == null) return;

            if (title.contains("Spawn Templates") || title.contains("Spawns")) {
                // Pagination
                if (item.getType() == Material.ARROW && item.getItemMeta() != null && item.getItemMeta().getDisplayName() != null) {
                    String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
                    if (name != null && name.contains("Next Page")) {
                        int page = pageMap.getOrDefault(p.getUniqueId(), 0);
                        openMain(p, page+1);
                        return;
                    } else if (name != null && name.contains("Previous Page")) {
                        int page = pageMap.getOrDefault(p.getUniqueId(), 0);
                        openMain(p, page-1);
                        return;
                    } else if (name != null && name.equals("Close")) { p.closeInventory(); return; }
                }
                if (item.getType() == Material.BARRIER && item.getItemMeta() != null && "Undo Last Build".equals(ChatColor.stripColor(item.getItemMeta().getDisplayName()))) {
                    p.closeInventory();
                    Bukkit.getScheduler().runTask(plugin, () -> p.performCommand("spawn undo"));
                    return;
                }
                if (item.getType() == Material.BARRIER && "Close".equals(ChatColor.stripColor(item.getItemMeta().getDisplayName()))) { p.closeInventory(); return; }
                if (item.getType() == Material.BOOK) return; // info

                if (item.getItemMeta() != null && item.getItemMeta().getLore() != null) {
                    List<String> lore = item.getItemMeta().getLore();
                    if (lore == null || lore.isEmpty()) return;
                    String last = lore.get(lore.size()-1);
                    if (last == null) return;
                    String id = ChatColor.stripColor(last);
                    if (id == null) return;
                    id = id.trim().toLowerCase();
                    SpawnTemplate t = TemplateRegistry.get(id);
                    if (t == null) return;
                    boolean shift = e.isShiftClick();
                    boolean right = e.isRightClick();
                    if (shift && right) {
                        openOptions(p, t.getId());
                    } else {
                        // Now ANIMATED by default (not all at once) — both left and right are animated for 2GB friendliness
                        // Use instant only via command: /spawnbuild <id> instant
                        boolean animated = true;
                        // Keep right-click as animated, left also animated now (was instant before)
                        // If player does Shift+Left, we could do instant, but we keep animated for safety
                        boolean confirm = true;
                        try { confirm = plugin.getConfig().getBoolean("building.confirm-gui", true); } catch (Exception ignored) {}
                        if (confirm) openConfirm(p, t.getId(), animated);
                        else executeBuild(p, t.getId(), animated, plugin.getConfigManager().getTerrain(t.getId()));
                    }
                }
            } else if (title.contains("Confirm:")) {
                PendingBuild pb = pending.get(p.getUniqueId());
                if (pb == null) { p.closeInventory(); return; }
                if (item.getType() == Material.GREEN_CONCRETE) {
                    p.closeInventory();
                    executeBuild(p, pb.template, pb.animated, pb.terrain);
                    pending.remove(p.getUniqueId());
                } else if (item.getType() == Material.RED_CONCRETE) {
                    p.closeInventory();
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.RED + "Cancelled.");
                    pending.remove(p.getUniqueId());
                }
            } else if (title.contains("Options:")) {
                String tId = title.replace("Options: ", "").replace(ChatColor.GRAY.toString(), "").trim();
                tId = ChatColor.stripColor(tId);
                if (item.getType().toString().contains("CONCRETE")) {
                    if (item.getItemMeta() == null || item.getItemMeta().getDisplayName() == null) return;
                    String terrain = ChatColor.stripColor(item.getItemMeta().getDisplayName());
                    if (terrain == null) return;
                    terrain = terrain.trim().toUpperCase();
                    if (!Arrays.asList("CLEAR","PRESERVE","PLATFORM").contains(terrain)) return;
                    PendingBuild pb = pending.get(p.getUniqueId());
                    if (pb != null) pb.terrain = terrain;
                    p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "Terrain set to " + terrain + ChatColor.GRAY + " - now choose Instant/Animated in main GUI");
                    int page = pageMap.getOrDefault(p.getUniqueId(), 0);
                    openMain(p, page);
                } else if (item.getType() == Material.ARROW) {
                    int page = pageMap.getOrDefault(p.getUniqueId(), 0);
                    openMain(p, page);
                }
            }
        } catch (Exception ex) {
            plugin.getLogger().warning("GUI click error for " + p.getName() + ": " + ex.getMessage());
            if (plugin.getConfig().getBoolean("debug", false)) ex.printStackTrace();
        }
    }

    private void executeBuild(Player p, String templateId, boolean animated, String terrain) {
        if (p == null || templateId == null) return;
        try {
            SpawnTemplate t = TemplateRegistry.get(templateId);
            if (t == null) { p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.RED + "Template not found."); return; }
            if (!plugin.getConfigManager().isTemplateEnabled(templateId)) { p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.RED + "Template disabled in config."); return; }
            int size = plugin.getConfigManager().getTemplateSize(templateId);
            int height = plugin.getConfigManager().getTemplateHeight(templateId);
            Location loc = p.getLocation();
            if (loc == null || loc.getWorld() == null) { p.sendMessage(ChatColor.RED+"Invalid location"); return; }
            if (!loc.getWorld().isChunkLoaded(loc.getBlockX()>>4, loc.getBlockZ()>>4)) {
                loc.getWorld().loadChunk(loc.getBlockX()>>4, loc.getBlockZ()>>4);
            }
            Location center = new Location(loc.getWorld(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
            SpawnTemplate.BuildContext ctx = new SpawnTemplate.BuildContext(animated, terrain, size, height);

            if (plugin.getConfig().getBoolean("building.backup-enabled", true)) {
                p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GRAY + "Creating backup...");
                try { plugin.getBackupManager().createBackup(center, size, templateId); } catch (Exception e) { plugin.getLogger().warning("Backup failed: "+e.getMessage()); }
                try { p.sendMessage(plugin.getConfigManager().getMessage("backup-created")); } catch (Exception ignored) {}
            }

            if (animated) {
                p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.YELLOW + "Building " + templateId + " animated... please wait.");
                try { new com.spawnarchitect.util.AnimatedBuilder(plugin, t, center, ctx, p).start(); }
                catch (Exception e) { p.sendMessage(ChatColor.RED+"Animated build failed: "+e.getMessage()); }
            } else {
                long start = System.currentTimeMillis();
                try {
                    t.build(center, ctx);
                } catch (Exception e) {
                    plugin.getLogger().warning("Build failed for "+templateId+": "+e.getMessage());
                    if (plugin.getConfig().getBoolean("debug", false)) e.printStackTrace();
                    p.sendMessage(ChatColor.RED+"Build failed: "+e.getMessage());
                    return;
                }
                long time = System.currentTimeMillis() - start;
                try {
                    Location spawnLoc = new Location(center.getWorld(), center.getX()+0.5, center.getY()+2, center.getZ()+0.5, loc.getYaw(), loc.getPitch());
                    plugin.getSpawnManager().setSpawn(spawnLoc);
                } catch (Exception e) { plugin.getLogger().warning("Failed to set spawn: "+e.getMessage()); }
                p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GREEN + "✓ " + t.getDisplayName() + ChatColor.GREEN + " built! (" + time + "ms)");
                p.sendMessage(plugin.getConfigManager().getPrefix() + ChatColor.GRAY + "Spawn set. Use /spawn to teleport. /spawn undo to revert.");
            }
        } catch (Exception e) {
            plugin.getLogger().warning("executeBuild error: "+e.getMessage());
            if (plugin.getConfig().getBoolean("debug", false)) e.printStackTrace();
            p.sendMessage(ChatColor.RED+"Build error: "+e.getMessage());
        }
    }
}
