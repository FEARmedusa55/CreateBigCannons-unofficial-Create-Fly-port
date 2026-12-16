package rbasamoyai.createbigcannons.index;

import rbasamoyai.createbigcannons.munitions.ArmorInspectionToolItem;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell.FluidShellBlock;
import rbasamoyai.createbigcannons.crafting.builtup.BuiltUpCannonBlock;
import rbasamoyai.createbigcannons.crafting.builtup.BigCannonLayerBlock;
import com.zurrtum.create.AllItems;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillBlock;
import rbasamoyai.createbigcannons.crafting.boring.DrillBitBlock;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderBlock;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderHeadBlock;
import rbasamoyai.createbigcannons.crafting.casting.FinishedCannonCastBlock;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastMouldBlock;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastBlock;
import rbasamoyai.createbigcannons.crafting.IncompleteBreechBlock;
import rbasamoyai.createbigcannons.crafting.UnboredSlidingBreechBlock;
import rbasamoyai.createbigcannons.crafting.UnboredCannonBlock;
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
import net.minecraft.world.level.block.state.BlockState;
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

    public static final Block CAST_IRON_QUICKFIRING_BREECH = cannon("cast_iron_quickfiring_breech",
            p -> new rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlock(
                    p, CBCBigCannonMaterials.CAST_IRON), METAL().noOcclusion());
    public static final Block BRONZE_QUICKFIRING_BREECH = cannon("bronze_quickfiring_breech",
            p -> new rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlock(
                    p, CBCBigCannonMaterials.BRONZE), METAL().noOcclusion());
    public static final Block STEEL_QUICKFIRING_BREECH = cannon("steel_quickfiring_breech",
            p -> new rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlock(
                    p, CBCBigCannonMaterials.STEEL), STRONG().noOcclusion());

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

    public static final Block CANNON_CARRIAGE = machine("cannon_carriage", CannonCarriageBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion());

    public static final Block CANNON_LOADER = machine("cannon_loader", CannonLoaderBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false));
    public static final Block RAM_HEAD = machine("ram_head", LoaderHeadBlock::ram,
            BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.WOOD).noOcclusion());
    public static final Block WORM_HEAD = machine("worm_head", LoaderHeadBlock::worm,
            BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.METAL).noOcclusion());

    public static final Block POWDER_CHARGE = machine("powder_charge", PowderChargeBlock::new,
            BlockBehaviour.Properties.of().instabreak().sound(SoundType.WOOL));
    public static final Block BIG_CARTRIDGE = register("big_cartridge",
            rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlock::new,
            BlockBehaviour.Properties.of().instabreak().sound(SoundType.WOOL).noOcclusion(),
            (block, properties) -> new rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockItem(
                    (rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlock) block, properties));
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
    public static final Block FLUID_SHELL = machine("fluid_shell", FluidShellBlock::new, SHELL());
    public static final Block TRAFFIC_CONE = machine("traffic_cone",
            p -> new ProjectileBlock(p, () -> CBCEntityTypes.TRAFFIC_CONE),
            BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.WOOL).noOcclusion());
    public static final Block HE_SHELL = shell("he_shell", () -> CBCEntityTypes.HE_SHELL, false);
    public static final Block SHRAPNEL_SHELL = shell("shrapnel_shell", () -> CBCEntityTypes.SHRAPNEL_SHELL, false);
    public static final Block AP_SHELL = shell("ap_shell", () -> CBCEntityTypes.AP_SHELL, true);

    public static final Block CASTING_SAND = machine("casting_sand", Block::new,
            BlockBehaviour.Properties.of().strength(0.6f).sound(SoundType.SAND));
    public static final Block CANNON_CAST = machine("cannon_cast", CannonCastBlock::new,
            BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.SAND).noOcclusion());
    public static final Block FINISHED_CANNON_CAST = machine("finished_cannon_cast", FinishedCannonCastBlock::new,
            BlockBehaviour.Properties.of().strength(0.6f).sound(SoundType.SAND).noOcclusion());
    public static final Block CANNON_DRILL = machine("cannon_drill", CannonDrillBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion());

    public static final Block CANNON_DRILL_BIT = bare("cannon_drill_bit", DrillBitBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion());

    public static final Block CANNON_BUILDER = machine("cannon_builder", CannonBuilderBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false));
    public static final Block CANNON_BUILDER_HEAD = bare("cannon_builder_head", CannonBuilderHeadBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.WOOD).noOcclusion());

    static {
        machine("unbored_cast_iron_cannon_barrel", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_cast_iron_cannon_chamber", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_bronze_cannon_barrel", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_bronze_cannon_chamber", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_cast_iron_sliding_breech", UnboredSlidingBreechBlock::new, CAST_PART());
        machine("unbored_cast_iron_autocannon_barrel", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_cast_iron_autocannon_breech", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_cast_iron_autocannon_recoil_spring", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_bronze_sliding_breech", UnboredSlidingBreechBlock::new, CAST_PART());
        machine("unbored_bronze_autocannon_barrel", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_bronze_autocannon_breech", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_bronze_autocannon_recoil_spring", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_steel_sliding_breech", UnboredSlidingBreechBlock::new, CAST_PART());
        machine("unbored_steel_autocannon_barrel", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_steel_autocannon_breech", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_steel_autocannon_recoil_spring", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_steel_screw_breech", UnboredCannonBlock::new, CAST_PART());
        machine("unbored_nethersteel_screw_breech", UnboredCannonBlock::new, CAST_PART());
        machine("incomplete_cast_iron_sliding_breech", p -> new IncompleteBreechBlock.Sliding(p,
                () -> new Item[]{AllItems.SHAFT, part("cast_iron_sliding_breechblock")}, () -> CAST_IRON_SLIDING_BREECH), CAST_PART());
        machine("incomplete_cast_iron_autocannon_breech", p -> new IncompleteBreechBlock(p,
                () -> new Item[]{part("cast_iron_autocannon_breech_extractor")}, () -> CAST_IRON_AUTOCANNON_BREECH), CAST_PART());
        machine("incomplete_cast_iron_autocannon_recoil_spring", p -> new IncompleteBreechBlock(p,
                () -> new Item[]{part("recoil_spring")}, () -> CAST_IRON_AUTOCANNON_RECOIL_SPRING), CAST_PART());
        machine("incomplete_bronze_sliding_breech", p -> new IncompleteBreechBlock.Sliding(p,
                () -> new Item[]{AllItems.SHAFT, part("bronze_sliding_breechblock")}, () -> BRONZE_SLIDING_BREECH), CAST_PART());
        machine("incomplete_bronze_autocannon_breech", p -> new IncompleteBreechBlock(p,
                () -> new Item[]{part("bronze_autocannon_breech_extractor")}, () -> BRONZE_AUTOCANNON_BREECH), CAST_PART());
        machine("incomplete_bronze_autocannon_recoil_spring", p -> new IncompleteBreechBlock(p,
                () -> new Item[]{part("recoil_spring")}, () -> BRONZE_AUTOCANNON_RECOIL_SPRING), CAST_PART());
        machine("incomplete_steel_sliding_breech", p -> new IncompleteBreechBlock.Sliding(p,
                () -> new Item[]{AllItems.SHAFT, part("steel_sliding_breechblock")}, () -> STEEL_SLIDING_BREECH), CAST_PART());
        machine("incomplete_steel_autocannon_breech", p -> new IncompleteBreechBlock(p,
                () -> new Item[]{part("steel_autocannon_breech_extractor")}, () -> STEEL_AUTOCANNON_BREECH), CAST_PART());
        machine("incomplete_steel_autocannon_recoil_spring", p -> new IncompleteBreechBlock(p,
                () -> new Item[]{part("recoil_spring")}, () -> STEEL_AUTOCANNON_RECOIL_SPRING), CAST_PART());
        machine("incomplete_steel_screw_breech", p -> new IncompleteBreechBlock.Staged(p,
                () -> new Item[]{AllItems.SHAFT, part("steel_screw_lock")}, () -> STEEL_SCREW_BREECH), CAST_PART());
        machine("incomplete_nethersteel_screw_breech", p -> new IncompleteBreechBlock.Staged(p,
                () -> new Item[]{AllItems.SHAFT, part("nethersteel_screw_lock")}, () -> NETHERSTEEL_SCREW_BREECH), CAST_PART());
        machine("very_small_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(2, 0, 2, 14, 17, 14), "very_small"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("medium_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(0, 0, 0, 16, 17, 16), "medium"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("cannon_end_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(0, 0, 0, 16, 17, 16), "cannon_end"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("sliding_breech_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(0, 0, 0, 16, 17, 16), "sliding_breech"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("screw_breech_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(0, 0, 0, 16, 17, 16), "screw_breech"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("autocannon_barrel_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(6, 0, 6, 10, 17, 10), "autocannon_barrel"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("autocannon_breech_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(4, 0, 4, 12, 17, 12), "autocannon_breech"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("autocannon_recoil_spring_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(5, 0, 5, 11, 17, 11), "autocannon_recoil_spring"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
    }

    static {
        machine("built_up_cannon", BuiltUpCannonBlock::new, CAST_PART());
        machine("unbored_very_small_steel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("very_small_steel_cannon_layer", p -> new BigCannonLayerBlock(p, "steel", 0), CAST_PART());
        machine("unbored_small_steel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("small_steel_cannon_layer", p -> new BigCannonLayerBlock(p, "steel", 1), CAST_PART());
        machine("unbored_medium_steel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("medium_steel_cannon_layer", p -> new BigCannonLayerBlock(p, "steel", 2), CAST_PART());
        machine("unbored_large_steel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("large_steel_cannon_layer", p -> new BigCannonLayerBlock(p, "steel", 3), CAST_PART());
        machine("unbored_very_large_steel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("very_large_steel_cannon_layer", p -> new BigCannonLayerBlock(p, "steel", 4), CAST_PART());
        machine("unbored_very_small_nethersteel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("very_small_nethersteel_cannon_layer", p -> new BigCannonLayerBlock(p, "nethersteel", 0), CAST_PART());
        machine("unbored_small_nethersteel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("small_nethersteel_cannon_layer", p -> new BigCannonLayerBlock(p, "nethersteel", 1), CAST_PART());
        machine("unbored_medium_nethersteel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("medium_nethersteel_cannon_layer", p -> new BigCannonLayerBlock(p, "nethersteel", 2), CAST_PART());
        machine("unbored_large_nethersteel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("large_nethersteel_cannon_layer", p -> new BigCannonLayerBlock(p, "nethersteel", 3), CAST_PART());
        machine("unbored_very_large_nethersteel_cannon_layer", UnboredCannonBlock::new, CAST_PART());
        machine("very_large_nethersteel_cannon_layer", p -> new BigCannonLayerBlock(p, "nethersteel", 4), CAST_PART());
        machine("small_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(1, 0, 1, 15, 17, 15), "small"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("large_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(0, 0, 0, 16, 17, 16), "large"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        machine("very_large_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(0, 0, 0, 16, 17, 16), "very_large"),
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD).noOcclusion());
    }

    public static final TagKey<Block> THICK_TUBING = tag("thick_tubing");
    public static final TagKey<Block> REDUCES_SPREAD = tag("reduces_spread");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
    }

    /** The original's big_cannon_breech_strength data; other ends are as strong as their material. */
    public static int breechStrength(Block block, int materialStrength) {
        if (block == CAST_IRON_QUICKFIRING_BREECH || block == BRONZE_QUICKFIRING_BREECH || block == STEEL_QUICKFIRING_BREECH) return 2;
        if (block == CAST_IRON_SLIDING_BREECH) return 2;
        if (block == BRONZE_SLIDING_BREECH || block == STEEL_SLIDING_BREECH) return 4;
        if (block == STEEL_SCREW_BREECH) return 8;
        if (block == NETHERSTEEL_SCREW_BREECH) return 10;
        return materialStrength;
    }

    /** The quick-firing breech a sliding breech becomes, with its facing kept, or null. */
    public static BlockState quickfiringFor(Block sliding, BlockState state) {
        Block target = sliding == CAST_IRON_SLIDING_BREECH ? CAST_IRON_QUICKFIRING_BREECH
                : sliding == BRONZE_SLIDING_BREECH ? BRONZE_QUICKFIRING_BREECH
                : sliding == STEEL_SLIDING_BREECH ? STEEL_QUICKFIRING_BREECH : null;
        if (target == null) return null;
        return target.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DirectionalBlock.FACING,
                        state.getValue(net.minecraft.world.level.block.DirectionalBlock.FACING))
                .setValue(com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE,
                        state.getValue(com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE));
    }

    /** The sliding breech a quick-firing one turns back into, or null. */
    public static BlockState slidingFor(Block quickfiring, BlockState state) {
        Block target = quickfiring == CAST_IRON_QUICKFIRING_BREECH ? CAST_IRON_SLIDING_BREECH
                : quickfiring == BRONZE_QUICKFIRING_BREECH ? BRONZE_SLIDING_BREECH
                : quickfiring == STEEL_QUICKFIRING_BREECH ? STEEL_SLIDING_BREECH : null;
        if (target == null) return null;
        return target.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DirectionalBlock.FACING,
                        state.getValue(net.minecraft.world.level.block.DirectionalBlock.FACING))
                .setValue(com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE,
                        state.getValue(com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE));
    }

    public static net.minecraft.world.item.Item quickfiringMechanism() {
        return BuiltInRegistries.ITEM.getValue(CreateBigCannons.resource("quickfiring_mechanism"));
    }

    private static void item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key))));
    }

    /** Like {@link #machine}, with an item of its own kind. */
    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
                                  BlockBehaviour.Properties properties,
                                  java.util.function.BiFunction<Block, Item.Properties, BlockItem> itemFactory) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, CreateBigCannons.resource(name));
        BlockItem item = itemFactory.apply(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        item.registerBlocks(Item.BY_BLOCK, item);
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    /** A block with no item of its own. */
    private static Block bare(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreateBigCannons.resource(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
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

    private static BlockBehaviour.Properties CAST_PART() {
        return BlockBehaviour.Properties.of().strength(4.0f, 6.0f).sound(SoundType.NETHERITE_BLOCK).noOcclusion();
    }

    private static Item part(String name) {
        return BuiltInRegistries.ITEM.getValue(CreateBigCannons.resource(name));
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
        item("cannon_welder", rbasamoyai.createbigcannons.crafting.welding.CannonWelderItem::new,
                new Item.Properties().durability(64));
        item("quickfiring_mechanism",
                rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringMechanismItem::new,
                new Item.Properties());
        for (String name : new String[]{"congealed_nitro", "hardened_nitro", "nitropowder", "big_cartridge_sheet"}) {
            item(name, Item::new, new Item.Properties());
        }
        item("partially_formed_big_cartridge", com.zurrtum.create.content.processing.sequenced.SequencedAssemblyItem::new,
                new Item.Properties());
        item("packed_guncotton", Item::new, new Item.Properties());
        item("recoil_spring", Item::new, new Item.Properties());
        for (String name : new String[]{"bronze_ingot", "steel_ingot", "nethersteel_ingot", "cast_iron_sliding_breechblock",
                "bronze_sliding_breechblock", "steel_sliding_breechblock", "steel_screw_lock", "nethersteel_screw_lock"}) {
            item(name, Item::new, new Item.Properties());
        }
        BlockStressValues.IMPACTS.register(CANNON_DRILL, () -> 8.0);
        BlockStressValues.IMPACTS.register(CANNON_BUILDER, () -> 8.0);
        item("tracer_tip", Item::new, new Item.Properties());
        item("pair_of_cannon_wheels", Item::new, new Item.Properties());
        item("block_armor_inspection_tool", ArmorInspectionToolItem::new, new Item.Properties().stacksTo(1));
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
                    output.accept(rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockItem.withPower(
                            BIG_CARTRIDGE.asItem(),
                            rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockItem.MAX_POWER));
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
