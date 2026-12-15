package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.PrimedPropellant;

/** Draws primed propellant the way primed TNT is drawn: it flashes white and swells before going off. */
public class PrimedPropellantRenderer extends EntityRenderer<PrimedPropellant, TntRenderState> {
    private final BlockModelResolver blockModelResolver;

    public PrimedPropellantRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5f;
        this.blockModelResolver = context.getBlockModelResolver();
    }

    @Override
    public TntRenderState createRenderState() {
        return new TntRenderState();
    }

    @Override
    public void extractRenderState(PrimedPropellant entity, TntRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.fuseRemainingInTicks = entity.getFuse() - partialTick + 1;
        this.blockModelResolver.update(state.blockState, entity.getAppearance(), TntRenderer.BLOCK_DISPLAY_CONTEXT);
    }

    @Override
    public void submit(TntRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0, 0.5f, 0);
        float fuse = state.fuseRemainingInTicks;
        if (fuse < 10) {
            float scale = 1 + TntRenderer.getSwellAmount(fuse) * 0.3f;
            poseStack.scale(scale, scale, scale);
        }
        poseStack.rotateDegrees(Axis.YP, -90);
        poseStack.translate(-0.5f, -0.5f, 0.5f);
        poseStack.rotateDegrees(Axis.YP, 90);
        if (!state.blockState.isEmpty()) {
            TntMinecartRenderer.submitWhiteSolidBlock(state.blockState, poseStack, collector, state.lightCoords,
                    TntRenderer.isLit(fuse), state.outlineColor);
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected int getBlockLightLevel(PrimedPropellant entity, BlockPos pos) {
        return 15;
    }
}
