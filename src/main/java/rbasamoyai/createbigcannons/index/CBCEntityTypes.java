package rbasamoyai.createbigcannons.index;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;

public class CBCEntityTypes {
    private static final ResourceKey<EntityType<?>> PITCH_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, CreateBigCannons.resource("pitch_contraption"));

    public static final EntityType<PitchOrientedContraptionEntity> PITCH_ORIENTED_CONTRAPTION = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, PITCH_KEY,
            EntityType.Builder.<PitchOrientedContraptionEntity>of(PitchOrientedContraptionEntity::new, MobCategory.MISC)
                    .clientTrackingRange(16)
                    .updateInterval(3)
                    .fireImmune()
                    .sized(1, 1)
                    .build(PITCH_KEY));

    public static void load() {
    }
}
