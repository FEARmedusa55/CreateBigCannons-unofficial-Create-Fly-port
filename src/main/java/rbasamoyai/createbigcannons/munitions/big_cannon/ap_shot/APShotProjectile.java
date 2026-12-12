package rbasamoyai.createbigcannons.munitions.big_cannon.ap_shot;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;

public class APShotProjectile extends AbstractBigCannonProjectile {
    public APShotProjectile(EntityType<? extends APShotProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.AP_SHOT.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.AP_SHOT;
    }
}
