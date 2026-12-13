package rbasamoyai.createbigcannons.munitions.big_cannon.mortar_stone;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;

/** A rock that bursts on the first block it hits. Too much powder shatters it as it is fired. */
public class MortarStoneProjectile extends AbstractBigCannonProjectile {
    private static final float MAX_CHARGES = 6;
    private static final float BLAST_POWER = 4;

    public MortarStoneProjectile(EntityType<? extends MortarStoneProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean shattersOnFiring(float charges) {
        if (charges <= MAX_CHARGES) return false;
        if (this.level() instanceof ServerLevel server) {
            BlockState state = this.getRenderedBlockState();
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    this.getX(), this.getY(), this.getZ(), 40, 0.1, 0.1, 0.1, 0.01);
            SoundType sound = state.getSoundType();
            server.playSound(null, this.getX(), this.getY(), this.getZ(), sound.getBreakSound(), SoundSource.BLOCKS,
                    sound.getVolume(), sound.getPitch() * 0.75f);
        }
        return true;
    }

    @Override
    protected ImpactResult calculateBlockPenetration(BlockState state, BlockHitResult hit) {
        Vec3 at = hit.getLocation();
        this.level().explode(this, this.entityDamage(), null, at.x, at.y, at.z, BLAST_POWER, false,
                Level.ExplosionInteraction.BLOCK);
        return new ImpactResult(ImpactResult.Outcome.STOP, true);
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.MORTAR_STONE.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.MORTAR_STONE;
    }
}
