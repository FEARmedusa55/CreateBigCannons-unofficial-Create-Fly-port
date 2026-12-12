package rbasamoyai.createbigcannons.index;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEndBlockEntity;

public class CBCBlockEntities {
    public static final BlockEntityType<BigCannonBlockEntity> CANNON = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateBigCannons.resource("cannon"), FabricBlockEntityTypeBuilder.create(BigCannonBlockEntity::new,
                    CBCBlocks.LOG_CANNON_CHAMBER, CBCBlocks.WROUGHT_IRON_CANNON_CHAMBER, CBCBlocks.CAST_IRON_CANNON_BARREL, CBCBlocks.CAST_IRON_CANNON_CHAMBER, CBCBlocks.BRONZE_CANNON_BARREL, CBCBlocks.BRONZE_CANNON_CHAMBER, CBCBlocks.STEEL_CANNON_BARREL, CBCBlocks.BUILT_UP_STEEL_CANNON_BARREL, CBCBlocks.STEEL_CANNON_CHAMBER, CBCBlocks.BUILT_UP_STEEL_CANNON_CHAMBER, CBCBlocks.THICK_STEEL_CANNON_CHAMBER, CBCBlocks.NETHERSTEEL_CANNON_BARREL, CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_BARREL, CBCBlocks.NETHERSTEEL_CANNON_CHAMBER, CBCBlocks.BUILT_UP_NETHERSTEEL_CANNON_CHAMBER, CBCBlocks.THICK_NETHERSTEEL_CANNON_CHAMBER).build());

    public static final BlockEntityType<BigCannonEndBlockEntity> CANNON_END = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            CreateBigCannons.resource("cannon_end"), FabricBlockEntityTypeBuilder.create(BigCannonEndBlockEntity::new,
                    CBCBlocks.LOG_CANNON_END, CBCBlocks.WROUGHT_IRON_CANNON_END, CBCBlocks.CAST_IRON_CANNON_END, CBCBlocks.BRONZE_CANNON_END).build());

    public static void load() {
    }
}
