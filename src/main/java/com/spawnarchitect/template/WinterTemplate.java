package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class WinterTemplate implements SpawnTemplate {
    @Override public String getId() { return "WINTER"; }
    @Override public String getDisplayName() { return "&f&lWinter Wonderland"; }
    @Override public String getDescription() { return "Ice palace and snowmen"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.SNOW_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f110x110", "", "&eLeft: Instant &7| &eRight: Animated"));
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

        Material snow=Material.SNOW_BLOCK, ice=Material.PACKED_ICE, spruce=Material.SPRUCE_LOG;
        BlockUtil.platform(w,cx,cy,cz,r, snow);
        for(int x=cx-r; x<=cx+r; x++) for(int z=cz-r; z<=cz+r; z++) if(x==cx-r||x==cx+r||z==cz-r||z==cz+r) for(int y=cy+1; y<=cy+3; y++) BlockUtil.set(w,x,y,z, ice);
        // igloo
        for(int dx=-4; dx<=4; dx++) for(int dz=-4; dz<=4; dz++) if(dx*dx+dz*dz<=20) for(int y=0; y<4; y++) BlockUtil.set(w,cx+dx,cy+1+y,cz+dz+10, snow);
        BlockUtil.set(w,cx,cy+2,cz+10, Material.AIR); BlockUtil.set(w,cx,cy+1,cz+10, Material.AIR);
        // christmas tree
        for(int y=cy+1; y<=cy+7; y++) BlockUtil.set(w,cx+12,y,cz, spruce);
        for(int rad=3; rad>=0; rad--) for(int y=0; y<2; y++) for(int dx=-rad; dx<=rad; dx++) for(int dz=-rad; dz<=rad; dz++) if(Math.abs(dx)+Math.abs(dz)<=rad) BlockUtil.set(w,cx+12+dx,cy+3+ (3-rad)*2 +y,cz+dz, Material.SPRUCE_LEAVES);
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);

    }
}
