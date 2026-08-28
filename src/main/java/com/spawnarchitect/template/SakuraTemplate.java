package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class SakuraTemplate implements SpawnTemplate {
    @Override public String getId() { return "SAKURA"; }
    @Override public String getDisplayName() { return "&d&lSakura Garden"; }
    @Override public String getDescription() { return "Cherry blossoms and zen pond"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.PINK_WOOL, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f120x120", "", "&eLeft: Instant &7| &eRight: Animated"));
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
Material pink=Material.PINK_WOOL, log=BlockUtil.mat("CHERRY_LOG", Material.OAK_LOG); BlockUtil.platform(w,cx,cy,cz,r, Material.GRASS_BLOCK); for(int y=cy+1;y<=cy+6;y++) BlockUtil.set(w,cx,y,cz, log); for(int dx=-4;dx<=4;dx++) for(int dz=-4;dz<=4;dz++) if(Math.abs(dx)+Math.abs(dz)<5) BlockUtil.set(w,cx+dx,cy+7,cz+dz, pink); BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
