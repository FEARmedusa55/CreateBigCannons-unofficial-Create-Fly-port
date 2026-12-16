package rbasamoyai.createbigcannons.munitions.big_cannon.drop_mortar_shell;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedProjectileBlock;

/** A mortar shell with its own charge, dropped into a drop mortar by hand. */
public class DropMortarShellBlock extends FuzedProjectileBlock {
    public DropMortarShellBlock(Properties properties) {
        super(properties, () -> CBCEntityTypes.DROP_MORTAR_SHELL, false);
    }

    /** The shell as it leaves the mortar, with whatever fuze the item carries. */
    public DropMortarShellProjectile dropped(Level level, ItemStack stack) {
        DropMortarShellProjectile shell = (DropMortarShellProjectile) this.createProjectile(level,
                new StructureBlockInfo(net.minecraft.core.BlockPos.ZERO,
                        this.defaultBlockState().setValue(TRACER, stack.getOrDefault(CBCDataComponents.TRACER, false)), null));
        shell.setFuze(stack.getOrDefault(CBCDataComponents.FUZE, ItemContainerContents.EMPTY).copyOne());
        return shell;
    }
}
