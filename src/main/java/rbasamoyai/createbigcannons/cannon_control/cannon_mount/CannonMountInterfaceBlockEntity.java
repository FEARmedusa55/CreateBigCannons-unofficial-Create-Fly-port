package rbasamoyai.createbigcannons.cannon_control.cannon_mount;

import com.zurrtum.create.content.kinetics.base.IRotate;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** One of the mount's two rotation inputs. It is never placed in the level; the mount holds it. */
public abstract class CannonMountInterfaceBlockEntity extends KineticBlockEntity {
    protected final CannonMountBlockEntity parent;
    private double sequencedAngleLimit = -1;

    protected CannonMountInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                              CannonMountBlockEntity parent) {
        super(type, pos, state);
        this.parent = parent;
        this.setLazyTickRate(3);
    }

    @Override
    public float calculateStressApplied() {
        this.lastStressApplied = this.parent.calculateCannonStressApplied();
        return this.lastStressApplied;
    }

    /** Tells the network about a changed cannon weight. */
    void refreshStress() {
        if (this.hasNetwork()) {
            this.getOrCreateNetwork().updateStressFor(this, this.calculateStressApplied());
        }
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        this.sequencedAngleLimit = -1;

        if (this.parent.mountedContraption != null && previousSpeed != 0
                && Math.signum(previousSpeed) != Math.signum(this.getSpeed())
                && !this.parent.mountedContraption.isStalled()) {
            this.parent.applyRotation();
        }

        if (this.sequenceContext != null && this.sequenceContext.instruction() == SequencerInstructions.TURN_ANGLE) {
            this.sequencedAngleLimit = this.sequenceContext.getEffectiveValue(this.getTheoreticalSpeed()) * 0.125f;
        }
    }

    public void tryUpdateSpeed() {
        if (this.preventSpeedUpdate > 0) return;
        this.warnOfMovement();
        this.clearKineticInformation();
        this.updateSpeed = true;
    }

    public double getSequencedAngleLimit() {
        return this.sequencedAngleLimit;
    }

    public void setSequencedAngleLimit(double value) {
        this.sequencedAngleLimit = value;
    }

    @Override
    public void sendData() {
        this.parent.sendData();
    }

    @Override
    public void setChanged() {
        this.parent.setChanged();
    }

    void save(ValueOutput view, boolean clientPacket) {
        this.write(view, clientPacket);
    }

    void load(ValueInput view, boolean clientPacket) {
        this.read(view, clientPacket);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        if (this.sequencedAngleLimit >= 0) view.putDouble("SequencedAngleLimit", this.sequencedAngleLimit);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.sequencedAngleLimit = view.getDoubleOr("SequencedAngleLimit", -1);
    }

    public static class PitchInterface extends CannonMountInterfaceBlockEntity {
        PitchInterface(BlockEntityType<?> type, BlockPos pos, BlockState state, CannonMountBlockEntity parent) {
            super(type, pos, state, parent);
        }

        @Override
        public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
            BlockPos side = BlockPos.ZERO.relative(Direction.fromAxisAndDirection(block.getRotationAxis(state),
                    Direction.AxisDirection.POSITIVE));
            List<BlockPos> locations = new ArrayList<>();
            locations.add(this.worldPosition.offset(side));
            locations.add(this.worldPosition.subtract(side));
            return locations;
        }
    }

    public static class YawInterface extends CannonMountInterfaceBlockEntity {
        YawInterface(BlockEntityType<?> type, BlockPos pos, BlockState state, CannonMountBlockEntity parent) {
            super(type, pos, state, parent);
        }

        @Override
        public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
            List<BlockPos> locations = new ArrayList<>();
            locations.add(this.worldPosition.relative(state.getValue(BlockStateProperties.VERTICAL_DIRECTION)));
            return locations;
        }
    }
}
