package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class DesertTemplate implements SpawnTemplate {
    @Override public String getId() { return "DESERT"; }
    @Override public String getDisplayName() { return "&e&lDesert Oasis"; }
    @Override public String getDescription() { return "Pyramid, palm and sandstone bazaar"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.SANDSTONE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f100x100", "", "&eLeft: Instant &7| &eRight: Animated"));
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

        Material sand=Material.SANDSTONE, cactus=Material.CACTUS, wood=Material.BIRCH_PLANKS;
        BlockUtil.platform(w,cx,cy,cz,r, Material.SAND);
        for(int x=cx-r; x<=cx+r; x++) for(int z=cz-r; z<=cz+r; z++) if(x==cx-r||x==cx+r||z==cz-r||z==cz+r) for(int y=cy+1; y<=cy+4; y++) BlockUtil.set(w,x,y,z, sand);
        // pyramid center
        for(int y=0; y<6; y++) BlockUtil.fill(w,cx-5+y,cy+1+y,cz-5+y,cx+5-y,cy+1+y,cz+5-y, sand);
        BlockUtil.set(w,cx,cy+7,cz, Material.GOLD_BLOCK);
        for(int i=0;i<4;i++) BlockUtil.set(w,cx+(i*3)-4,cy+1,cz+r-2, cactus);
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);

    }
}
