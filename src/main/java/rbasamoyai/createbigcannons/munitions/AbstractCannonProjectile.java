package rbasamoyai.createbigcannons.munitions;

import rbasamoyai.createbigcannons.effects.CBCEffects;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.WeakHashMap;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;

/**
 * A shot that flies under its own drag and gravity and checks its whole path every tick. Only the server
 * decides what it hits; the client carries it along between the server's updates.
 */
public abstract class AbstractCannonProjectile extends Projectile {
    private static final EntityDataAccessor<Boolean> IN_GROUND =
            SynchedEntityData.defineId(AbstractCannonProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> PROJECTILE_MASS =
            SynchedEntityData.defineId(AbstractCannonProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Vector3fc> ORIENTATION =
            SynchedEntityData.defineId(AbstractCannonProjectile.class, EntityDataSerializers.VECTOR3);

    protected final float damage;
    private int inGroundTime = 0;
    private int penetrationTime = 0;
    private Vec3 nextVelocity = null;
    private BlockState lastPenetratedBlock = Blocks.AIR.defaultBlockState();
    protected boolean removeNextTick = false;
    private final WeakHashMap<Entity, Integer> untouchableEntities = new WeakHashMap<>();

    protected AbstractCannonProjectile(EntityType<? extends AbstractCannonProjectile> type, Level level) {
        super(type, level);
        this.damage = this.properties().entityDamage();
        this.setProjectileMass(this.properties().durabilityMass());
    }

    protected abstract BigCannonProjectileProperties properties();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IN_GROUND, false);
        builder.define(PROJECTILE_MASS, 0.0f);
        builder.define(ORIENTATION, new Vector3f());
    }

    @Override
    public void tick() {
        if (this.removeNextTick) {
            this.discard();
            return;
        }
        super.tick();

        if (this.nextVelocity != null) {
            if (this.nextVelocity.lengthSqr() < 1e-4d) this.setInGround(true);
            this.setDeltaMovement(this.nextVelocity);
            this.nextVelocity = null;
        }

        if (!this.isInGround() && !this.level().isClientSide()) this.clipAndDamage();
        if (this.level() instanceof ServerLevel water && !this.isInGround()) {
            CBCEffects.splash(water, this.position(), this.position().add(this.getDeltaMovement()),
                    this.getBbWidth() > 0.5f);
        }

        this.onTickRotate();

        if (this.isInGround()) {
            this.setDeltaMovement(Vec3.ZERO);
            if (!this.level().isClientSide()) {
                if (this.level().noCollision(new AABB(this.position(), this.position()).inflate(0.06d))) {
                    this.setInGround(false);
                } else if (!this.canLingerInGround() && ++this.inGroundTime == 400) {
                    this.discard();
                }
            }
        } else {
            this.inGroundTime = 0;
            Vec3 velocity = this.getDeltaMovement();
            if (this.nextVelocity != null) {
                this.setPos(this.position().add(velocity));
            } else {
                Vec3 acceleration = this.getForces(velocity);
                this.setPos(this.position().add(velocity).add(acceleration.scale(0.5)));
                this.setDeltaMovement(velocity.add(acceleration));
            }
        }

        this.untouchableEntities.entrySet().removeIf(entry -> entry.getKey().isRemoved() || entry.getValue() == 1);
        this.untouchableEntities.replaceAll((entity, ticks) -> ticks > 0 ? ticks - 1 : ticks);
        if (this.penetrationTime > 0) --this.penetrationTime;

        if (this.level() instanceof ServerLevel server && !this.isRemoved()) {
            RitchiesProjectileLib.queueForceLoad(server, this.chunkPosition().x(), this.chunkPosition().z());
        }
    }

    protected void onTickRotate() {
    }

    protected Vec3 getForces(Vec3 velocity) {
        return velocity.normalize().scale(-this.getDragForce(velocity)).add(0, this.gravity(), 0);
    }

    private double gravity() {
        if (this.isNoGravity()) return 0;
        double multiplier = this.level().dimension() == Level.NETHER ? 1.1 : this.level().dimension() == Level.END ? 0.8 : 1;
        return this.properties().gravity() * multiplier;
    }

