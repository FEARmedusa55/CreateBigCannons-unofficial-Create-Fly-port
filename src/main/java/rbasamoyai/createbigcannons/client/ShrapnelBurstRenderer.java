package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurst;
import rbasamoyai.ritchiesprojectilelib.projectile_burst.ProjectileBurstRenderer;

/** Each bullet is a picture facing the camera; its dot fills only the middle of the texture. */
public class ShrapnelBurstRenderer<T extends ShrapnelBurst> extends ProjectileBurstRenderer<T> {
    private static final RenderType RENDER_TYPE =
            RenderTypes.entityCutout(CreateBigCannons.resource("textures/entity/shrapnel.png"));

    private final float size;

    public ShrapnelBurstRenderer(EntityRendererProvider.Context context) {
        this(context, 1);
    }

    public ShrapnelBurstRenderer(EntityRendererProvider.Context context, float size) {
        super(context);
        this.size = size;
    }

    /** The bullets fly far from the burst's own box, so it must not decide whether they are on screen. */
    @Override
    protected boolean affectedByCulling(T burst) {
        return false;
    }

    @Override
    protected void submitSubProjectile(State state, Vec3 velocity, PoseStack poseStack, SubmitNodeCollector collector,
                                       CameraRenderState camera) {
        poseStack.rotate(camera.orientation);
        poseStack.scale(this.size, this.size, this.size);
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
            vertex(buffer, pose, light, -0.5f, -0.5f, 0, 1);
            vertex(buffer, pose, light, 0.5f, -0.5f, 1, 1);
            vertex(buffer, pose, light, 0.5f, 0.5f, 1, 0);
            vertex(buffer, pose, light, -0.5f, 0.5f, 0, 0);
        });
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int light, float x, float y, int u, int v) {
        buffer.addVertex(pose, x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0, 1, 0);
    }
}
