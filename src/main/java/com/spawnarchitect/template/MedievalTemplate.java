package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Arrays;

public class MedievalTemplate implements SpawnTemplate {
    @Override public String getId() { return "MEDIEVAL"; }
    @Override public String getDisplayName() { return "&8&lMedieval Village"; }
    @Override public String getDescription() { return "Timbered houses and market stalls"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.STONE_BRICKS, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f130x130", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 130; }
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

        Material wood=Material.OAK_PLANKS, log=Material.OAK_LOG, cob=Material.COBBLESTONE;
        BlockUtil.platform(w,cx,cy,cz,r, Material.GRASS_BLOCK);
        // path
        for(int z=cz-r; z<=cz+r; z++) for(int x=cx-2; x<=cx+2; x++) BlockUtil.set(w,x,cy,z, Material.GRAVEL);
        // houses around
        for(int[] pos: new int[][]{{-r/2,0},{r/2,0},{0,-r/2},{0,r/2}}){
            int hx=cx+pos[0], hz=cz+pos[1];
            BlockUtil.fill(w,hx-3,cy+1,hz-3,hx+3,cy+3,hz+3, cob);
            for(int y=cy+4; y<=cy+6; y++){ BlockUtil.fill(w,hx-2,y,hz-2,hx+2,y,hz+2, wood); }
            for(int y=cy+1; y<=cy+3; y++){ BlockUtil.set(w,hx-3,y,hz, Material.AIR); BlockUtil.set(w,hx,y,hz-3, Material.AIR); }
            BlockUtil.set(w,hx,cy+1,hz, Material.CRAFTING_TABLE);
        }
        BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
        BlockUtil.set(w,cx,cy,cz, Material.GOLD_BLOCK);

    }
}
