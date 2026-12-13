package rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.BlockHitResult;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedProjectileBlock;

/** A shell that is filled by bucket or pipe and throws what it holds when it goes off. */
public class FluidShellBlock extends FuzedProjectileBlock {
    public FluidShellBlock(Properties properties) {
        super(properties, () -> CBCEntityTypes.FLUID_SHELL, false);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidShellBlockEntity(pos, state);
    }

    /** Buckets work anywhere but the nose, which takes the fuze. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof FluidShellBlockEntity be && !stack.isEmpty()
                && net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil.class != null
                && net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil.interactWithFluidStorage(be.tank, player, hand)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    private static FluidFill fillIn(CompoundTag data, HolderLookup.Provider registries) {
        if (data == null || !data.contains("Fill")) return null;
        return FluidFill.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), data.get("Fill")).result().orElse(null);
    }

    private static void putFill(CompoundTag data, FluidFill fill, HolderLookup.Provider registries) {
        data.put("Fill", FluidFill.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), fill).getOrThrow());
    }

    @Override
    public StructureBlockInfo getHandloadingInfo(ItemStack stack, BlockPos localPos, Direction cannonOrientation,
                                                 HolderLookup.Provider registries) {
        StructureBlockInfo info = super.getHandloadingInfo(stack, localPos, cannonOrientation, registries);
        FluidFill fill = stack.get(CBCDataComponents.FLUID_FILL);
        if (fill != null) {
            putFill(info.nbt(), fill, registries);
            info.nbt().put("Fluid", FluidVariant.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE),
                    fill.fluid()).getOrThrow());
            info.nbt().putLong("Amount", fill.amount());
        }
        return info;
    }

    /** A loaded shell carries its block entity data, so read the fluid from either form. */
    private static FluidFill stored(CompoundTag data, HolderLookup.Provider registries) {
        FluidFill fill = fillIn(data, registries);
        if (fill != null || data == null || !data.contains("Fluid")) return fill;
        FluidVariant fluid = FluidVariant.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), data.get("Fluid"))
                .result().orElse(FluidVariant.blank());
        long amount = data.getLongOr("Amount", 0);
        return fluid.isBlank() || amount <= 0 ? null : new FluidFill(fluid, amount);
    }

    @Override
    public ItemStack getExtractedItem(StructureBlockInfo info, HolderLookup.Provider registries) {
        ItemStack stack = super.getExtractedItem(info, registries);
        FluidFill fill = stored(info.nbt(), registries);
        if (fill != null) stack.set(CBCDataComponents.FLUID_FILL, fill);
        return stack;
    }

    @Override
    public AbstractBigCannonProjectile createProjectile(Level level, StructureBlockInfo loaded) {
        AbstractBigCannonProjectile projectile = super.createProjectile(level, loaded);
        FluidFill fill = stored(loaded.nbt(), level.registryAccess());
        if (projectile instanceof FluidShellProjectile shell && fill != null) shell.setFill(fill);
        return projectile;
    }
}
