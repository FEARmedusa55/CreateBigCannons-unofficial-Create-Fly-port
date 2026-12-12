package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.foundation.block.connected.CTType;
import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;

/** Like the barrels, with a different texture on the faces the breechblock slides out of. */
class SlidingBreechCTBehaviour extends CannonCTBehaviour {
    private final CTSpriteShiftEntry side;
    private final CTSpriteShiftEntry sideWithHole;

    SlidingBreechCTBehaviour(CTSpriteShiftEntry side, CTSpriteShiftEntry sideWithHole) {
        super(side);
        this.side = side;
        this.sideWithHole = sideWithHole;
    }

    @Override
    public @Nullable CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
        Direction.Axis facing = state.getValue(BlockStateProperties.FACING).getAxis();
        if (facing == direction.getAxis()) return null;
        boolean alongFirst = state.getValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
        Direction.Axis shaft = switch (facing) {
            case X -> alongFirst ? Direction.Axis.Y : Direction.Axis.Z;
            case Y -> alongFirst ? Direction.Axis.X : Direction.Axis.Z;
            case Z -> alongFirst ? Direction.Axis.X : Direction.Axis.Y;
        };
        return direction.getAxis() == shaft ? this.side : this.sideWithHole;
    }

    @Override
    protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        return Direction.fromAxisAndDirection(state.getValue(BlockStateProperties.FACING).getAxis(),
                Direction.AxisDirection.POSITIVE);
    }

    @Override
    protected boolean flipped(BigCannonBlock cannon, BlockState state) {
        return cannon.getFacing(state).getAxisDirection() == Direction.AxisDirection.NEGATIVE;
    }
}
