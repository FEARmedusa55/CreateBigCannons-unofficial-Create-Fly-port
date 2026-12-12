package rbasamoyai.createbigcannons.equipment.manual_loading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;

public interface HandloadingTool {
    /** Use on the face of an assembled cannon. Server side only. */
    void onUseOnCannon(Player player, Level level, BlockPos startPos, Direction face,
                       MountedBigCannonContraption contraption, PitchOrientedContraptionEntity entity);
}
