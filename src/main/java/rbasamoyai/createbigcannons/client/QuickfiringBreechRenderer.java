package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;

/** The breechblock, shaft and lever of a quick-firing breech, which turn and slide as it opens. */
public class QuickfiringBreechRenderer implements BlockEntityRenderer<QuickfiringBreechBlockEntity, PartsRenderer.State> {
    private static final Map<BigCannonMaterial, PartialModel> BREECHBLOCKS = Map.of(
            CBCBigCannonMaterials.CAST_IRON, part("item/cast_iron_sliding_breechblock"),
            CBCBigCannonMaterials.BRONZE, part("item/bronze_sliding_breechblock"),
            CBCBigCannonMaterials.STEEL, part("item/steel_sliding_breechblock"));
    private static final PartialModel LEVER = part("block/quickfiring_breech_lever");

    /** Partial models must exist before models load, so touch this class during client start. */
    static void load() {
    }

    private static PartialModel part(String path) {
        return PartialModel.of(CreateBigCannons.resource(path));
    }

    @Override
    public PartsRenderer.State createRenderState() {
        return new PartsRenderer.State();
    }

    @Override
    public void extractRenderState(QuickfiringBreechBlockEntity be, PartsRenderer.State state, float partialTicks, Vec3 camera,
                                   @Nullable CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, overlay);
        state.parts.clear();
        BlockState block = state.blockState;
        Level level = be.getLevel();
        Direction facing = block.getValue(BlockStateProperties.FACING);
        boolean alongFirst = block.getValue(QuickfiringBreechBlock.AXIS);
        Direction.Axis shaft = switch (facing.getAxis()) {
            case X -> alongFirst ? Direction.Axis.Y : Direction.Axis.Z;
            case Y -> alongFirst ? Direction.Axis.X : Direction.Axis.Z;
            case Z -> alongFirst ? Direction.Axis.X : Direction.Axis.Y;
        };
        Direction slide = facing.getCounterClockWise(shaft);
        if (slide == Direction.DOWN) slide = Direction.UP;
        Quaternionf turn;
        if (facing.getAxis().isHorizontal() && !alongFirst) {
            Direction around = facing.getAxis() == Direction.Axis.X ? Direction.UP : Direction.EAST;
            turn = Axis.of(around.step()).rotationDegrees(90);
        } else {
            turn = Axis.of(slide.step()).rotationDegrees(facing.getAxis() == Direction.Axis.X && alongFirst ? 90 : 0);
        }
        float progress = be.getOpenProgress(partialTicks);
        Vector3f offset = new Vector3f(slide.step()).mul(progress / 16.0f * 13.0f);
        BigCannonMaterial material = ((BigCannonBlock) block.getBlock()).getCannonMaterial();
        add(state, level, CachedBuffers.partialFacing(BREECHBLOCKS.get(material), block, slide)
                .translate(offset.x(), offset.y(), offset.z()).rotateCentered(turn));

        float angle = progress * 90;
        Direction lever = facing.getCounterClockWise(slide.getAxis());
        Quaternionf spin = Axis.of(lever.step()).rotationDegrees(angle);
        add(state, level, CachedBuffers.block(KineticBlockEntityRenderer.KINETIC_BLOCK, KineticBlockEntityRenderer.shaft(shaft))
                .rotateCentered(spin));
        Vector3f leverShift = lever.step();
        add(state, level, CachedBuffers.partialFacing(LEVER, block, lever).rotateCentered(spin)
                .translate(leverShift.x(), leverShift.y(), leverShift.z()));
    }

    private static void add(PartsRenderer.State state, Level level, SuperByteBuffer model) {
        state.parts.add(model.cardinalLighting(SmartBlockEntityRenderer.getCardinalLighting(level))
                .light(state.lightCoords).extractRenderState());
    }

    @Override
    public void submit(PartsRenderer.State state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState camera) {
        for (SuperByteBufferRenderState part : state.parts) part.submit(matrices, queue);
    }
}
