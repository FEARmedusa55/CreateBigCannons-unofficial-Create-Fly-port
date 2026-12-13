package rbasamoyai.createbigcannons.index;

import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonMaterial;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockItem;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonRecoilSpringBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBreechBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBarrelBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.drop_mortar_shell.DropMortarShellBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.drop_mortar.DropMortarEndBlock;
import rbasamoyai.createbigcannons.munitions.fuzes.WiredFuzeItem;
import rbasamoyai.createbigcannons.munitions.fuzes.DelayedInertiaFuzeItem;
import rbasamoyai.createbigcannons.munitions.fuzes.InertiaFuzeItem;
import rbasamoyai.createbigcannons.munitions.fuzes.DelayedImpactFuzeItem;
import rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount.FixedCannonMountBlock;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.YawControllerBlock;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountExtensionBlock;
import rbasamoyai.createbigcannons.cannon_loading.LoaderHeadBlock;
import rbasamoyai.createbigcannons.cannon_loading.CannonLoaderBlock;
import net.minecraft.tags.TagKey;
import rbasamoyai.createbigcannons.equipment.manual_loading.RamRodItem;
import rbasamoyai.createbigcannons.equipment.manual_loading.WormItem;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.PowderChargeBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedProjectileBlock;
import rbasamoyai.createbigcannons.munitions.fuzes.ImpactFuzeItem;
import rbasamoyai.createbigcannons.munitions.fuzes.ProximityFuzeItem;
import rbasamoyai.createbigcannons.munitions.fuzes.TimedFuzeItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech.ScrewBreechBlock;
import com.zurrtum.create.api.stress.BlockStressValues;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockItem;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonTubeBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEndBlock;

public class CBCBlocks {
    /** In registration order, for the creative tab. */
    private static final List<Item> ITEMS = new ArrayList<>();

    public static final Block WROUGHT_IRON_DROP_MORTAR_END = cannon("wrought_iron_drop_mortar_end",
            p -> new DropMortarEndBlock(p, CBCBigCannonMaterials.WROUGHT_IRON),
            METAL().noOcclusion());
    public static final Block LOG_CANNON_CHAMBER = cannon("log_cannon_chamber",
            p -> BigCannonTubeBlock.medium(p, CBCBigCannonMaterials.LOG),
            LOG());
    public static final Block LOG_CANNON_END = cannon("log_cannon_end",
            p -> new BigCannonEndBlock(p, CBCBigCannonMaterials.LOG),
            LOG().noOcclusion());
    public static final Block WROUGHT_IRON_CANNON_CHAMBER = cannon("wrought_iron_cannon_chamber",
            p -> BigCannonTubeBlock.medium(p, CBCBigCannonMaterials.WROUGHT_IRON),
            METAL());
    public static final Block WROUGHT_IRON_CANNON_END = cannon("wrought_iron_cannon_end",
            p -> new BigCannonEndBlock(p, CBCBigCannonMaterials.WROUGHT_IRON),
            METAL().noOcclusion());
    public static final Block CAST_IRON_CANNON_BARREL = cannon("cast_iron_cannon_barrel",
            p -> BigCannonTubeBlock.verySmall(p, CBCBigCannonMaterials.CAST_IRON),
            METAL());
    public static final Block CAST_IRON_CANNON_CHAMBER = cannon("cast_iron_cannon_chamber",
            p -> BigCannonTubeBlock.medium(p, CBCBigCannonMaterials.CAST_IRON),
            METAL());
    public static final Block CAST_IRON_CANNON_END = cannon("cast_iron_cannon_end",
            p -> new BigCannonEndBlock(p, CBCBigCannonMaterials.CAST_IRON),
            METAL().noOcclusion());
    public static final Block BRONZE_CANNON_BARREL = cannon("bronze_cannon_barrel",
            p -> BigCannonTubeBlock.verySmall(p, CBCBigCannonMaterials.BRONZE),
            METAL());
    public static final Block BRONZE_CANNON_CHAMBER = cannon("bronze_cannon_chamber",
            p -> BigCannonTubeBlock.medium(p, CBCBigCannonMaterials.BRONZE),
            METAL());
    public static final Block BRONZE_CANNON_END = cannon("bronze_cannon_end",
            p -> new BigCannonEndBlock(p, CBCBigCannonMaterials.BRONZE),
            METAL().noOcclusion());
    public static final Block STEEL_CANNON_BARREL = cannon("steel_cannon_barrel",
            p -> BigCannonTubeBlock.verySmall(p, CBCBigCannonMaterials.STEEL),
            STRONG());
    public static final Block BUILT_UP_STEEL_CANNON_BARREL = cannon("built_up_steel_cannon_barrel",
            p -> BigCannonTubeBlock.small(p, CBCBigCannonMaterials.STEEL),
            STRONG());
    public static final Block STEEL_CANNON_CHAMBER = cannon("steel_cannon_chamber",
            p -> BigCannonTubeBlock.medium(p, CBCBigCannonMaterials.STEEL),
            STRONG());
    public static final Block BUILT_UP_STEEL_CANNON_CHAMBER = cannon("built_up_steel_cannon_chamber",
            p -> BigCannonTubeBlock.large(p, CBCBigCannonMaterials.STEEL),
            STRONG());
    public static final Block THICK_STEEL_CANNON_CHAMBER = cannon("thick_steel_cannon_chamber",
            p -> BigCannonTubeBlock.veryLarge(p, CBCBigCannonMaterials.STEEL),
            STRONG());
    public static final Block NETHERSTEEL_CANNON_BARREL = cannon("nethersteel_cannon_barrel",
            p -> BigCannonTubeBlock.verySmall(p, CBCBigCannonMaterials.NETHERSTEEL),
            STRONG());
    public static final Block BUILT_UP_NETHERSTEEL_CANNON_BARREL = cannon("built_up_nethersteel_cannon_barrel",
            p -> BigCannonTubeBlock.small(p, CBCBigCannonMaterials.NETHERSTEEL),
            STRONG());
    public static final Block NETHERSTEEL_CANNON_CHAMBER = cannon("nethersteel_cannon_chamber",
            p -> BigCannonTubeBlock.medium(p, CBCBigCannonMaterials.NETHERSTEEL),
            STRONG());
    public static final Block BUILT_UP_NETHERSTEEL_CANNON_CHAMBER = cannon("built_up_nethersteel_cannon_chamber",
            p -> BigCannonTubeBlock.large(p, CBCBigCannonMaterials.NETHERSTEEL),
            STRONG());
    public static final Block THICK_NETHERSTEEL_CANNON_CHAMBER = cannon("thick_nethersteel_cannon_chamber",
            p -> BigCannonTubeBlock.veryLarge(p, CBCBigCannonMaterials.NETHERSTEEL),
            STRONG());

