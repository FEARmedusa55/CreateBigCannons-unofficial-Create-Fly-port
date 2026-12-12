package rbasamoyai.createbigcannons.munitions.big_cannon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/** A block that can be loaded into a big cannon. */
public interface BigCannonMunitionBlock {
    BlockState onCannonRotate(BlockState oldState, Direction.Axis rotationAxis, Rotation rotation);

    boolean canBeLoaded(BlockState state, Direction.Axis facing);

    StructureBlockInfo getHandloadingInfo(ItemStack stack, BlockPos localPos, Direction cannonOrientation,
                                          HolderLookup.Provider registries);

    ItemStack getExtractedItem(StructureBlockInfo info, HolderLookup.Provider registries);

    /** What a placed munition's block entity holds, to carry it into a cannon. */
    static @Nullable CompoundTag blockData(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be == null ? null : be.saveWithoutMetadata(level.registryAccess());
    }

    /** Places a munition that came out of a cannon, with what it was carrying. */
    static void place(Level level, BlockPos pos, StructureBlockInfo info, int flags) {
        level.setBlock(pos, info.state(), flags);
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || info.nbt() == null) return;
        be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), info.nbt()));
        be.setChanged();
        level.sendBlockUpdated(pos, info.state(), info.state(), Block.UPDATE_CLIENTS);
    }
}
