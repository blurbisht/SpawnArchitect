package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class VolcanoTemplate implements SpawnTemplate {
    @Override public String getId() { return "VOLCANO"; }
    @Override public String getDisplayName() { return "&c&lVolcano Lair"; }
    @Override public String getDescription() { return "Lava flows and obsidian"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.MAGMA_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f130x130", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 130; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material magma=Material.MAGMA_BLOCK, obs=Material.OBSIDIAN; BlockUtil.platform(w,cx,cy,cz,r, Material.NETHERRACK); for(int y=0;y<6;y++) BlockUtil.fill(w,cx-6+y,cy+1+y,cz-6+y,cx+6-y,cy+1+y,cz+6-y, magma); BlockUtil.set(w,cx,cy+7,cz, obs); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
