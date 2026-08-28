package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class KingdomTemplate implements SpawnTemplate {
    @Override public String getId() { return "KINGDOM"; }
    @Override public String getDisplayName() { return "&6&lKingdom Hub"; }
    @Override public String getDescription() { return "Majestic castle with towers and throne"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.GOLD_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f120x120", "", "&eLeft: Instant &7| &eRight: Animated"));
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

        // Kingdom: outer wall, 4 towers, throne
        Material wall = Material.STONE_BRICKS, wall2 = Material.COBBLESTONE, floor = Material.POLISHED_ANDESITE;
        BlockUtil.platform(w, cx, cy, cz, r, floor);
        // outer wall
        for(int x=cx-r; x<=cx+r; x++){ BlockUtil.set(w,x,cy+1,cz-r, wall); BlockUtil.set(w,x,cy+1,cz+r, wall); }
        for(int z=cz-r; z<=cz+r; z++){ BlockUtil.set(w,cx-r,cy+1,z, wall); BlockUtil.set(w,cx+r,cy+1,z, wall); }
        for(int x=cx-r; x<=cx+r; x++) for(int y=cy+1; y<=cy+4; y++){ BlockUtil.set(w,x,y,cz-r, wall); BlockUtil.set(w,x,y,cz+r, wall); }
        for(int z=cz-r; z<=cz+r; z++) for(int y=cy+1; y<=cy+4; y++){ BlockUtil.set(w,cx-r,y,z, wall); BlockUtil.set(w,cx+r,y,z, wall); }
        // crenellations
        for(int x=cx-r; x<=cx+r; x+=2){ BlockUtil.set(w,x,cy+5,cz-r, wall); BlockUtil.set(w,x,cy+5,cz+r, wall); }
        for(int z=cz-r; z<=cz+r; z+=2){ BlockUtil.set(w,cx-r,cy+5,z, wall); BlockUtil.set(w,cx+r,cy+5,z, wall); }
        // 4 corner towers 5x5
        int[][] corners = {{cx-r,cz-r},{cx+r,cz-r},{cx-r,cz+r},{cx+r,cz+r}};
        for(int[] c: corners){ for(int dx=-2; dx<=2; dx++) for(int dz=-2; dz<=2; dz++) for(int y=cy+1; y<=cy+9; y++) if(Math.abs(dx)==2||Math.abs(dz)==2) BlockUtil.set(w,c[0]+dx,y,c[1]+dz, wall); BlockUtil.set(w,c[0],cy+10,c[1], Material.GOLD_BLOCK); }
        // gate
        for(int y=cy+1; y<=cy+3; y++) for(int x=cx-2; x<=cx+2; x++) BlockUtil.set(w,x,y,cz-r, Material.AIR);
        BlockUtil.set(w,cx,cy+1,cz-r+1, Material.OAK_DOOR);
        // throne center
        BlockUtil.fill(w,cx-1,cy+1,cz,cx+1,cy+1,cz+2, Material.GOLD_BLOCK);
        BlockUtil.set(w,cx,cy+2,cz+1, Material.GOLD_BLOCK);
        for(int y=cy+1; y<=cy+4; y++) BlockUtil.set(w,cx,y,cz+3, Material.GOLD_BLOCK);
        // spawn point
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
        BlockUtil.set(w,cx,cy,cz, Material.EMERALD_BLOCK);

    }
}
