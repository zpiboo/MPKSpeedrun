package io.github.zpiboo.mpkspeedrun.util.misc;

import io.github.kurrycat.mpkmod.util.BoundingBox2D;
import io.github.kurrycat.mpkmod.util.BoundingBox3D;
import io.github.kurrycat.mpkmod.util.Vector2D;
import io.github.kurrycat.mpkmod.util.Vector3D;

public class XZGeometry {
    public static Vector2D xzVec(Vector3D vec) {
        return new Vector2D(vec.getZ(), vec.getX());
    }

    public static BoundingBox2D xzBox(BoundingBox3D box) {
        return new BoundingBox2D(
                xzVec(box.getMin()),
                xzVec(box.getMax())
        );
    }

    public static double proportion(double a, double b, double x) {
        return (a - x) / (a - b);
    }

    /**
     * Computes subtick in position mode in a given axis.
     *
     * @param axis the axis to compute the subtick along; either X or Y
     * @param start the position that is outside the goal
     * @param end the position that is inside the goal
     * @param goal the goal box
     *
     * @return the computed subtick if the start box is outside the goal in the given {@code axis}; {@code Double.NaN} otherwise
     */
    private static double posSubtickForAxis(Axis axis, Vector2D start, Vector2D end, BoundingBox2D goal) {
        double startCoord = get2DCoord(axis, start);
        double endCoord = get2DCoord(axis, end);

        double goalCoord;
        double minGoal = get2DCoord(axis, goal.getMin());
        double maxGoal = get2DCoord(axis, goal.getMax());

        if (startCoord < minGoal) {
            goalCoord = minGoal;
        } else if (startCoord > maxGoal) {
            goalCoord = maxGoal;
        } else {
            return Double.NaN;
        }

        return proportion(startCoord, endCoord, goalCoord);
    }

    public static double posSubtick(Vector2D start, Vector2D end, BoundingBox2D goal) {
        double xSubtick = posSubtickForAxis(Axis.X, start, end, goal);
        double ySubtick = posSubtickForAxis(Axis.Y, start, end, goal);

        // start is inside the goal (above/below)
        if (Double.isNaN(xSubtick) && Double.isNaN(ySubtick))
            return Double.NaN;

        if (Double.isNaN(xSubtick)) return ySubtick;
        if (Double.isNaN(ySubtick)) return xSubtick;

        return Math.max(xSubtick, ySubtick);
    }

    // TODO: move this over to a dedicated util class
    private static double get2DCoord(Axis axis, Vector2D vec) {
        switch (axis) {
            case X: return vec.getX();
            case Y: return vec.getY();

            default: return Double.NaN;
        }
    }

    /**
     * Computes subtick in box mode in a given axis.
     *
     * @param axis the axis to compute the subtick along; either X or Y
     * @param start the box that is outside the goal
     * @param end the box that is inside the goal
     * @param goal the goal box
     *
     * @return the computed subtick if the start box is outside the goal in the given {@code axis}; {@code Double.NaN} otherwise
     */
    private static double boxSubtickForAxis(Axis axis, BoundingBox2D start, BoundingBox2D end, BoundingBox2D goal) {
        assert axis == Axis.X || axis == Axis.Y;

        double startCoord;
        double minStart = get2DCoord(axis, start.getMin());
        double maxStart = get2DCoord(axis, start.getMax());

        double endCoord;
        double minEnd = get2DCoord(axis, end.getMin());
        double maxEnd = get2DCoord(axis, end.getMax());

        double goalCoord;
        double minGoal = get2DCoord(axis, goal.getMin());
        double maxGoal = get2DCoord(axis, goal.getMax());

        if (maxStart < minGoal) {
            startCoord = maxStart;
            endCoord = maxEnd;

            goalCoord = minGoal;
        } else if (minStart > maxGoal) {
            startCoord = minStart;
            endCoord = minEnd;

            goalCoord = maxGoal;
        } else {
            return Double.NaN;
        }

        return proportion(startCoord, endCoord, goalCoord);
    }

    public static double boxSubtick(BoundingBox2D start, BoundingBox2D end, BoundingBox2D goal) {
        double xSubtick = boxSubtickForAxis(Axis.X, start, end, goal);
        double ySubtick = boxSubtickForAxis(Axis.Y, start, end, goal);

        // start is inside the goal (above/below)
        if (Double.isNaN(xSubtick) && Double.isNaN(ySubtick))
            return Double.NaN;

        if (Double.isNaN(xSubtick)) return ySubtick;
        if (Double.isNaN(ySubtick)) return xSubtick;

        return Math.max(xSubtick, ySubtick);
    }
}
