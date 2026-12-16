package rbasamoyai.createbigcannons.crafting.boring;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;

/** What an unbored part turns into, and how it joins the parts beside it while still on the lathe. */
public final class BoringResult {

    public static boolean canBore(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().startsWith("unbored_");
    }

    /** Breeches and recoil springs come out incomplete, to be finished by hand. */
    public static BlockState of(BlockState state) {
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().substring("unbored_".length());
        boolean needsFinishing = name.endsWith("breech") || name.endsWith("recoil_spring");
        BlockState result = BuiltInRegistries.BLOCK
                .getValue(CreateBigCannons.resource((needsFinishing ? "incomplete_" : "") + name)).defaultBlockState();
        for (Property<?> property : state.getProperties()) {
            Property<?> other = result.getBlock().getStateDefinition().getProperty(property.getName());
            if (other != null) result = copy(result, other, state.getValue(property));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> BlockState copy(BlockState result, Property<T> to, Comparable<?> value) {
        return to.getPossibleValues().contains(value) ? result.setValue(to, (T) value) : result;
    }

    /**
     * Saved data for a newly bored part at {@code pos} among the lathe's blocks, with connections to the finished
     * parts before and behind it, whose data is updated to match.
     */
    public static @Nullable CompoundTag data(Map<BlockPos, StructureBlockInfo> blocks, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof EntityBlock entityBlock)) return null;
        BlockEntity made = entityBlock.newBlockEntity(BlockPos.ZERO, state);
        if (made == null) return null;
        CompoundTag tag = new CompoundTag();
        tag.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(made.getType()).toString());

        Direction facing = facing(state);
        if (facing == null) return tag;
        List<Direction> connected = new ArrayList<>();
        for (Direction side : new Direction[]{facing, facing.getOpposite()}) {
            BlockPos otherPos = pos.relative(side);
            StructureBlockInfo other = blocks.get(otherPos);
            if (other == null || other.nbt() == null || !joins(state, other.state(), side)) continue;
            connected.add(side);
            CompoundTag otherTag = other.nbt().copy();
            ListTag connections = otherTag.getListOrEmpty("Connections").copy();
            StringTag back = StringTag.valueOf(side.getOpposite().getSerializedName());
            if (!connections.contains(back)) connections.add(back);
            otherTag.put("Connections", connections);
            blocks.put(otherPos, new StructureBlockInfo(other.pos(), other.state(), otherTag));
        }
        ListTag connections = new ListTag();
        connected.forEach(side -> connections.add(StringTag.valueOf(side.getSerializedName())));
        tag.put("Connections", connections);
        tag.putString("Facing", facing.getSerializedName());
        return tag;
    }

    private static @Nullable Direction facing(BlockState state) {
        if (state.getBlock() instanceof BigCannonBlock cannon) return cannon.getFacing(state);
        return state.getBlock() instanceof AutocannonBaseBlock ? state.getValue(AutocannonBaseBlock.FACING) : null;
    }

    private static boolean joins(BlockState state, BlockState other, Direction side) {
        if (state.getBlock() instanceof BigCannonBlock cannon) {
            return other.getBlock() instanceof BigCannonBlock next
                    && next.getCannonMaterial() == cannon.getCannonMaterial()
                    && cannon.canConnectToSide(state, side) && next.canConnectToSide(other, side.getOpposite());
        }
        return state.getBlock() instanceof AutocannonBaseBlock block
                && other.getBlock() instanceof AutocannonBaseBlock next && next.material() == block.material()
                && block.canConnectToSide(state, side) && next.canConnectToSide(other, side.getOpposite());
    }

    private BoringResult() {
    }
}
