package io.github.zpiboo.mpkspeedrun.util.api_compat;

import io.github.kurrycat.mpkmod.util.Vector2D;
import io.github.kurrycat.mpkmod.util.Vector3D;
import io.github.zpiboo.mpkspeedrun.util.misc.Axis;

public class VectorUtil {
    public static double get3DCoord(Vector3D vec, Axis axis) {
        switch (axis) {
            case X: return vec.getX();
            case Y: return vec.getY();
            case Z: return vec.getZ();
        }
        throw new IllegalStateException("Unexpected axis: " + axis);
    }
    public static void set3DCoord(Vector3D vec, Axis axis, double value) {
        switch (axis) {
            case X: vec.setX(value); break;
            case Y: vec.setY(value); break;
            case Z: vec.setZ(value); break;
        }
    }

    public static double get2DCoord(Vector2D vec, Axis axis) {
        switch (axis) {
            case X: return vec.getX();
            case Y: return vec.getY();
        }
        throw new IllegalStateException("Unexpected axis: " + axis);
    }
    public static void set2DCoord(Vector2D vec, Axis axis, double value) {
        switch (axis) {
            case X: vec.setX(value); break;
            case Y: vec.setY(value); break;

            default: throw new IllegalStateException("Unexpected axis: " + axis);
        }
    }
}
