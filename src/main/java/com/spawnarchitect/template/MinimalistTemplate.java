package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class MinimalistTemplate implements SpawnTemplate {
    @Override public String getId() { return "MINIMALIST"; }
    @Override public String getDisplayName() { return "&7&lMinimalist"; }
    @Override public String getDescription() { return "Ultra-clean white & glass"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.WHITE_CONCRETE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f60x60", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 60; }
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

        Material white=Material.WHITE_CONCRETE, gray=Material.LIGHT_GRAY_CONCRETE, glass=Material.GLASS;
        BlockUtil.platform(w,cx,cy,cz,r, white);
        for(int x=cx-r; x<=cx+r; x++) for(int z=cz-r; z<=cz+r; z++) if(x==cx-r||x==cx+r||z==cz-r||z==cz+r) for(int y=cy+1; y<=cy+3; y++) BlockUtil.set(w,x,y,z, gray);
        BlockUtil.fill(w,cx-1,cy+1,cz-1,cx+1,cy+4,cz+1, glass);
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
        BlockUtil.set(w,cx,cy,cz, Material.DIAMOND_BLOCK);

    }
}
