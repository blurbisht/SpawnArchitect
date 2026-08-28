package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class SpaceTemplate implements SpawnTemplate {
    @Override public String getId() { return "SPACE"; }
    @Override public String getDisplayName() { return "&0&lSpace Station"; }
    @Override public String getDescription() { return "Rocket, planets and stars"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.BLACK_CONCRETE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f120x120", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 120; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material black=Material.BLACK_CONCRETE, star=Material.GLOWSTONE; BlockUtil.platform(w,cx,cy,cz,r, black); for(int x=cx-3;x<=cx+3;x++) for(int z=cz-3;z<=cz+3;z++) if(Math.abs(x-cx)+Math.abs(z-cz)<4) BlockUtil.set(w,x,cy+5,z, Material.IRON_BLOCK); BlockUtil.set(w,cx,cy+6,cz, star); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
