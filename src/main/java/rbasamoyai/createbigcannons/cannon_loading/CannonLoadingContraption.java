package rbasamoyai.createbigcannons.cannon_loading;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.contraptions.TranslatingContraption;
import com.zurrtum.create.content.contraptions.piston.PistonExtensionPoleBlock;
import com.zurrtum.create.infrastructure.config.AllConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;

/**
 * The loader's poles and head, plus the line of munitions it rams (ram head, extending) or pulls (worm head,
 * retracting). It puts blocks into cannon sections and takes them out again by itself.
 */
public class CannonLoadingContraption extends TranslatingContraption {

    private enum LoadingHead { RAM_HEAD, WORM_HEAD, NOTHING }

    protected int extensionLength;
    protected int initialExtensionProgress;
    private Direction orientation = Direction.NORTH;
    private boolean retract;
    private LoadingHead loadingHead = LoadingHead.NOTHING;
    private AABB extensionHitbox = new AABB(0, 0, 0, 0, 0, 0);

    public CannonLoadingContraption() {
    }

    public CannonLoadingContraption(Direction orientation, boolean retract) {
        this.orientation = orientation;
        this.retract = retract;
    }

    @Override
    public ContraptionType getType() {
        return CBCContraptionTypes.CANNON_LOADER;
    }

    @Override
    public boolean assemble(Level level, BlockPos pos) throws AssemblyException {
        if (!this.collectExtensions(level, pos)) return false;
        int count = this.blocks.size();
        if (!this.searchMovedStructure(level, this.anchor,
                this.retract ? this.orientation.getOpposite() : this.orientation)) return false;
        this.bounds = this.blocks.size() == count ? this.extensionHitbox : this.bounds.minmax(this.extensionHitbox);
        this.startMoving(level);
        return true;
    }

    private boolean collectExtensions(Level level, BlockPos pos) throws AssemblyException {
        if (!level.getBlockState(pos).is(CBCBlocks.CANNON_LOADER)) return false;

        Direction direction = this.orientation;
        Direction.Axis axis = direction.getAxis();
        PistonExtensionPoleBlock.PlacementHelper matcher = PistonExtensionPoleBlock.PlacementHelper.get();
        List<StructureBlockInfo> poles = new ArrayList<>();
        this.loadingHead = LoadingHead.NOTHING;

        BlockPos start = pos;
        BlockState next = level.getBlockState(start.relative(direction));
        int inFront = 0;
        while (matcher.matchesAxis(next, axis)
                || CannonLoaderBlock.isLoaderHead(next) && next.getValue(BlockStateProperties.FACING).getAxis() == axis
                || this.isAlignedCannon(level, next, start.relative(direction), axis)) {
            start = start.relative(direction);
            // a pole or head may be sitting inside a cannon
            BlockState part = CannonContents.innerState(level, next, start, direction);
            boolean head = CannonLoaderBlock.isLoaderHead(part);
            if (!head && !matcher.matchesAxis(part, axis)) {
                if (part.isAir()) break;
            } else {
                poles.add(new StructureBlockInfo(start, part.setValue(BlockStateProperties.FACING, direction), null));
                if (head) {
                    this.loadingHead = part.is(CBCBlocks.RAM_HEAD) ? LoadingHead.RAM_HEAD : LoadingHead.WORM_HEAD;
                    break;
                }
            }
            inFront++;
            next = level.getBlockState(start.relative(direction));
            if (inFront > CBCDefaults.MAX_LOADER_LENGTH) throw AssemblyException.tooManyPistonPoles();
        }

        poles.add(new StructureBlockInfo(pos, AllBlocks.PISTON_EXTENSION_POLE.defaultBlockState()
                .setValue(BlockStateProperties.FACING, direction), null));

        BlockPos end = pos;
        int inBack = 0;
        next = level.getBlockState(end.relative(direction.getOpposite()));
        while (matcher.matchesAxis(next, axis)) {
            end = end.relative(direction.getOpposite());
            poles.add(new StructureBlockInfo(end, next.setValue(BlockStateProperties.FACING, direction), null));
            inBack++;
            BlockPos behind = end.relative(direction.getOpposite());
            next = CannonContents.innerState(level, level.getBlockState(behind), behind, direction);
            if (inFront + inBack > CBCDefaults.MAX_LOADER_LENGTH) throw AssemblyException.tooManyPistonPoles();
        }

        this.extensionLength = inFront + inBack;
        if (this.extensionLength == 0) throw AssemblyException.noPistonPoles();

        this.anchor = pos.relative(direction, this.loadingHead == LoadingHead.NOTHING ? 1 : 2);
        this.initialExtensionProgress = inFront;
        this.extensionHitbox = new AABB(
                Vec3.atLowerCornerOf(BlockPos.ZERO.relative(direction, -1)),
                Vec3.atLowerCornerOf(BlockPos.ZERO.relative(direction, -this.extensionLength - 2)))
                .expandTowards(1, 1, 1);
        this.bounds = new AABB(0, 0, 0, 0, 0, 0);

        for (StructureBlockInfo pole : poles) {
            BlockPos local = pole.pos().relative(direction, -inFront).subtract(this.anchor);
            this.getBlocks().put(local, new StructureBlockInfo(local, pole.state(), null));
        }
        return true;
    }

