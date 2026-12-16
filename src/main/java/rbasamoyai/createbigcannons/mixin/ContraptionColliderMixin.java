package rbasamoyai.createbigcannons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.contraptions.ContraptionCollider;
import com.zurrtum.create.content.contraptions.TranslatingContraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rbasamoyai.createbigcannons.cannon_loading.CannonLoadingContraption;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuildingContraption;
import rbasamoyai.createbigcannons.crafting.builtup.CannonLayers;

/** Lets a cannon loader move its blocks into cannon sections with room, and a cannon builder layers into layers. */
@Mixin(ContraptionCollider.class)
public abstract class ContraptionColliderMixin {

    /** Pushing: a layer that stands where one it fits is has arrived, so the builder goes no further. */
    @Inject(method = "isCollidingWithWorld", at = @At("HEAD"), cancellable = true)
    private static void createbigcannons$layersMet(Level level, TranslatingContraption contraption, BlockPos anchor,
                                                   Direction movementDirection, CallbackInfoReturnable<Boolean> result) {
        if (!(contraption instanceof CannonBuildingContraption builder) || contraption.entity == null
                || movementDirection != builder.orientation()) return;
        boolean arrived = false;
        for (StructureBlockInfo moving : contraption.getBlocks().values()) {
            if (!CannonLayers.isLayers(moving.state(), movementDirection.getAxis())) continue;
            // the anchor given is where it would be next; the cell behind that is where the block is now
            BlockPos now = anchor.offset(moving.pos()).relative(movementDirection.getOpposite());
            // a row goes on until every layer in it has something to join
            if (CannonLayers.merge(level.getBlockState(now), moving.state(), movementDirection.getAxis()) == null) return;
            arrived = true;
        }
        if (arrived) result.setReturnValue(true);
    }

    @ModifyExpressionValue(method = "isCollidingWithWorld", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;canBeReplaced()Z"))
    private static boolean createbigcannons$enterCannon(boolean original, Level level, TranslatingContraption contraption,
                                                        BlockPos anchor, Direction movementDirection,
                                                        @Local(ordinal = 1) BlockPos pos,
                                                        @Local(ordinal = 2) BlockPos colliderPos,
                                                        @Local BlockState collidedState,
                                                        @Local StructureBlockInfo blockInfo) {
        if (contraption instanceof CannonBuildingContraption builder) {
            if (original) return true;
            if (contraption.entity == null && contraption.getBlocks().containsKey(pos.relative(movementDirection))) return true;
            return CannonLayers.merge(collidedState, blockInfo.state(), movementDirection.getAxis()) != null;
        }
        if (original) return true;
        if (!(contraption instanceof CannonLoadingContraption)) return false;
        // before assembly, a block moving into the place of another one that is also moving
        if (contraption.entity == null && contraption.getBlocks().containsKey(pos.relative(movementDirection))) return true;
        return collidedState.getBlock() instanceof BigCannonBlock cannon
                && cannon.getFacing(collidedState).getAxis() == movementDirection.getAxis()
                && level.getBlockEntity(colliderPos) instanceof IBigCannonBlockEntity be
                && be.canLoadBlock(blockInfo);
    }
}
