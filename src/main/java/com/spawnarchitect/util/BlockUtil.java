package com.spawnarchitect.util;

import com.spawnarchitect.SpawnArchitect;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.concurrent.atomic.AtomicInteger;

public class BlockUtil {

    // Inheritable for FAWE async threads
    private static final InheritableThreadLocal<RotationContext> rotationContext = new InheritableThreadLocal<>();
    public static class RotationContext {
        final int cx, cz, rotation; final boolean mirrorX, mirrorZ;
        public RotationContext(int cx, int cz, int rotation, boolean mirrorX, boolean mirrorZ) { this.cx=cx; this.cz=cz; this.rotation=rotation; this.mirrorX=mirrorX; this.mirrorZ=mirrorZ; }
    }
    public static void setRotationContext(int cx, int cz, int rotation, boolean mirrorX, boolean mirrorZ) {
        if (rotation==0 && !mirrorX && !mirrorZ) rotationContext.remove();
        else rotationContext.set(new RotationContext(cx,cz,rotation%360,mirrorX,mirrorZ));
    }
    public static void clearRotationContext() { rotationContext.remove(); }

    // Animated capture — true layer-by-layer instead of instant
    public static class QueuedBlock {
        public final int x, y, z;
        public final org.bukkit.block.data.BlockData data;
        public QueuedBlock(int x, int y, int z, org.bukkit.block.data.BlockData data) { this.x=x; this.y=y; this.z=z; this.data=data; }
    }
    private static final ThreadLocal<java.util.List<QueuedBlock>> captureQueue = new ThreadLocal<>();
    private static final ThreadLocal<Location> captureCenter = new ThreadLocal<>();
    public static void startCapture(java.util.List<QueuedBlock> queue, Location center) {
        captureQueue.set(queue);
        captureCenter.set(center);
    }
    public static void stopCapture() { captureQueue.remove(); captureCenter.remove(); }
    public static void clearCapture() { captureQueue.remove(); captureCenter.remove(); }
    public static boolean isCapturing() { return captureQueue.get() != null; }

    // Single block - queued if capturing for animated, else direct
    public static void set(World w, int x, int y, int z, Material m) {
        if (w == null || m == null) return;
        if (y < w.getMinHeight() || y >= w.getMaxHeight()) return;
        RotationContext ctx = rotationContext.get();
        if (ctx != null) {
            int relX = x - ctx.cx;
            int relZ = z - ctx.cz;
            int[] t = RotationUtil.transform(relX, relZ, ctx.rotation, ctx.mirrorX, ctx.mirrorZ);
            x = ctx.cx + t[0];
            z = ctx.cz + t[1];
        }
        java.util.List<QueuedBlock> queue = captureQueue.get();
        if (queue != null) {
            try {
                org.bukkit.block.data.BlockData data = m.createBlockData();
                queue.add(new QueuedBlock(x, y, z, data));
            } catch (Exception e) {
                // Fallback: try direct if queue fails
                try {
                    Block b = w.getBlockAt(x,y,z);
                    if (b.getType() != m) b.setType(m, false);
                } catch (Exception ignored) {}
            }
            return;
        }
        try {
            Block b = w.getBlockAt(x,y,z);
            if (b.getType() != m) b.setType(m, false);
        } catch (Exception e) {
            if (Bukkit.getLogger().isLoggable(java.util.logging.Level.FINE))
                Bukkit.getLogger().fine("BlockUtil.set failed at "+x+","+y+","+z+": "+e.getMessage());
        }
    }

    // Batched fill - if area > 8000 blocks, split across ticks to avoid freeze
    public static void fill(World w, int x1,int y1,int z1,int x2,int y2,int z2, Material m) {
        if (w == null || m == null) return;
        int minX=Math.min(x1,x2), maxX=Math.max(x1,x2);
        int minY=Math.min(y1,y2), maxY=Math.max(y1,y2);
        int minZ=Math.min(z1,z2), maxZ=Math.max(z1,z2);
        long volume = (long)(maxX-minX+1)*(maxY-minY+1)*(maxZ-minZ+1);
        if (volume > 50000 && FAWEUtil.isFAWEAvailable()) {
            // Let FAWE handle large fills async if possible - fall back to batched sync
            fillBatched(w, minX, minY, minZ, maxX, maxY, maxZ, m);
        } else if (volume > 30000) {
            fillBatched(w, minX, minY, minZ, maxX, maxY, maxZ, m);
        } else {
            for (int x=minX; x<=maxX; x++)
                for (int y=minY; y<=maxY; y++)
                    for (int z=minZ; z<=maxZ; z++)
                        set(w,x,y,z,m);
        }
    }

