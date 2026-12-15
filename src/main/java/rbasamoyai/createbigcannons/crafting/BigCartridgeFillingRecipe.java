package rbasamoyai.createbigcannons.crafting;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockItem;

/** A big cartridge and some nitropowder in the grid: each piece of powder adds a level, up to the bag's limit. */
public class BigCartridgeFillingRecipe extends CustomRecipe {
    public static final BigCartridgeFillingRecipe INSTANCE = new BigCartridgeFillingRecipe();
    public static final RecipeSerializer<BigCartridgeFillingRecipe> SERIALIZER = new RecipeSerializer<>(
            MapCodec.unit(INSTANCE), StreamCodec.<RegistryFriendlyByteBuf, BigCartridgeFillingRecipe>unit(INSTANCE));
    private static final TagKey<Item> NITROPOWDER = TagKey.create(Registries.ITEM, CreateBigCannons.resource("nitropowder"));

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !this.assemble(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack cartridge = ItemStack.EMPTY;
        int powder = 0;
        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof BigCartridgeBlockItem) {
                if (!cartridge.isEmpty()) return ItemStack.EMPTY;
                cartridge = stack;
            } else if (stack.is(NITROPOWDER)) {
                ++powder;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (cartridge.isEmpty() || powder == 0) return ItemStack.EMPTY;
        int power = BigCartridgeBlockItem.getPower(cartridge) + powder;
        if (power > BigCartridgeBlockItem.MAX_POWER) return ItemStack.EMPTY;
        ItemStack result = cartridge.copyWithCount(1);
        result.set(CBCDataComponents.POWER, power);
        return result;
    }

    @Override
    public RecipeSerializer<BigCartridgeFillingRecipe> getSerializer() {
        return SERIALIZER;
    }
}
