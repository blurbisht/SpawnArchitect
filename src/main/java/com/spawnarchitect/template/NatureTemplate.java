package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class NatureTemplate implements SpawnTemplate {
    @Override public String getId() { return "NATURE"; }
    @Override public String getDisplayName() { return "&2&lNature Sanctuary"; }
    @Override public String getDescription() { return "Waterfalls, trees and forest spirit"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.OAK_LEAVES, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f120x120", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 120; }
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

        Material grass=Material.GRASS_BLOCK, leaves=Material.OAK_LEAVES, log=Material.OAK_LOG;
        BlockUtil.platform(w,cx,cy,cz,r, grass);
        // central tree
        for(int y=cy+1; y<=cy+8; y++) BlockUtil.set(w,cx,y,cz, log);
        for(int dx=-3; dx<=3; dx++) for(int dz=-3; dz<=3; dz++) for(int dy=0; dy<3; dy++) if(Math.abs(dx)+Math.abs(dz)+dy <5) BlockUtil.set(w,cx+dx,cy+8+dy,cz+dz, leaves);
        // pond
        for(int x=cx+10; x<=cx+18; x++) for(int z=cz+10; z<=cz+16; z++) BlockUtil.set(w,x,cy,z, Material.WATER);
        for(int x=cx+10; x<=cx+18; x++){ BlockUtil.set(w,x,cy,cz+10, Material.SAND); BlockUtil.set(w,x,cy,cz+16, Material.SAND); }
        BlockUtil.set(w,cx,cy+1,cz+1, Material.BEACON);

    }
}
