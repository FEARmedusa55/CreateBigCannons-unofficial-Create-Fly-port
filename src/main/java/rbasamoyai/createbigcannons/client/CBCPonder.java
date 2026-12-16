package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.ponder.api.registration.MultiSceneBuilder;
import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import java.util.Arrays;
import net.minecraft.resources.Identifier;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.client.ponder.CannonCraftingScenes;
import rbasamoyai.createbigcannons.client.ponder.CannonKineticsScenes;
import rbasamoyai.createbigcannons.client.ponder.CannonLoadingScenes;
import rbasamoyai.createbigcannons.client.ponder.CannonMountScenes;
import rbasamoyai.createbigcannons.client.ponder.CannonPortScenes;

/** The original's scenes for everything that is ported. */
public class CBCPonder implements PonderPlugin {
    @Override
    public String getModId() {
        return CreateBigCannons.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        components(helper, "cannon_mount", "yaw_controller", "cannon_mount_extension")
            .addStoryBoard("cannon_mount/assembly_and_use", CannonMountScenes::assemblyAndUse)
            .addStoryBoard("cannon_mount/firing_big_cannons", CannonMountScenes::firingBigCannons)
            .addStoryBoard("cannon_mount/upside_down_cannon_mounts", CannonMountScenes::upsideDownCannonMounts)
            .addStoryBoard("cannon_mount/using_cannon_mount_extensions", CannonMountScenes::usingExtensions)
            .addStoryBoard("cannon_mount/using_autocannons", CannonMountScenes::usingAutocannons)
            .addStoryBoard("cannon_mount/customizing_autocannons", CannonMountScenes::customizingAutocannons);
        components(helper, "cast_iron_autocannon_breech", "cast_iron_autocannon_barrel", "cast_iron_autocannon_recoil_spring", "bronze_autocannon_breech", "bronze_autocannon_barrel", "bronze_autocannon_recoil_spring", "steel_autocannon_breech", "steel_autocannon_barrel", "steel_autocannon_recoil_spring")
            .addStoryBoard("cannon_mount/using_autocannons", CannonMountScenes::usingAutocannons)
            .addStoryBoard("cannon_mount/customizing_autocannons", CannonMountScenes::customizingAutocannons);
        components(helper, "fixed_cannon_mount")
            .addStoryBoard("cannon_mount/using_fixed_cannon_mounts", CannonMountScenes::usingFixedCannonMounts);
        components(helper, "cannon_loader", "ram_head", "worm_head")
            .addStoryBoard("cannon_loader/loading_big_cannons", CannonLoadingScenes::loadingBigCannons);
        components(helper, "cannon_loader", "powder_charge")
            .addStoryBoard("munitions/cannon_loads", CannonLoadingScenes::cannonLoads);
        components(helper, "powder_charge")
            .addStoryBoard("munitions/wet_ammo_storage", CannonLoadingScenes::wetAmmoStorage);
        components(helper, "impact_fuze", "timed_fuze", "proximity_fuze", "delayed_impact_fuze", "wired_fuze", "he_shell", "shrapnel_shell", "ap_shell", "fluid_shell", "smoke_shell", "drop_mortar_shell", "flak_autocannon_round")
            .addStoryBoard("munitions/fuzing_munitions", CannonLoadingScenes::fuzingMunitions);
        components(helper, "cast_iron_sliding_breech", "bronze_sliding_breech", "steel_sliding_breech")
            .addStoryBoard("cannon_kinetics/sliding_breech", CannonKineticsScenes::slidingBreech);
        components(helper, "steel_screw_breech", "nethersteel_screw_breech")
            .addStoryBoard("cannon_kinetics/screw_breech", CannonKineticsScenes::screwBreech);
        components(helper, "casting_sand")
            .addStoryBoard("cannon_crafting/cannon_casting", CannonCraftingScenes::cannonCasting);
        components(helper, "cannon_builder")
            .addStoryBoard("cannon_crafting/cannon_building", rbasamoyai.createbigcannons.client.ponder.CannonLaterScenes::cannonBuilding);
        components(helper, "cast_iron_quickfiring_breech", "bronze_quickfiring_breech", "steel_quickfiring_breech", "quickfiring_mechanism")
            .addStoryBoard("cannon_crafting/making_quick_firing_breeches", rbasamoyai.createbigcannons.client.ponder.CannonLaterScenes::makingQuickFiringBreeches)
            .addStoryBoard("cannon_kinetics/quick_firing_breech", rbasamoyai.createbigcannons.client.ponder.CannonLaterScenes::quickFiringBreechLoading);
        components(helper, "big_cartridge")
            .addStoryBoard("cannon_kinetics/quick_firing_breech", rbasamoyai.createbigcannons.client.ponder.CannonLaterScenes::quickFiringBreechLoading);
        components(helper, "cannon_welder")
            .addStoryBoard("cannon_crafting/cannon_welder", rbasamoyai.createbigcannons.client.ponder.CannonLaterScenes::weldingCannons);
        components(helper, "tracer_tip", "solid_shot")
            .addStoryBoard("munitions/adding_tracers", rbasamoyai.createbigcannons.client.ponder.CannonLaterScenes::addingTracers);
        components(helper, "cannon_drill")
            .addStoryBoard("cannon_crafting/cannon_boring", rbasamoyai.createbigcannons.client.ponder.CannonCraftingScenes::cannonBoring);
        components(helper, "very_small_steel_cannon_layer", "small_steel_cannon_layer", "medium_steel_cannon_layer", "large_steel_cannon_layer", "very_large_steel_cannon_layer", "very_small_nethersteel_cannon_layer", "small_nethersteel_cannon_layer", "medium_nethersteel_cannon_layer", "large_nethersteel_cannon_layer", "very_large_nethersteel_cannon_layer")
            .addStoryBoard("cannon_crafting/finishing_built_up_cannons", CannonPortScenes::builtUpCannons);
        components(helper, "incomplete_cast_iron_sliding_breech", "incomplete_cast_iron_autocannon_breech", "incomplete_cast_iron_autocannon_recoil_spring", "incomplete_bronze_sliding_breech", "incomplete_bronze_autocannon_breech", "incomplete_bronze_autocannon_recoil_spring", "incomplete_steel_sliding_breech", "incomplete_steel_autocannon_breech", "incomplete_steel_autocannon_recoil_spring", "incomplete_steel_screw_breech", "incomplete_nethersteel_screw_breech")
            .addStoryBoard("cannon_crafting/incomplete_cannon_blocks", CannonCraftingScenes::incompleteCannonBlocks);
        components(helper, "worm", "ram_rod")
            .addStoryBoard("cannon_loader/handloading_tools", CannonLoadingScenes::handloadingTools);
        components(helper, "autocannon_ammo_container")
            .addStoryBoard("munitions/using_autocannon_ammo_container", CannonLoadingScenes::usingAutocannonAmmoContainer)
            .addStoryBoard("munitions/filling_autocannon_ammo_container", CannonLoadingScenes::fillingAutocannonAmmoContainer);
    }

    private static MultiSceneBuilder components(PonderSceneRegistrationHelper<Identifier> helper, String... items) {
        return helper.forComponents(Arrays.stream(items).map(CreateBigCannons::resource).toArray(Identifier[]::new));
    }
}
