package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class IceCastleTemplate implements SpawnTemplate {
    @Override public String getId() { return "ICECASTLE"; }
    @Override public String getDisplayName() { return "&b&lIce Castle"; }
    @Override public String getDescription() { return "Frozen palace and aurora"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.ICE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f135x135", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 135; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material ice=Material.PACKED_ICE, snow=Material.SNOW_BLOCK; BlockUtil.platform(w,cx,cy,cz,r, snow); for(int x=cx-r;x<=cx+r;x+=4) for(int z=cz-r;z<=cz+r;z+=4) for(int y=cy+1;y<=cy+8;y++) BlockUtil.set(w,x,y,z, ice); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
