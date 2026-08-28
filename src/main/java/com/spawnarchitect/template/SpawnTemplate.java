package com.spawnarchitect.template;

import org.bukkit.Location;

public interface SpawnTemplate {
    String getId(); // kingdom, modern...
    String getDisplayName();
    String getDescription();
    MaterialIcon getIcon(); // for GUI
    int getSize(); // radius based
    int getHeight();
    void build(Location center, BuildContext ctx);
    
    class MaterialIcon {
        public final org.bukkit.Material mat;
        public final String name;
        public final java.util.List<String> lore;
        public MaterialIcon(org.bukkit.Material mat, String name, java.util.List<String> lore){ this.mat=mat; this.name=name; this.lore=lore; }
    }
    class BuildContext {
        public final boolean animated;
        public final String terrain; // CLEAR, PRESERVE, PLATFORM
        public final int size;
        public final int height;
        public BuildContext(boolean animated, String terrain, int size, int height){ this.animated=animated; this.terrain=terrain; this.size=size; this.height=height; }
    }
}
