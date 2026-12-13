package rbasamoyai.createbigcannons.munitions.big_cannon.smoke_shell;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile;

public class SmokeShellProjectile extends FuzedBigCannonProjectile {
    public SmokeShellProjectile(EntityType<? extends SmokeShellProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void detonate(ServerLevel level, Vec3 at) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 4, 0.6f);
        SmokeEmitterEntity smoke = CBCEntityTypes.SMOKE_EMITTER.create(level, EntitySpawnReason.TRIGGERED);
        if (smoke == null) return;
        smoke.setPos(at);
        level.addFreshEntity(smoke);
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.SMOKE_SHELL.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.SMOKE_SHELL;
    }
}
