package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.contraptions.render.ContraptionEntityRenderer.AbstractContraptionState;
import com.zurrtum.create.client.content.contraptions.render.OrientedContraptionEntityRenderer;
import com.zurrtum.create.client.content.contraptions.render.OrientedContraptionVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.visualization.SimpleEntityVisualizer;
import com.zurrtum.create.content.contraptions.OrientedContraptionEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;

/** Create draws oriented contraptions tilted about one fixed axis; a cannon tilts about the axis across its barrel. */
class PitchContraptionRendering {
    static void register() {
        EntityRenderers.register(CBCEntityTypes.PITCH_ORIENTED_CONTRAPTION, Renderer::new);
        SimpleEntityVisualizer.builder(CBCEntityTypes.PITCH_ORIENTED_CONTRAPTION)
                .factory(Visual::new)
                .skipVanillaRender(entity -> false)
                .apply();
    }

    private static void rotate(Pose pose, OrientedContraptionEntity entity, float partialTicks) {
        float yaw = entity.getViewYRot(partialTicks) + entity.getInitialYaw();
        float pitch = entity.getViewXRot(partialTicks);
        pose.translate(0.5f, 0.5f, 0.5f);
        pose.rotate(Axis.YP.rotationDegrees(yaw));
        Axis axis = entity.getInitialOrientation().getAxis() == Direction.Axis.X ? Axis.ZP : Axis.XP;
        pose.rotate(axis.rotationDegrees(pitch));
        pose.translate(-0.5f, -0.5f, -0.5f);
    }

    private static class Renderer extends OrientedContraptionEntityRenderer<PitchOrientedContraptionEntity, AbstractContraptionState> {
        Renderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public Pose createTransform(OrientedContraptionEntity entity, float partialTicks) {
            Pose pose = new Pose();
            pose.translate(-0.5f, 0, -0.5f);
            SuperByteBuffer.nudge(pose, entity.getId());
            rotate(pose, entity, partialTicks);
            return pose;
        }
    }

    private static class Visual extends OrientedContraptionVisual<PitchOrientedContraptionEntity> {
        Visual(VisualizationContext context, PitchOrientedContraptionEntity entity, float partialTicks) {
            super(context, entity, partialTicks);
        }

        @Override
        public void transform(PoseStack matrices, float partialTicks) {
            Pose pose = matrices.last();
            pose.translate(-0.5f, 0, -0.5f);
            SuperByteBuffer.nudge(pose, this.entity.getId());
            rotate(pose, this.entity, partialTicks);
        }
    }
}
