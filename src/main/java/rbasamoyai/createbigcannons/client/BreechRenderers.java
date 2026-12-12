package rbasamoyai.createbigcannons.client;

import com.mojang.math.Axis;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech.ScrewBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;

/** The shaft and the moving part of each breech. */
class BreechRenderers {
    private static final Map<BigCannonMaterial, PartialModel> BREECHBLOCKS = Map.of(
            CBCBigCannonMaterials.CAST_IRON, part("cast_iron_sliding_breechblock"),
            CBCBigCannonMaterials.BRONZE, part("bronze_sliding_breechblock"),
            CBCBigCannonMaterials.STEEL, part("steel_sliding_breechblock"));
    private static final Map<BigCannonMaterial, PartialModel> SCREW_LOCKS = Map.of(
            CBCBigCannonMaterials.STEEL, part("steel_screw_lock"),
            CBCBigCannonMaterials.NETHERSTEEL, part("nethersteel_screw_lock"));

    /** Partial models must exist before models load, so touch this class during client start. */
    static void load() {
    }

    private static PartialModel part(String name) {
        return PartialModel.of(CreateBigCannons.resource("item/" + name));
    }

    static void sliding(SlidingBreechBlockEntity be, PartsRenderer.Painter<SlidingBreechBlockEntity> painter) {
        BlockState state = painter.state().blockState;
        Direction facing = state.getValue(BlockStateProperties.FACING);
        boolean alongFirst = state.getValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
        Direction.Axis shaft = switch (facing.getAxis()) {
            case X -> alongFirst ? Direction.Axis.Y : Direction.Axis.Z;
            case Y -> alongFirst ? Direction.Axis.X : Direction.Axis.Z;
            case Z -> alongFirst ? Direction.Axis.X : Direction.Axis.Y;
        };
        painter.shaft(shaft);

        Direction slide = facing.getCounterClockWise(shaft);
        if (slide == Direction.DOWN) slide = Direction.UP;
        Quaternionf turn;
        if (facing.getAxis().isHorizontal() && !alongFirst) {
            Direction around = facing.getAxis() == Direction.Axis.X ? Direction.UP : Direction.EAST;
            turn = Axis.of(around.step()).rotationDegrees(90);
        } else {
            turn = Axis.of(slide.step()).rotationDegrees(facing.getAxis() == Direction.Axis.X && alongFirst ? 90 : 0);
        }
        Vector3f offset = new Vector3f(slide.step()).mul(be.getRenderedBlockOffset(painter.partialTicks()) / 16.0f * 13.0f);
        SuperByteBuffer breechblock = CachedBuffers.partialFacing(
                BREECHBLOCKS.get(((BigCannonBlock) state.getBlock()).getCannonMaterial()), state, slide);
        breechblock.translate(offset.x(), offset.y(), offset.z()).rotateCentered(turn);
        painter.turned(breechblock, shaft, 0);
    }

    static void screw(ScrewBreechBlockEntity be, PartsRenderer.Painter<ScrewBreechBlockEntity> painter) {
        BlockState state = painter.state().blockState;
        Direction facing = state.getValue(BlockStateProperties.FACING);
        painter.spinning(CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, facing), facing.getAxis());

        float open = be.getRenderedBlockOffset(painter.partialTicks());
        Vector3f normal = new Vector3f(facing.step());
        Vector3f height = new Vector3f(normal).mul(open * 0.25f);
        SuperByteBuffer lock = CachedBuffers.partialFacing(
                SCREW_LOCKS.get(((BigCannonBlock) state.getBlock()).getCannonMaterial()), state, facing);
        lock.translate(height.x(), height.y(), height.z())
                .rotateCentered(Axis.of(normal).rotationDegrees(open * 360));
        painter.turned(lock, facing.getAxis(), 0);
    }
}
