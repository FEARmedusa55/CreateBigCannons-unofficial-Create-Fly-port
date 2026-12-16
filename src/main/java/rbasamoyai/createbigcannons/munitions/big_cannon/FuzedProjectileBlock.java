package rbasamoyai.createbigcannons.munitions.big_cannon;

import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.redstone.Orientation;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.BlockHitResult;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

/** A shell block: a fuze is screwed into its nose, or its base, by using the fuze on that end. */
public class FuzedProjectileBlock extends ProjectileBlock implements EntityBlock {
    private final boolean baseFuze;

    public FuzedProjectileBlock(Properties properties, Supplier<EntityType<? extends AbstractBigCannonProjectile>> entityType,
                                boolean baseFuze) {
        super(properties, entityType);
        this.baseFuze = baseFuze;
    }

    public Direction fuzeFace(BlockState state) {
        Direction facing = state.getValue(FACING);
        return this.baseFuze ? facing.getOpposite() : facing;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FuzedBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (stack.is(tracerTip())) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        // anything but a fuze is used as usual, so that the ram rod works on a shell
        if (!(stack.getItem() instanceof FuzeItem) || hit.getDirection() != this.fuzeFace(state)
                || !(level.getBlockEntity(pos) instanceof FuzedBlockEntity be) || !be.getFuze().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            be.setFuze(stack.copyWithCount(1));
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.NEUTRAL, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (hit.getDirection() != this.fuzeFace(state) || !(level.getBlockEntity(pos) instanceof FuzedBlockEntity be)
                || be.getFuze().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack fuze = be.getFuze();
            be.setFuze(ItemStack.EMPTY);
            if (!player.addItem(fuze) && !player.isCreative()) popResource(level, pos, fuze);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.NEUTRAL, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide() || !level.hasNeighborSignal(pos) || !(level.getBlockEntity(pos) instanceof FuzedBlockEntity be)
                || !(be.getFuze().getItem() instanceof FuzeItem fuze) || !fuze.detonatesOnRedstone()) return;
        StructureBlockInfo info = new StructureBlockInfo(pos, state, BigCannonMunitionBlock.blockData(level, pos));
        AbstractBigCannonProjectile projectile = this.createProjectile(level, info);
        if (!(projectile instanceof FuzedBigCannonProjectile shell)) return;
        level.removeBlock(pos, false);
        Vec3 ahead = this.fuzeFace(state).getUnitVec3();
        shell.setPos(Vec3.atCenterOf(pos));
        shell.setDeltaMovement(ahead);
        shell.setOrientation(ahead);
        level.addFreshEntity(shell);
        shell.detonateInPlace();
    }

    @Override
    public AbstractBigCannonProjectile createProjectile(Level level, StructureBlockInfo loaded) {
        AbstractBigCannonProjectile projectile = super.createProjectile(level, loaded);
        if (projectile instanceof FuzedBigCannonProjectile shell) shell.setFuze(fuzeIn(loaded.nbt(), level.registryAccess()));
        return projectile;
    }

    @Override
    public StructureBlockInfo getHandloadingInfo(ItemStack stack, BlockPos localPos, Direction cannonOrientation,
                                                 HolderLookup.Provider registries) {
        CompoundTag data = new CompoundTag();
        ItemStack fuze = stack.getOrDefault(CBCDataComponents.FUZE, ItemContainerContents.EMPTY).copyOne();
        if (!fuze.isEmpty()) {
            data.put("Fuze", ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), fuze)
                    .getOrThrow());
        }
        return new StructureBlockInfo(localPos, this.defaultBlockState().setValue(FACING, cannonOrientation)
                .setValue(TRACER, stack.getOrDefault(CBCDataComponents.TRACER, false)), data);
    }

    @Override
    public ItemStack getExtractedItem(StructureBlockInfo info, HolderLookup.Provider registries) {
        ItemStack stack = super.getExtractedItem(info, registries);
        ItemStack fuze = fuzeIn(info.nbt(), registries);
        if (!fuze.isEmpty()) stack.set(CBCDataComponents.FUZE, ItemContainerContents.fromItems(List.of(fuze)));
        return stack;
    }

    private static ItemStack fuzeIn(CompoundTag data, HolderLookup.Provider registries) {
        if (data == null || !data.contains("Fuze")) return ItemStack.EMPTY;
        return ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), data.get("Fuze"))
                .result().orElse(ItemStack.EMPTY);
    }
}
