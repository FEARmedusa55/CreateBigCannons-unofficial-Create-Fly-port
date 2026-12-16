package rbasamoyai.createbigcannons.index;

import rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell.FluidShellBlockEntity;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillBlockEntity;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderBlockEntity;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockEntity;
import rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount.FixedCannonMountBlockEntity;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.YawControllerBlockEntity;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountExtensionBlockEntity;
import rbasamoyai.createbigcannons.cannon_loading.CannonLoaderBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech.ScrewBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech.SlidingBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEndBlockEntity;

public class CBCBlockEntities {
    public static final BlockEntityType<BigCannonBlockEntity> CANNON = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateBigCannons.resource("cannon"), FabricBlockEntityTypeBuilder.create(BigCannonBlockEntity::new,
                    CBCBlocks.LOG_CANNON_CHAMBER, CBCBlocks.WROUGHT_IRON_CANNON_CHAMBER, CBCBlocks.CAST_IRON_CANNON_BARREL, CBCBlocks.CAST_IRON_CANNON_CHAMBER, CBCBlocks.BRONZE_CANNON_BARREL, CBCBlocks.BRONZE_CANNON_CHAMBER, CBCBlocks.STEEL_CANNON_BARREL, CBCBlocks.BUILT_UP_STEEL_CANNON_BARREL, CBCBlocks.STEEL_CANNON_CHAMBER, CBCBlocks.BUILT_UP_STEEL_CANNON_CHAMBER, CBCBlocks.THICK_STEEL_CANNON_CHAMBER, CBCBlocks.NETHERSTEEL_CANNON_BARREL, CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_BARREL, CBCBlocks.NETHERSTEEL_CANNON_CHAMBER, CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_CHAMBER, CBCBlocks.THICK_NETHERSTEEL_CANNON_CHAMBER).build());

    public static final BlockEntityType<BigCannonEndBlockEntity> CANNON_END = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateBigCannons.resource("cannon_end"), FabricBlockEntityTypeBuilder.create(BigCannonEndBlockEntity::new,
                    CBCBlocks.LOG_CANNON_END, CBCBlocks.WROUGHT_IRON_CANNON_END, CBCBlocks.CAST_IRON_CANNON_END, CBCBlocks.BRONZE_CANNON_END,
                    CBCBlocks.WROUGHT_IRON_DROP_MORTAR_END).build());

    public static final BlockEntityType<SlidingBreechBlockEntity> SLIDING_BREECH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateBigCannons.resource("sliding_breech"), FabricBlockEntityTypeBuilder.create(SlidingBreechBlockEntity::new,
                    CBCBlocks.CAST_IRON_SLIDING_BREECH, CBCBlocks.BRONZE_SLIDING_BREECH, CBCBlocks.STEEL_SLIDING_BREECH).build());

    public static final BlockEntityType<ScrewBreechBlockEntity> SCREW_BREECH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateBigCannons.resource("screw_breech"), FabricBlockEntityTypeBuilder.create(ScrewBreechBlockEntity::new,
                    CBCBlocks.STEEL_SCREW_BREECH, CBCBlocks.NETHERSTEEL_SCREW_BREECH).build());

    public static final BlockEntityType<CannonMountBlockEntity> CANNON_MOUNT = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateBigCannons.resource("cannon_mount"), FabricBlockEntityTypeBuilder.create(CannonMountBlockEntity::new,
                    CBCBlocks.CANNON_MOUNT).build());

    public static final BlockEntityType<FuzedBlockEntity> FUZED_BLOCK = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("fuzed_block"),
            FabricBlockEntityTypeBuilder.create(FuzedBlockEntity::new,
                    CBCBlocks.HE_SHELL, CBCBlocks.SHRAPNEL_SHELL, CBCBlocks.AP_SHELL,
                    CBCBlocks.SMOKE_SHELL, CBCBlocks.DROP_MORTAR_SHELL).build());

    public static final BlockEntityType<CannonLoaderBlockEntity> CANNON_LOADER = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("cannon_loader"),
            FabricBlockEntityTypeBuilder.create(CannonLoaderBlockEntity::new, CBCBlocks.CANNON_LOADER).build());

    public static final BlockEntityType<CannonMountExtensionBlockEntity> CANNON_MOUNT_EXTENSION = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("cannon_mount_extension"),
            FabricBlockEntityTypeBuilder.create(CannonMountExtensionBlockEntity::new, CBCBlocks.CANNON_MOUNT_EXTENSION).build());

    public static final BlockEntityType<YawControllerBlockEntity> YAW_CONTROLLER = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("yaw_controller"),
            FabricBlockEntityTypeBuilder.create(YawControllerBlockEntity::new, CBCBlocks.YAW_CONTROLLER).build());

    public static final BlockEntityType<FixedCannonMountBlockEntity> FIXED_CANNON_MOUNT = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("fixed_cannon_mount"),
            FabricBlockEntityTypeBuilder.create(FixedCannonMountBlockEntity::new, CBCBlocks.FIXED_CANNON_MOUNT).build());

    public static final BlockEntityType<AutocannonBlockEntity> AUTOCANNON = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("autocannon"),
            FabricBlockEntityTypeBuilder.<AutocannonBlockEntity>create(AutocannonBlockEntity::new,
                    CBCBlocks.CAST_IRON_AUTOCANNON_BARREL, CBCBlocks.CAST_IRON_AUTOCANNON_RECOIL_SPRING, CBCBlocks.BRONZE_AUTOCANNON_BARREL, CBCBlocks.BRONZE_AUTOCANNON_RECOIL_SPRING, CBCBlocks.STEEL_AUTOCANNON_BARREL, CBCBlocks.STEEL_AUTOCANNON_RECOIL_SPRING).build());

    public static final BlockEntityType<AutocannonBreechBlockEntity> AUTOCANNON_BREECH = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("autocannon_breech"),
            FabricBlockEntityTypeBuilder.create(AutocannonBreechBlockEntity::new,
                    CBCBlocks.CAST_IRON_AUTOCANNON_BREECH, CBCBlocks.BRONZE_AUTOCANNON_BREECH, CBCBlocks.STEEL_AUTOCANNON_BREECH).build());

    public static final BlockEntityType<CannonCastBlockEntity> CANNON_CAST = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("cannon_cast"),
            FabricBlockEntityTypeBuilder.create(CannonCastBlockEntity::new, CBCBlocks.CANNON_CAST).build());

    public static final BlockEntityType<CannonBuilderBlockEntity> CANNON_BUILDER = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("cannon_builder"),
            FabricBlockEntityTypeBuilder.create(CannonBuilderBlockEntity::new, CBCBlocks.CANNON_BUILDER).build());

    public static final BlockEntityType<CannonDrillBlockEntity> CANNON_DRILL = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("cannon_drill"),
            FabricBlockEntityTypeBuilder.create(CannonDrillBlockEntity::new, CBCBlocks.CANNON_DRILL).build());

    public static final BlockEntityType<FluidShellBlockEntity> FLUID_SHELL = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("fluid_shell"),
            FabricBlockEntityTypeBuilder.create(FluidShellBlockEntity::new, CBCBlocks.FLUID_SHELL).build());

    public static final BlockEntityType<rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockEntity> BIG_CARTRIDGE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("big_cartridge"),
                    FabricBlockEntityTypeBuilder.create(
                            rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockEntity::new,
                            CBCBlocks.BIG_CARTRIDGE).build());

    public static final BlockEntityType<rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity> QUICKFIRING_BREECH =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, CreateBigCannons.resource("quickfiring_breech"),
                    FabricBlockEntityTypeBuilder.create(
                            rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity::new,
                            CBCBlocks.CAST_IRON_QUICKFIRING_BREECH, CBCBlocks.BRONZE_QUICKFIRING_BREECH,
                            CBCBlocks.STEEL_QUICKFIRING_BREECH).build());

    public static void load() {
    }
}
