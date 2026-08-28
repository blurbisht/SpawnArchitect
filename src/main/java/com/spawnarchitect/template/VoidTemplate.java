package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class VoidTemplate implements SpawnTemplate {
    @Override public String getId() { return "VOID"; }
    @Override public String getDisplayName() { return "&8&lVoid Spawn"; }
    @Override public String getDescription() { return "Floating obsidian island in the void"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.END_STONE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f70x70", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 70; }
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

        // floating island
        for(int x=cx-r; x<=cx+r; x++) for(int z=cz-r; z<=cz+r; z++) if((x-cx)*(x-cx)+(z-cz)*(z-cz) <= r*r) BlockUtil.set(w,x,cy,z, Material.END_STONE);
        for(int x=cx-r+2; x<=cx+r-2; x++) for(int z=cz-r+2; z<=cz+r-2; z++) if((x-cx)*(x-cx)+(z-cz)*(z-cz) <= (r-2)*(r-2)) BlockUtil.set(w,x,cy+1,z, Material.OBSIDIAN);
        // pillars to void
        for(int[] p: new int[][]{{r,0},{-r,0},{0,r},{0,-r}}) for(int y=cy-10; y<cy; y++) BlockUtil.set(w,cx+p[0],y,cz+p[1], Material.OBSIDIAN);
        BlockUtil.set(w,cx,cy+2,cz, Material.BEACON);
        BlockUtil.set(w,cx,cy+1,cz, Material.END_PORTAL_FRAME);

    }
}
