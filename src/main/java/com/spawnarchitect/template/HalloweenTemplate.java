package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class HalloweenTemplate implements SpawnTemplate {
    @Override public String getId() { return "HALLOWEEN"; }
    @Override public String getDisplayName() { return "&6&lHalloween Town"; }
    @Override public String getDescription() { return "Haunted pumpkins and fog"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.PUMPKIN, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f115x115", "", "&eLeft: Instant &7| &eRight: Animated"));
    }
    @Override public int getSize() { return 115; }
    @Override public int getHeight() { return 12; }
    @Override public void build(Location center, BuildContext ctx) {
        World w = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int r = ctx.size / 2;
        BlockUtil.clearArea(w, cx, cy, cz, ctx.size, ctx.height, ctx.terrain);
Material pump=Material.PUMPKIN, soul=Material.SOUL_SAND; BlockUtil.platform(w,cx,cy,cz,r, soul); for(int x=cx-4;x<=cx+4;x+=2) BlockUtil.set(w,x,cy+1,cz, pump); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
