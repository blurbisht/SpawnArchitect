package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class FantasyTemplate implements SpawnTemplate {
    @Override public String getId() { return "FANTASY"; }
    @Override public String getDisplayName() { return "&d&lFantasy Realm"; }
    @Override public String getDescription() { return "Enchanted crystals and floating arches"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.AMETHYST_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f140x140", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 140; }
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

        Material floor=Material.PURPUR_BLOCK, crystal=Material.AMETHYST_BLOCK, glow=Material.GLOWSTONE;
        BlockUtil.platform(w,cx,cy,cz,r, floor);
        // amethyst circle
        for(double a=0; a<Math.PI*2; a+=Math.PI/12){ int x=(int)(cx+Math.cos(a)*(r-5)); int z=(int)(cz+Math.sin(a)*(r-5)); for(int y=cy+1; y<=cy+6; y++) BlockUtil.set(w,x,y,z, crystal); }
        // floating arches
        for(int[] p: new int[][]{{r/2,0},{-r/2,0},{0,r/2},{0,-r/2}}){
            for(int y=0; y<6; y++) BlockUtil.set(w,cx+p[0],cy+1+y,cz+p[1]+y, Material.QUARTZ_PILLAR);
        }
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
        BlockUtil.set(w,cx,cy,cz, Material.DIAMOND_BLOCK);
        BlockUtil.fill(w,cx-1,cy+7,cz-1,cx+1,cy+7,cz+1, glow);

    }
}