    /** The line of munitions ahead of the head; poles and the head are already collected. */
    @Override
    protected boolean addToInitialFrontier(Level level, BlockPos pos, @Nullable Direction forcedDirection,
                                           Queue<BlockPos> frontier) throws AssemblyException {
        frontier.clear();
        if (this.loadingHead == LoadingHead.NOTHING) return true;
        boolean retracting = forcedDirection != this.orientation;
        if (retracting != (this.loadingHead == LoadingHead.WORM_HEAD)) return true;

        for (int offset = 0; offset <= AllConfigs.server().kinetics.maxChassisRange.get(); ++offset) {
            if (offset == 1 && retracting) return true;
            BlockPos current = pos.relative(this.orientation, offset + this.initialExtensionProgress);
            if (retracting && level.isOutsideBuildHeight(current)) return true;
            if (!level.isLoaded(current)) throw AssemblyException.unloadedChunk(current);
            if (!this.holdsMunition(level, current)) return true;
            frontier.add(current);
        }
        return true;
    }

    /** A placed munition, or a cannon section along the loader with one inside. */
    private boolean holdsMunition(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (this.isLoadBlock(state)) return true;
        return this.isAlignedCannon(level, state, pos, this.orientation.getAxis())
                && this.isLoadBlock(CannonContents.innerState(level, state, pos, this.orientation));
    }

    private boolean isLoadBlock(BlockState state) {
        return state.getBlock() instanceof BigCannonMunitionBlock munition
                && munition.canBeLoaded(state, this.orientation.getAxis());
    }

    private boolean isAlignedCannon(LevelAccessor level, BlockState state, BlockPos pos, Direction.Axis axis) {
        return state.getBlock() instanceof BigCannonBlock cannon
                && cannon.getFacing(state).getAxis() == axis
                && level.getBlockEntity(pos) instanceof IBigCannonBlockEntity;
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

        BlockPos ahead = pos.relative(direction);
        if (this.isAnchoringBlockAt(ahead)) return true;
        if (!visited.contains(ahead) && this.holdsMunition(level, ahead)) frontier.add(ahead);

        this.addBlock(level, pos, this.capture(level, pos));
        if (this.blocks.size() <= AllConfigs.server().kinetics.maxBlocksMoved.get()) return true;
        throw AssemblyException.structureTooLarge();
    }

    @Override
    protected boolean isAnchoringBlockAt(BlockPos pos) {
        return this.extensionHitbox.contains(Vec3.atCenterOf(pos.subtract(this.anchor)));
    }

    /** Takes what a cannon section holds, not the section. */
    @Override
    protected void addBlock(Level level, BlockPos pos, Pair<StructureBlockInfo, @Nullable BlockEntity> pair) {
        if (pair.getRight() instanceof IBigCannonBlockEntity cannon) {
            StructureBlockInfo contained = cannon.cannonBehavior().block();
            CompoundTag tag = contained.nbt() == null ? null : contained.nbt().copy();
            BlockEntity be = null;
            if (contained.state().getBlock() instanceof EntityBlock block) {
                be = block.newBlockEntity(pos, contained.state());
                if (be != null && tag != null) {
                    be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
                }
            }
            pair = Pair.of(new StructureBlockInfo(pos, contained.state(), tag), be);
        }
        super.addBlock(level, pos.relative(this.orientation, -this.initialExtensionProgress), pair);
    }

    private BlockPos loaderPos() {
        return this.anchor.relative(this.orientation, this.loadingHead == LoadingHead.NOTHING ? -1 : -2);
    }

    @Override
    protected boolean customBlockPlacement(LevelAccessor level, BlockPos pos, BlockState state) {
        if (pos.equals(this.loaderPos())) {
            BlockState loader = level.getBlockState(pos);
            if (loader.is(CBCBlocks.CANNON_LOADER)) {
                level.setBlock(pos, loader.setValue(CannonLoaderBlock.MOVING, false),
                        Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
            }
            return true;
        }
        if (this.entity != null && level.getBlockEntity(pos) instanceof IBigCannonBlockEntity cannon) {
            BlockPos entityAnchor = BlockPos.containing(this.entity.getAnchorVec().add(0.5, 0.5, 0.5));
            StructureBlockInfo info = this.blocks.get(pos.subtract(entityAnchor));
            if (info != null) {
                if (cannon.cannonBehavior().tryLoadingBlock(info)) {
                    cannon.cannonBehavior().blockEntity.notifyUpdate();
                } else {
                    Block.dropResources(info.state(), this.entity.level(), pos); // never replace the cannon section
                }
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean customBlockRemoval(LevelAccessor level, BlockPos pos, BlockState state) {
        if (pos.equals(this.loaderPos())) {
            BlockState loader = level.getBlockState(pos);
            if (loader.is(CBCBlocks.CANNON_LOADER)) {
                level.setBlock(pos, loader.setValue(CannonLoaderBlock.MOVING, true),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_MOVE_BY_PISTON);
                return true;
            }
        }
        BlockState inWorld = level.getBlockState(pos);
        if (inWorld != state && inWorld.getBlock() instanceof BigCannonBlock
                && level.getBlockEntity(pos) instanceof IBigCannonBlockEntity cannon) {
            cannon.cannonBehavior().removeBlock();
            cannon.cannonBehavior().blockEntity.notifyUpdate();
            return true;
        }
        return false;
    }

    @Override
    public void read(Level level, ValueInput view, boolean spawnData) {
        super.read(level, view, spawnData);
        this.initialExtensionProgress = view.getIntOr("InitialLength", 0);
        this.extensionLength = view.getIntOr("ExtensionLength", 0);
        this.orientation = Direction.from3DDataValue(view.getIntOr("Orientation", 0));
        this.loadingHead = LoadingHead.values()[view.getIntOr("LoadingHead", LoadingHead.NOTHING.ordinal())];
    }

    @Override
    public void write(ValueOutput view, boolean spawnPacket) {
        super.write(view, spawnPacket);
        view.putInt("InitialLength", this.initialExtensionProgress);
        view.putInt("ExtensionLength", this.extensionLength);
        view.putInt("Orientation", this.orientation.get3DDataValue());
        view.putInt("LoadingHead", this.loadingHead.ordinal());
    }
}
