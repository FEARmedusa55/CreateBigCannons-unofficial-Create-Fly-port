package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import java.util.Arrays;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import rbasamoyai.createbigcannons.CreateBigCannons;

/**
 * The original's Ponder structures and captions. Its animations are not ported: each scene builds the
 * setup layer by layer and then reads through the captions.
 */
public class CBCPonder implements PonderPlugin {
    @Override
    public String getModId() {
        return CreateBigCannons.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        scene(helper, "cannon_mount/assembly_and_use", "cannon_mount/assembly_and_use", 5, 6, 5, 4, "cannon_mount");
        scene(helper, "cannon_mount/firing_big_cannons", "cannon_mount/firing_big_cannons", 5, 5, 5, 4, "cannon_mount");
        scene(helper, "cannon_mount/upside_down_cannon_mounts", "cannon_mount/upside_down_cannon_mounts", 5, 4, 5, 2, "cannon_mount");
        scene(helper, "cannon_mount/using_extensions", "cannon_mount/using_cannon_mount_extensions", 6, 6, 6, 2, "cannon_mount_extension", "cannon_mount");
        scene(helper, "cannon_mount/using_autocannons", "cannon_mount/using_autocannons", 5, 6, 5, 5, "cast_iron_autocannon_breech", "cast_iron_autocannon_barrel", "cast_iron_autocannon_recoil_spring", "bronze_autocannon_breech", "bronze_autocannon_barrel", "bronze_autocannon_recoil_spring", "steel_autocannon_breech", "steel_autocannon_barrel", "steel_autocannon_recoil_spring");
        scene(helper, "cannon_mount/using_fixed_cannon_mounts", "cannon_mount/using_fixed_cannon_mounts", 5, 3, 5, 7, "fixed_cannon_mount");
        scene(helper, "cannon_loader/loading_big_cannons", "cannon_loader/loading_big_cannons", 9, 4, 9, 6, "cannon_loader", "ram_head", "worm_head");
        scene(helper, "cannon_loader/handloading_tools", "cannon_loader/handloading_tools", 5, 2, 5, 3, "ram_rod", "worm");
        scene(helper, "munitions/cannon_loads", "munitions/cannon_loads", 5, 3, 5, 13, "powder_charge");
        scene(helper, "munitions/fuzing_munitions", "munitions/fuzing_munitions", 6, 2, 5, 3, "impact_fuze", "timed_fuze", "proximity_fuze", "he_shell");
        scene(helper, "cannon_mount/sliding_breech", "cannon_kinetics/sliding_breech", 5, 3, 5, 4, "cast_iron_sliding_breech", "bronze_sliding_breech", "steel_sliding_breech");
        scene(helper, "cannon_mount/screw_breech", "cannon_kinetics/screw_breech", 5, 4, 5, 4, "steel_screw_breech", "nethersteel_screw_breech");
        scene(helper, "cannon_crafting/cannon_casting", "cannon_crafting/cannon_casting", 6, 5, 6, 11, "casting_sand");
    }

    private static void scene(PonderSceneRegistrationHelper<Identifier> helper, String id, String structure,
                              int width, int height, int depth, int captions, String... items) {
        helper.forComponents(Arrays.stream(items).map(CreateBigCannons::resource).toArray(Identifier[]::new))
                .addStoryBoard(structure, (scene, util) -> {
                    scene.title(id, "");
                    scene.configureBasePlate(0, 0, Math.max(width, depth));
                    scene.showBasePlate();
                    scene.idle(10);
                    for (int y = 1; y < height; ++y) {
                        scene.world().showSection(util.select().fromTo(0, y, 0, width - 1, y, depth - 1), Direction.DOWN);
                        scene.idle(5);
                    }
                    scene.idle(20);
                    for (int i = 0; i < captions; ++i) {
                        scene.overlay().showText(80).text("")
                                .pointAt(util.vector().centerOf(width / 2, Math.min(2, height - 1), depth / 2))
                                .placeNearTarget()
                                .attachKeyFrame();
                        scene.idle(90);
                    }
                    scene.markAsFinished();
                });
    }
}
