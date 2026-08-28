package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class SamuraiTemplate implements SpawnTemplate {
    @Override public String getId() { return "SAMURAI"; }
    @Override public String getDisplayName() { return "&c&lSamurai Shrine"; }
    @Override public String getDescription() { return "Torii gates, pagoda and lanterns"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.CRIMSON_PLANKS, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f125x125", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 125; }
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

        Material wood=Material.CRIMSON_PLANKS, lantern=Material.LANTERN, stone=Material.STONE_BRICKS;
        BlockUtil.platform(w,cx,cy,cz,r, Material.GRASS_BLOCK);
        // torii gate south
        for(int y=cy+1; y<=cy+5; y++){ BlockUtil.set(w,cx-3,y,cz-r, stone); BlockUtil.set(w,cx+3,y,cz-r, stone); }
        BlockUtil.fill(w,cx-4,cy+6,cz-r,cx+4,cy+6,cz-r, wood);
        // pagoda center
        for(int level=0; level<3; level++){ int y0=cy+1+level*4; BlockUtil.fill(w,cx-4,y0,cz-4,cx+4,y0+3,cz+4, wood); BlockUtil.fill(w,cx-6,y0+3,cz-6,cx+6,y0+3,cz+6, Material.DARK_OAK_SLAB); }
        for(int z=cz-r+2; z<cz+r-2; z+=4) BlockUtil.set(w,cx,cy+1,z, lantern);
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);

    }
}
