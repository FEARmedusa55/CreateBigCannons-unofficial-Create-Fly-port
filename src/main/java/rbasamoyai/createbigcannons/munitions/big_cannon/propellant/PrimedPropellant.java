package rbasamoyai.createbigcannons.munitions.big_cannon.propellant;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;

/** Propellant that was set off outside a cannon: it hops like primed TNT, then explodes. */
public class PrimedPropellant extends Entity {
    private static final EntityDataAccessor<Integer> DATA_FUSE =
            SynchedEntityData.defineId(PrimedPropellant.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockState> DATA_APPEARANCE =
            SynchedEntityData.defineId(PrimedPropellant.class, EntityDataSerializers.BLOCK_STATE);

    private float explosionPower = 4;

    public PrimedPropellant(EntityType<? extends PrimedPropellant> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public static PrimedPropellant create(Level level, double x, double y, double z, BlockState appearance) {
        PrimedPropellant propellant = new PrimedPropellant(CBCEntityTypes.PRIMED_PROPELLANT, level);
        propellant.setPos(x, y, z);
        RandomSource random = level.getRandom();
        double angle = random.nextDouble() * Math.PI * 2;
        propellant.setDeltaMovement(-Math.sin(angle) * 0.02, 0.2, -Math.cos(angle) * 0.02);
        propellant.setFuse(random.nextInt(10) + 5);
        propellant.entityData.set(DATA_APPEARANCE, appearance);
        propellant.xo = x;
        propellant.yo = y;
        propellant.zo = z;
        return propellant;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FUSE, 20);
        builder.define(DATA_APPEARANCE, CBCBlocks.POWDER_CHARGE.defaultBlockState());
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public void tick() {
        if (!this.isNoGravity()) this.setDeltaMovement(this.getDeltaMovement().add(0, -0.04, 0));
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        if (this.onGround()) this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));

        int fuse = this.getFuse() - 1;
        this.setFuse(fuse);
        if (fuse <= 0) {
            this.discard();
            if (!this.level().isClientSide()) {
                this.level().explode(this, this.getX(), this.getY(0.0625), this.getZ(), this.explosionPower,
                        Level.ExplosionInteraction.BLOCK);
            }
        } else {
            this.updateFluidInteraction();
            if (this.level().isClientSide()) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 0, 0, 0);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        view.putInt("Fuse", this.getFuse());
        view.store("Appearance", BlockState.CODEC, this.getAppearance());
        view.putFloat("ExplosionPower", this.explosionPower);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        this.setFuse(view.getIntOr("Fuse", 10));
        view.read("Appearance", BlockState.CODEC).ifPresent(state -> this.entityData.set(DATA_APPEARANCE, state));
        this.explosionPower = view.getFloatOr("ExplosionPower", 4);
    }

    public void setFuse(int fuse) {
        this.entityData.set(DATA_FUSE, fuse);
    }

    public int getFuse() {
        return this.entityData.get(DATA_FUSE);
    }

    public BlockState getAppearance() {
        return this.entityData.get(DATA_APPEARANCE);
    }

    public void setExplosionPower(float explosionPower) {
        this.explosionPower = explosionPower;
    }
}
