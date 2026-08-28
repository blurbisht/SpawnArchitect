package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class JungleTemplate implements SpawnTemplate {
    @Override public String getId() { return "JUNGLE"; }
    @Override public String getDisplayName() { return "&2&lJungle Ruins"; }
    @Override public String getDescription() { return "Vines, trees and hidden altar"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.JUNGLE_LEAVES, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f125x125", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 125; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material leaves=Material.JUNGLE_LEAVES, log=Material.JUNGLE_LOG; BlockUtil.platform(w,cx,cy,cz,r, Material.GRASS_BLOCK); for(int y=cy+1;y<=cy+7;y++) BlockUtil.set(w,cx,y,cz, log); for(int dx=-3;dx<=3;dx++) for(int dz=-3;dz<=3;dz++) BlockUtil.set(w,cx+dx,cy+8,cz+dz, leaves); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
