package com.spawnarchitect;

import com.spawnarchitect.command.SpawnCommand;
import com.spawnarchitect.command.SpawnsCommand;
import com.spawnarchitect.listener.JoinListener;
import com.spawnarchitect.listener.JumpPadListener;
import com.spawnarchitect.listener.PortalListener;
import com.spawnarchitect.listener.VoidListener;
import com.spawnarchitect.listener.WandListener;
import com.spawnarchitect.manager.*;
import com.spawnarchitect.template.TemplateRegistry;
import org.bukkit.plugin.java.JavaPlugin;

public class SpawnArchitect extends JavaPlugin {

    private static SpawnArchitect instance;
    private ConfigManager configManager;
    private SpawnManager spawnManager;
    private BackupManager backupManager;
    private PreviewManager previewManager;
    private SchematicManager schematicManager;
    private SelectionManager selectionManager;
    private JumpPadListener jumpPadListener;
    private PortalListener portalListener;
    private SnapshotManager snapshotManager;

    @Override
    public void onEnable() {
        instance = this;

        // Load managers
        this.configManager = new ConfigManager(this);
        this.spawnManager = new SpawnManager(this);
        this.backupManager = new BackupManager(this);
        this.previewManager = new PreviewManager(this);
        this.schematicManager = new SchematicManager(this);
        this.selectionManager = new SelectionManager();
        this.jumpPadListener = new JumpPadListener(this);
        this.portalListener = new PortalListener(this);
        this.snapshotManager = new SnapshotManager(this);
        com.spawnarchitect.util.VersionGuard.check(this);

        // Register templates (15)
        TemplateRegistry.registerAll();

        // Commands
        SpawnsCommand spawnsCmd = new SpawnsCommand(this);
        com.spawnarchitect.command.LobbyHubCommand lobbyHubCmd = new com.spawnarchitect.command.LobbyHubCommand(this);
        getCommand("spawn").setExecutor(new SpawnCommand(this));
        getCommand("setspawn").setExecutor(new SpawnCommand(this));
        getCommand("setlobby").setExecutor(lobbyHubCmd);
        getCommand("sethub").setExecutor(lobbyHubCmd);
        getCommand("lobby").setExecutor(lobbyHubCmd);
        getCommand("hub").setExecutor(lobbyHubCmd);
        getCommand("spawns").setExecutor(spawnsCmd);
        getCommand("spawnbuild").setExecutor(spawnsCmd);
        getCommand("spawnsave").setExecutor(new com.spawnarchitect.command.SchematicCommand(this));
        getCommand("spawnwand").setExecutor(new com.spawnarchitect.command.WandCommand(this));
        getCommand("spawnpreview").setExecutor(new com.spawnarchitect.command.PreviewCommand(this));
        getCommand("jumppad").setExecutor(new com.spawnarchitect.command.JumpPadCommand(this));
        getCommand("spawnportal").setExecutor(new com.spawnarchitect.command.PortalCommand(this));
        getCommand("woof").setExecutor(new com.spawnarchitect.command.WoofCommand(this));
        getCommand("fun").setExecutor(new com.spawnarchitect.command.FunCommand(this));
        getCommand("sadev").setExecutor(new com.spawnarchitect.command.SadevCommand(this));
        // History & Import
        com.spawnarchitect.gui.HistoryGUI historyGUI = new com.spawnarchitect.gui.HistoryGUI(this);
        getCommand("spawnhistory").setExecutor((sender, cmd, label, args) -> {
            if(!(sender instanceof org.bukkit.entity.Player)){ sender.sendMessage("Players only"); return true; }
            org.bukkit.entity.Player p=(org.bukkit.entity.Player)sender;
            if(!p.isOp() && !p.hasPermission("spawnarchitect.admin")){ p.sendMessage(getConfigManager().getMessage("no-permission")); return true; }
            historyGUI.open(p); return true;
        });
        getCommand("spawnimport").setExecutor((sender, cmd, label, args) -> {
            if(!sender.isOp() && !sender.hasPermission("spawnarchitect.admin")){ sender.sendMessage(getConfigManager().getMessage("no-permission")); return true; }
            var map=getSchematicManager().bulkImport();
            if(map.isEmpty()) sender.sendMessage(getConfigManager().getPrefix()+org.bukkit.ChatColor.GRAY+"No schematics in schematics/ folder. Drop .yml/.schem there then run again.");
            else { sender.sendMessage(getConfigManager().getPrefix()+org.bukkit.ChatColor.GREEN+"Bulk import scanned "+map.size()+" files:"); map.forEach((k,v)-> sender.sendMessage(org.bukkit.ChatColor.GRAY+" - "+k+": "+v)); sender.sendMessage(org.bukkit.ChatColor.GRAY+"Use /spawnsave paste <name> to place, or /spawns GUI to browse."); }
            return true;
        });

        // Listeners
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
        getServer().getPluginManager().registerEvents(new VoidListener(this), this);
        getServer().getPluginManager().registerEvents(new com.spawnarchitect.gui.SpawnGUI(this), this);
        getServer().getPluginManager().registerEvents(historyGUI, this);
        getServer().getPluginManager().registerEvents(jumpPadListener, this);
        getServer().getPluginManager().registerEvents(portalListener, this);
        getServer().getPluginManager().registerEvents(new WandListener(this, selectionManager), this);
        getServer().getPluginManager().registerEvents(new com.spawnarchitect.listener.EventInspectorListener(), this);
        getServer().getPluginManager().registerEvents(new com.spawnarchitect.listener.DevStickListener(), this);

        // BungeeCord channel
        getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");

        // PlaceholderAPI hook (reflection, no compile dep)
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try { new com.spawnarchitect.placeholder.SpawnArchitectPlaceholder(this).register(); } catch(Exception e){ getLogger().warning("PAPI hook failed: "+e.getMessage()); }
            getLogger().info("Hooked into PlaceholderAPI - placeholders: %spawnarchitect_template_count% etc.");
        }
        if (com.spawnarchitect.util.FAWEUtil.isFAWEAvailable()) {
            getLogger().info("Found WorldEdit/FAWE - async building enabled.");
        }

        getLogger().info("SpawnArchitect v" + getDescription().getVersion() + " enabled! 30 templates loaded.");
        getLogger().info("Use /spawns to open the builder GUI (OP only) - 6 rows, 30 spawns.");
        getLogger().info("New: /spawnpreview, /spawnwand, /spawnsave, /jumppad, /spawnportal + rotation/mirror + FAWE async + sadev toolkit");
    }

    @Override
    public void onDisable() {
        try {
            if (previewManager != null) previewManager.clearAll();
            if (selectionManager != null) selectionManager.clearAll();
            com.spawnarchitect.util.BlockUtil.clearRotationContext();
        } catch (Exception ignored) {}
        if (spawnManager != null) {
            try { spawnManager.saveSync(); } catch (Exception e) { getLogger().warning("Failed to save spawns on disable: "+e.getMessage()); }
        }
        getLogger().info("SpawnArchitect disabled.");
    }

    public static SpawnArchitect getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public SpawnManager getSpawnManager() { return spawnManager; }
    public BackupManager getBackupManager() { return backupManager; }
    public PreviewManager getPreviewManager() { return previewManager; }
    public SchematicManager getSchematicManager() { return schematicManager; }
    public SelectionManager getSelectionManager() { return selectionManager; }
    public JumpPadListener getJumpPadListener() { return jumpPadListener; }
    public PortalListener getPortalListener() { return portalListener; }
    public SnapshotManager getSnapshotManager() { return snapshotManager; }

    public void reloadAll() {
        configManager.reload();
        spawnManager.reload();
    }
}
