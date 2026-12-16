package rbasamoyai.createbigcannons.crafting.boring;

import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.content.contraptions.piston.MechanicalPistonBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.base.PoleContraption;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;

/** The drill's poles and bit. Unlike a mechanical piston it pushes nothing else. */
public class CannonDrillingContraption extends PoleContraption {

    public CannonDrillingContraption() {
    }

    public CannonDrillingContraption(Direction orientation, boolean retract) {
        super(orientation, retract);
    }

    @Override
    public ContraptionType getType() {
        return CBCContraptionTypes.CANNON_DRILL;
    }

    /** The cell the bit fills when the drill has moved this many whole blocks. */
    public BlockPos bitCell(int offset) {
        return this.anchor.offset(this.head).relative(this.orientation, offset);
    }

    @Override
    protected Block mover() {
        return CBCBlocks.CANNON_DRILL;
    }

    @Override
    protected Block headBlock() {
        return CBCBlocks.CANNON_DRILL_BIT;
    }

    @Override
    protected boolean isExtended(BlockState mover) {
        return mover.getValue(CannonDrillBlock.STATE) == MechanicalPistonBlock.PistonState.EXTENDED;
    }

    @Override
    protected BlockState retracted(BlockState mover, BlockState head) {
        return mover.setValue(CannonDrillBlock.STATE, MechanicalPistonBlock.PistonState.RETRACTED);
    }

    @Override
    protected BlockState moving(BlockState mover) {
        return mover.setValue(CannonDrillBlock.STATE, MechanicalPistonBlock.PistonState.MOVING);
    }
}
