package rbasamoyai.createbigcannons;

import rbasamoyai.createbigcannons.munitions.BlockArmor;
import rbasamoyai.createbigcannons.network.CannonControlPayload;
import rbasamoyai.createbigcannons.effects.CBCParticles;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import rbasamoyai.createbigcannons.index.CBCFluids;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import rbasamoyai.createbigcannons.crafting.BigCartridgeFillingRecipe;
import rbasamoyai.createbigcannons.crafting.CombineMunitionRecipe;
import rbasamoyai.createbigcannons.index.CBCItems;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCSounds;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.index.CBCMenuTypes;

public class CreateBigCannons implements ModInitializer {
    public static final String MOD_ID = "createbigcannons";
    public static final Logger LOGGER = LoggerFactory.getLogger("Create Big Cannons");

    public static Identifier resource(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        rbasamoyai.createbigcannons.config.CBCConfig.load();
        CBCDataComponents.load();
        CBCSounds.load();
        BlockArmor.register();
        CannonControlPayload.register();
        rbasamoyai.createbigcannons.network.CannonSectionPayload.register();
        CBCParticles.load();
        CBCBlocks.load();
        CBCItems.all();
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, resource("combine_munition"), CombineMunitionRecipe.SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, resource("big_cartridge_filling"), BigCartridgeFillingRecipe.SERIALIZER);
        CBCFluids.load();
        CBCBlockEntities.load();
        FluidStorage.SIDED.registerForBlockEntity((cast, side) -> cast.storage(), CBCBlockEntities.CANNON_CAST);
        FluidStorage.SIDED.registerForBlockEntity((shell, side) -> shell.getFuze().isEmpty() ? shell.tank : null,
                CBCBlockEntities.FLUID_SHELL);
        FluidStorage.SIDED.registerForBlockEntity(
                (drill, side) -> side == null || drill.acceptsPipe(side) ? drill.water : null,
                CBCBlockEntities.CANNON_DRILL);
        CBCEntityTypes.load();
        CBCContraptionTypes.load();
        CBCMenuTypes.load();
        // breaking a loaded section gives back what was in it
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (!level.isClientSide() && blockEntity instanceof AutocannonBlockEntity autocannon) {
                autocannon.contents().forEach(stack -> Block.popResource(level, pos, stack));
                return true;
            }
            if (!level.isClientSide() && blockEntity instanceof IBigCannonBlockEntity cannon
                    && cannon.cannonBehavior().block().state().getBlock() instanceof BigCannonMunitionBlock munition) {
                Block.popResource(level, pos, munition.getExtractedItem(cannon.cannonBehavior().block(), level.registryAccess()));
                cannon.cannonBehavior().removeBlock();
            } else if (!level.isClientSide() && blockEntity instanceof IBigCannonBlockEntity cannon
                    && IBigCannonBlockEntity.isLoaderPart(cannon.cannonBehavior().block().state())) {
                Block.popResource(level, pos, new ItemStack(cannon.cannonBehavior().block().state().getBlock()));
                cannon.cannonBehavior().removeBlock();
            }
            return true;
        });
    }
}
