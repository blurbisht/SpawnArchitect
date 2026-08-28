package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class MushroomTemplate implements SpawnTemplate {
    @Override public String getId() { return "MUSHROOM"; }
    @Override public String getDisplayName() { return "&c&lMushroom Isle"; }
    @Override public String getDescription() { return "Giant mushrooms and spores"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.RED_MUSHROOM_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f110x110", "", "&eLeft: Instant &7| &eRight: Animated"));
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
Material mush=Material.RED_MUSHROOM_BLOCK, myc=Material.MYCELIUM; BlockUtil.platform(w,cx,cy,cz,r, myc); for(int y=cy+1;y<=cy+5;y++) BlockUtil.set(w,cx,y,cz, Material.MUSHROOM_STEM); BlockUtil.fill(w,cx-3,cy+6,cz-3,cx+3,cy+6,cz+3, mush); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
