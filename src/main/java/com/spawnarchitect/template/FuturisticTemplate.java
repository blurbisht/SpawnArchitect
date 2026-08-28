package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class FuturisticTemplate implements SpawnTemplate {
    @Override public String getId() { return "FUTURISTIC"; }
    @Override public String getDisplayName() { return "&b&lFuturistic Hub"; }
    @Override public String getDescription() { return "Neon, beacons and sci-fi dome"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.IRON_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f110x110", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 110; }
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

        Material iron=Material.IRON_BLOCK, glass=Material.GLASS, beacon=Material.BEACON;
        BlockUtil.platform(w,cx,cy,cz,r, Material.POLISHED_BLACKSTONE);
        // outer ring lights
        for(double a=0; a<Math.PI*2; a+=Math.PI/16){ int x=(int)(cx+Math.cos(a)*(r-4)); int z=(int)(cz+Math.sin(a)*(r-4)); BlockUtil.set(w,x,cy+1,z, Material.SEA_LANTERN); }
        // dome pillars
        for(int[] p: new int[][]{{r/3,0},{-r/3,0},{0,r/3},{0,-r/3}}){ for(int y=cy+1; y<=cy+8; y++) BlockUtil.set(w,cx+p[0],y,cz+p[1], iron); }
        BlockUtil.fill(w,cx-5,cy+9,cz-5,cx+5,cy+9,cz+5, glass);
        BlockUtil.set(w,cx,cy+1,cz, beacon);
        BlockUtil.set(w,cx,cy,cz, Material.NETHERITE_BLOCK);

    }
}
