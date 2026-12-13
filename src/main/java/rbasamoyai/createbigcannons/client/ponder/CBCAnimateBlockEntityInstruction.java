package rbasamoyai.createbigcannons.client.ponder;

import com.zurrtum.create.client.foundation.ponder.instruction.AnimateBlockEntityInstruction;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import com.zurrtum.create.client.ponder.api.level.PonderLevel;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;

class CBCAnimateBlockEntityInstruction extends AnimateBlockEntityInstruction {
    private CBCAnimateBlockEntityInstruction(BlockPos location, float totalDelta, int ticks,
                                             BiConsumer<PonderLevel, Float> setter, Function<PonderLevel, Float> getter) {
        super(location, totalDelta, ticks, setter, getter);
    }

    static CBCAnimateBlockEntityInstruction cannonMountPitch(BlockPos location, float angle, int ticks) {
        return new CBCAnimateBlockEntityInstruction(location, angle, ticks, (level, value) -> {
            if (level.getBlockEntity(location) instanceof CannonMountBlockEntity mount) mount.setPitch(value);
        }, level -> level.getBlockEntity(location) instanceof CannonMountBlockEntity mount ? mount.getPitchOffset(0) : 0f);
    }

    static CBCAnimateBlockEntityInstruction cannonMountYaw(BlockPos location, float angle, int ticks) {
        return new CBCAnimateBlockEntityInstruction(location, angle, ticks, (level, value) -> {
            if (level.getBlockEntity(location) instanceof CannonMountBlockEntity mount) mount.setYaw(value);
        }, level -> level.getBlockEntity(location) instanceof CannonMountBlockEntity mount ? mount.getYawOffset(1) : 0f);
    }

    static CBCAnimateBlockEntityInstruction autocannon(BlockPos location, int ticks) {
        return new CBCAnimateBlockEntityInstruction(location, ticks, ticks, (level, value) -> {
        }, level -> 0f);
    }
}
