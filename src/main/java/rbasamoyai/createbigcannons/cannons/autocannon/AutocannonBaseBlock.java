package rbasamoyai.createbigcannons.cannons.autocannon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

/** A part of an autocannon: it joins matching parts in front of and behind it. */
public abstract class AutocannonBaseBlock extends DirectionalBlock {
    private final AutocannonMaterial material;

    protected AutocannonBaseBlock(Properties properties, AutocannonMaterial material) {
        super(properties.pushReaction(PushReaction.IMMOVEABLE));
        this.material = material;
    }

    public AutocannonMaterial material() {
        return this.material;
    }

    public boolean isBreech() {
        return false;
    }

    public boolean canConnectToSide(BlockState state, Direction side) {
        return state.getValue(FACING).getAxis() == side.getAxis();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    /** Joins a newly placed part to the ones it touches end on. */
    public static void connect(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof AutocannonBaseBlock block)
                || !(level.getBlockEntity(pos) instanceof AutocannonBlockEntity be)) return;
        for (Direction side : new Direction[]{state.getValue(FACING), state.getValue(FACING).getOpposite()}) {
            BlockPos otherPos = pos.relative(side);
            BlockState other = level.getBlockState(otherPos);
            if (!block.canConnectToSide(state, side) || !(other.getBlock() instanceof AutocannonBaseBlock next)
                    || next.material() != block.material() || !next.canConnectToSide(other, side.getOpposite())
                    || !(level.getBlockEntity(otherPos) instanceof AutocannonBlockEntity otherBe)) continue;
            be.cannonBehavior().setConnectedFace(side, true);
            otherBe.cannonBehavior().setConnectedFace(side.getOpposite(), true);
            otherBe.notifyUpdate();
            if (level instanceof ServerLevel server) {
                Vec3 at = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(side.getUnitVec3i()).scale(0.5));
                server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 10, 0.5, 0.5, 0.5, 0.1);
            }
        }
        be.notifyUpdate();
    }

    /** Lets go of the neighbouring parts when this one is taken away. */
    static void disconnect(Level level, BlockPos pos, BlockState state) {
        for (Direction side : new Direction[]{state.getValue(FACING), state.getValue(FACING).getOpposite()}) {
            if (level.getBlockEntity(pos.relative(side)) instanceof AutocannonBlockEntity other
                    && !other.cannonBehavior().isProtectedFromSurroundingRemovals()) {
                other.cannonBehavior().setConnectedFace(side.getOpposite(), false);
                other.notifyUpdate();
            }
        }
    }
}
