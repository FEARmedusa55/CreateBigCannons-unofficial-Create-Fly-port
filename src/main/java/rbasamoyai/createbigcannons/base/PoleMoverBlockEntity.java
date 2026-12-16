package rbasamoyai.createbigcannons.base;

import com.zurrtum.create.AllClientHandle;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.contraptions.ContraptionCollider;
import com.zurrtum.create.content.contraptions.ControlledContraptionEntity;
import com.zurrtum.create.content.contraptions.piston.LinearActuatorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Drives a {@link PoleContraption}. */
public abstract class PoleMoverBlockEntity extends LinearActuatorBlockEntity {

    protected int extensionLength;

    protected PoleMoverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** A new contraption for this block, or null if the block here is not the right one any more. */
    protected abstract PoleContraption createContraption(Direction facing, boolean retract);

    /** Last check before the contraption is taken out of the world. */
    protected boolean mayStart(PoleContraption contraption, Direction movement) {
        return true;
    }

    /** The driving block once its contraption has been put down with the head out. */
    protected abstract BlockState extendedState();

    protected abstract void destroyPoles();

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        this.extensionLength = view.getIntOr("ExtensionLength", 0);
        super.read(view, clientPacket);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        view.putInt("ExtensionLength", this.extensionLength);
        super.write(view, clientPacket);
    }

    @Override
    protected void assemble() throws AssemblyException {
        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        PoleContraption contraption = this.createContraption(facing, this.getMovementSpeed() < 0);
        if (contraption == null || !contraption.assemble(this.level, this.worldPosition)) return;

        Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, facing.getAxis());
        Direction movement = this.getSpeed() > 0 ^ facing.getAxis() != Direction.Axis.Z ? positive : positive.getOpposite();
        BlockPos anchor = contraption.anchor.relative(facing, contraption.initialExtensionProgress);
        if (ContraptionCollider.isCollidingWithWorld(this.level, contraption, anchor.relative(movement), movement)) return;

        this.extensionLength = contraption.extensionLength;
        float resultingOffset = contraption.initialExtensionProgress + Math.signum(this.getMovementSpeed()) * 0.5f;
        if (resultingOffset <= 0 || resultingOffset >= this.extensionLength) return;
        if (!this.mayStart(contraption, movement)) return;

        this.running = true;
        this.offset = contraption.initialExtensionProgress;
        this.sendData();
        this.clientOffsetDiff = 0;

        contraption.removeBlocksFromWorld(this.level, BlockPos.ZERO.relative(facing, contraption.initialExtensionProgress));
        this.movedContraption = ControlledContraptionEntity.create(this.level, this, contraption);
        this.resetContraptionToOffset();
        this.forceMove = true;
        this.level.addFreshEntity(this.movedContraption);

        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(this.level, this.worldPosition);
    }

    @Override
    public void disassemble() {
        if (!this.running && this.movedContraption == null) return;
        if (!this.remove) {
            this.level.setBlock(this.worldPosition, this.extendedState(), Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
        }
        if (this.movedContraption != null) {
            this.resetContraptionToOffset();
            this.movedContraption.disassemble();
            AllSoundEvents.CONTRAPTION_DISASSEMBLE.playOnServer(this.level, this.worldPosition);
        }
        this.running = false;
        this.movedContraption = null;
        this.sendData();
        if (this.remove) {
            this.level.levelEvent(2001, this.worldPosition, Block.getId(this.getBlockState()));
            this.level.gameEvent(null, GameEvent.BLOCK_DESTROY, this.worldPosition);
            this.destroyPoles();
        }
    }

    @Override
    protected void collided() {
        super.collided();
        if (!this.running && this.getMovementSpeed() > 0) this.assembleNextTick = true;
    }

    @Override
    protected int getExtensionRange() {
        return this.extensionLength;
    }

    @Override
    protected int getInitialOffset() {
        return this.movedContraption == null ? 0
                : ((PoleContraption) this.movedContraption.getContraption()).initialExtensionProgress;
    }

    /** Blocks a tick the head would move at this shaft speed. */
    protected float headSpeed() {
        return Mth.clamp(convertToLinear(this.getSpeed()), -0.49f, 0.49f);
    }

    @Override
    public float getMovementSpeed() {
        float movementSpeed = this.headSpeed();
        if (this.level.isClientSide()) movementSpeed *= AllClientHandle.INSTANCE.getServerSpeed();
        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        int modifier = facing.getAxisDirection().getStep() * (facing.getAxis() == Direction.Axis.Z ? -1 : 1);
        movementSpeed = movementSpeed * -modifier + this.clientOffsetDiff / 2.0f;

        movementSpeed = Mth.clamp(movementSpeed, -this.offset, this.getExtensionRange() - this.offset);
        if (this.sequencedOffsetLimit >= 0) {
            movementSpeed = (float) Mth.clamp(movementSpeed, -this.sequencedOffsetLimit, this.sequencedOffsetLimit);
        }
        return movementSpeed;
    }

    @Override
    protected Vec3 toMotionVector(float speed) {
        return Vec3.atLowerCornerOf(this.getBlockState().getValue(BlockStateProperties.FACING).getUnitVec3i()).scale(speed);
    }

    @Override
    protected Vec3 toPosition(float offset) {
        return Vec3.atLowerCornerOf(this.getBlockState().getValue(BlockStateProperties.FACING).getUnitVec3i())
                .scale(offset)
                .add(Vec3.atLowerCornerOf(this.movedContraption.getContraption().anchor));
    }
}
