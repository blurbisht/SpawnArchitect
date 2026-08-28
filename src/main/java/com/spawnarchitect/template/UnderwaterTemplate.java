package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class UnderwaterTemplate implements SpawnTemplate {
    @Override public String getId() { return "UNDERWATER"; }
    @Override public String getDisplayName() { return "&3&lUnderwater Dome"; }
    @Override public String getDescription() { return "Glass dome, coral and sea lanterns"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.PRISMARINE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f90x90", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 90; }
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

        Material prism=Material.PRISMARINE, lantern=Material.SEA_LANTERN, glass=Material.GLASS;
        BlockUtil.platform(w,cx,cy,cz,r, Material.SAND);
        // fill water dome area
        for(int x=cx-r; x<=cx+r; x++) for(int z=cz-r; z<=cz+r; z++) for(int y=cy+1; y<=cy+10; y++) if((x-cx)*(x-cx)+(z-cz)*(z-cz) <= r*r-10) BlockUtil.set(w,x,y,z, Material.WATER);
        // glass dome
        for(double a=0; a<Math.PI*2; a+=Math.PI/32) for(int y=0; y<8; y++){ int x=(int)(cx+Math.cos(a)*(r-3)); int z=(int)(cz+Math.sin(a)*(r-3)); BlockUtil.set(w,x,cy+1+y,z, glass); if(y>4) BlockUtil.set(w,x,cy+1+y,z, lantern); }
        // coral
        for(int i=0;i<5;i++) BlockUtil.set(w,cx+(i*4)-8,cy+1,cz+8, Material.BRAIN_CORAL_BLOCK);
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);

    }
}
