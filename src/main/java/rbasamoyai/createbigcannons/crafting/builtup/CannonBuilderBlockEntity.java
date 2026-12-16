package rbasamoyai.createbigcannons.crafting.builtup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.base.PoleContraption;
import rbasamoyai.createbigcannons.base.PoleMoverBlockEntity;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillBlock;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;

public class CannonBuilderBlockEntity extends PoleMoverBlockEntity {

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
