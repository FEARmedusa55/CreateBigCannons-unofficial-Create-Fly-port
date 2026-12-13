package rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCSounds;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.ShellExplosions;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile;

/**
 * Water puts out fires, lava starts them and potions leave a cloud. The original throws blobs of the
 * fluid; this spreads the effect over the area instead.
 */
public class FluidShellProjectile extends FuzedBigCannonProjectile {
    private FluidFill fill;

    public FluidShellProjectile(EntityType<? extends FluidShellProjectile> type, Level level) {
        super(type, level);
    }

    public void setFill(FluidFill fill) {
        this.fill = fill;
    }

    @Override
    protected void detonate(ServerLevel level, Vec3 at) {
        ShellExplosions.explode(level, this, at, 2, 3, CBCSounds.SHRAPNEL_SHELL_EXPLOSION, 6);
        if (this.fill == null) return;
        // one block of reach for every eighth of a bucket
        int radius = (int) Math.min(12, 2 + this.fill.amount() / (81000 / 8) / 2);
        BlockPos centre = BlockPos.containing(at);
        AABB area = new AABB(at, at).inflate(radius);
        if (this.fill.fluid().getFluid() == Fluids.WATER) {
            for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, -radius, -radius), centre.offset(radius, radius, radius))) {
                if (level.getBlockState(pos).getBlock() instanceof BaseFireBlock) level.removeBlock(pos, false);
            }
            level.getEntitiesOfClass(LivingEntity.class, area).forEach(LivingEntity::clearFire);
            level.sendParticles(ParticleTypes.SPLASH, true, true, at.x, at.y, at.z, 400, radius / 2.0, 1, radius / 2.0, 0.2);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 4, 0.8f);
        } else if (this.fill.fluid().getFluid() == Fluids.LAVA) {
            for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, -radius, -radius), centre.offset(radius, radius, radius))) {
                if (pos.distSqr(centre) <= radius * radius && level.getRandom().nextFloat() < 0.25f
                        && level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isSolidRender()) {
                    level.setBlockAndUpdate(pos.immutable(), Blocks.FIRE.defaultBlockState());
                }
            }
            level.getEntitiesOfClass(LivingEntity.class, area).forEach(e -> e.igniteForSeconds(8));
            level.sendParticles(ParticleTypes.LAVA, true, true, at.x, at.y, at.z, 100, radius / 2.0, 1, radius / 2.0, 0.2);
        } else {
            PotionContents potion = this.fill.fluid().getComponentsPatch().split().added().get(DataComponents.POTION_CONTENTS);
            if (potion == null) return;
            AreaEffectCloud cloud = new AreaEffectCloud(level, at.x, at.y, at.z);
            cloud.setPotionContents(potion);
            cloud.setRadius(radius);
            cloud.setDuration(200);
            cloud.setRadiusPerTick(-radius / 400f);
            level.addFreshEntity(cloud);
        }
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.FLUID_SHELL.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.SHRAPNEL_SHELL;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        if (this.fill != null) view.store("Fill", FluidFill.CODEC, this.fill);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        this.fill = view.read("Fill", FluidFill.CODEC).orElse(null);
    }
}
