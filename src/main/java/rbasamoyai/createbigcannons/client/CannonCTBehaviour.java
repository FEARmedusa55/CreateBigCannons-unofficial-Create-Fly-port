package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.foundation.block.connected.CTType;
import com.zurrtum.create.client.foundation.block.connected.ConnectedTextureBehaviour;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;

/** Joins the sides of neighbouring barrel sections that are actually connected. */
class CannonCTBehaviour extends ConnectedTextureBehaviour.Base {
    private final CTSpriteShiftEntry shift;

    CannonCTBehaviour(CTSpriteShiftEntry shift) {
        this.shift = shift;
    }

    @Override
    public @Nullable CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
        return state.getValue(BlockStateProperties.FACING).getAxis() == direction.getAxis() ? null : this.shift;
    }

    @Override
    protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        Direction.Axis axis = state.getValue(BlockStateProperties.FACING).getAxis();
        return Direction.fromAxisAndDirection(axis,
                face == Direction.DOWN ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
    }

    @Override
    protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        Direction.Axis axis = state.getValue(BlockStateProperties.FACING).getAxis();
        return face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? face.getClockWise(axis) : face.getCounterClockWise(axis);
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face) {
        if (!(state.getBlock() instanceof BigCannonBlock cannon) || !(other.getBlock() instanceof BigCannonBlock next)) return false;
        Direction.Axis axis = cannon.getFacing(state).getAxis();
        if (axis != next.getFacing(other).getAxis() || pos.distManhattan(otherPos) != 1) return false;
        BlockPos diff = otherPos.subtract(pos);
        Direction towards = Direction.getApproximateNearest(diff.getX(), diff.getY(), diff.getZ());
        if (towards.getAxis() != axis) return false;
        if (cannon.getCannonShape().diameter() > next.getCannonShape().diameter()
                || !cannon.getCannonShape().texturesCanConnect() || !next.getCannonShape().texturesCanConnect()) return false;
        if (!(reader.getBlockEntity(pos) instanceof IBigCannonBlockEntity be)
                || !(reader.getBlockEntity(otherPos) instanceof IBigCannonBlockEntity otherBe)) return false;
        return be.cannonBehavior().isConnectedTo(towards) || otherBe.cannonBehavior().isConnectedTo(towards.getOpposite());
    }

    /** A barrel pointing the positive way has its texture's up and down the other way round. */
    protected boolean flipped(BigCannonBlock cannon, BlockState state) {
        return cannon.getFacing(state).getAxisDirection() == Direction.AxisDirection.POSITIVE;
    }

    @Override
    public int buildContext(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face, CTType type) {
        int context = super.buildContext(reader, pos, state, face, type);
        if (state.getBlock() instanceof BigCannonBlock cannon && this.flipped(cannon, state)) {
            boolean up = (context & CTType.UP_FLAG) != 0;
            boolean down = (context & CTType.DOWN_FLAG) != 0;
            context = (down ? CTType.UP_FLAG : 0) | (up ? CTType.DOWN_FLAG : 0);
        }
        return context;
    }
}
