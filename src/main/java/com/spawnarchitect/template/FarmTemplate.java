package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class FarmTemplate implements SpawnTemplate {
    @Override public String getId() { return "FARM"; }
    @Override public String getDisplayName() { return "&a&lFarm Village"; }
    @Override public String getDescription() { return "Barn, crops and windmill"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.HAY_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f130x130", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 130; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material hay=Material.HAY_BLOCK, barn=Material.RED_CONCRETE; BlockUtil.platform(w,cx,cy,cz,r, Material.GRASS_BLOCK); BlockUtil.fill(w,cx-6,cy+1,cz-6,cx+6,cy+4,cz+6, barn); for(int x=cx-10;x<=cx+10;x++) for(int z=cz+8;z<=cz+12;z++) BlockUtil.set(w,x,cy,z, Material.FARMLAND); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
