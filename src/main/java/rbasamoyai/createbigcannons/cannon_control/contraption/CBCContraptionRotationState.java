package rbasamoyai.createbigcannons.cannon_control.contraption;

import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.foundation.collision.Matrix3d;
import net.minecraft.core.Direction;

public class CBCContraptionRotationState extends AbstractContraptionEntity.ContraptionRotationState {
    private final PitchOrientedContraptionEntity entity;
    private Matrix3d cannonMatrix;
    private float yaw;
    private float yawOffset;

    public CBCContraptionRotationState(PitchOrientedContraptionEntity entity) {
        this.entity = entity;
        if (entity.pitch != 0 && entity.yaw != 0) {
            this.yawOffset = entity.yaw;
            this.yaw = -entity.getYawOffset();
        } else {
            this.yaw = entity.yaw + entity.getYawOffset();
        }
    }

    @Override
    public Matrix3d asMatrix() {
        if (this.cannonMatrix != null) return this.cannonMatrix;

        this.cannonMatrix = new Matrix3d().asIdentity();
        boolean alongX = this.entity.getContraption() instanceof AbstractMountedCannonContraption cannon
                && cannon.initialOrientation().getAxis() == Direction.Axis.X;
        float yawAdjust = alongX && !this.hasVerticalRotation() ? this.yaw + 180 : this.yaw;
        if (this.hasVerticalRotation()) {
            this.cannonMatrix.multiply(alongX
                    ? new Matrix3d().asZRotation(AngleHelper.rad(-this.entity.pitch))
                    : new Matrix3d().asXRotation(AngleHelper.rad(-this.entity.pitch)));
        }
        this.cannonMatrix.multiply(new Matrix3d().asYRotation(AngleHelper.rad(yawAdjust)));
        return this.cannonMatrix;
    }

    @Override
    public boolean hasVerticalRotation() {
        return this.entity.pitch != 0;
    }

    @Override
    public float getYawOffset() {
        return -this.yawOffset;
    }
}
