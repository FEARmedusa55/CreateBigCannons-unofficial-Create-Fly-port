package rbasamoyai.createbigcannons.crafting.boring;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.contraptions.TranslatingContraption;
import com.zurrtum.create.content.contraptions.piston.MechanicalPistonBlock;
import com.zurrtum.create.content.contraptions.piston.PistonExtensionPoleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;

/** The drill's poles and bit. Unlike a mechanical piston it pushes nothing else. */
public class CannonDrillingContraption extends TranslatingContraption {

    protected int extensionLength;
    protected int initialExtensionProgress;
    private Direction orientation = Direction.NORTH;
    private boolean retract;
    /** Where the bit is, counted from the anchor, before the offset is added. */
    private BlockPos bit = BlockPos.ZERO;
    private AABB extensionHitbox = new AABB(0, 0, 0, 0, 0, 0);

    public CannonDrillingContraption() {
    }

    public CannonDrillingContraption(Direction orientation, boolean retract) {
        this.orientation = orientation;
        this.retract = retract;
    }

    @Override
    public ContraptionType getType() {
        return CBCContraptionTypes.CANNON_DRILL;
    }

    public Direction orientation() {
        return this.orientation;
    }

    /** The cell the bit fills when the drill has moved this many whole blocks. */
    public BlockPos bitCell(int offset) {
        return this.anchor.offset(this.bit).relative(this.orientation, offset);
    }

    public BlockPos drillPos() {
        return this.anchor.relative(this.orientation, -1);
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
        BlockState drill = level.getBlockState(pos);
        if (!drill.is(CBCBlocks.CANNON_DRILL)) return false;

        Direction direction = this.orientation;
        Direction.Axis axis = direction.getAxis();
        PistonExtensionPoleBlock.PlacementHelper matcher = PistonExtensionPoleBlock.PlacementHelper.get();
        List<StructureBlockInfo> parts = new ArrayList<>();

        BlockPos start = pos;
        BlockState next = level.getBlockState(start.relative(direction));
        int inFront = 0;
        if (drill.getValue(CannonDrillBlock.STATE) == MechanicalPistonBlock.PistonState.EXTENDED) {
            while (matcher.matchesAxis(next, axis) || isBit(next, direction)) {
                start = start.relative(direction);
                parts.add(new StructureBlockInfo(start, next.setValue(BlockStateProperties.FACING, direction), null));
                inFront++;
                if (isBit(next, direction)) break;
                next = level.getBlockState(start.relative(direction));
                if (inFront > CBCDefaults.MAX_DRILL_LENGTH) throw AssemblyException.tooManyPistonPoles();
            }
        }

        // the drill's own cell carries the bit while it is retracted, and a pole once it is out
        BlockState own = inFront == 0 ? CBCBlocks.CANNON_DRILL_BIT.defaultBlockState()
                : AllBlocks.PISTON_EXTENSION_POLE.defaultBlockState();
        parts.add(new StructureBlockInfo(pos, own.setValue(BlockStateProperties.FACING, direction), null));

        BlockPos end = pos;
        int inBack = 0;
        next = level.getBlockState(end.relative(direction.getOpposite()));
        while (matcher.matchesAxis(next, axis)) {
            end = end.relative(direction.getOpposite());
            parts.add(new StructureBlockInfo(end, next.setValue(BlockStateProperties.FACING, direction), null));
            inBack++;
            next = level.getBlockState(end.relative(direction.getOpposite()));
            if (inFront + inBack > CBCDefaults.MAX_DRILL_LENGTH) throw AssemblyException.tooManyPistonPoles();
        }

        this.extensionLength = inFront + inBack;
        if (this.extensionLength == 0) throw AssemblyException.noPistonPoles();

        this.anchor = pos.relative(direction);
        this.initialExtensionProgress = inFront;
        this.extensionHitbox = new AABB(Vec3.ZERO,
                Vec3.atLowerCornerOf(BlockPos.ZERO.relative(direction, -this.extensionLength - 1)))
                .expandTowards(1, 1, 1);
        this.bounds = new AABB(0, 0, 0, 0, 0, 0);

        for (StructureBlockInfo part : parts) {
            BlockPos local = part.pos().relative(direction, -inFront).subtract(this.anchor);
            if (part.state().is(CBCBlocks.CANNON_DRILL_BIT)) this.bit = local;
            this.getBlocks().put(local, new StructureBlockInfo(local, part.state(), null));
        }
        return true;
    }

    private static boolean isBit(BlockState state, Direction direction) {
        return state.is(CBCBlocks.CANNON_DRILL_BIT) && state.getValue(BlockStateProperties.FACING) == direction;
    }

    @Override
    protected boolean addToInitialFrontier(Level level, BlockPos pos, @Nullable Direction forcedDirection,
                                           Queue<BlockPos> frontier) {
        frontier.clear();
        return true;
    }

    @Override
    protected boolean isAnchoringBlockAt(BlockPos pos) {
        return this.extensionHitbox.contains(Vec3.atCenterOf(pos.subtract(this.anchor)));
    }

    @Override
    protected boolean customBlockPlacement(LevelAccessor level, BlockPos pos, BlockState state) {
        if (!pos.equals(this.drillPos())) return false;
        BlockState drill = level.getBlockState(pos);
        if (drill.is(CBCBlocks.CANNON_DRILL) && !state.is(AllBlocks.PISTON_EXTENSION_POLE)) {
            level.setBlock(pos, drill.setValue(CannonDrillBlock.STATE, MechanicalPistonBlock.PistonState.RETRACTED),
                    Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
        }
        return true;
    }

    @Override
    protected boolean customBlockRemoval(LevelAccessor level, BlockPos pos, BlockState state) {
        if (!pos.equals(this.drillPos())) return false;
        BlockState drill = level.getBlockState(pos);
        if (!drill.is(CBCBlocks.CANNON_DRILL)) return false;
        level.setBlock(pos, drill.setValue(CannonDrillBlock.STATE, MechanicalPistonBlock.PistonState.MOVING),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_MOVE_BY_PISTON);
        return true;
    }

    @Override
    public void read(Level level, ValueInput view, boolean spawnData) {
        super.read(level, view, spawnData);
        this.initialExtensionProgress = view.getIntOr("InitialLength", 0);
        this.extensionLength = view.getIntOr("ExtensionLength", 0);
        this.orientation = Direction.from3DDataValue(view.getIntOr("Orientation", 0));
        this.bit = view.read("Bit", BlockPos.CODEC).orElse(BlockPos.ZERO);
    }

    @Override
    public void write(ValueOutput view, boolean spawnPacket) {
        super.write(view, spawnPacket);
        view.putInt("InitialLength", this.initialExtensionProgress);
        view.putInt("ExtensionLength", this.extensionLength);
        view.putInt("Orientation", this.orientation.get3DDataValue());
        view.store("Bit", BlockPos.CODEC, this.bit);
    }
}
