package rbasamoyai.createbigcannons.munitions.big_cannon.traffic_cone;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;

/** Exactly what it looks like. */
public class TrafficConeProjectile extends AbstractBigCannonProjectile {
    public TrafficConeProjectile(EntityType<? extends TrafficConeProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.TRAFFIC_CONE.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.MORTAR_STONE;
    }
}
