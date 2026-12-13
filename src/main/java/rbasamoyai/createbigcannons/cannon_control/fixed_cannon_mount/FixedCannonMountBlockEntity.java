package rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount;

import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class FixedCannonMountBlockEntity extends SmartBlockEntity implements ControlPitchContraption.Block {
    private AssemblyException lastException = null;
    private PitchOrientedContraptionEntity mountedContraption;
    private boolean running;
    private FixedMountAngles angles;

    public FixedCannonMountBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.FIXED_CANNON_MOUNT, pos, state);
        this.setLazyTickRate(3);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(this.angles = new FixedMountAngles(this));
    }

    void onRedstoneUpdate(boolean assemblyPowered, boolean prevAssemblyPowered, boolean firePowered, boolean prevFirePowered) {
        if (assemblyPowered != prevAssemblyPowered) {
            this.level.setBlock(this.worldPosition,
                    this.getBlockState().setValue(FixedCannonMountBlock.ASSEMBLY_POWERED, assemblyPowered), 3);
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
                    this.getBlockState().setValue(FixedCannonMountBlock.FIRE_POWERED, firePowered), 3);
            if (this.running && this.mountedContraption != null && this.mountedContraption.isAlive()
                    && this.level instanceof ServerLevel server
                    && this.mountedContraption.getContraption() instanceof AbstractMountedCannonContraption cannon) {
                cannon.onFirePowered(server, this.mountedContraption, firePowered,
                        this.level.getBestNeighborSignal(this.worldPosition));
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mountedContraption != null && !this.mountedContraption.isAlive()) this.mountedContraption = null;
        this.applyRotation();
    }

    private void applyRotation() {
        if (this.mountedContraption == null) return;
        Direction direction = this.mountedContraption.getInitialOrientation();
        float sign = (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) == (direction.getAxis() == Direction.Axis.X) ? 1 : -1;
        this.mountedContraption.pitch = (this.angles == null ? 0 : this.angles.pitch()) * sign;
        this.mountedContraption.yaw = direction.toYRot() + (this.angles == null ? 0 : this.angles.yaw());
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (this.running && this.mountedContraption != null) this.sendData();
    }

    private void assemble() throws AssemblyException {
        if (this.running || !(this.getBlockState().getBlock() instanceof FixedCannonMountBlock)) return;
        BlockPos assemblyPos = this.worldPosition.relative(this.getBlockState().getValue(FixedCannonMountBlock.FACING));
        if (this.level.isOutsideBuildHeight(assemblyPos)) {
            throw new AssemblyException(Component.translatable("exception." + CreateBigCannons.MOD_ID
                    + ".cannon_mount.cannonBlockOutsideOfWorld", assemblyPos.getX(), assemblyPos.getY(), assemblyPos.getZ()));
        }
        AbstractMountedCannonContraption cannon = AbstractMountedCannonContraption.forBlock(this.level.getBlockState(assemblyPos));
        if (cannon == null || !cannon.assemble(this.level, assemblyPos)) return;
        this.running = true;

        cannon.removeBlocksFromWorld(this.level, BlockPos.ZERO);
        PitchOrientedContraptionEntity entity = PitchOrientedContraptionEntity.create(this.level, cannon,
                cannon.initialOrientation(), this);
        this.mountedContraption = entity;
        this.resetContraptionToOffset();
        this.level.addFreshEntity(entity);
        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(this.level, this.worldPosition);
    }

    private void resetContraptionToOffset() {
        if (this.mountedContraption == null) return;
        float yaw = this.mountedContraption.getInitialOrientation().toYRot();
        this.mountedContraption.pitch = 0;
        this.mountedContraption.yaw = yaw;
        this.mountedContraption.prevPitch = 0;
        this.mountedContraption.prevYaw = yaw;
        this.mountedContraption.setXRot(0);
        this.mountedContraption.setYRot(yaw);
        this.mountedContraption.xRotO = 0;
        this.mountedContraption.yRotO = yaw;
        this.mountedContraption.setPos(Vec3.atBottomCenterOf(
                this.worldPosition.relative(this.getBlockState().getValue(FixedCannonMountBlock.FACING))));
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
    }

    public @Nullable AssemblyException getLastAssemblyException() {
        return this.lastException;
    }

    public @Nullable PitchOrientedContraptionEntity getContraption() {
        return this.mountedContraption;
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
    public float maximumDepression() {
        return 90;
    }

    @Override
    public float maximumElevation() {
        return 90;
    }

    @Override
    public Vec3 getDismountPositionForContraption(PitchOrientedContraptionEntity contraption) {
        return Vec3.atBottomCenterOf(this.worldPosition.relative(contraption.getInitialOrientation().getOpposite())
                .relative(this.getBlockState().getValue(FixedCannonMountBlock.FACING)));
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putBoolean("Running", this.running);
        AssemblyException.write(view, this.lastException);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.running = view.getBooleanOr("Running", false);
        this.lastException = AssemblyException.read(view);
        if (clientPacket && !this.running) this.mountedContraption = null;
    }

    @Override
    public void remove() {
        this.remove = true;
        if (!this.level.isClientSide()) this.disassemble();
        super.remove();
    }
}
