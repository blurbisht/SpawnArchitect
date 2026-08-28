package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class CandyTemplate implements SpawnTemplate {
    @Override public String getId() { return "CANDY"; }
    @Override public String getDisplayName() { return "&d&lCandy Land"; }
    @Override public String getDescription() { return "Sweet pastel sugar world"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.PINK_CONCRETE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f110x110", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 110; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material pink=Material.PINK_CONCRETE, white=Material.WHITE_CONCRETE; BlockUtil.platform(w,cx,cy,cz,r, pink); for(int x=cx-r;x<=cx+r;x+=4) for(int z=cz-r;z<=cz+r;z+=4) BlockUtil.set(w,x,cy+1,z, white); BlockUtil.fill(w,cx-3,cy+1,cz-3,cx+3,cy+5,cz+3, Material.CAKE); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
