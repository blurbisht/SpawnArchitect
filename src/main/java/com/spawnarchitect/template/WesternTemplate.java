package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class WesternTemplate implements SpawnTemplate {
    @Override public String getId() { return "WESTERN"; }
    @Override public String getDisplayName() { return "&6&lWestern Town"; }
    @Override public String getDescription() { return "Saloon, tumbleweed and desert"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.SANDSTONE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f120x120", "", "&eLeft: Instant &7| &eRight: Animated"));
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
Material sand=Material.SANDSTONE, wood=Material.OAK_PLANKS; BlockUtil.platform(w,cx,cy,cz,r, sand); BlockUtil.fill(w,cx-5,cy+1,cz-5,cx+5,cy+4,cz+5, wood); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
