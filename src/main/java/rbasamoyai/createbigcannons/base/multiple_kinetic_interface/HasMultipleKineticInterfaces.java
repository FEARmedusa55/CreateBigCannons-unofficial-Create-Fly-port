package rbasamoyai.createbigcannons.base.multiple_kinetic_interface;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/** One block that sits in two or more separate kinetic networks, with an inner block entity for each. */
public interface HasMultipleKineticInterfaces {
    /**
     * @param from the position connecting to this block, relative to it
     * @return the inner block entity facing that position
     */
    @Nullable KineticBlockEntity getInterfacingBlockEntity(BlockPos from);

    List<KineticBlockEntity> getAllKineticBlockEntities();

    static BlockEntity replaceGetBlockEntity(BlockEntity original, BlockPos relativePos) {
        if (!(original instanceof HasMultipleKineticInterfaces multiple)) return original;
        KineticBlockEntity inner = multiple.getInterfacingBlockEntity(relativePos);
        return inner == null ? original : inner;
    }
}
