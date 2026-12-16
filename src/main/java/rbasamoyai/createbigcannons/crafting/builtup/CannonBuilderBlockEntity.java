package rbasamoyai.createbigcannons.crafting.builtup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.base.PoleContraption;
import rbasamoyai.createbigcannons.base.PoleMoverBlockEntity;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillBlock;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;

public class CannonBuilderBlockEntity extends PoleMoverBlockEntity {
    /** The head has just put a layer where it belongs, so it does not push on until it is reversed or pulsed. */
    private boolean met;

    public void layersMet() {
        this.met = true;
        this.setChanged();
    }

    @Override
    protected boolean mayStart(PoleContraption contraption, Direction movement) {
        if (movement != this.getBlockState().getValue(CannonBuilderBlock.FACING)) this.met = false;
        return !this.met;
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        view.putBoolean("Met", this.met);
        super.write(view, clientPacket);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        this.met = view.getBooleanOr("Met", false);
        super.read(view, clientPacket);
    }

    public CannonBuilderBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_BUILDER, pos, state);
    }

    @Override
    protected PoleContraption createContraption(Direction facing, boolean retract) {
        if (!(this.level.getBlockState(this.worldPosition).getBlock() instanceof CannonBuilderBlock)) return null;
        return new CannonBuildingContraption(facing, retract);
    }

    @Override
    protected BlockState extendedState() {
        return this.getBlockState().setValue(CannonBuilderBlock.STATE, CannonBuilderBlock.BuilderState.EXTENDED);
    }

    @Override
    protected void destroyPoles() {
        CannonDrillBlock.destroyExtensionPoles(this.level, this.worldPosition, this.getBlockState(), true,
                CBCBlocks.CANNON_BUILDER_HEAD);
    }

    /** Switches the head between holding and not holding, wherever it is. Not while it moves. */
    public BlockState toggle(BlockState state) {
        this.met = false;
        // a shaft that is already turning starts the head on the pulse
        if (this.getSpeed() != 0) this.assembleNextTick = true;
        CannonBuilderBlock.BuilderState builder = state.getValue(CannonBuilderBlock.STATE);
        if (builder == CannonBuilderBlock.BuilderState.UNACTIVATED) {
            return state.setValue(CannonBuilderBlock.STATE, CannonBuilderBlock.BuilderState.ACTIVATED);
        }
        if (builder == CannonBuilderBlock.BuilderState.ACTIVATED) {
            return state.setValue(CannonBuilderBlock.STATE, CannonBuilderBlock.BuilderState.UNACTIVATED);
        }
        if (this.running || this.movedContraption != null) return state;

        Direction facing = state.getValue(CannonBuilderBlock.FACING);
        for (int offset = 1; offset <= CBCDefaults.MAX_DRILL_LENGTH; offset++) {
            BlockPos pos = this.worldPosition.relative(facing, offset);
            BlockState current = this.level.getBlockState(pos);
            if (CannonDrillBlock.isPole(current, facing)) continue;
            if (current.is(CBCBlocks.CANNON_BUILDER_HEAD)) {
                this.level.setBlock(pos, current.cycle(CannonBuilderHeadBlock.ATTACHED), Block.UPDATE_CLIENTS);
            }
            break;
        }
        return state;
    }
}
