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
import rbasamoyai.createbigcannons.cannon_loading.CannonLoadingContraption;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuildingContraption;
import rbasamoyai.createbigcannons.crafting.builtup.CannonLayers;

/** Lets a cannon loader move its blocks into cannon sections with room, and a cannon builder layers into layers. */
@Mixin(ContraptionCollider.class)
public abstract class ContraptionColliderMixin {

    @ModifyExpressionValue(method = "isCollidingWithWorld", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;canBeReplaced()Z"))
    private static boolean createbigcannons$enterCannon(boolean original, Level level, TranslatingContraption contraption,
                                                        BlockPos anchor, Direction movementDirection,
                                                        @Local(ordinal = 1) BlockPos pos,
                                                        @Local(ordinal = 2) BlockPos colliderPos,
                                                        @Local BlockState collidedState,
                                                        @Local StructureBlockInfo blockInfo) {
        if (original) return true;
        if (contraption instanceof CannonBuildingContraption) {
            if (contraption.entity == null && contraption.getBlocks().containsKey(pos.relative(movementDirection))) return true;
            return CannonLayers.merge(collidedState, blockInfo.state(), movementDirection.getAxis()) != null;
        }
        if (!(contraption instanceof CannonLoadingContraption)) return false;
        // before assembly, a block moving into the place of another one that is also moving
        if (contraption.entity == null && contraption.getBlocks().containsKey(pos.relative(movementDirection))) return true;
        return collidedState.getBlock() instanceof BigCannonBlock cannon
                && cannon.getFacing(collidedState).getAxis() == movementDirection.getAxis()
                && level.getBlockEntity(colliderPos) instanceof IBigCannonBlockEntity be
                && be.canLoadBlock(blockInfo);
    }
}