    private double getDragForce(Vec3 velocity) {
        double speed = velocity.length();
        double density = this.level().dimension() == Level.NETHER ? 1.1 : this.level().dimension() == Level.END ? 0 : 1;
        if (!this.level().getFluidState(this.blockPosition()).isEmpty()) density += this.fluidDrag();
        return Math.min(this.properties().drag() * density * speed, speed);
    }

    /** The original's fluid_drag data for water and lava. */
    private double fluidDrag() {
        return this.level().getFluidState(this.blockPosition()).getType()
                .isSame(net.minecraft.world.level.material.Fluids.LAVA) ? 40 : 20;
    }

    private void clipAndDamage() {
        Set<Entity> hit = new LinkedHashSet<>();

        Vec3 position = this.position();
        Vec3 currentStart = position;
        double reach = Math.max(this.getBbWidth(), this.getBbHeight()) * 0.5;

        double t = 1;
        Vec3 velocity = this.getDeltaMovement();
        Vec3 trajectory = velocity.add(this.getForces(velocity));
        double length = trajectory.length();
        double lengthReciprocal = 1 / length;

        boolean remove = false;
        boolean stop = false;

        for (int p = 0; p < 100; ++p) {
            if (length * t < 1e-2d) {
                this.lastPenetratedBlock = Blocks.AIR.defaultBlockState();
                break;
            }
            Vec3 currentEnd = currentStart.add(trajectory.scale(t));
            BlockHitResult blockHit = this.level().clip(new ClipContext(currentStart, currentEnd,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (blockHit.getType() != HitResult.Type.MISS) currentEnd = blockHit.getLocation();

            if (this.onClip(currentStart, currentEnd)) {
                remove = true;
                break;
            }

            Vec3 displacement = currentEnd.subtract(currentStart);
            AABB region = this.getBoundingBox().expandTowards(displacement).inflate(1).move(currentStart.subtract(position));
            for (Entity target : this.level().getEntities(this, region)) {
                if (hit.contains(target) || !this.canHitEntity(target)) continue;
                AABB box = target.getBoundingBox();
                if (box.intersects(this.getBoundingBox()) || box.inflate(reach).clip(currentStart, currentEnd).isPresent()) {
                    hit.add(target);
                    remove |= this.onHitEntity(target);
                }
            }

            currentStart = currentEnd;
            t -= displacement.length() * lengthReciprocal;
            if (remove) break;
            if (blockHit.getType() != HitResult.Type.MISS) {
                BlockPos pos = blockHit.getBlockPos().immutable();
                BlockState state = this.level().getBlockState(pos);
                ImpactResult result = this.calculateBlockPenetration(state, blockHit);
                switch (result.outcome()) {
                    case PENETRATE -> {
                        this.lastPenetratedBlock = state;
                        this.penetrationTime = 2;
                    }
                    case BOUNCE -> {
                        this.setDeltaMovement(trajectory.scale(1 - t));
                        Vec3 normal = blockHit.getDirection().getUnitVec3();
                        this.nextVelocity = trajectory.subtract(normal.scale(normal.dot(trajectory) * 1.7));
                        stop = true;
                    }
                    case STOP -> {
                        this.setDeltaMovement(trajectory.scale(1 - t));
                        this.nextVelocity = Vec3.ZERO;
                        this.lastPenetratedBlock = state;
                        this.penetrationTime = 2;
                        stop = true;
                    }
                }
                remove |= result.shouldRemove();
            }
            if (remove || stop || t <= 0) break;
        }

        this.setOrientation(trajectory);
        if (remove) this.removeNextTick = true;
    }

    /** Whether this hit is from open air, not while still going through the last block. */
    protected boolean canHitSurface() {
        return this.lastPenetratedBlock.isAir() && this.penetrationTime == 0;
    }

    protected abstract ImpactResult calculateBlockPenetration(BlockState state, BlockHitResult hit);

    /** Whether something goes off before the shot gets from start to end. */
    protected boolean onClip(Vec3 start, Vec3 end) {
        return false;
    }

    /** Called for everything the shot hits. True if that was the end of it. */
    protected boolean onImpact(Vec3 location, ImpactResult result) {
        return false;
    }

    /** Whether a shot stuck in a block should stay until something happens to it. */
    protected boolean canLingerInGround() {
        return false;
    }

    private boolean onHitEntity(Entity entity) {
        float mass = this.getProjectileMass();
        if (mass <= 0 || !(this.level() instanceof ServerLevel server)) return false;
        entity.setDeltaMovement(this.getDeltaMovement().scale(this.properties().knockback()));
        entity.syncVelocity = true;
        // every hit counts, whatever hit the target just before
        entity.setInvulnerableTime(0);
        entity.hurtServer(server, this.entityDamage(), this.damage);
        entity.setInvulnerableTime(0);
        this.setProjectileMass(Math.max(mass - (entity.isAlive() ? 2f : 0.2f), 0));
        return this.onImpact(entity.position(), new ImpactResult(ImpactResult.Outcome.PENETRATE, false));
    }

    protected CannonDamageSource entityDamage() {
        return CannonDamageSource.of(this.level(), CannonDamageSource.CANNON_PROJECTILE, this.properties().ignoresEntityArmor());
    }

    @Override
    public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float damage) {
        return false;
    }

    public Vec3 getOrientation() {
        Vector3fc orientation = this.entityData.get(ORIENTATION);
        return new Vec3(orientation.x(), orientation.y(), orientation.z());
    }

    public void setOrientation(Vec3 orientation) {
        this.entityData.set(ORIENTATION, new Vector3f((float) orientation.x, (float) orientation.y, (float) orientation.z));
    }

    public boolean isInGround() {
        return this.entityData.get(IN_GROUND);
    }

    public void setInGround(boolean inGround) {
        this.entityData.set(IN_GROUND, inGround);
    }

    public float getProjectileMass() {
        return this.entityData.get(PROJECTILE_MASS);
    }

    public void setProjectileMass(float mass) {
        this.entityData.set(PROJECTILE_MASS, mass);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !(entity instanceof Projectile) && !this.untouchableEntities.containsKey(entity);
    }

    /** What a fuze looking ahead can notice. */
    public boolean canDetect(Entity entity) {
        return this.canHitEntity(entity);
    }

    public void addUntouchableEntity(Entity entity, int ticks) {
        if (!entity.isRemoved()) this.untouchableEntities.put(entity, ticks);
    }

    @Override
    protected AABB makeBoundingBox(Vec3 position) {
        AABB box = super.makeBoundingBox(position);
        return box.move(0, -box.getYsize() * 0.5d, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.putFloat("ProjectileMass", this.getProjectileMass());
        view.putBoolean("InGround", this.isInGround());
        view.putInt("InGroundTime", this.inGroundTime);
        view.store("Orientation", Vec3.CODEC, this.getOrientation());
        if (this.nextVelocity != null) view.store("NextMotion", Vec3.CODEC, this.nextVelocity);
        view.store("LastPenetration", BlockState.CODEC, this.lastPenetratedBlock);
        view.putBoolean("RemoveNextTick", this.removeNextTick);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        this.setProjectileMass(view.getFloatOr("ProjectileMass", this.properties().durabilityMass()));
        this.setInGround(view.getBooleanOr("InGround", false));
        this.inGroundTime = view.getIntOr("InGroundTime", 0);
        this.setOrientation(view.read("Orientation", Vec3.CODEC).orElse(this.getDeltaMovement()));
        this.nextVelocity = view.read("NextMotion", Vec3.CODEC).orElse(null);
        this.lastPenetratedBlock = view.read("LastPenetration", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
        this.removeNextTick = view.getBooleanOr("RemoveNextTick", false);
    }

    public record ImpactResult(Outcome outcome, boolean shouldRemove) {
        public enum Outcome { PENETRATE, STOP, BOUNCE }
    }
}
