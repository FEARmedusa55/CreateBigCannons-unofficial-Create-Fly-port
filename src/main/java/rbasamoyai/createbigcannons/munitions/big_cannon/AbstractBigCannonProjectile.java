package rbasamoyai.createbigcannons.munitions.big_cannon;

import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.effects.CBCEffects;
import rbasamoyai.createbigcannons.effects.CBCEffectOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
import rbasamoyai.createbigcannons.munitions.BlockArmor;
import rbasamoyai.createbigcannons.munitions.CannonDamageSource;

public abstract class AbstractBigCannonProjectile extends AbstractCannonProjectile {
    private static final EntityDataAccessor<Boolean> TRACER =
            SynchedEntityData.defineId(AbstractBigCannonProjectile.class, EntityDataSerializers.BOOLEAN);

    protected AbstractBigCannonProjectile(EntityType<? extends AbstractBigCannonProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TRACER, false);
    }

    public void setTracer(boolean tracer) {
        this.entityData.set(TRACER, tracer);
    }

    /** A tracer round glows as it flies. */
    public boolean hasTracer() {
        return this.entityData.get(TRACER);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.putBoolean("Tracer", this.hasTracer());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        this.setTracer(view.getBooleanOr("Tracer", false));
    }

    /** The block to draw, facing north. */
    public abstract BlockState getRenderedBlockState();

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() || this.isInGround() || this.isRemoved()) return;
        for (int i = 0; i < 4; ++i) {
            double partial = i * 0.25;
            this.level().addAlwaysVisibleParticle(new CBCEffectOptions(CBCParticles.TRAIL_SMOKE, 1.6f, 0, 100), true,
                    Mth.lerp(partial, this.xOld, this.getX()), Mth.lerp(partial, this.yOld, this.getY()),
                    Mth.lerp(partial, this.zOld, this.getZ()), 0, 0, 0);
        }
    }

    @Override
    protected ImpactResult calculateBlockPenetration(BlockState state, BlockHitResult blockHit) {
        ServerLevel level = (ServerLevel) this.level();
        BlockPos pos = blockHit.getBlockPos();
        Vec3 location = blockHit.getLocation();

        BlockArmor armor = BlockArmor.of(level, pos, state);
        boolean unbreakable = state.getDestroySpeed(level, pos) == -1;

        Vec3 velocity = this.getDeltaMovement();
        velocity = velocity.add(this.getForces(velocity));

        Vec3 normal = blockHit.getDirection().getUnitVec3();
        double incidence = Math.max(0, velocity.normalize().dot(normal.reverse()));
        double speed = velocity.length();
        double mass = this.getProjectileMass();
        double bonusMomentum = 1 + Math.max(0, (speed - CBCDefaults.MIN_VELOCITY_FOR_PENETRATION_BONUS)
                * CBCDefaults.PENETRATION_BONUS_SCALE);
        double incidentSpeed = speed * incidence;
        double momentum = mass * incidentSpeed * bonusMomentum;

        double toughness = armor.toughness();
        double toughnessPenalty = toughness - momentum;
        double hardnessPenalty = armor.hardness() - this.properties().penetration();
        double bounceBonus = Math.max(1 - hardnessPenalty, 0);

        double deflection = this.properties().deflection();
        double bounceChance = deflection < 1e-2d || incidence > deflection ? 0
                : Math.max(CBCDefaults.PROJECTILE_BOUNCE_CHANCE, 1 - incidence / deflection) * bounceBonus;

        boolean surfaceImpact = this.canHitSurface();
        boolean blockBroken = toughnessPenalty < 1e-2d && !unbreakable;
        ImpactResult.Outcome outcome;
        if (surfaceImpact && CBCDefaults.PROJECTILES_CAN_BOUNCE && level.getRandom().nextDouble() < bounceChance) {
            outcome = ImpactResult.Outcome.BOUNCE;
        } else if (blockBroken) {
            outcome = ImpactResult.Outcome.PENETRATE;
        } else {
            outcome = ImpactResult.Outcome.STOP;
        }
        boolean shatter = surfaceImpact && outcome != ImpactResult.Outcome.BOUNCE
                && hardnessPenalty > this.properties().toughness();
        float durabilityPenalty = ((float) Math.max(0, hardnessPenalty) + 1) * (float) toughness / (float) incidentSpeed;

        state.onProjectileHit(level, state, blockHit, this);
        CBCEffects.blockHit(level, state, location, normal, true);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                location.x, location.y, location.z, 40, 0.3, 0.3, 0.3, 0.2);

        if (blockBroken) {
            this.setProjectileMass(incidentSpeed < 1e-4d ? 0 : Math.max(this.getProjectileMass() - durabilityPenalty, 0));
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            if (surfaceImpact) {
                float ratio = (float) toughness / (float) momentum;
                float overPenetration = ratio < 0.15f ? 2 - 2 * ratio : 0;
                if (overPenetration > 0 && outcome == ImpactResult.Outcome.PENETRATE) {
                    Vec3 centre = Vec3.atCenterOf(pos);
                    level.explode(this, this.entityDamage(), null, centre.x, centre.y, centre.z, overPenetration,
                            false, Level.ExplosionInteraction.BLOCK);
                }
            }
        } else {
            if (outcome == ImpactResult.Outcome.STOP) {
                this.setProjectileMass(0);
            } else {
                this.setProjectileMass(incidentSpeed < 1e-4d ? 0
                        : Math.max(this.getProjectileMass() - durabilityPenalty / 2f, 0));
            }
            // a blast that hurts what is behind without breaking blocks
            Vec3 spall = location.add(velocity.normalize().scale(2));
            level.explode(this, this.entityDamage(), null, spall.x, spall.y, spall.z, 2, false,
                    Level.ExplosionInteraction.NONE);
            SoundType sound = state.getSoundType();
            level.playSound(null, spall.x, spall.y, spall.z, sound.getBreakSound(), SoundSource.BLOCKS,
                    sound.getVolume(), sound.getPitch());
        }
        boolean done = this.onImpact(location, new ImpactResult(outcome, shatter));
        return new ImpactResult(outcome, shatter || done);
    }

    @Override
    protected CannonDamageSource entityDamage() {
        return CannonDamageSource.of(this.level(), CannonDamageSource.BIG_CANNON_PROJECTILE,
                this.properties().ignoresEntityArmor());
    }

    /** Whether this much powder destroys the projectile instead of firing it. */
    public boolean shattersOnFiring(float charges) {
        return false;
    }

    public float addedChargePower() {
        return this.properties().addedChargePower();
    }

    public float minimumChargePower() {
        return this.properties().minimumChargePower();
    }

    public boolean canSquib() {
        return this.properties().canSquib();
    }

    public float addedRecoil() {
        return this.properties().addedRecoil();
    }
}
