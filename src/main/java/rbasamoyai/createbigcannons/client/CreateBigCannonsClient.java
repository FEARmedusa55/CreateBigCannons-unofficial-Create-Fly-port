package rbasamoyai.createbigcannons.client;

import rbasamoyai.createbigcannons.client.effects.CBCParticleClient;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.LinearActuatorTooltipBehaviour;
import com.zurrtum.create.client.content.kinetics.base.ShaftRenderer;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import com.zurrtum.create.client.AllModels;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShifter;
import com.zurrtum.create.client.foundation.block.connected.CTType;
import com.zurrtum.create.client.infrastructure.model.CTModel;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import rbasamoyai.createbigcannons.index.CBCMenuTypes;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import rbasamoyai.createbigcannons.index.CBCBlocks;

public class CreateBigCannonsClient implements ClientModInitializer {
    /** Four tiles: which of the sections above and below are joined on. */
    private static final CTType CANNON = new CTType(CreateBigCannons.resource("cannon"), 4, CTType.VERTICAL) {
        @Override
        public int getTextureIndex(int context) {
            boolean up = (context & CTType.UP_FLAG) != 0;
            boolean down = (context & CTType.DOWN_FLAG) != 0;
            return (up == down ? 1 : 0) + (up ? 0 : 2);
        }

        @Override
        public boolean replaceOriginal() {
            return true;
        }
    };

    /** The same four cases laid out two by two, as Create's vertical type has them. */
    private static final CTType BREECH = new CTType(CreateBigCannons.resource("breech"), 4, CTType.VERTICAL) {
        @Override
        public int getTextureIndex(int context) {
            return CANNON.getTextureIndex(context);
        }

        @Override
        public boolean replaceOriginal() {
            return true;
        }
    };

    private static CTSpriteShiftEntry breechShift(String name) {
        return CTSpriteShifter.getCT(BREECH, CreateBigCannons.resource("block/sliding_breech/" + name),
                CreateBigCannons.resource("block/sliding_breech/" + name + "_connected"));
    }

    private static void connected(Block block, String texture) {
        AllModels.register(block, CTModel.of(new CannonCTBehaviour(CTSpriteShifter.getCT(CANNON,
                CreateBigCannons.resource("block/" + texture + "_side"),
                CreateBigCannons.resource("block/" + texture + "_side_connected")))));
    }

    @SuppressWarnings("unchecked")
    private static <T extends SmartBlockEntity> void mountTooltip(BlockEntityType<T> type) {
        BlockEntityBehaviour.addClient(type, be -> new CannonMountTooltip(be));
    }

    private static <T extends KineticBlockEntity> void shaft(BlockEntityType<T> type) {
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(type, ShaftRenderer::new);
        SimpleBlockEntityVisualizer.builder(type)
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();
    }

