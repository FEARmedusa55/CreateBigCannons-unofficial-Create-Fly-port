package rbasamoyai.createbigcannons.crafting;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCItems;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedProjectileBlock;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

/** Two things in the grid: a filled cartridge and a round, or a shell or flak round and its fuze. */
public class CombineMunitionRecipe extends CustomRecipe {
    public static final CombineMunitionRecipe INSTANCE = new CombineMunitionRecipe();
    public static final RecipeSerializer<CombineMunitionRecipe> SERIALIZER = new RecipeSerializer<>(
            MapCodec.unit(INSTANCE), StreamCodec.<RegistryFriendlyByteBuf, CombineMunitionRecipe>unit(INSTANCE));

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !this.assemble(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < input.size(); ++i) {
            if (!input.getItem(i).isEmpty()) stacks.add(input.getItem(i));
        }
        if (stacks.size() != 2) return ItemStack.EMPTY;
        for (int i = 0; i < 2; ++i) {
            ItemStack base = stacks.get(i);
            ItemStack added = stacks.get(1 - i);
            if (base.is(CBCItems.FILLED_AUTOCANNON_CARTRIDGE)
                    && (added.is(CBCItems.AP_AUTOCANNON_ROUND) || added.is(CBCItems.FLAK_AUTOCANNON_ROUND))) {
                ItemStack out = new ItemStack(CBCItems.AUTOCANNON_CARTRIDGE);
                out.set(CBCDataComponents.PROJECTILE, ItemContainerContents.fromItems(List.of(added.copyWithCount(1))));
                return out;
            }
            boolean round = base.is(CBCItems.AP_AUTOCANNON_ROUND) || base.is(CBCItems.FLAK_AUTOCANNON_ROUND)
                    || base.is(CBCItems.MACHINE_GUN_ROUND)
                    || Block.byItem(base.getItem()) instanceof rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
            if (round && added.is(tracerTip()) && !base.has(CBCDataComponents.TRACER)) {
                ItemStack out = base.copyWithCount(1);
                out.set(CBCDataComponents.TRACER, true);
                return out;
            }
            boolean fuzable = base.is(CBCItems.FLAK_AUTOCANNON_ROUND)
                    || Block.byItem(base.getItem()) instanceof FuzedProjectileBlock;
            if (fuzable && added.getItem() instanceof FuzeItem && !base.has(CBCDataComponents.FUZE)) {
                ItemStack out = base.copyWithCount(1);
                out.set(CBCDataComponents.FUZE, ItemContainerContents.fromItems(List.of(added.copyWithCount(1))));
                return out;
            }
        }
        return ItemStack.EMPTY;
    }

    private static net.minecraft.world.item.Item tracerTip() {
        return BuiltInRegistries.ITEM.getValue(rbasamoyai.createbigcannons.CreateBigCannons.resource("tracer_tip"));
    }

    @Override
    public RecipeSerializer<CombineMunitionRecipe> getSerializer() {
        return SERIALIZER;
    }
}
