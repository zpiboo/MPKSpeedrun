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

    public static double slabMethod(Vector2D start, Vector2D end, BoundingBox2D goal) {
        double[] startArr = new double[2];
        double[] endArr = new double[2];
        double[] direction = new double[2];
        double[] boxMin = new double[2];
        double[] boxMax = new double[2];

        startArr[0] = start.getX();
        startArr[1] = start.getY();
        endArr[0] = end.getX();
        endArr[1] = end.getY();

        boxMin[0] = goal.minX();
        boxMin[1] = goal.minY();
        boxMax[0] = goal.maxX();
        boxMax[1] = goal.maxY();

        for (int i = 0; i < 2; i++) {
            direction[i] = endArr[i] - startArr[i];
        }

        double tMin = 0.0;
        double tMax = 1.0;

        for (int i = 0; i < 2; i++) {
            double boxMinCoord = boxMin[i];
            double boxMaxCoord = boxMax[i];

            if (Math.abs(direction[i]) == 0) {
                // Line is parallel to edge
                if (startArr[i] < boxMinCoord || startArr[i] > boxMaxCoord) {
                    return 1.0;
                }
            } else {
                double t1 = (boxMinCoord - startArr[i]) / direction[i];
                double t2 = (boxMaxCoord - startArr[i]) / direction[i];

                if (t1 > t2) {
                    double temp = t1;
                    t1 = t2;
                    t2 = temp;
                }

                tMin = Math.max(tMin, t1);
                tMax = Math.min(tMax, t2);

                if (tMin > tMax) { return 1.0; }
            }
        }

        if (tMax < 0 || tMin > 1) {
            return 1.0;
        }

        return Math.max(tMin, 0.0);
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
     * Computes subtick in BOX mode in a given axis.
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

        // start is inside the goal
        if (Double.isNaN(xSubtick) && Double.isNaN(ySubtick))
            return Double.NaN;

        if (Double.isNaN(xSubtick)) return ySubtick;
        if (Double.isNaN(ySubtick)) return xSubtick;

        return Math.max(xSubtick, ySubtick);
    }
}