    @Override
    public void onInitializeClient() {
		rbasamoyai.createbigcannons.client.OverlaySpriteSource.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("createbigcannons", "overlay"));
        BreechRenderers.load();
        QuickfiringBreechRenderer.load();
        CannonMountRenderers.load();
        PitchContraptionRendering.register();
        EntityRendererRegistry.register(CBCEntityTypes.SHOT, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.PRIMED_PROPELLANT, PrimedPropellantRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.AP_SHOT, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.HE_SHELL, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.SHRAPNEL_SHELL, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.AP_SHELL, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.SHRAPNEL_BURST, ShrapnelBurstRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.GRAPESHOT_BURST,
                context -> new ShrapnelBurstRenderer<>(context, 2));
        EntityRendererRegistry.register(CBCEntityTypes.SMOKE_SHELL, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.DROP_MORTAR_SHELL, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.SMOKE_EMITTER,
                net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.AP_AUTOCANNON, AutocannonRoundRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.MACHINE_GUN_BULLET, AutocannonRoundRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.FLAK_AUTOCANNON, AutocannonRoundRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.FLAK_BURST, ShrapnelBurstRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.FLUID_SHELL, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.TRAFFIC_CONE, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.MORTAR_STONE, BigCannonProjectileRenderer::new);
        EntityRendererRegistry.register(CBCEntityTypes.BAG_OF_GRAPESHOT, BigCannonProjectileRenderer::new);
        FuzedBlockRenderer.load();
        BlockEntityRendererRegistry.register(CBCBlockEntities.FUZED_BLOCK, context -> new FuzedBlockRenderer());
        MenuScreens.register(CBCMenuTypes.SET_TIMED_FUZE, FuzeSettingScreen::new);
        MenuScreens.register(CBCMenuTypes.SET_PROXIMITY_FUZE, FuzeSettingScreen::new);
        ShellTooltips.register();
        ItemInfo.register();
        LookOverlay.register();
        BlockEntityBehaviour.addClient(CBCBlockEntities.CANNON_DRILL, CannonDrillTooltip::new);
        ObjModel.register();
        CarriageRenderer.load();
        CannonControls.register();
        CannonSectionClient.register();
        EntityRendererRegistry.register(CBCEntityTypes.CANNON_CARRIAGE, CarriageRenderer::new);
        CBCParticleClient.register();
        PonderIndex.addPlugin(new CBCPonder());
        CastingClient.register();
        shaft(CBCBlockEntities.CANNON_DRILL);
        shaft(CBCBlockEntities.CANNON_BUILDER);
        BlockEntityBehaviour.addClient(CBCBlockEntities.CANNON_BUILDER, LinearActuatorTooltipBehaviour::new);
        BlockEntityRendererRegistry.register(CBCBlockEntities.CANNON_MOUNT,
                context -> new PartsRenderer<>(CannonMountRenderers::mount));
        mountTooltip(CBCBlockEntities.CANNON_MOUNT);
        mountTooltip(CBCBlockEntities.CANNON_MOUNT_EXTENSION);
        mountTooltip(CBCBlockEntities.YAW_CONTROLLER);
        mountTooltip(CBCBlockEntities.FIXED_CANNON_MOUNT);
        BlockEntityBehaviour.addClient(CBCBlockEntities.FIXED_CANNON_MOUNT, FixedMountValueBehaviour::new);
        shaft(CBCBlockEntities.CANNON_MOUNT_EXTENSION);
        shaft(CBCBlockEntities.YAW_CONTROLLER);
        shaft(CBCBlockEntities.CANNON_LOADER);
        BlockEntityBehaviour.addClient(CBCBlockEntities.CANNON_LOADER, LinearActuatorTooltipBehaviour::new);
        AllModels.register(CBCBlocks.STEEL_SLIDING_BREECH, CTModel.of(new SlidingBreechCTBehaviour(
                breechShift("steel_sliding_breech_side"), breechShift("steel_sliding_breech_side_hole"))));
        BlockEntityRendererRegistry.register(CBCBlockEntities.SLIDING_BREECH,
                context -> new PartsRenderer<>(BreechRenderers::sliding));
        BlockEntityRendererRegistry.register(CBCBlockEntities.QUICKFIRING_BREECH, context -> new QuickfiringBreechRenderer());
        BlockEntityRendererRegistry.register(CBCBlockEntities.SCREW_BREECH,
                context -> new PartsRenderer<>(BreechRenderers::screw));
        connected(CBCBlocks.STEEL_CANNON_BARREL, "cannon_barrel/steel_cannon_barrel");
        connected(CBCBlocks.BUILT_UP_STEEL_CANNON_BARREL, "cannon_barrel/built_up_steel_cannon_barrel");
        connected(CBCBlocks.STEEL_CANNON_CHAMBER, "cannon_chamber/steel_cannon_chamber");
        connected(CBCBlocks.BUILT_UP_STEEL_CANNON_CHAMBER, "cannon_chamber/built_up_steel_cannon_chamber");
        connected(CBCBlocks.THICK_STEEL_CANNON_CHAMBER, "cannon_chamber/thick_steel_cannon_chamber");
        connected(CBCBlocks.NETHERSTEEL_CANNON_BARREL, "cannon_barrel/nethersteel_cannon_barrel");
        connected(CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_BARREL, "cannon_barrel/built_up_nethersteel_cannon_barrel");
        connected(CBCBlocks.NETHERSTEEL_CANNON_CHAMBER, "cannon_chamber/nethersteel_cannon_chamber");
        connected(CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_CHAMBER, "cannon_chamber/built_up_nethersteel_cannon_chamber");
        connected(CBCBlocks.THICK_NETHERSTEEL_CANNON_CHAMBER, "cannon_chamber/thick_nethersteel_cannon_chamber");
    }
}
