package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class ModernTemplate implements SpawnTemplate {
    @Override public String getId() { return "MODERN"; }
    @Override public String getDisplayName() { return "&f&lModern Spawn"; }
    @Override public String getDescription() { return "Clean quartz & glass contemporary hub"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.QUARTZ_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f100x100", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 100; }
    @Override public int getHeight() { return 12; }

    @Override
    public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        int h = ctx.height;
        // Common: prepare terrain
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, h, ctx.terrain);

        Material floor = Material.QUARTZ_BLOCK, glass = Material.GLASS, line = Material.IRON_BLOCK;
        BlockUtil.platform(w,cx,cy,cz,r, Material.WHITE_CONCRETE);
        // modern floor pattern
        for(int x=cx-r; x<=cx+r; x++) for(int z=cz-r; z<=cz+r; z++) if((x+z)%4==0) BlockUtil.set(w,x,cy,z, Material.LIGHT_GRAY_CONCRETE);
        // glass walls
        for(int x=cx-r+5; x<=cx+r-5; x++){ for(int y=cy+1; y<=cy+5; y++){ BlockUtil.set(w,x,y,cz-r+5, glass); BlockUtil.set(w,x,y,cz+r-5, glass); } }
        for(int z=cz-r+5; z<=cz+r-5; z++){ for(int y=cy+1; y<=cy+5; y++){ BlockUtil.set(w,cx-r+5,y,z, glass); BlockUtil.set(w,cx+r-5,y,z, glass); } }
        // pillars
        int[][] pillars = {{cx-r+5,cz-r+5},{cx+r-5,cz-r+5},{cx-r+5,cz+r-5},{cx+r-5,cz+r-5}};
        for(int[] p: pillars) for(int y=cy+1; y<=cy+6; y++) BlockUtil.set(w,p[0],y,p[1], line);
        // center beacon/quartz
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
        BlockUtil.set(w,cx,cy,cz, Material.DIAMOND_BLOCK);
        // ceiling light
        BlockUtil.fill(w,cx-1,cy+6,cz-1,cx+1,cy+6,cz+1, Material.SEA_LANTERN);

    }
}
