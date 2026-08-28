package com.spawnarchitect.template;

import com.spawnarchitect.util.BlockUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Arrays;

public class PrisonTemplate implements SpawnTemplate {
    @Override public String getId() { return "PRISON"; }
    @Override public String getDisplayName() { return "&8&lPrison Yard"; }
    @Override public String getDescription() { return "Cells, walls and watchtower"; }
    @Override public MaterialIcon getIcon() {
        return new MaterialIcon(Material.IRON_BLOCK, getDisplayName(), Arrays.asList("&7" + getDescription(), "&7Size: &f135x135", "", "&eLeft: Instant &7| &eRight: Animated"));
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
Material iron=Material.IRON_BLOCK, stone=Material.STONE_BRICKS; BlockUtil.platform(w,cx,cy,cz,r, stone); for(int x=cx-r;x<=cx+r;x++){BlockUtil.set(w,x,cy+1,cz-r, iron); BlockUtil.set(w,x,cy+1,cz+r, iron);} for(int z=cz-r;z<=cz+r;z++){BlockUtil.set(w,cx-r,cy+1,z, iron); BlockUtil.set(w,cx+r,cy+1,z, iron);} BlockUtil.set(w,cx,cy+1,cz, Material.BEACON);
    }
}