    public static final Block CAST_IRON_SLIDING_BREECH = cannon("cast_iron_sliding_breech",
            p -> new SlidingBreechBlock(p, CBCBigCannonMaterials.CAST_IRON), METAL().noOcclusion());
    public static final Block BRONZE_SLIDING_BREECH = cannon("bronze_sliding_breech",
            p -> new SlidingBreechBlock(p, CBCBigCannonMaterials.BRONZE), METAL().noOcclusion());
    public static final Block STEEL_SLIDING_BREECH = cannon("steel_sliding_breech",
            p -> new SlidingBreechBlock(p, CBCBigCannonMaterials.STEEL), STRONG().noOcclusion());
    public static final Block STEEL_SCREW_BREECH = cannon("steel_screw_breech",
            p -> new ScrewBreechBlock(p, CBCBigCannonMaterials.STEEL), STRONG().noOcclusion());
    public static final Block NETHERSTEEL_SCREW_BREECH = cannon("nethersteel_screw_breech",
            p -> new ScrewBreechBlock(p, CBCBigCannonMaterials.NETHERSTEEL), STRONG().noOcclusion());

    public static final Block CAST_IRON_AUTOCANNON_BARREL = autocannon("cast_iron_autocannon_barrel",
            p -> new AutocannonBarrelBlock(p, AutocannonMaterial.CAST_IRON), METAL().noOcclusion());
    public static final Block CAST_IRON_AUTOCANNON_BREECH = autocannon("cast_iron_autocannon_breech",
            p -> new AutocannonBreechBlock(p, AutocannonMaterial.CAST_IRON), METAL().noOcclusion());
    public static final Block CAST_IRON_AUTOCANNON_RECOIL_SPRING = autocannon("cast_iron_autocannon_recoil_spring",
            p -> new AutocannonRecoilSpringBlock(p, AutocannonMaterial.CAST_IRON), METAL().noOcclusion());
    public static final Block BRONZE_AUTOCANNON_BARREL = autocannon("bronze_autocannon_barrel",
            p -> new AutocannonBarrelBlock(p, AutocannonMaterial.BRONZE), METAL().noOcclusion());
    public static final Block BRONZE_AUTOCANNON_BREECH = autocannon("bronze_autocannon_breech",
            p -> new AutocannonBreechBlock(p, AutocannonMaterial.BRONZE), METAL().noOcclusion());
    public static final Block BRONZE_AUTOCANNON_RECOIL_SPRING = autocannon("bronze_autocannon_recoil_spring",
            p -> new AutocannonRecoilSpringBlock(p, AutocannonMaterial.BRONZE), METAL().noOcclusion());
    public static final Block STEEL_AUTOCANNON_BARREL = autocannon("steel_autocannon_barrel",
            p -> new AutocannonBarrelBlock(p, AutocannonMaterial.STEEL), STRONG().noOcclusion());
    public static final Block STEEL_AUTOCANNON_BREECH = autocannon("steel_autocannon_breech",
            p -> new AutocannonBreechBlock(p, AutocannonMaterial.STEEL), STRONG().noOcclusion());
    public static final Block STEEL_AUTOCANNON_RECOIL_SPRING = autocannon("steel_autocannon_recoil_spring",
            p -> new AutocannonRecoilSpringBlock(p, AutocannonMaterial.STEEL), STRONG().noOcclusion());

