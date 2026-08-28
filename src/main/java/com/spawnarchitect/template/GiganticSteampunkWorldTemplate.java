package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class GiganticSteampunkWorldTemplate implements SpawnTemplate {
    @Override public String getId() { return "GIGANTIC_STEAMPUNK_WORLD"; }
    @Override public String getDisplayName() { return "&6&lGigantic Steampunk"; }
    @Override public String getDescription() { return "Steampunk world"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(BlockUtil.mat("COPPER_BLOCK", Material.STONE), getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f295x295 (Gigantic)", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 295; }
    @Override public int getHeight() { return 20; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
        // Scaled build - size aware
        Material primary = BlockUtil.mat("COPPER_BLOCK", Material.STONE);
        Material secondary = Material.STONE_BRICKS;
        Material beaconMat = Material.BEACON;
        // Platform
        BlockUtil.platform(w, cx, cy, cz, r, primary);
        // Center beacon
        BlockUtil.set(w, cx, cy+1, cz, beaconMat);
        BlockUtil.set(w, cx, cy, cz, Material.EMERALD_BLOCK);
        // Size-scaled walls
        int wallH = ctx.height > 0 ? Math.min(ctx.height, 8) : 4;
        if (ctx.size >= 180) wallH = 8;
        else if (ctx.size >= 100) wallH = 5;
        else wallH = 3;
        for(int x=cx-r; x<=cx+r; x++){ for(int y=cy+1; y<=cy+wallH; y++){ BlockUtil.set(w,x,y,cz-r, secondary); BlockUtil.set(w,x,y,cz+r, secondary); } }
        for(int z=cz-r; z<=cz+r; z++){ for(int y=cy+1; y<=cy+wallH; y++){ BlockUtil.set(w,cx-r,y,z, secondary); BlockUtil.set(w,cx+r,y,z, secondary); } }
        // Corner accent
        int cr = Math.min(3, r/10+2);
        for(int[] c : new int[][]{{cx-r,cz-r},{cx+r,cz-r},{cx-r,cz+r},{cx+r,cz+r}}){ for(int dx=-cr; dx<=cr; dx++) for(int dz=-cr; dz<=cr; dz++) for(int y=cy+1; y<=cy+wallH+2; y++) if(Math.abs(dx)==cr||Math.abs(dz)==cr) BlockUtil.set(w,c[0]+dx,y,c[1]+dz, primary); }
        // Gate
        for(int y=cy+1; y<=cy+3; y++) for(int x=cx-2; x<=cx+2; x++) BlockUtil.set(w,x,y,cz-r, Material.AIR);
    }
}
