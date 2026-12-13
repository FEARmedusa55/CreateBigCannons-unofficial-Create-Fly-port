package rbasamoyai.createbigcannons.munitions.big_cannon.smoke_shell;

import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.effects.CBCEffectOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A cloud of smoke that hangs where a smoke shell went off. */
public class SmokeEmitterEntity extends Entity {
    private static final int DURATION = 300;
    private static final double SIZE = 10;
    private int age;

    public SmokeEmitterEntity(EntityType<? extends SmokeEmitterEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            if (++this.age >= DURATION) this.discard();
            return;
        }
        if (this.tickCount % 4 != 0) return;
        RandomSource random = this.level().getRandom();
        for (int i = 0; i < 30; ++i) {
            this.level().addAlwaysVisibleParticle(new CBCEffectOptions(CBCParticles.SMOKE_SHELL_SMOKE, 1.2f, 0, 90), true,
                    this.getX() + (random.nextDouble() - 0.5) * SIZE,
                    this.getY() + (random.nextDouble() - 0.3) * SIZE * 0.6,
                    this.getZ() + (random.nextDouble() - 0.5) * SIZE,
                    random.nextGaussian() * 0.01, 0.002, random.nextGaussian() * 0.01);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        this.age = view.getIntOr("Age", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        view.putInt("Age", this.age);
    }
}
