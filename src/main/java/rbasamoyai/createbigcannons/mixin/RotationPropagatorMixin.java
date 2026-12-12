package rbasamoyai.createbigcannons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.zurrtum.create.content.kinetics.RotationPropagator;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import rbasamoyai.createbigcannons.base.multiple_kinetic_interface.HasMultipleKineticInterfaces;

/** Sends rotation to the inner block entity that faces each neighbour. */
@Mixin(RotationPropagator.class)
public class RotationPropagatorMixin {
    @WrapOperation(method = "handleAdded", at = @At(value = "INVOKE",
            target = "Lcom/zurrtum/create/content/kinetics/RotationPropagator;propagateNewSource(Lcom/zurrtum/create/content/kinetics/base/KineticBlockEntity;)V"))
    private static void createbigcannons$handleAdded(KineticBlockEntity added, Operation<Void> original) {
        if (!(added instanceof HasMultipleKineticInterfaces multiple)) {
            original.call(added);
            return;
        }
        for (KineticBlockEntity inner : multiple.getAllKineticBlockEntities()) {
            original.call(inner);
            if (added.isRemoved()) return;
        }
    }

    @ModifyExpressionValue(method = "findConnectedNeighbour", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private static BlockEntity createbigcannons$findConnectedNeighbour(BlockEntity original,
            @Local(argsOnly = true) KineticBlockEntity current, @Local(argsOnly = true) BlockPos neighbourPos) {
        return HasMultipleKineticInterfaces.replaceGetBlockEntity(original, current.getBlockPos().subtract(neighbourPos));
    }

    @ModifyExpressionValue(method = "handleRemoved", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private static BlockEntity createbigcannons$handleRemoved(BlockEntity original,
            @Local(argsOnly = true) KineticBlockEntity removed, @Local(ordinal = 1) BlockPos neighbourPos) {
        return HasMultipleKineticInterfaces.replaceGetBlockEntity(original, removed.getBlockPos().subtract(neighbourPos));
    }

    // While looking for a new source only positions are kept, so remember which side each inner one was reached from.
    @WrapMethod(method = "propagateMissingSource")
    private static void createbigcannons$rememberStart(KineticBlockEntity updated, Operation<Void> original,
            @Share("sources") LocalRef<Map<BlockPos, Queue<BlockPos>>> sources) {
        original.call(updated);
    }

    @ModifyExpressionValue(method = "propagateMissingSource", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private static BlockEntity createbigcannons$innerFromFrontier(BlockEntity original,
            @Local(argsOnly = true) KineticBlockEntity updated,
            @Share("sources") LocalRef<Map<BlockPos, Queue<BlockPos>>> sources) {
        if (!(original instanceof HasMultipleKineticInterfaces)) return original;
        BlockPos pos = original.getBlockPos();
        Map<BlockPos, Queue<BlockPos>> map = sources.get();
        Queue<BlockPos> queue = map == null ? null : map.get(pos);
        BlockPos from = queue == null ? null : queue.poll();
        // the first position looked up is the block the search started at
        if (from == null && updated.getBlockPos().equals(pos) && updated.hasSource()) from = updated.source;
        return from == null ? original
                : HasMultipleKineticInterfaces.replaceGetBlockEntity(original, from.subtract(pos));
    }

    @WrapOperation(method = "propagateMissingSource", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 3))
    private static boolean createbigcannons$rememberSide(List<Object> frontier, Object pos, Operation<Boolean> original,
            @Local(ordinal = 1) KineticBlockEntity current, @Local(ordinal = 2) KineticBlockEntity neighbour,
            @Share("sources") LocalRef<Map<BlockPos, Queue<BlockPos>>> sources) {
        boolean result = original.call(frontier, pos);
        Level level = neighbour.getLevel();
        if (level.getBlockEntity(neighbour.getBlockPos()) instanceof HasMultipleKineticInterfaces) {
            if (sources.get() == null) sources.set(new HashMap<>());
            sources.get().computeIfAbsent(neighbour.getBlockPos(), p -> new LinkedList<>()).add(current.getBlockPos());
        }
        return result;
    }
}
