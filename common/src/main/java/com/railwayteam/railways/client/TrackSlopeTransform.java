package com.railwayteam.railways.client;

import com.simibubi.create.content.trains.track.TrackShape;
import java.util.function.UnaryOperator;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Create's track-smoothing geometry, adapted to native immutable quad positions.
 * Original algorithm: Creators-of-Create/Create, TrackModel (MIT; see licenses).
 */
public final class TrackSlopeTransform {
    private TrackSlopeTransform() {}
    public static UnaryOperator<Vec3> create(TrackShape shape, double signedAngle) {
        double angle = Math.abs(signedAngle);
        boolean flip = signedAngle < 0;
        double horizontal = switch (shape) { case XO -> 0; case PD -> 45; case ZO -> 90; case ND -> 135; default -> 0; };
        Vec3 vertical = new Vec3(0, -0.25, 0);
        Vec3 diagonal = shape == TrackShape.ND || shape == TrackShape.PD
                ? new Vec3((Mth.SQRT_OF_TWO - 1) / 2, 0, 0) : Vec3.ZERO;
        return position -> {
            Vec3 value = rotateCentered(position.add(vertical), horizontal, Direction.Axis.Y);
            value = rotate(value.add(diagonal), angle, Direction.Axis.Z).subtract(diagonal);
            return rotateCentered(value, -horizontal + (flip ? 180 : 0), Direction.Axis.Y).subtract(vertical);
        };
    }
    private static Vec3 rotateCentered(Vec3 value, double degrees, Direction.Axis axis) {
        return rotate(value.add(-0.5, -0.5, -0.5), degrees, axis).add(0.5, 0.5, 0.5);
    }
    private static Vec3 rotate(Vec3 value, double degrees, Direction.Axis axis) {
        double radians = Math.toRadians(degrees), sin = Math.sin(radians), cos = Math.cos(radians);
        return switch (axis) {
            case X -> new Vec3(value.x, value.y * cos - value.z * sin, value.z * cos + value.y * sin);
            case Y -> new Vec3(value.x * cos + value.z * sin, value.y, value.z * cos - value.x * sin);
            case Z -> new Vec3(value.x * cos - value.y * sin, value.y * cos + value.x * sin, value.z);
        };
    }
}
