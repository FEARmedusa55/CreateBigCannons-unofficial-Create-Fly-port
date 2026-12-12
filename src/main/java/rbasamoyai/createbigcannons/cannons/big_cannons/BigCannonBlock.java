package rbasamoyai.createbigcannons.cannons.big_cannons;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

public interface BigCannonBlock {
    BigCannonMaterial getCannonMaterial();

    Direction getFacing(BlockState state);

    CannonCastShape getCannonShape();

    BigCannonEnd getDefaultOpeningType();

    /** Whether this section's end is open right now, which a breech can change. */
    default BigCannonEnd getOpeningType(Level level, BlockState state, BlockPos pos) {
        return this.getDefaultOpeningType();
    }

    /** The same for a section of an assembled cannon, which has no place in the world. */
    default BigCannonEnd getOpeningType(BlockState state, BlockEntity be) {
        return this.getDefaultOpeningType();
    }

    default boolean canConnectToSide(BlockState state, Direction face) {
        return this.getFacing(state).getAxis() == face.getAxis();
    }

    /** Disconnects the neighbouring sections when this one is removed. */
    default void onRemoveCannon(BlockState state, Level level, BlockPos pos) {
        for (Direction side : new Direction[]{this.getFacing(state), this.getFacing(state).getOpposite()}) {
            if (!this.canConnectToSide(state, side)) continue;
            BlockPos otherPos = pos.relative(side);
            BlockState other = level.getBlockState(otherPos);
            if (other.getBlock() instanceof BigCannonBlock block
                    && block.getCannonMaterial() == this.getCannonMaterial()
                    && block.canConnectToSide(other, side.getOpposite())
                    && level.getBlockEntity(otherPos) instanceof IBigCannonBlockEntity be
                    && !be.cannonBehavior().isProtectedFromSurroundingRemovals()) {
                be.cannonBehavior().setConnectedFace(side.getOpposite(), false);
                be.cannonBehavior().setWelded(side.getOpposite(), false);
                be.cannonBehavior().blockEntity.notifyUpdate();
            }
        }
    }

    /** Joins a newly placed section to matching sections in front of and behind it. */
    static void onPlace(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BigCannonBlock cannon)
                || !(level.getBlockEntity(pos) instanceof IBigCannonBlockEntity be)) return;
        for (Direction side : new Direction[]{cannon.getFacing(state), cannon.getFacing(state).getOpposite()}) {
            BlockPos otherPos = pos.relative(side);
            BlockState other = level.getBlockState(otherPos);
            if (!cannon.canConnectToSide(state, side)
                    || !(other.getBlock() instanceof BigCannonBlock block)
                    || block.getCannonMaterial() != cannon.getCannonMaterial()
                    || !(level.getBlockEntity(otherPos) instanceof IBigCannonBlockEntity otherBe)
                    || !block.canConnectToSide(other, side.getOpposite())) continue;
            be.cannonBehavior().setConnectedFace(side, true);
            otherBe.cannonBehavior().setConnectedFace(side.getOpposite(), true);
            otherBe.cannonBehavior().blockEntity.notifyUpdate();
            if (level instanceof ServerLevel server) {
                Vec3 at = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(side.getUnitVec3i()).scale(0.5));
                server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 10, 0.5d, 0.5d, 0.5d, 0.1d);
            }
        }
        be.cannonBehavior().blockEntity.notifyUpdate();
    }
}
