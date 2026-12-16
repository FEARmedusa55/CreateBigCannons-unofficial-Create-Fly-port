package rbasamoyai.createbigcannons.crafting.builtup;

import java.util.Queue;
import java.util.Set;

import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.infrastructure.config.AllConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.base.PoleContraption;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;

/**
 * The builder's poles and head, plus, when the head is holding, the line of layers in front of it. A layer that
 * comes to rest where the layer inside or around it already is becomes one stack with it.
 */
public class CannonBuildingContraption extends PoleContraption {

    private boolean activated;
    /** What is left where the outermost layer of a stack was taken off, to be put back once the rest is lifted out. */
    private @Nullable BlockPos remainderPos;
    private @Nullable BlockState remainder;
    private @Nullable BlockState taken;

    public CannonBuildingContraption() {
    }

    public CannonBuildingContraption(Direction orientation, boolean retract) {
        super(orientation, retract);
    }

    @Override
    public ContraptionType getType() {
        return CBCContraptionTypes.CANNON_BUILDER;
    }

    @Override
    protected Block mover() {
        return CBCBlocks.CANNON_BUILDER;
    }

    @Override
    protected Block headBlock() {
        return CBCBlocks.CANNON_BUILDER_HEAD;
    }

    @Override
    protected boolean isExtended(BlockState mover) {
        return mover.getValue(CannonBuilderBlock.STATE) == CannonBuilderBlock.BuilderState.EXTENDED;
    }

    @Override
    protected BlockState storedHead(BlockState mover) {
        return CBCBlocks.CANNON_BUILDER_HEAD.defaultBlockState().setValue(CannonBuilderHeadBlock.ATTACHED,
                mover.getValue(CannonBuilderBlock.STATE) == CannonBuilderBlock.BuilderState.ACTIVATED);
    }

    @Override
    protected void foundHead(BlockState head) {
        this.activated = head.getValue(CannonBuilderHeadBlock.ATTACHED);
    }

    @Override
    protected BlockState retracted(BlockState mover, BlockState head) {
        boolean holding = head.is(CBCBlocks.CANNON_BUILDER_HEAD) && head.getValue(CannonBuilderHeadBlock.ATTACHED);
        return mover.setValue(CannonBuilderBlock.STATE, holding
                ? CannonBuilderBlock.BuilderState.ACTIVATED : CannonBuilderBlock.BuilderState.UNACTIVATED);
    }

    @Override
    protected BlockState moving(BlockState mover) {
        return mover.setValue(CannonBuilderBlock.STATE, CannonBuilderBlock.BuilderState.MOVING);
    }

    private boolean takes(Level level, BlockPos pos) {
        return CannonLayers.isLayers(level.getBlockState(pos), this.orientation.getAxis());
    }

    @Override
    protected boolean addToInitialFrontier(Level level, BlockPos pos, @Nullable Direction forcedDirection,
                                           Queue<BlockPos> frontier) throws AssemblyException {
        frontier.clear();
        this.remainderPos = null;
        this.remainder = null;
        this.taken = null;
        if (!this.activated) return true;
        BlockPos first = pos.relative(this.orientation, this.initialExtensionProgress);
        if (!level.isLoaded(first)) throw AssemblyException.unloadedChunk(first);
        if (this.takes(level, first)) frontier.add(first);
        return true;
    }

    @Override
    protected boolean moveBlock(Level level, @Nullable Direction direction, Queue<BlockPos> frontier,
                                Set<BlockPos> visited) throws AssemblyException {
        BlockPos pos = frontier.poll();
        if (pos == null) return false;
        visited.add(pos);

        if (level.isOutsideBuildHeight(pos)) return true;
        if (!level.isLoaded(pos)) throw AssemblyException.unloadedChunk(pos);
        if (this.isAnchoringBlockAt(pos)) return true;

        BlockState state = level.getBlockState(pos);
        int mask = CannonLayers.mask(state);
        // pulled backwards, the head takes only the outermost layer of the stack it holds
        if (this.retract && pos.equals(this.anchor.relative(this.orientation, this.initialExtensionProgress))
                && Integer.bitCount(mask) > 1) {
            int outer = Integer.highestOneBit(mask);
            String metal = CannonLayers.metalOf(state);
            Direction facing = state.getValue(DirectionalBlock.FACING);
            this.remainderPos = pos.immutable();
            this.remainder = CannonLayers.stateFor(mask ^ outer, metal, facing);
            this.taken = CannonLayers.stateFor(outer, metal, facing);
            this.addBlock(level, pos, Pair.of(new StructureBlockInfo(pos, this.taken, null), null));
            return true;
        }

        BlockPos ahead = pos.relative(this.orientation);
        // a row moves together only while it is the same part repeated, so a layer never drags off what it should meet
        if (!visited.contains(ahead) && this.takes(level, ahead)
                && CannonLayers.sameLayers(level.getBlockState(pos), level.getBlockState(ahead))) frontier.add(ahead);

        this.addBlock(level, pos, this.capture(level, pos));
        if (this.blocks.size() <= AllConfigs.server().kinetics.maxBlocksMoved.get()) return true;
        throw AssemblyException.structureTooLarge();
    }

    @Override
    public void removeBlocksFromWorld(Level level, BlockPos offset) {
        // only blocks that match the world are lifted out, so the layer being taken stands in for its stack first
        if (this.remainderPos != null && this.taken != null) {
            level.setBlock(this.remainderPos, this.taken, Block.UPDATE_KNOWN_SHAPE);
        }
        super.removeBlocksFromWorld(level, offset);
        if (this.remainder != null && this.remainderPos != null) {
            level.setBlock(this.remainderPos, this.remainder, Block.UPDATE_ALL);
            this.remainder = null;
        }
    }

    @Override
    protected void addBlock(Level level, BlockPos pos, Pair<StructureBlockInfo, @Nullable BlockEntity> pair) {
        super.addBlock(level, pos.relative(this.orientation, -this.initialExtensionProgress), pair);
    }

    @Override
    protected boolean customBlockPlacement(LevelAccessor level, BlockPos pos, BlockState state) {
        if (super.customBlockPlacement(level, pos, state)) return true;
        BlockState merged = CannonLayers.merge(level.getBlockState(pos), state, this.orientation.getAxis());
        if (merged == null) return false;
        level.setBlock(pos, merged, Block.UPDATE_ALL);
        if (level.getBlockEntity(this.moverPos()) instanceof CannonBuilderBlockEntity builder) builder.layersMet();
        level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.5f, 1.2f);
        return true;
    }

    @Override
    public void read(Level level, ValueInput view, boolean spawnData) {
        super.read(level, view, spawnData);
        this.activated = view.getBooleanOr("Activated", false);
    }

    @Override
    public void write(ValueOutput view, boolean spawnPacket) {
        super.write(view, spawnPacket);
        view.putBoolean("Activated", this.activated);
    }
}
