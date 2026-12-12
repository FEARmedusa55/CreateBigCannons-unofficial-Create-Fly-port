package rbasamoyai.createbigcannons.client;

import com.mojang.math.Axis;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlock;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;

/** The shafts, turntable and cannon cradle of the mount. */
class CannonMountRenderers {
    private static final PartialModel ROTATING_MOUNT =
            PartialModel.of(CreateBigCannons.resource("block/cannon_mount/rotating_mount"));
    private static final PartialModel CARRIAGE_AXLE =
            PartialModel.of(CreateBigCannons.resource("block/cannon_carriage/carriage_axle"));

    /** Partial models must exist before models load, so touch this class during client start. */
    static void load() {
    }

    static void mount(CannonMountBlockEntity be, PartsRenderer.Painter<CannonMountBlockEntity> painter) {
        BlockState state = painter.state().blockState;
        Direction vertical = state.getValue(CannonMountBlock.VERTICAL_DIRECTION);
        boolean upsideDown = vertical == Direction.UP;

        KineticBlockEntity yawInput = be.getYawInterface();
        painter.turned(CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, vertical), Direction.Axis.Y,
                KineticBlockEntityRenderer.getAngleForBe(yawInput, painter.state().blockPos, Direction.Axis.Y));

        Direction.Axis pitchAxis = ((CannonMountBlock) state.getBlock()).getRotationAxis(state);
        KineticBlockEntity pitchInput = be.getPitchInterface();
        painter.turned(CachedBuffers.block(KineticBlockEntityRenderer.KINETIC_BLOCK,
                        KineticBlockEntityRenderer.shaft(pitchAxis)), pitchAxis,
                KineticBlockEntityRenderer.getAngleForBe(pitchInput, painter.state().blockPos, pitchAxis));

        float time = AnimationTickHolder.getPartialTicks(be.getLevel()) - 1;
        float yaw = be.getYawOffset(time);
        Quaternionf turn = upsideDown
                ? Axis.ZP.rotationDegrees(180).mul(Axis.YP.rotationDegrees(yaw))
                : Axis.YP.rotationDegrees(-yaw);
        SuperByteBuffer table = CachedBuffers.partial(ROTATING_MOUNT, state);
        table.translate(0.0f, upsideDown ? -1.0f : 1.0f, 0.0f).rotateCentered(turn);
        painter.turned(table, Direction.Axis.Y, 0);

        float pitch = be.getPitchOffset(time);
        Quaternionf tilt = new Quaternionf(turn).mul(Axis.XP.rotationDegrees(upsideDown ? pitch : -pitch));
        SuperByteBuffer axle = CachedBuffers.partialFacing(CARRIAGE_AXLE, state, Direction.NORTH);
        axle.translate(0.0f, upsideDown ? -2.0f : 2.0f, 0.0f).rotateCentered(tilt);
        painter.turned(axle, Direction.Axis.Y, 0);
    }
}
