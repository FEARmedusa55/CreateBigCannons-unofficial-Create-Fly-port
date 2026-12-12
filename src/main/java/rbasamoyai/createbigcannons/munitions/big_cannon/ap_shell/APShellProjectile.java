package rbasamoyai.createbigcannons.munitions.big_cannon.ap_shell;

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

public class APShellProjectile extends FuzedBigCannonProjectile {
    public APShellProjectile(EntityType<? extends APShellProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean baseFuze() {
        return true;
    }

    @Override
    protected void detonate(ServerLevel level, Vec3 at) {
        ShellExplosions.explode(level, this, at, 5, 7, CBCSounds.SHELL_EXPLOSION, 10);
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.AP_SHELL.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.AP_SHELL;
    }
}
