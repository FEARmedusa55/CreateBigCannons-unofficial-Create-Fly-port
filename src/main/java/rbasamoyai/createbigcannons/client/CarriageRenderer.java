package rbasamoyai.createbigcannons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageEntity;
import rbasamoyai.createbigcannons.index.CBCBlocks;

public class CarriageRenderer extends EntityRenderer<CannonCarriageEntity, CarriageRenderer.State> {
    private static final PartialModel BODY = model("carriage");
    private static final PartialModel SADDLE = model("carriage_saddle");
    private static final PartialModel AXLE = model("carriage_axle");
    private static final PartialModel WHEEL = model("carriage_wheel");

    private static PartialModel model(String name) {
        return PartialModel.of(CreateBigCannons.resource("block/cannon_carriage/" + name));
    }

    /** Partial models must exist before models load. */
    static void load() {
    }

    public CarriageRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8f;
    }

    public static class State extends EntityRenderState {
        final List<SuperByteBufferRenderState> parts = new ArrayList<>();
        float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CannonCarriageEntity carriage, State state, float partialTicks) {
        super.extractRenderState(carriage, state, partialTicks);
        state.parts.clear();
        state.yaw = carriage.getYRot(partialTicks);
        BlockState block = CBCBlocks.CANNON_CARRIAGE.defaultBlockState();
        add(state, CachedBuffers.partial(carriage.isSaddled() ? SADDLE : BODY, block).translate(-0.5, 0, -0.5));
        add(state, CachedBuffers.partial(AXLE, block).translate(-0.5, (float) CannonCarriageEntity.CANNON_HEIGHT, -0.5)
                .rotateCentered(carriage.axlePitch() * Mth.DEG_TO_RAD, Direction.EAST));
        float wheels = Mth.lerp(partialTicks, carriage.previousWheels, carriage.wheelAngle());
        for (int i = 0; i < 4; ++i) {
            boolean left = i < 2;
            SuperByteBuffer wheel = CachedBuffers.partial(WHEEL, block);
            wheel.translate(left ? -11 / 16f : 11 / 16f, 0.25f, i % 2 == 0 ? -5 / 32f : 37 / 32f)
                    .rotateXDegrees(90).rotateZDegrees(left ? 90 : -90).rotateYDegrees(left ? wheels : -wheels);
            wheel.translate(-0.5, 0, -0.5);
            add(state, wheel);
        }
    }

    private static void add(State state, SuperByteBuffer buffer) {
        state.parts.add(buffer.light(state.lightCoords).extractRenderState());
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(180 - state.yaw));
        for (SuperByteBufferRenderState part : state.parts) part.submit(poseStack, collector);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
