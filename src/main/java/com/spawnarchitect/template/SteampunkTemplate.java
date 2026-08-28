package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class SteampunkTemplate implements SpawnTemplate {
    @Override public String getId() { return "STEAMPUNK"; }
    @Override public String getDisplayName() { return "&6&lSteampunk Foundry"; }
    @Override public String getDescription() { return "Gears, chains and brass pipes"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.COPPER_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f115x115", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 115; }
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

        Material copper=BlockUtil.mat("COPPER_BLOCK", Material.BRICKS), chain=Material.CHAIN, gear=Material.IRON_BLOCK;
        BlockUtil.platform(w,cx,cy,cz,r, Material.POLISHED_DEEPSLATE);
        for(int x=cx-r; x<=cx+r; x++) if(x%5==0) for(int y=cy+1; y<=cy+6; y++) BlockUtil.set(w,x,y,cz, chain);
        // central boiler
        BlockUtil.fill(w,cx-3,cy+1,cz-3,cx+3,cy+6,cz+3, copper);
        BlockUtil.set(w,cx,cy+7,cz, Material.BLAST_FURNACE);
        for(int[] p: new int[][]{{r/2,0},{-r/2,0}}) for(int y=cy+1; y<=cy+8; y++) BlockUtil.set(w,cx+p[0],y,cz+p[1], gear);
        BlockUtil.set(w,cx,cy+1,cz+4, Material.BEACON);

    }
}
