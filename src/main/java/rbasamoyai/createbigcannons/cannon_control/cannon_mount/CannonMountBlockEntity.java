package rbasamoyai.createbigcannons.cannon_control.cannon_mount;

import net.minecraft.server.level.ServerLevel;
import com.zurrtum.create.AllClientHandle;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.base.multiple_kinetic_interface.HasMultipleKineticInterfaces;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;

public class CannonMountBlockEntity extends KineticBlockEntity
        implements ControlPitchContraption.Block, HasMultipleKineticInterfaces {
    private AssemblyException lastException = null;
    protected PitchOrientedContraptionEntity mountedContraption;
    private boolean running;

    private float cannonYaw;
    private float cannonPitch;
    private float prevYaw;
    private float prevPitch;
    private float clientYawDiff;
    private float clientPitchDiff;

    private final CannonMountInterfaceBlockEntity pitchInterface;
    private final CannonMountInterfaceBlockEntity yawInterface;

    public CannonMountBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_MOUNT, pos, state);
        if (state.is(CBCBlocks.CANNON_MOUNT)) {
            this.cannonYaw = state.getValue(CannonMountBlock.HORIZONTAL_FACING).toYRot();
        }
        this.setLazyTickRate(3);
        this.pitchInterface = new CannonMountInterfaceBlockEntity.PitchInterface(this.getType(), pos, state, this);
        this.yawInterface = new CannonMountInterfaceBlockEntity.YawInterface(this.getType(), pos, state, this);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        this.pitchInterface.setLevel(level);
        this.yawInterface.setLevel(level);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
    }

    @Override
    public void tick() {
        super.tick();
        this.pitchInterface.tick();
        this.yawInterface.tick();

        if (this.mountedContraption != null && !this.mountedContraption.isAlive()) {
            this.mountedContraption = null;
            this.refreshStress();
        }

        this.prevYaw = this.cannonYaw;
        this.prevPitch = this.cannonPitch;

        boolean turning = this.mountedContraption != null && this.mountedContraption.canBeTurnedByController(this);

        if (this.level.isClientSide()) {
            this.clientYawDiff = turning ? this.clientYawDiff * 0.5f : 0;
            this.clientPitchDiff = turning ? this.clientPitchDiff * 0.5f : 0;
        }

        if (!this.running && !this.isVirtual()) {
            if (this.getBlockState().is(CBCBlocks.CANNON_MOUNT)) {
                this.cannonYaw = this.getBlockState().getValue(CannonMountBlock.HORIZONTAL_FACING).toYRot();
                this.cannonPitch = 0;
                this.prevPitch = 0;
            }
            return;
        }

        if (turning && !this.mountedContraption.isStalled()) {
            float sign = pitchSign(this.mountedContraption.getInitialOrientation());

            float yawSpeed = this.getAngularSpeed(-this.yawInterface.getSpeed(), this.clientYawDiff);
            float pitchSpeed = this.getAngularSpeed(this.pitchInterface.getSpeed(), this.clientPitchDiff * sign);

            double yawLimit = this.yawInterface.getSequencedAngleLimit();
            if (yawLimit >= 0) {
                yawSpeed = (float) Mth.clamp(yawSpeed, -yawLimit, yawLimit);
                this.yawInterface.setSequencedAngleLimit(Math.max(0, yawLimit - Math.abs(yawSpeed)));
            }
            double pitchLimit = this.pitchInterface.getSequencedAngleLimit();
            if (pitchLimit >= 0) {
                pitchSpeed = (float) Mth.clamp(pitchSpeed, -pitchLimit, pitchLimit);
                this.pitchInterface.setSequencedAngleLimit(Math.max(0, pitchLimit - Math.abs(pitchSpeed)));
            }

            this.cannonYaw = (this.cannonYaw + yawSpeed) % 360.0f;
            float newPitch = this.cannonPitch + pitchSpeed * sign;
            this.cannonPitch = Mth.clamp(newPitch % 360.0f, -this.getMaxDepress(), this.getMaxElevate());
        }
        this.applyRotation();
    }

    private static float pitchSign(Direction direction) {
        return (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) == (direction.getAxis() == Direction.Axis.X) ? 1 : -1;
    }

    // The defaults from the original's cannon mount data; data packs cannot change them yet.
    @Override
    public float maximumDepression() {
        return this.getBlockState().getValue(CannonMountBlock.VERTICAL_DIRECTION) == Direction.UP ? 90 : 30;
    }

    @Override
    public float maximumElevation() {
        return this.getBlockState().getValue(CannonMountBlock.VERTICAL_DIRECTION) == Direction.UP ? 15 : 60;
    }

    private float getMaxDepress() {
        return this.mountedContraption.maximumDepression();
    }

    private float getMaxElevate() {
        return this.mountedContraption.maximumElevation();
    }

    /** For Ponder, which turns the mount by hand. */
    public void setPitch(float pitch) {
        this.cannonPitch = pitch;
    }

    public void setYaw(float yaw) {
        this.cannonYaw = yaw;
    }

    public boolean isRunning() {
        return this.running;
    }

    void applyRotation() {
        if (this.mountedContraption == null) return;
        float sign = pitchSign(this.mountedContraption.getInitialOrientation());
        if (!this.mountedContraption.canBeTurnedByController(this)) {
            this.cannonPitch = Mth.clamp(this.mountedContraption.pitch, -this.getMaxDepress(), this.getMaxElevate()) * sign;
            this.cannonYaw = this.mountedContraption.yaw;
        } else {
            this.mountedContraption.pitch = this.cannonPitch * sign;
            this.mountedContraption.yaw = this.cannonYaw;
        }
    }

    void onRedstoneUpdate(boolean assemblyPowered, boolean prevAssemblyPowered, boolean firePowered, boolean prevFirePowered) {
        if (assemblyPowered != prevAssemblyPowered) {
            this.level.setBlock(this.worldPosition,
                    this.getBlockState().setValue(CannonMountBlock.ASSEMBLY_POWERED, assemblyPowered), 3);
            if (assemblyPowered) {
                try {
                    this.assemble();
                    this.lastException = null;
                } catch (AssemblyException e) {
                    this.lastException = e;
                }
            } else {
                this.disassemble();
            }
            this.sendData();
        }
        if (firePowered != prevFirePowered) {
            this.level.setBlock(this.worldPosition,
                    this.getBlockState().setValue(CannonMountBlock.FIRE_POWERED, firePowered), 3);
            if (this.running && this.mountedContraption != null && this.mountedContraption.isAlive()
                    && this.level instanceof ServerLevel server
                    && this.mountedContraption.getContraption() instanceof AbstractMountedCannonContraption cannon) {
                cannon.onFirePowered(server, this.mountedContraption, firePowered,
                        this.level.getBestNeighborSignal(this.worldPosition));
            }
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (this.running && this.mountedContraption != null) this.sendData();
    }

    /** Pitch for drawing the mount, between the last tick and the next. */
    public float getPitchOffset(float partialTicks) {
        float downSign = this.mountedContraption != null
                && this.mountedContraption.getInitialOrientation() == Direction.DOWN ? -1 : 1;
        float horizontalSign = pitchSign(this.getContraptionDirection());

        if (this.isVirtual()) return Mth.lerp(partialTicks + 0.5f, this.prevPitch, this.cannonPitch) * downSign;
        if (this.mountedContraption == null || this.mountedContraption.isStalled() || !this.running) partialTicks = 0;
        if (this.mountedContraption != null && !this.mountedContraption.canBeTurnedByController(this)) {
            return this.mountedContraption.getViewXRot(partialTicks + 1) * horizontalSign * downSign;
        }

        float speed = this.getAngularSpeed(this.pitchInterface.getSpeed(), this.clientPitchDiff * horizontalSign);
        double limit = this.pitchInterface.getSequencedAngleLimit();
        if (limit >= 0) speed = (float) Mth.clamp(speed, -limit, limit);
        float pitch = Mth.lerp(partialTicks, this.cannonPitch, this.cannonPitch + speed * horizontalSign);
        if (this.mountedContraption != null) {
            float low = -this.getMaxDepress();
            float high = this.getMaxElevate();
            if (this.cannonPitch <= low) {
                pitch = low;
            } else if (high <= this.cannonPitch) {
                pitch = high;
            } else {
                pitch = Mth.clamp(pitch % 360.0f, low, high);
            }
        }
        return pitch * downSign;
    }

    public float getYawOffset(float partialTicks) {
        if (this.isVirtual()) return Mth.lerp(partialTicks + 0.5f, this.prevYaw, this.cannonYaw);
        if (this.mountedContraption == null || this.mountedContraption.isStalled() || !this.running) partialTicks = 0;
        if (this.mountedContraption != null && !this.mountedContraption.canBeTurnedByController(this)) {
            return -this.mountedContraption.getViewYRot(partialTicks + 1);
        }
        float speed = this.getAngularSpeed(-this.yawInterface.getSpeed(), this.clientYawDiff);
        double limit = this.yawInterface.getSequencedAngleLimit();
        if (limit >= 0) speed = (float) Mth.clamp(speed, -limit, limit);
        return Mth.lerp(partialTicks, this.cannonYaw, this.cannonYaw + speed);
    }

    public KineticBlockEntity getPitchInterface() {
        return this.pitchInterface;
    }

    public KineticBlockEntity getYawInterface() {
        return this.yawInterface;
    }

    public Direction getContraptionDirection() {
        return this.mountedContraption != null
                && this.mountedContraption.getContraption() instanceof AbstractMountedCannonContraption cannon
                ? cannon.initialOrientation() : Direction.NORTH;
    }

    private float getAngularSpeed(float value, float clientDiff) {
        float speed = value == 0 ? 0 : KineticBlockEntity.convertToAngular(value) * 0.125f;
        if (this.level.isClientSide()) {
            speed *= AllClientHandle.INSTANCE.getServerSpeed();
            speed += clientDiff / 3.0f;
        }
        return speed;
    }

    private void assemble() throws AssemblyException {
        if (this.running || !this.getBlockState().is(CBCBlocks.CANNON_MOUNT)) return;
        Direction vertical = this.getBlockState().getValue(CannonMountBlock.VERTICAL_DIRECTION);
        BlockPos assemblyPos = this.worldPosition.relative(vertical, -2);
        if (this.level.isOutsideBuildHeight(assemblyPos)) {
            throw new AssemblyException(Component.translatable("exception." + CreateBigCannons.MOD_ID
                    + ".cannon_mount.cannonBlockOutsideOfWorld", assemblyPos.getX(), assemblyPos.getY(), assemblyPos.getZ()));
        }
        AbstractMountedCannonContraption cannon = AbstractMountedCannonContraption.forBlock(this.level.getBlockState(assemblyPos));
        if (cannon == null || !cannon.assemble(this.level, assemblyPos)) return;
        Direction facing = this.getBlockState().getValue(CannonMountBlock.HORIZONTAL_FACING);
        Direction cannonFacing = cannon.initialOrientation();
        if (facing.getAxis() != cannonFacing.getAxis() && cannonFacing.getAxis().isHorizontal()) return;
        this.running = true;

        cannon.removeBlocksFromWorld(this.level, BlockPos.ZERO);
        PitchOrientedContraptionEntity entity = PitchOrientedContraptionEntity.create(this.level, cannon, cannonFacing, this);
        this.mountedContraption = entity;
        this.resetContraptionToOffset();
        this.level.addFreshEntity(entity);
        this.refreshStress();

        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(this.level, this.worldPosition);
    }

    @Override
    public void disassemble() {
        if (!this.running && this.mountedContraption == null) return;
        if (this.mountedContraption != null) {
            this.resetContraptionToOffset();
            this.mountedContraption.disassemble();
            AllSoundEvents.CONTRAPTION_DISASSEMBLE.playOnServer(this.level, this.worldPosition);
        }
        this.mountedContraption = null;
        this.running = false;
        if (!this.isRemoved()) this.refreshStress();
    }

    private void refreshStress() {
        if (this.level == null || this.level.isClientSide()) return;
        this.pitchInterface.refreshStress();
        this.yawInterface.refreshStress();
    }

    private void resetContraptionToOffset() {
        if (this.mountedContraption == null) return;
        this.cannonPitch = 0;
        this.cannonYaw = this.getContraptionDirection().toYRot();
        this.prevPitch = this.cannonPitch;
        this.prevYaw = this.cannonYaw;

        this.mountedContraption.pitch = this.cannonPitch;
        this.mountedContraption.yaw = this.cannonYaw;
        this.mountedContraption.prevPitch = this.cannonPitch;
        this.mountedContraption.prevYaw = this.cannonYaw;

        this.mountedContraption.setXRot(this.cannonPitch);
        this.mountedContraption.setYRot(this.cannonYaw);
        this.mountedContraption.xRotO = this.mountedContraption.getXRot();
        this.mountedContraption.yRotO = this.mountedContraption.getYRot();

        Direction vertical = this.getBlockState().getValue(CannonMountBlock.VERTICAL_DIRECTION);
        this.mountedContraption.setPos(Vec3.atBottomCenterOf(this.worldPosition.relative(vertical, -2)));
    }

    float calculateCannonStressApplied() {
        return this.running && this.mountedContraption != null
                && this.mountedContraption.getContraption() instanceof AbstractMountedCannonContraption cannon
                ? cannon.getWeightForStress() : 0.0f;
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putBoolean("Running", this.running);
        view.putFloat("CannonYaw", this.cannonYaw);
        view.putFloat("CannonPitch", this.cannonPitch);
        AssemblyException.write(view, this.lastException);
        this.pitchInterface.save(view.child("PitchInterface"), clientPacket);
        this.yawInterface.save(view.child("YawInterface"), clientPacket);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        boolean wasRunning = this.running;
        this.running = view.getBooleanOr("Running", false);
        this.cannonYaw = view.getFloatOr("CannonYaw", 0);
        this.cannonPitch = view.getFloatOr("CannonPitch", 0);
        this.lastException = AssemblyException.read(view);
        view.child("PitchInterface").ifPresent(child -> this.pitchInterface.load(child, clientPacket));
        view.child("YawInterface").ifPresent(child -> this.yawInterface.load(child, clientPacket));

        if (!clientPacket) return;
        if (!this.running) {
            this.mountedContraption = null;
        } else if (wasRunning && (this.mountedContraption == null || !this.mountedContraption.isStalled())) {
            this.clientYawDiff = AngleHelper.getShortestAngleDiff(this.prevYaw, this.cannonYaw);
            this.clientPitchDiff = AngleHelper.getShortestAngleDiff(this.prevPitch, this.cannonPitch);
            this.prevYaw = this.cannonYaw;
            this.prevPitch = this.cannonPitch;
        }
    }

    @Override
    public void remove() {
        this.remove = true;
        if (!this.level.isClientSide()) this.disassemble();
        this.pitchInterface.remove();
        this.yawInterface.remove();
        super.remove();
    }

    @Override
    public boolean isAttachedTo(AbstractContraptionEntity entity) {
        return this.mountedContraption == entity;
    }

    @Override
    public void attach(PitchOrientedContraptionEntity contraption) {
        if (!(contraption.getContraption() instanceof AbstractMountedCannonContraption)) return;
        this.mountedContraption = contraption;
        if (!this.level.isClientSide()) {
            this.running = true;
            this.refreshStress();
            this.sendData();
        }
    }

    @Override
    public void onStall() {
        if (!this.level.isClientSide()) this.sendData();
    }

    @Override
    public BlockPos getControllerBlockPos() {
        return this.worldPosition;
    }

    @Override
    public Vec3 getDismountPositionForContraption(PitchOrientedContraptionEntity contraption) {
        Direction vertical = this.getBlockState().getValue(CannonMountBlock.VERTICAL_DIRECTION);
        return Vec3.atBottomCenterOf(this.worldPosition
                .relative(contraption.getInitialOrientation().getOpposite()).relative(vertical.getOpposite()));
    }

    public AssemblyException getLastAssemblyException() {
        return this.lastException;
    }

    public @Nullable PitchOrientedContraptionEntity getContraption() {
        return this.mountedContraption;
    }

    @Override
    public @Nullable KineticBlockEntity getInterfacingBlockEntity(BlockPos from) {
        BlockState state = this.getBlockState();
        boolean upsideDown = state.getValue(CannonMountBlock.VERTICAL_DIRECTION) == Direction.UP;
        if (from.equals(new BlockPos(0, upsideDown ? 1 : -1, 0))) return this.yawInterface;
        BlockPos side = BlockPos.ZERO.relative(Direction.fromAxisAndDirection(
                ((CannonMountBlock) state.getBlock()).getRotationAxis(state), Direction.AxisDirection.POSITIVE));
        return from.equals(side) || from.equals(BlockPos.ZERO.subtract(side)) ? this.pitchInterface : null;
    }

    @Override
    public List<KineticBlockEntity> getAllKineticBlockEntities() {
        return List.of(this.pitchInterface, this.yawInterface);
    }

    void tryUpdatingSpeed() {
        this.pitchInterface.tryUpdateSpeed();
        this.yawInterface.tryUpdateSpeed();
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        this.pitchInterface.setBlockState(state);
        this.yawInterface.setBlockState(state);
    }
}
