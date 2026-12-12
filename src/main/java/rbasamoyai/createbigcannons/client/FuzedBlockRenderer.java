package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedProjectileBlock;

/** Shows the fuze sticking out of a placed shell. */
public class FuzedBlockRenderer implements BlockEntityRenderer<FuzedBlockEntity, FuzedBlockRenderer.State> {
    private static final PartialModel FUZE = PartialModel.of(CreateBigCannons.resource("block/fuze"));

    /** Partial models must exist before models load, so touch this class during client start. */
    static void load() {
    }

    public static class State extends BlockEntityRenderState {
        @Nullable SuperByteBufferRenderState fuze;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FuzedBlockEntity be, State state, float partialTicks, Vec3 camera,
                                   @Nullable CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, overlay);
        state.fuze = null;
        if (be.getFuze().isEmpty() || !(state.blockState.getBlock() instanceof FuzedProjectileBlock block)) return;
        state.fuze = CachedBuffers.partialFacing(FUZE, state.blockState, block.fuzeFace(state.blockState))
                .cardinalLighting(SmartBlockEntityRenderer.getCardinalLighting(be.getLevel()))
                .light(state.lightCoords)
                .extractRenderState();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.fuze != null) state.fuze.submit(poseStack, collector);
    }
}