    public static final Block CANNON_MOUNT = machine("cannon_mount", CannonMountBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false));

    public static final Block CANNON_MOUNT_EXTENSION = machine("cannon_mount_extension", CannonMountExtensionBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false));
    public static final Block YAW_CONTROLLER = machine("yaw_controller", YawControllerBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false));
    public static final Block FIXED_CANNON_MOUNT = machine("fixed_cannon_mount", FixedCannonMountBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false));

    public static final Block CANNON_LOADER = machine("cannon_loader", CannonLoaderBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false));
    public static final Block RAM_HEAD = machine("ram_head", LoaderHeadBlock::ram,
            BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.WOOD).noOcclusion());
    public static final Block WORM_HEAD = machine("worm_head", LoaderHeadBlock::worm,
            BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.METAL).noOcclusion());

    public static final Block POWDER_CHARGE = machine("powder_charge", PowderChargeBlock::new,
            BlockBehaviour.Properties.of().instabreak().sound(SoundType.WOOL));
    public static final Block SOLID_SHOT = machine("solid_shot",
            p -> new ProjectileBlock(p, () -> CBCEntityTypes.SHOT),
            SHELL());
    public static final Block AP_SHOT = machine("ap_shot",
            p -> new ProjectileBlock(p, () -> CBCEntityTypes.AP_SHOT), SHELL());
    public static final Block MORTAR_STONE = machine("mortar_stone",
            p -> new ProjectileBlock(p, () -> CBCEntityTypes.MORTAR_STONE),
            BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.STONE).noOcclusion());
    public static final Block BAG_OF_GRAPESHOT = machine("bag_of_grapeshot",
            p -> new ProjectileBlock(p, () -> CBCEntityTypes.BAG_OF_GRAPESHOT),
            BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.WOOL).noOcclusion());
    public static final Block SMOKE_SHELL = shell("smoke_shell", () -> CBCEntityTypes.SMOKE_SHELL, false);
    public static final Block DROP_MORTAR_SHELL = machine("drop_mortar_shell", DropMortarShellBlock::new, SHELL());
    public static final Block HE_SHELL = shell("he_shell", () -> CBCEntityTypes.HE_SHELL, false);
    public static final Block SHRAPNEL_SHELL = shell("shrapnel_shell", () -> CBCEntityTypes.SHRAPNEL_SHELL, false);
    public static final Block AP_SHELL = shell("ap_shell", () -> CBCEntityTypes.AP_SHELL, true);

    public static final TagKey<Block> THICK_TUBING = tag("thick_tubing");
    public static final TagKey<Block> REDUCES_SPREAD = tag("reduces_spread");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
    }

    /** The original's big_cannon_breech_strength data; other ends are as strong as their material. */
    public static int breechStrength(Block block, int materialStrength) {
        if (block == CAST_IRON_SLIDING_BREECH) return 2;
        if (block == BRONZE_SLIDING_BREECH || block == STEEL_SLIDING_BREECH) return 4;
        if (block == STEEL_SCREW_BREECH) return 8;
        if (block == NETHERSTEEL_SCREW_BREECH) return 10;
        return materialStrength;
    }

    private static void item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key))));
    }

    private static Block machine(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        BlockItem item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        item.registerBlocks(Item.BY_BLOCK, item);
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    private static BlockBehaviour.Properties SHELL() {
        return BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.NETHERITE_BLOCK).noOcclusion();
    }

    private static Block shell(String name, Supplier<EntityType<? extends AbstractBigCannonProjectile>> entity,
                               boolean baseFuze) {
        return machine(name, p -> new FuzedProjectileBlock(p, entity, baseFuze), SHELL());
    }

    private static BlockBehaviour.Properties METAL() {
        return BlockBehaviour.Properties.of().strength(5.0f, 6.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties STRONG() {
        return METAL().strength(10.0f, 1200.0f);
    }

    private static BlockBehaviour.Properties LOG() {
        return BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD);
    }

    private static Block cannon(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        BigCannonBlockItem item = new BigCannonBlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        item.registerBlocks(Item.BY_BLOCK, item);
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    private static Block autocannon(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        AutocannonBlockItem item = new AutocannonBlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        item.registerBlocks(Item.BY_BLOCK, item);
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    private static void scrap(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key))));
    }

    public static void load() {
        for (String name : new String[]{"cast_iron_nugget", "bronze_scrap", "steel_scrap", "nethersteel_nugget"}) {
            scrap(name);
        }
        item("ram_rod", RamRodItem::new, new Item.Properties().stacksTo(1));
        item("worm", WormItem::new, new Item.Properties().stacksTo(1));
        item("empty_powder_charge", Item::new, new Item.Properties());
        item("packed_gunpowder", Item::new, new Item.Properties());
        item("cast_iron_ingot", Item::new, new Item.Properties());
        item("shot_balls", Item::new, new Item.Properties());
        item("guncotton", Item::new, new Item.Properties());
        item("packed_guncotton", Item::new, new Item.Properties());
        item("recoil_spring", Item::new, new Item.Properties());
        item("impact_fuze", ImpactFuzeItem::new, new Item.Properties());
        item("timed_fuze", TimedFuzeItem::new, new Item.Properties().component(CBCDataComponents.FUZE_TIMER, 20));
        item("proximity_fuze", ProximityFuzeItem::new,
                new Item.Properties().component(CBCDataComponents.DETONATION_DISTANCE, 1));
        item("delayed_impact_fuze", DelayedImpactFuzeItem::new, new Item.Properties().component(CBCDataComponents.FUZE_TIMER, 20));
        item("inertia_fuze", InertiaFuzeItem::new, new Item.Properties());
        item("delayed_inertia_fuze", DelayedInertiaFuzeItem::new,
                new Item.Properties().component(CBCDataComponents.FUZE_TIMER, 20));
        item("wired_fuze", WiredFuzeItem::new, new Item.Properties());
        BlockStressValues.IMPACTS.register(CANNON_LOADER, () -> 4.0);
        BlockStressValues.IMPACTS.register(CAST_IRON_SLIDING_BREECH, () -> 16.0);
        BlockStressValues.IMPACTS.register(BRONZE_SLIDING_BREECH, () -> 12.0);
        BlockStressValues.IMPACTS.register(STEEL_SLIDING_BREECH, () -> 32.0);
        BlockStressValues.IMPACTS.register(STEEL_SCREW_BREECH, () -> 16.0);
        BlockStressValues.IMPACTS.register(NETHERSTEEL_SCREW_BREECH, () -> 40.0);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CreateBigCannons.resource("base"), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.createbigcannons"))
                .icon(() -> CAST_IRON_CANNON_BARREL.asItem().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    ITEMS.forEach(output::accept);
                    for (Item item : CBCItems.all()) {
                        // cartridges come ready to fire, one for each round
                        if (item == CBCItems.AUTOCANNON_CARTRIDGE) {
                            for (Item round : new Item[]{CBCItems.AP_AUTOCANNON_ROUND, CBCItems.FLAK_AUTOCANNON_ROUND}) {
                                ItemStack shell = new ItemStack(round);
                                if (round == CBCItems.FLAK_AUTOCANNON_ROUND) {
                                    shell.set(CBCDataComponents.FUZE, ItemContainerContents.fromItems(
                                            List.of(new ItemStack(BuiltInRegistries.ITEM.getValue(
                                                    CreateBigCannons.resource("impact_fuze"))))));
                                }
                                ItemStack cartridge = new ItemStack(item);
                                cartridge.set(CBCDataComponents.PROJECTILE, ItemContainerContents.fromItems(List.of(shell)));
                                output.accept(cartridge);
                            }
                        } else {
                            output.accept(item);
                        }
                    }
                })
                .build());
    }
}
