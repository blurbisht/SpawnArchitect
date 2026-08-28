package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class AztecTemplate implements SpawnTemplate {
    @Override public String getId() { return "AZTEC"; }
    @Override public String getDisplayName() { return "&2&lAztec Temple"; }
    @Override public String getDescription() { return "Jungle temple and sacrificial altar"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.MOSSY_COBBLESTONE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f120x120", "", "&eLeft: Instant &7| &eRight: Animated"));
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

        Material stone=Material.MOSSY_COBBLESTONE, jungle=Material.JUNGLE_PLANKS, gold=Material.GOLD_BLOCK;
        BlockUtil.platform(w,cx,cy,cz,r, Material.GRASS_BLOCK);
        // temple steps
        for(int y=0; y<7; y++) BlockUtil.fill(w,cx-8+y,cy+1+y,cz-8+y,cx+8-y,cy+1+y,cz+8-y, stone);
        BlockUtil.fill(w,cx-2,cy+8,cz-2,cx+2,cy+10,cz+2, jungle);
        BlockUtil.set(w,cx,cy+11,cz, gold);
        for(int x=cx-r; x<=cx+r; x+=6) for(int z=cz-r; z<=cz+r; z+=6) if(x!=cx||z!=cz) BlockUtil.set(w,x,cy+1,z, Material.JUNGLE_LEAVES);
        BlockUtil.set(w,cx,cy+1,cz+9, Material.BEACON);

    }
}
