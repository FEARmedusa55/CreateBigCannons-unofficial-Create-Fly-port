package rbasamoyai.createbigcannons.cannon_control.contraption;

import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.content.contraptions.AssemblyException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;

/** A big cannon: the joined sections of one material, closed at one end and open at the other. */
public class MountedBigCannonContraption extends AbstractMountedCannonContraption {
    private BigCannonMaterial cannonMaterial;

    @Override
    public boolean assemble(Level level, BlockPos pos) throws AssemblyException {
        BlockState startState = level.getBlockState(pos);
        if (!(startState.getBlock() instanceof BigCannonBlock startCannon)) return false;
        BigCannonMaterial material = startCannon.getCannonMaterial();
        Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, startCannon.getFacing(startState).getAxis());
        BigCannonEnd startEnd = startCannon.getOpeningType(level, startState, pos);

        List<BlockPos> sections = new ArrayList<>();
        sections.add(pos);
        Walk front = this.walk(level, pos, positive, material, startEnd, sections);
        this.frontExtensionLength = front.length;
        Walk back = this.walk(level, pos, positive.getOpposite(), material, startEnd, sections);
        this.backExtensionLength = back.length;

        if (front.end == back.end) throw invalidCannon();

        boolean frontIsOpen = front.end == BigCannonEnd.OPEN;
        this.initialOrientation = frontIsOpen ? positive : positive.getOpposite();
        this.startPos = (frontIsOpen ? back.endPos : front.endPos).subtract(pos);
        this.cannonMaterial = material;
        this.anchor = pos;
        this.bounds = new AABB(BlockPos.ZERO);
        for (BlockPos section : sections) {
            this.addBlock(level, section, this.capture(level, section));
        }
        this.bounds = this.createBoundsFromExtensionLengths();
        this.startMoving(level);
        return true;
    }

    private record Walk(int length, BigCannonEnd end, BlockPos endPos) {
    }

    /** Follows joined sections one way until a closed end or a gap. */
    private Walk walk(Level level, BlockPos from, Direction direction, BigCannonMaterial material,
                      BigCannonEnd startEnd, List<BlockPos> sections) throws AssemblyException {
        BlockPos current = from;
        BigCannonEnd end = startEnd;
        int length = 0;
        while (this.isConnectedToCannon(level, current, direction, material)) {
            current = current.relative(direction);
            sections.add(current);
            length++;
            BlockState state = level.getBlockState(current);
            end = ((BigCannonBlock) state.getBlock()).getOpeningType(level, state, current);
            if (sections.size() > MAX_CANNON_LENGTH) throw cannonTooLarge();
            if (end != BigCannonEnd.OPEN) break;
        }
        return new Walk(length, end, end == BigCannonEnd.OPEN ? current : current.relative(direction.getOpposite()));
    }

    private boolean isConnectedToCannon(Level level, BlockPos from, Direction direction, BigCannonMaterial material) {
        BlockPos next = from.relative(direction);
        return level.getBlockState(next).getBlock() instanceof BigCannonBlock cannon
                && cannon.getCannonMaterial() == material
                && level.getBlockEntity(next) instanceof IBigCannonBlockEntity nextBe
                && level.getBlockEntity(from) instanceof IBigCannonBlockEntity fromBe
                && nextBe.cannonBehavior().isConnectedTo(direction.getOpposite())
                && fromBe.cannonBehavior().isConnectedTo(direction);
    }

    @Override
    public float getWeightForStress() {
        if (this.cannonMaterial == null) return this.blocks.size();
        return this.blocks.size() * this.cannonMaterial.properties().weight();
    }

    @Override
    public void write(ValueOutput view, boolean spawnPacket) {
        super.write(view, spawnPacket);
        if (this.cannonMaterial != null) view.store("CannonMaterial", Identifier.CODEC, this.cannonMaterial.name());
    }

    @Override
    public void read(Level level, ValueInput view, boolean spawnData) {
        super.read(level, view, spawnData);
        this.cannonMaterial = view.read("CannonMaterial", Identifier.CODEC)
                .map(BigCannonMaterial::fromNameOrNull)
                .orElse(CBCBigCannonMaterials.CAST_IRON);
    }

    @Override
    public ContraptionType getType() {
        return CBCContraptionTypes.MOUNTED_CANNON;
    }
}
