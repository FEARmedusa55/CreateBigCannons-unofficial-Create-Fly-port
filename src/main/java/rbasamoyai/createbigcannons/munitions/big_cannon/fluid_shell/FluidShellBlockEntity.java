package rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;

/** A placed fluid shell: its fuze, and up to two buckets of something. */
public class FluidShellBlockEntity extends FuzedBlockEntity {
    public static final long CAPACITY = 2 * 81000;

    public final SingleVariantStorage<FluidVariant> tank = new SingleVariantStorage<>() {
        @Override
        protected FluidVariant getBlankVariant() {
            return FluidVariant.blank();
        }

        @Override
        protected long getCapacity(FluidVariant variant) {
            return CAPACITY;
        }

        @Override
        protected void onFinalCommit() {
            FluidShellBlockEntity.this.setChanged();
            if (FluidShellBlockEntity.this.level != null) {
                FluidShellBlockEntity.this.level.sendBlockUpdated(FluidShellBlockEntity.this.worldPosition,
                        FluidShellBlockEntity.this.getBlockState(), FluidShellBlockEntity.this.getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    };

    public FluidShellBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.FLUID_SHELL, pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        if (!this.tank.variant.isBlank()) view.store("Fluid", FluidVariant.CODEC, this.tank.variant);
        view.putLong("Amount", this.tank.amount);
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        this.tank.variant = view.read("Fluid", FluidVariant.CODEC).orElse(FluidVariant.blank());
        this.tank.amount = view.getLongOr("Amount", 0);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        FluidFill fill = components.get(CBCDataComponents.FLUID_FILL);
        if (fill != null) {
            this.tank.variant = fill.fluid();
            this.tank.amount = fill.amount();
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.tank.amount > 0) components.set(CBCDataComponents.FLUID_FILL, new FluidFill(this.tank.variant, this.tank.amount));
    }

    @Override
    public void removeComponentsFromTag(ValueOutput view) {
        super.removeComponentsFromTag(view);
        view.discard("Fluid");
        view.discard("Amount");
    }
}
