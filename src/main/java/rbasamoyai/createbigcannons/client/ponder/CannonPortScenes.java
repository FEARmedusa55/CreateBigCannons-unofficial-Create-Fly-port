package rbasamoyai.createbigcannons.client.ponder;

import rbasamoyai.createbigcannons.index.CBCItems;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.client.foundation.ponder.CreateSceneBuilder;
import com.zurrtum.create.client.ponder.api.PonderPalette;
import com.zurrtum.create.client.ponder.api.scene.SceneBuilder;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import com.zurrtum.create.client.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Scenes for the steps that work differently from the original. */
public class CannonPortScenes {
    public static void cannonBoring(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_crafting/boring_with_drill", "Boring Holes in Cast Cannons");
        scene.configureBasePlate(2, 0, 5);
        scene.world().showSection(util.select().fromTo(0, 0, 0, 9, 0, 3), Direction.UP);
        scene.idle(10);

        BlockPos drill = util.grid().at(3, 1, 1);
        BlockPos first = util.grid().at(4, 1, 1);
        BlockPos second = util.grid().at(5, 1, 1);
        BlockPos end = util.grid().at(6, 1, 1);
        scene.world().setBlock(first, facing("unbored_cast_iron_cannon_barrel", Direction.EAST), false);
        scene.world().setBlock(second, facing("unbored_cast_iron_cannon_chamber", Direction.EAST), false);
        scene.world().setBlock(end, facing("cast_iron_cannon_end", Direction.EAST), false);
        scene.world().showSection(util.select().fromTo(4, 1, 1, 6, 1, 1), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(util.select().position(drill), Direction.EAST);
        scene.idle(15);
        scene.overlay().showText(60)
            .text("Cannon Drills bore out unbored cannon parts.")
            .pointAt(util.vector().centerOf(drill));
        scene.idle(75);

        Selection gears = util.select().fromTo(3, 1, 2, 3, 1, 3);
        Selection lowGear = util.select().position(4, 0, 3);
        scene.world().showSection(gears, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(lowGear, 16);
        scene.world().setKineticSpeed(gears, -32);
        scene.world().setKineticSpeed(util.select().position(drill), -32);
        scene.overlay().showText(60)
            .attachKeyFrame()
            .text("Point the drill at the parts and power it with a shaft.")
            .pointAt(util.vector().topOf(3, 1, 2));
        scene.idle(75);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .text("It works through the parts in front of it, nearest first, reaching up to 16 blocks. A gap stops it.")
            .pointAt(util.vector().blockSurface(first, Direction.WEST))
            .colored(PonderPalette.BLUE);
        chips(scene, util, first, "unbored_cast_iron_cannon_barrel");
        scene.idle(80);
        scene.world().setBlock(first, facing("cast_iron_cannon_barrel", Direction.EAST), true);
        scene.idle(10);
        scene.overlay().showText(60)
            .attachKeyFrame()
            .text("Each bored part drops a little scrap.")
            .pointAt(util.vector().centerOf(first))
            .colored(PonderPalette.GREEN);
        scene.overlay().showControls(util.vector().topOf(first), Pointing.DOWN, 40)
            .withItem(new ItemStack(PonderStuff.item("cast_iron_nugget")));
        scene.idle(70);
        chips(scene, util, second, "unbored_cast_iron_cannon_chamber");
        scene.idle(60);
        scene.world().setBlock(second, facing("cast_iron_cannon_chamber", Direction.EAST), true);
        scene.idle(20);
        scene.world().setKineticSpeed(util.select().everywhere(), 0);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .text("Breeches and recoil springs come out incomplete, and still need their parts added.")
            .colored(PonderPalette.RED);
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void builtUpCannons(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_crafting/building_by_hand", "Building Built-Up Cannons");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(15);

        BlockPos part = util.grid().at(2, 2, 2);
        BlockPos below = util.grid().at(2, 1, 2);
        Vec3 top = util.vector().topOf(part);
        scene.overlay().showText(70)
            .text("Built-up cannon parts are put together by hand from steel or nethersteel layers.");
        scene.idle(80);

        scene.overlay().showText(60)
            .attachKeyFrame()
            .text("Place a very small layer.")
            .pointAt(top);
        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick().withItem(layer("very_small"));
        scene.idle(20);
        scene.world().setBlock(part, facing("very_small_steel_cannon_layer", Direction.WEST), false);
        scene.world().showSection(util.select().position(part), Direction.DOWN);
        scene.idle(55);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .text("Use the next layer size on it, working from the inside out.")
            .pointAt(top);
        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick().withItem(layer("small"));
        scene.idle(20);
        scene.world().setBlock(part, builtUp(2), true);
        scene.idle(35);
        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick().withItem(layer("medium"));
        scene.idle(20);
        scene.world().setBlock(part, builtUp(3), true);
        scene.idle(40);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .text("Then heat it from below: a lit campfire, fire, lava, magma or a fed blaze burner.")
            .pointAt(util.vector().centerOf(below))
            .colored(PonderPalette.RED);
        scene.world().setBlock(below, Blocks.CAMPFIRE.defaultBlockState(), false);
        scene.world().showSection(util.select().position(below), Direction.NORTH);
        scene.idle(95);

        scene.overlay().showText(60)
            .text("After ten seconds the layers shrink together into a cannon part.")
            .pointAt(top);
        scene.idle(70);
        scene.world().setBlock(part, facing("steel_cannon_chamber", Direction.WEST), true);
        scene.idle(30);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .text("One layer makes a barrel, two a built-up barrel, three a chamber, four a built-up chamber and five a thick chamber.")
            .pointAt(top)
            .colored(PonderPalette.BLUE);
        scene.idle(110);
        scene.markAsFinished();
    }

    private static BlockState facing(String block, Direction direction) {
        return PonderStuff.block(block).defaultBlockState().trySetValue(DirectionalBlock.FACING, direction);
    }

    private static BlockState builtUp(int layers) {
        return facing("built_up_cannon", Direction.WEST)
            .trySetValue(rbasamoyai.createbigcannons.crafting.builtup.BuiltUpCannonBlock.LAYERS, layers);
    }

    private static ItemStack layer(String size) {
        return new ItemStack(PonderStuff.block(size + "_steel_cannon_layer"));
    }

    private static void chips(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos pos, String block) {
        scene.effects().emitParticles(util.vector().centerOf(pos).add(0, 0.6, 0), scene.effects().simpleParticleEmitter(
            new BlockParticleOption(ParticleTypes.BLOCK, PonderStuff.block(block).defaultBlockState()), Vec3.ZERO), 3, 70);
    }
}
