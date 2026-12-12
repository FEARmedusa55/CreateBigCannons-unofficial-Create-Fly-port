package rbasamoyai.createbigcannons.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;

/** Draws the projectile's block model, nose first along its flight. */
public class BigCannonProjectileRenderer
        extends EntityRenderer<AbstractBigCannonProjectile, BigCannonProjectileRenderer.State> {
    private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();

    private final BlockModelResolver blockModels;

    public BigCannonProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockModels = context.getBlockModelResolver();
        this.shadowRadius = 0.5f;
    }

    public static class State extends EntityRenderState {
        final BlockModelRenderState block = new BlockModelRenderState();
        Vec3 orientation = Vec3.ZERO;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractBigCannonProjectile entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        this.blockModels.update(state.block, entity.getRenderedBlockState(), CONTEXT);
        state.orientation = entity.getOrientation();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 nose = state.orientation.lengthSqr() < 1e-4d ? new Vec3(0, -1, 0) : state.orientation.normalize();
        poseStack.pushPose();
        // the model points north
        poseStack.rotate(new Quaternionf().rotationTo(0, 0, -1, (float) nose.x, (float) nose.y, (float) nose.z));
        poseStack.translate(-0.5f, -0.5f, -0.5f);
        state.block.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
