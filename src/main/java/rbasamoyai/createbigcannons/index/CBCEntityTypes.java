package rbasamoyai.createbigcannons.index;

import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.PrimedPropellant;
import rbasamoyai.createbigcannons.munitions.big_cannon.traffic_cone.TrafficConeProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell.FluidShellProjectile;
import rbasamoyai.createbigcannons.munitions.autocannon.FlakBurst;
import rbasamoyai.createbigcannons.munitions.autocannon.FlakProjectile;
import rbasamoyai.createbigcannons.munitions.autocannon.MachineGunProjectile;
import rbasamoyai.createbigcannons.munitions.autocannon.APProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.drop_mortar_shell.DropMortarShellProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.smoke_shell.SmokeEmitterEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.smoke_shell.SmokeShellProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.grapeshot.GrapeshotBurst;
import rbasamoyai.createbigcannons.munitions.big_cannon.grapeshot.GrapeshotBagProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.mortar_stone.MortarStoneProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.solid_shot.SolidShotProjectile;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.ap_shell.APShellProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.ap_shot.APShotProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.he_shell.HEShellProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurst;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelShellProjectile;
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

    private static final ResourceKey<EntityType<?>> SHOT_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, CreateBigCannons.resource("shot"));

    public static final EntityType<SolidShotProjectile> SHOT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, SHOT_KEY,
            EntityType.Builder.<SolidShotProjectile>of(SolidShotProjectile::new, MobCategory.MISC)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .sized(0.8f, 0.8f)
                    .eyeHeight(0)
                    .build(SHOT_KEY));

    public static final EntityType<APShotProjectile> AP_SHOT = projectile("ap_shot", APShotProjectile::new);
    public static final EntityType<HEShellProjectile> HE_SHELL = projectile("he_shell", HEShellProjectile::new);
    public static final EntityType<ShrapnelShellProjectile> SHRAPNEL_SHELL =
            projectile("shrapnel_shell", ShrapnelShellProjectile::new);
    public static final EntityType<APShellProjectile> AP_SHELL = projectile("ap_shell", APShellProjectile::new);

    public static final EntityType<ShrapnelBurst> SHRAPNEL_BURST = register("shrapnel_burst",
            EntityType.Builder.<ShrapnelBurst>of(ShrapnelBurst::new, MobCategory.MISC)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .sized(0.8f, 0.8f));

    public static final EntityType<MortarStoneProjectile> MORTAR_STONE = projectile("mortar_stone", MortarStoneProjectile::new);
    public static final EntityType<GrapeshotBagProjectile> BAG_OF_GRAPESHOT =
            projectile("bag_of_grapeshot", GrapeshotBagProjectile::new);
    public static final EntityType<GrapeshotBurst> GRAPESHOT_BURST = register("grapeshot_burst",
            EntityType.Builder.<GrapeshotBurst>of(GrapeshotBurst::new, MobCategory.MISC)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .sized(0.8f, 0.8f));

    public static final EntityType<SmokeShellProjectile> SMOKE_SHELL = projectile("smoke_shell", SmokeShellProjectile::new);
    public static final EntityType<DropMortarShellProjectile> DROP_MORTAR_SHELL =
            projectile("drop_mortar_shell", DropMortarShellProjectile::new);
    public static final EntityType<SmokeEmitterEntity> SMOKE_EMITTER = register("smoke_emitter",
            EntityType.Builder.<SmokeEmitterEntity>of(SmokeEmitterEntity::new, MobCategory.MISC)
                    .clientTrackingRange(16)
                    .updateInterval(20)
                    .fireImmune()
                    .sized(1, 1));

    public static final EntityType<APProjectile> AP_AUTOCANNON = round("ap_autocannon", APProjectile::new);
    public static final EntityType<MachineGunProjectile> MACHINE_GUN_BULLET =
            round("machine_gun_bullet", MachineGunProjectile::new);
    public static final EntityType<FlakProjectile> FLAK_AUTOCANNON = round("flak_autocannon", FlakProjectile::new);
    public static final EntityType<FlakBurst> FLAK_BURST = register("flak_burst",
            EntityType.Builder.<FlakBurst>of(FlakBurst::new, MobCategory.MISC)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .sized(0.8f, 0.8f));

    private static <T extends Entity> EntityType<T> round(String name, EntityType.EntityFactory<T> factory) {
        return register(name, EntityType.Builder.of(factory, MobCategory.MISC)
                .clientTrackingRange(16)
                .updateInterval(1)
                .fireImmune()
                .sized(0.2f, 0.2f)
                .eyeHeight(0));
    }

    public static final EntityType<FluidShellProjectile> FLUID_SHELL = projectile("fluid_shell", FluidShellProjectile::new);
    public static final EntityType<TrafficConeProjectile> TRAFFIC_CONE = projectile("traffic_cone", TrafficConeProjectile::new);

    public static final EntityType<CannonCarriageEntity> CANNON_CARRIAGE = register("cannon_carriage",
            EntityType.Builder.<CannonCarriageEntity>of(CannonCarriageEntity::new, MobCategory.MISC)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .sized(1.5f, 0.875f));

    private static <T extends AbstractBigCannonProjectile> EntityType<T> projectile(String name,
                                                                                  EntityType.EntityFactory<T> factory) {
        return register(name, EntityType.Builder.of(factory, MobCategory.MISC)
                .clientTrackingRange(16)
                .updateInterval(1)
                .fireImmune()
                .sized(0.8f, 0.8f)
                .eyeHeight(0));
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, CreateBigCannons.resource(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static final EntityType<PrimedPropellant> PRIMED_PROPELLANT = register("primed_propellant",
            EntityType.Builder.<PrimedPropellant>of(PrimedPropellant::new, MobCategory.MISC)
                    .clientTrackingRange(10)
                    .updateInterval(10)
                    .fireImmune()
                    .sized(0.98f, 0.98f)
                    .eyeHeight(0.15f));

    public static void load() {
    }
}
