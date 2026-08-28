package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class PirateTemplate implements SpawnTemplate {
    @Override public String getId() { return "PIRATE"; }
    @Override public String getDisplayName() { return "&6&lPirate Cove"; }
    @Override public String getDescription() { return "Docked ship, crates and cannons"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.OAK_PLANKS, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f125x125", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 125; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material wood=Material.OAK_PLANKS, ship=Material.DARK_OAK_PLANKS; BlockUtil.platform(w,cx,cy,cz,r, Material.SAND); BlockUtil.fill(w,cx-8,cy+1,cz-2,cx+8,cy+4,cz+6, ship); for(int y=cy+5;y<=cy+10;y++) BlockUtil.set(w,cx,y,cz, Material.OAK_FENCE); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
