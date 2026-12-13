package rbasamoyai.createbigcannons.client;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount.FixedMountAngles;

/** The value box on the sides of a fixed mount: one row for pitch, one for yaw. */
class FixedMountValueBehaviour extends ScrollValueBehaviour<SmartBlockEntity, FixedMountAngles> {
    FixedMountValueBehaviour(SmartBlockEntity be) {
        super(Component.translatable("createbigcannons.fixed_cannon_mount.angle"), be,
                new CenteredSideValueBoxTransform((state, side) -> state.getValue(BlockStateProperties.FACING) != side));
        this.withFormatter(v -> signed(v - FixedMountAngles.RANGE));
    }

    private static String signed(int angle) {
        return (angle > 0 ? "+" : "") + angle + "\u00b0";
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(this.label, FixedMountAngles.RANGE * 2, 15,
                ImmutableList.of(Component.translatable("createbigcannons.fixed_cannon_mount.angle_pitch"),
                        Component.translatable("createbigcannons.fixed_cannon_mount.angle_yaw")),
                new ValueSettingsFormatter(settings -> Component.literal(signed(settings.value() - FixedMountAngles.RANGE))));
    }
}
