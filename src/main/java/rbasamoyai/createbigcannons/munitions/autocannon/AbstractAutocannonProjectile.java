package rbasamoyai.createbigcannons.munitions.autocannon;

import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.effects.CBCEffects;
import rbasamoyai.createbigcannons.effects.CBCEffectOptions;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.BlockArmor;

/** A small round with a short life. Hits wear a block down until it breaks. */
public abstract class AbstractAutocannonProjectile extends AbstractCannonProjectile {
    private static final EntityDataAccessor<Boolean> TRACER =
            SynchedEntityData.defineId(AbstractAutocannonProjectile.class, EntityDataSerializers.BOOLEAN);
    private int life = 20;

    protected AbstractAutocannonProjectile(EntityType<? extends AbstractAutocannonProjectile> type, Level level) {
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

    public void setLifetime(int ticks) {
        this.life = ticks;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isRemoved()) return;
        if (this.level().isClientSide()) {
            if (!this.isInGround()) this.trail();
        } else if (--this.life <= 0) {
            this.expire();
        }
    }

    protected void expire() {
        this.discard();
    }

    private void trail() {
        for (int i = 0; i < 3; ++i) {
            double partial = i / 3.0;
            this.level().addAlwaysVisibleParticle(this.entityData.get(TRACER) ? ParticleTypes.FLAME : new CBCEffectOptions(CBCParticles.TRAIL_SMOKE, 0.6f, 0, 30), true, Mth.lerp(partial, this.xOld, this.getX()),
                    Mth.lerp(partial, this.yOld, this.getY()), Mth.lerp(partial, this.zOld, this.getZ()), 0, 0, 0);
        }
    }

    @Override
    protected ImpactResult calculateBlockPenetration(BlockState state, BlockHitResult hit) {
        ServerLevel level = (ServerLevel) this.level();
        BlockPos pos = hit.getBlockPos();
        Vec3 location = hit.getLocation();
        BigCannonProjectileProperties properties = this.properties();
        BlockArmor armor = BlockArmor.of(level, pos, state);
        Vec3 velocity = this.getDeltaMovement();
        velocity = velocity.add(this.getForces(velocity));
        double incidence = Math.max(0, velocity.normalize().dot(hit.getDirection().getUnitVec3().reverse()));
        double speed = velocity.length();
        double momentum = this.getProjectileMass() * speed * incidence * (1 + Math.max(0,
                (speed - CBCDefaults.MIN_VELOCITY_FOR_PENETRATION_BONUS) * CBCDefaults.PENETRATION_BONUS_SCALE));
        double hardnessPenalty = Math.max(armor.hardness() - properties.penetration(), 0);
        double deflection = properties.deflection();
        boolean bounce = this.canHitSurface() && deflection >= 1e-2 && incidence <= deflection
                && level.getRandom().nextDouble() < Math.max(CBCDefaults.PROJECTILE_BOUNCE_CHANCE, 1 - incidence / deflection);
        if (hardnessPenalty > 1e-2) {
            momentum *= properties.toughness() < 1e-2 ? 0 : Math.max(0.25, 1 - hardnessPenalty / properties.toughness());
        }

        state.onProjectileHit(level, state, hit, this);
        CBCEffects.blockHit(level, state, location, hit.getDirection().getUnitVec3(), false);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), location.x, location.y, location.z,
                6, 0.1, 0.1, 0.1, 0.1);
        SoundType sound = state.getSoundType();
        level.playSound(null, location.x, location.y, location.z, sound.getHitSound(), SoundSource.BLOCKS, 1, sound.getPitch());
        if (state.getDestroySpeed(level, pos) != -1) BlockWear.damage(level, pos, state, momentum, armor.toughness());

        ImpactResult.Outcome outcome = bounce ? ImpactResult.Outcome.BOUNCE : ImpactResult.Outcome.STOP;
        if (!bounce) this.setProjectileMass(0);
        boolean done = this.onImpact(location, new ImpactResult(outcome, false));
        return new ImpactResult(outcome, done || !bounce);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.putInt("Life", this.life);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        this.life = view.getIntOr("Life", 20);
    }
}
