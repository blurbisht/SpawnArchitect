package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class CyberTemplate implements SpawnTemplate {
    @Override public String getId() { return "CYBER"; }
    @Override public String getDisplayName() { return "&b&lCyber City"; }
    @Override public String getDescription() { return "Neon circuits and holograms"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.CYAN_CONCRETE, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f115x115", "", "&eLeft: Instant &7| &eRight: Animated"));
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
Material cyan=Material.CYAN_CONCRETE, black=Material.BLACK_CONCRETE; BlockUtil.platform(w,cx,cy,cz,r, black); for(double a=0;a<Math.PI*2;a+=Math.PI/8){int x=(int)(cx+Math.cos(a)*(r-4)), z=(int)(cz+Math.sin(a)*(r-4)); for(int y=cy+1;y<=cy+5;y++) BlockUtil.set(w,x,y,z, cyan);} BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
