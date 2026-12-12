package rbasamoyai.createbigcannons.cannon_control;

import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;

/** Whatever holds and aims an assembled cannon. */
public interface ControlPitchContraption {
    boolean isAttachedTo(AbstractContraptionEntity entity);

    void attach(PitchOrientedContraptionEntity contraption);

    void onStall();

    void disassemble();

    /** Only carriages move when fired. */
    default void onRecoil(Vec3 recoilForce, Vec3 recoilPoint, AbstractContraptionEntity cannon) {
    }

    Vec3 getDismountPositionForContraption(PitchOrientedContraptionEntity contraption);

    float maximumDepression();

    float maximumElevation();

    interface Block extends ControlPitchContraption {
        BlockPos getControllerBlockPos();
    }
}
