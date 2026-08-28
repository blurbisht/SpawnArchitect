package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class SkyTemplate implements SpawnTemplate {
    @Override public String getId() { return "SKY"; }
    @Override public String getDisplayName() { return "&b&lSky Hub"; }
    @Override public String getDescription() { return "Floating clouds and light quartz paths"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.WHITE_CONCRETE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f95x95", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 95; }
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

        Material cloud=Material.WHITE_CONCRETE, quartz=Material.QUARTZ_BLOCK;
        BlockUtil.clearArea(w,cx,cy,cz,ctx.size, h, "PLATFORM"); // keep sky void
        // central cloud platform
        for(int x=cx-r; x<=cx+r; x++) for(int z=cz-r; z<=cz+r; z++) if((x-cx)*(x-cx)+(z-cz)*(z-cz) <= r*r*0.6) BlockUtil.set(w,x,cy,z, cloud);
        for(int x=cx-r/2; x<=cx+r/2; x++) for(int z=cz-r/2; z<=cz+r/2; z++) if(Math.abs(x-cx)+Math.abs(z-cz)<r/2) BlockUtil.set(w,x,cy+1,z, quartz);
        // floating mini islands
        for(int[] o: new int[][]{{r,0},{-r,0},{0,r}}) { for(int x=o[0]+cx-3; x<=o[0]+cx+3; x++) for(int z=o[1]+cz-3; z<=o[1]+cz+3; z++) BlockUtil.set(w,x,cy,z, cloud); }
        BlockUtil.set(w,cx,cy+2,cz, Material.BEACON);

    }
}