    private static void fillBatched(World w, int minX,int minY,int minZ,int maxX,int maxY,int maxZ, Material m) {
        // If not on main thread, just do direct (FAWE async thread)
        if (!Bukkit.isPrimaryThread()) {
            for (int x=minX; x<=maxX; x++) for (int y=minY; y<=maxY; y++) for (int z=minZ; z<=maxZ; z++) set(w,x,y,z,m);
            return;
        }
        // Batched on main thread
        AtomicInteger x = new AtomicInteger(minX);
        Bukkit.getScheduler().runTaskTimer(SpawnArchitect.getInstance(), task -> {
            int batch = 0;
            while (x.get() <= maxX && batch < 4096) {
                int curX = x.getAndIncrement();
                for (int y=minY; y<=maxY; y++) for (int z=minZ; z<=maxZ; z++) { set(w,curX,y,z,m); batch++; }
            }
            if (x.get() > maxX) task.cancel();
        }, 0L, 1L);
    }

    public static void platform(World w, int cx,int y,int cz,int radius, Material floor) {
        if (w == null || floor == null) return;
        if (radius > 100) {
            // Large platform batched
            fill(w, cx-radius, y, cz-radius, cx+radius, y, cz+radius, floor);
        } else {
            for (int x=cx-radius; x<=cx+radius; x++)
                for (int z=cz-radius; z<=cz+radius; z++)
                    set(w,x,y,z,floor);
        }
    }

    public static void clearArea(World w, int cx,int cy,int cz,int size, int height, String terrain) {
        if (w == null) return;
        if (size <= 0 || height < 0) return;
        int r = Math.min(size/2, 250); // cap
        if (terrain == null) terrain = "CLEAR";
        int minY = Math.max(w.getMinHeight(), cy-4);
        int maxY = Math.min(w.getMaxHeight()-1, cy+height+20);
        // Guard huge clear
        long vol = (long)(r*2+5)*(r*2+5)*(maxY-minY+1);
        if (vol > 2000000) {
            Bukkit.getLogger().warning("[SpawnArchitect] clearArea too large ("+vol+" blocks) capped to 2M");
            maxY = minY + 30;
        }
        try {
            if ("CLEAR".equalsIgnoreCase(terrain)) {
                // Clear in batches to avoid freeze
                fill(w, cx-r-2, minY, cz-r-2, cx+r+2, maxY, cz+r+2, Material.AIR);
                // flat grass base - small, do direct
                for (int x=cx-r-2; x<=cx+r+2; x++)
                    for (int z=cz-r-2; z<=cz+r+2; z++) {
                        set(w,x,minY,z, Material.BEDROCK);
                        for (int y=minY+1; y<minY+3; y++) set(w,x,y,z, Material.DIRT);
                        set(w,x,minY+3,z, Material.GRASS_BLOCK);
                    }
                for (int x=cx-r; x<=cx+r; x++)
                    for (int z=cz-r; z<=cz+r; z++)
                        set(w,x,minY+3,z, Material.AIR);
            } else if ("PLATFORM".equalsIgnoreCase(terrain)) {
                for (int x=cx-r; x<=cx+r; x++)
                    for (int z=cz-r; z<=cz+r; z++)
                        for (int y=minY; y<=maxY; y++)
                            if (y != cy) set(w,x,y,z, Material.AIR);
            } else { // PRESERVE
                fill(w, cx-r, cy, cz-r, cx+r, cy+height+20, cz+r, Material.AIR);
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("clearArea failed: "+e.getMessage());
        }
    }

    public static Material mat(String name, Material fallback) {
        if (name == null) return fallback;
        try { return Material.valueOf(name); } catch (Exception e) { return fallback; }
    }
}
