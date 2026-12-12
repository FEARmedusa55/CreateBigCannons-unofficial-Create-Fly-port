package rbasamoyai.createbigcannons.munitions.big_cannon.he_shell;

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

public class HEShellProjectile extends FuzedBigCannonProjectile {
    public HEShellProjectile(EntityType<? extends HEShellProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void detonate(ServerLevel level, Vec3 at) {
        ShellExplosions.explode(level, this, at, 8, 12, CBCSounds.SHELL_EXPLOSION, 10);
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.HE_SHELL.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.HE_SHELL;
    }
}
