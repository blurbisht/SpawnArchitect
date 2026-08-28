package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class HarborTemplate implements SpawnTemplate {
    @Override public String getId() { return "HARBOR"; }
    @Override public String getDisplayName() { return "&9&lHarbor Port"; }
    @Override public String getDescription() { return "Lighthouse, docks and boats"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.STONE_BRICKS, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f130x130", "", "&eLeft: Instant &7| &eRight: Animated"));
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
Material stone=Material.STONE_BRICKS, water=Material.WATER; BlockUtil.platform(w,cx,cy,cz,r, stone); for(int x=cx+8;x<=cx+16;x++) for(int z=cz-6;z<=cz+6;z++) BlockUtil.set(w,x,cy,z, water); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
