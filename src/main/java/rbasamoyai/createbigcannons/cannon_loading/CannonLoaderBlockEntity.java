package rbasamoyai.createbigcannons.cannon_loading;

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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class CannonLoaderBlockEntity extends LinearActuatorBlockEntity {

    protected int extensionLength;

    public CannonLoaderBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_LOADER, pos, state);
    }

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
        if (!(this.level.getBlockState(this.worldPosition).getBlock() instanceof CannonLoaderBlock)) return;

        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        CannonLoadingContraption contraption = new CannonLoadingContraption(facing, this.getMovementSpeed() < 0);
        if (!contraption.assemble(this.level, this.worldPosition)) return;

        Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, facing.getAxis());
        Direction movement = this.getSpeed() > 0 ^ facing.getAxis() != Direction.Axis.Z ? positive : positive.getOpposite();
        BlockPos anchor = contraption.anchor.relative(facing, contraption.initialExtensionProgress);
        if (ContraptionCollider.isCollidingWithWorld(this.level, contraption, anchor.relative(movement), movement)) return;

        this.extensionLength = contraption.extensionLength;
        float resultingOffset = contraption.initialExtensionProgress + Math.signum(this.getMovementSpeed()) * 0.5f;
        if (resultingOffset <= 0 || resultingOffset >= this.extensionLength) return;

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
            this.level.setBlock(this.worldPosition, this.getBlockState().setValue(CannonLoaderBlock.MOVING, false),
                    Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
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
            CannonLoaderBlock.destroyExtensionPoles(this.level, this.worldPosition, this.getBlockState(), true);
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
                : ((CannonLoadingContraption) this.movedContraption.getContraption()).initialExtensionProgress;
    }

    @Override
    public float getMovementSpeed() {
        float movementSpeed = Mth.clamp(convertToLinear(this.getSpeed()), -0.49f, 0.49f);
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
