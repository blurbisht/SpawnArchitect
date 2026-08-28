package com.spawnarchitect.util;

import org.bukkit.util.Vector;

public class RotationUtil {

    // Rotate XZ around center, Y unchanged. Rotation 0,90,180,270 and mirrorX/Z
    public static int[] rotate(int x, int z, int rotation) {
        rotation = ((rotation % 360) + 360) % 360;
        switch (rotation) {
            case 90: return new int[]{-z, x};
            case 180: return new int[]{-x, -z};
            case 270: return new int[]{z, -x};
            default: return new int[]{x, z};
        }
    }

    public static int[] mirror(int x, int z, boolean mirrorX, boolean mirrorZ) {
        if (mirrorX) x = -x;
        if (mirrorZ) z = -z;
        return new int[]{x, z};
    }

    public static int[] transform(int x, int z, int rotation, boolean mirrorX, boolean mirrorZ) {
        int[] m = mirror(x, z, mirrorX, mirrorZ);
        return rotate(m[0], m[1], rotation);
    }
}
