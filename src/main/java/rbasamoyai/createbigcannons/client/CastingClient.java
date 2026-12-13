package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.TooltipBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import java.util.List;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.network.chat.Component;
import com.zurrtum.create.infrastructure.fluids.FluidEntry;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastBlockEntity;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCFluids;

/** How the molten metals look, and what goggles say about a cast. */
class CastingClient {
    static void register() {
        fluid(CBCFluids.MOLTEN_CAST_IRON, "molten_cast_iron");
        fluid(CBCFluids.MOLTEN_BRONZE, "molten_bronze");
        fluid(CBCFluids.MOLTEN_STEEL, "molten_steel");
        fluid(CBCFluids.MOLTEN_NETHERSTEEL, "molten_nethersteel");
        BlockEntityBehaviour.addClient(CBCBlockEntities.CANNON_CAST, Tooltip::new);
    }

    private static void fluid(FluidEntry entry, String name) {
        FluidRenderingRegistry.register(entry.still, entry.flowing, new FluidModel.Unbaked(
                new Material(CreateBigCannons.resource("fluid/" + name + "_still"), true),
                new Material(CreateBigCannons.resource("fluid/" + name + "_flow"), true), null, null));
    }

    private static class Tooltip extends TooltipBehaviour<CannonCastBlockEntity> implements IHaveGoggleInformation {
        Tooltip(CannonCastBlockEntity be) {
            super(be);
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            CreateLang.builder().add(Component.literal("Cannon Cast: " + Math.round(this.blockEntity.fillFraction() * 100) + "% full"))
                    .forGoggles(tooltip);
            float cooled = this.blockEntity.castFraction();
            if (cooled > 0) {
                CreateLang.builder().add(Component.literal("Cooling: " + Math.round(cooled * 100) + "%")
                        .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            }
            return true;
        }
    }
}
