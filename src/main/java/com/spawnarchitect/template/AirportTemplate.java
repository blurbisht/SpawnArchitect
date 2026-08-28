package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class AirportTemplate implements SpawnTemplate {
    @Override public String getId() { return "AIRPORT"; }
    @Override public String getDisplayName() { return "&f&lAirport Hub"; }
    @Override public String getDescription() { return "Runway, terminal and tower"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.GRAY_CONCRETE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f140x140", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 140; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material gray=Material.GRAY_CONCRETE, white=Material.WHITE_CONCRETE; BlockUtil.platform(w,cx,cy,cz,r, gray); for(int x=cx-r;x<=cx+r;x++) BlockUtil.set(w,x,cy,cz, white); BlockUtil.fill(w,cx-5,cy+1,cz-8,cx+5,cy+4,cz-4, Material.QUARTZ_BLOCK); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
