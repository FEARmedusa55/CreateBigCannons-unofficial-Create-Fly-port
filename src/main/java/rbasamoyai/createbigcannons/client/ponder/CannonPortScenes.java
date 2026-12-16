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
            .text("Use the other sizes on it. It can be heated once none is missing from the inside out.")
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
        BlockState state = facing("built_up_cannon", Direction.WEST);
        for (int size = 0; size < rbasamoyai.createbigcannons.crafting.builtup.BuiltUpCannonBlock.SIZE.size(); ++size) {
            state = state.setValue(rbasamoyai.createbigcannons.crafting.builtup.BuiltUpCannonBlock.SIZE.get(size), size < layers);
        }
        return state;
    }

    private static ItemStack layer(String size) {
        return new ItemStack(PonderStuff.block(size + "_steel_cannon_layer"));
    }

}
