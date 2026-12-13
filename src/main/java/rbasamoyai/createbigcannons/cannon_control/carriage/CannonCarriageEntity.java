package rbasamoyai.createbigcannons.cannon_control.carriage;

import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.InterpolationHandler;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/**
 * A cannon on wheels. The rider drives it with the movement keys, pitches the cannon with them while
 * holding the pitch key, and fires with the attack key. The server does the moving.
 */
public class CannonCarriageEntity extends Entity implements ControlPitchContraption {
    public static final double CANNON_HEIGHT = 27 / 32.0;
    private static final float SPEED = 0.04f;
    private static final float TURN = 1;
    private static final EntityDataAccessor<Boolean> SADDLED =
            SynchedEntityData.defineId(CannonCarriageEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> WHEELS =
            SynchedEntityData.defineId(CannonCarriageEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> AXLE =
            SynchedEntityData.defineId(CannonCarriageEntity.class, EntityDataSerializers.FLOAT);

    private boolean forward;
    private boolean backward;
    private boolean left;
    private boolean right;
    private boolean pitching;
    private int inputTicks;
    private float damage;
    public float previousWheels;

    public CannonCarriageEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SADDLED, false);
        builder.define(WHEELS, 0f);
        builder.define(AXLE, 0f);
    }

    /** Positions from the server are eased in over a few ticks, inside the tick, so riders keep step. */
    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 3);
    }

    public boolean isSaddled() {
        return this.entityData.get(SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.entityData.set(SADDLED, saddled);
    }

    public float wheelAngle() {
        return this.entityData.get(WHEELS);
    }

    public float axlePitch() {
        return this.entityData.get(AXLE);
    }

    public void setInput(boolean forward, boolean backward, boolean left, boolean right, boolean pitching) {
        this.forward = forward;
        this.backward = backward;
        this.left = left;
        this.right = right;
        this.pitching = pitching;
        this.inputTicks = 4;
    }

    public @Nullable Player rider() {
        for (Entity passenger : this.getPassengers()) {
            if (passenger instanceof Player player) return player;
        }
        return null;
    }

    public @Nullable PitchOrientedContraptionEntity cannon() {
        for (Entity passenger : this.getPassengers()) {
            if (passenger instanceof PitchOrientedContraptionEntity cannon) return cannon;
        }
        return null;
    }

    @Override
    public void tick() {
        this.previousWheels = this.wheelAngle();
        super.tick();
        PitchOrientedContraptionEntity cannon = this.cannon();
        if (this.level().isClientSide()) {
            this.getInterpolation().interpolate();
            if (cannon != null) this.aim(cannon);
            return;
        }
        if (this.inputTicks > 0 && --this.inputTicks == 0) this.setInput(false, false, false, false, false);
        this.drive();
        if (cannon != null) this.aim(cannon);
    }

    private void drive() {
        Vec3 velocity = this.getDeltaMovement();
        velocity = new Vec3(velocity.x * 0.05, velocity.y - (this.isInWater() ? 0.001 : 0.04), velocity.z * 0.05);
        PitchOrientedContraptionEntity cannon = this.cannon();
        float weight = cannon != null && cannon.getContraption() instanceof AbstractMountedCannonContraption mounted
                ? mounted.getWeightForStress() : 0;
        // a five long cast iron cannon moves at full speed
        float load = weight <= 0 ? 1 : Math.min(1.5f, 25 / weight);
        if (this.rider() != null && this.onGround()) {
            float wheels = this.wheelAngle();
            if (this.left != this.right) {
                float turn = (this.left ? -TURN : TURN) * load;
                this.setYRot(this.getYRot() + turn);
                wheels += turn * 7;
            }
            if (this.pitching && cannon != null) {
                float pitch = this.axlePitch() + (this.forward ? -TURN : 0) + (this.backward ? TURN : 0);
                this.entityData.set(AXLE, Mth.clamp(pitch, -30, 15));
            } else {
                float speed = (this.forward ? SPEED * load : 0) - (this.backward ? SPEED * load * 0.5f : 0);
                float yaw = this.getYRot() * Mth.DEG_TO_RAD;
                velocity = velocity.add(Mth.sin(-yaw) * speed * 4, 0, Mth.cos(yaw) * speed * 4);
                wheels += speed * 800;
            }
            this.entityData.set(WHEELS, wheels);
        }
        this.setDeltaMovement(velocity);
        this.move(MoverType.SELF, velocity);
        this.applyEffectsFromBlocks();
    }

    private void aim(PitchOrientedContraptionEntity cannon) {
        Direction direction = cannon.getInitialOrientation();
        float sign = (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) == (direction.getAxis() == Direction.Axis.X) ? 1 : -1;
        // where it was last tick, for drawing the moments between
        cannon.prevPitch = cannon.pitch;
        cannon.prevYaw = cannon.yaw;
        cannon.pitch = -this.axlePitch() * sign;
        cannon.yaw = this.getYRot();
    }

    /** The trigger, from the rider's attack key. */
    public void fire() {
        PitchOrientedContraptionEntity cannon = this.cannon();
        if (cannon != null && this.level() instanceof ServerLevel server
                && cannon.getContraption() instanceof AbstractMountedCannonContraption mounted) {
            mounted.pullTrigger(server, cannon);
        }
    }

    public void scrollFireRate(int delta) {
        PitchOrientedContraptionEntity cannon = this.cannon();
        if (cannon != null && cannon.getContraption() instanceof AbstractMountedCannonContraption mounted) {
            mounted.scrollFireRate(this.level(), this.rider(), delta);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 at) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(AllItems.WRENCH)) {
            if (!this.level().isClientSide()) this.packUp(true);
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.SADDLE) && !this.isSaddled()) {
            if (!this.level().isClientSide()) {
                this.setSaddled(true);
                if (!player.isCreative()) stack.shrink(1);
                this.playSound(SoundEvents.HORSE_SADDLE.value(), 0.5f, 1);
            }
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            if (!stack.isEmpty() || !this.isSaddled()) return InteractionResult.PASS;
            if (!this.level().isClientSide()) {
                this.setSaddled(false);
                if (!player.addItem(new ItemStack(Items.SADDLE)) && !player.isCreative()) {
                    player.drop(new ItemStack(Items.SADDLE), false, net.minecraft.util.Prediction.SERVER_ONLY);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (this.rider() != null) return InteractionResult.PASS;
        if (!this.level().isClientSide()) player.startRiding(this);
        return InteractionResult.SUCCESS;
    }

    /** Back into a block, with the cannon put down on top of it. */
    public void packUp(boolean placeBlock) {
        Level level = this.level();
        Direction facing = this.getDirection();
        BlockPos pos = this.blockPosition();
        PitchOrientedContraptionEntity cannon = this.cannon();
        if (cannon != null) {
            cannon.stopRiding();
            cannon.pitch = 0;
            cannon.yaw = facing.toYRot();
            cannon.prevPitch = 0;
            cannon.prevYaw = cannon.yaw;
            cannon.setPos(Vec3.atBottomCenterOf(pos.above()));
            cannon.disassemble();
        }
        this.ejectPassengers();
        if (placeBlock && level.getBlockState(pos).canBeReplaced()) {
            level.setBlock(pos, CBCBlocks.CANNON_CARRIAGE.defaultBlockState()
                    .setValue(CannonCarriageBlock.FACING, facing)
                    .setValue(CannonCarriageBlock.SADDLED, this.isSaddled()), net.minecraft.world.level.block.Block.UPDATE_ALL);
        } else if (level instanceof ServerLevel) {
            net.minecraft.world.level.block.Block.popResource(level, pos, new ItemStack(CBCBlocks.CANNON_CARRIAGE));
            if (this.isSaddled()) net.minecraft.world.level.block.Block.popResource(level, pos, new ItemStack(Items.SADDLE));
        }
        AllSoundEvents.CONTRAPTION_DISASSEMBLE.playOnServer(level, pos);
        this.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isRemoved()) return true;
        boolean creative = source.getEntity() instanceof Player player && player.isCreative();
        this.damage += amount * 10;
        if (creative || this.damage > 40) this.packUp(false);
        return true;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return other != this.cannon();
    }

    @Override
    protected boolean canAddPassenger(Entity entity) {
        return entity instanceof Player ? this.rider() == null
                : entity instanceof PitchOrientedContraptionEntity && this.cannon() == null;
    }

    @Override
    protected void positionRider(Entity entity, Entity.MoveFunction move) {
        if (entity instanceof PitchOrientedContraptionEntity) {
            move.accept(entity, this.getX(), this.getY() + CANNON_HEIGHT, this.getZ());
        } else if (this.isSaddled()) {
            move.accept(entity, this.getX(), this.getY() + 1.375, this.getZ());
        } else {
            // without a saddle the driver stands beside it
            double yaw = Math.toRadians(this.getYRot());
            move.accept(entity, this.getX() + Math.cos(yaw) * 1.5, this.getY(), this.getZ() + Math.sin(yaw) * 1.5);
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        double yaw = Math.toRadians(this.getYRot());
        return new Vec3(this.getX() + Math.cos(yaw) * 1.5, this.getY() + 0.5, this.getZ() + Math.sin(yaw) * 1.5);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(CBCBlocks.CANNON_CARRIAGE);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        this.setSaddled(view.getBooleanOr("Saddled", false));
        this.entityData.set(AXLE, view.getFloatOr("AxlePitch", 0));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        view.putBoolean("Saddled", this.isSaddled());
        view.putFloat("AxlePitch", this.axlePitch());
    }

    // ---- what the cannon asks of whatever carries it

    @Override
    public boolean isAttachedTo(AbstractContraptionEntity entity) {
        return entity.getVehicle() == this;
    }

    @Override
    public void attach(PitchOrientedContraptionEntity contraption) {
    }

    @Override
    public void onStall() {
    }

    @Override
    public void disassemble() {
        this.packUp(true);
    }

    @Override
    public void onRecoil(Vec3 force, Vec3 point, AbstractContraptionEntity cannon) {
        this.setDeltaMovement(this.getDeltaMovement().add(force.x * 0.3, 0, force.z * 0.3));
    }

    @Override
    public Vec3 getDismountPositionForContraption(PitchOrientedContraptionEntity contraption) {
        return this.position().add(0, 0.25, 0);
    }

    @Override
    public float maximumDepression() {
        return 15;
    }

    @Override
    public float maximumElevation() {
        return 30;
    }
}
