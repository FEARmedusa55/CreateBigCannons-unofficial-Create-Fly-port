package rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCSounds;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.ShellExplosions;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile;

public class ShrapnelShellProjectile extends FuzedBigCannonProjectile {
    public ShrapnelShellProjectile(EntityType<? extends ShrapnelShellProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void detonate(ServerLevel level, Vec3 at) {
        ShellExplosions.explode(level, this, at, 2, 3, CBCSounds.SHRAPNEL_SHELL_EXPLOSION, 6);
        ShrapnelBurst.spawnCone(level, at, this.getDeltaMovement(), 50, 0.6);
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.SHRAPNEL_SHELL.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.SHRAPNEL_SHELL;
    }
}
