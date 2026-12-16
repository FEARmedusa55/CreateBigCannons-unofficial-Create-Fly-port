package rbasamoyai.createbigcannons.client.ponder;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.client.foundation.ponder.CreateSceneBuilder;
import com.zurrtum.create.client.ponder.api.PonderPalette;
import com.zurrtum.create.client.ponder.api.element.ElementLink;
import com.zurrtum.create.client.ponder.api.element.WorldSectionElement;
import com.zurrtum.create.client.ponder.api.scene.SceneBuilder;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import com.zurrtum.create.client.ponder.api.scene.Selection;
import com.zurrtum.create.client.ponder.foundation.instruction.HighlightValueBoxInstruction;
import com.zurrtum.create.content.kinetics.deployer.DeployerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderHeadBlock;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlockItem;

/** The original's scenes for the builder, the quick-firing breech, the welder and tracers on big rounds. */
public class CannonLaterScenes {
	private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	private static final BooleanProperty ATTACHED = CannonBuilderHeadBlock.ATTACHED;
	private static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

	public static void cannonBuilding(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_crafting/cannon_building", "Building Built-Up Cannons");
		scene.configureBasePlate(6, 0, 3);
		scene.world().showSection(util.select().cuboid(util.grid().zero(), util.grid().at(9, 0, 3)), Direction.UP);

		Selection builderGearDown = util.select().position(4, 0, 3);
		Selection builderGearUp = util.select().fromTo(3, 1, 1, 3, 1, 3);
		scene.world().showSection(builderGearDown, Direction.UP);
		scene.world().showSection(builderGearUp, Direction.UP);
		ElementLink<WorldSectionElement> builderPiston = scene.world().showIndependentSection(util.select().fromTo(0, 2, 1, 3, 2, 1), Direction.UP);
		scene.world().moveSection(builderPiston, util.vector().of(0, -1, 0), 0);
		scene.idle(15);

		scene.world().showSection(util.select().fromTo(6, 1, 1, 8, 1, 1), Direction.DOWN);
		scene.idle(30);

		scene.overlay().showText(80)
			.text("Cannon Builders are used to put together the layers of built-up cannons.")
			.pointAt(util.vector().centerOf(3, 1, 1));
		scene.idle(60);

		ElementLink<WorldSectionElement> layer1 = scene.world().showIndependentSection(util.select().fromTo(6, 1, 2, 7, 1, 2), Direction.DOWN);
		scene.world().moveSection(layer1, util.vector().of(-2, 0, -1), 0);
		scene.idle(40);

		scene.overlay().showText(80)
			.text("Pulse the Cannon Builder with power to toggle its attachment state.")
			.pointAt(util.vector().centerOf(3, 1, 1));
		scene.idle(20);
		BlockPos leverPos = util.grid().at(3, 1, 0);
		scene.world().showSection(util.select().position(leverPos), null);
		scene.idle(10);
		scene.world().modifyBlock(leverPos, setStateValue(POWERED, true), false);
		scene.effects().createRedstoneParticles(leverPos, 0xFF0000, 10);
		BlockPos headPos = util.grid().at(3, 2, 1);
		scene.world().modifyBlock(headPos, setStateValue(ATTACHED, true), false);
		scene.idle(15);
		scene.world().modifyBlock(leverPos, setStateValue(POWERED, false), false);
		scene.idle(15);
		scene.world().setKineticSpeed(builderGearDown, 16);
		scene.world().setKineticSpeed(builderGearUp, -32);

		scene.world().moveSection(builderPiston, util.vector().of(2, 0, 0), 32);
		scene.world().moveSection(layer1, util.vector().of(2, 0, 0), 32);
		scene.idle(40);

		scene.world().modifyBlock(leverPos, setStateValue(POWERED, true), false);
		scene.effects().createRedstoneParticles(leverPos, 0xFF0000, 10);
		scene.world().modifyBlock(headPos, setStateValue(ATTACHED, false), false);
		scene.idle(15);
		scene.world().modifyBlock(leverPos, setStateValue(POWERED, false), false);
		scene.idle(15);

		scene.world().setKineticSpeed(builderGearDown, -16);
		scene.world().setKineticSpeed(builderGearUp, 32);
		scene.world().moveSection(builderPiston, util.vector().of(-2, 0, 0), 32);
		scene.idle(40);

		ElementLink<WorldSectionElement> layer2 = scene.world().showIndependentSection(util.select().position(6, 1, 0), Direction.DOWN);
		scene.world().moveSection(layer2, util.vector().of(-2, 0, 1), 0);
		scene.idle(20);
		scene.world().modifyBlock(leverPos, setStateValue(POWERED, true), false);
		scene.effects().createRedstoneParticles(leverPos, 0xFF0000, 10);
		scene.world().modifyBlock(headPos, setStateValue(ATTACHED, true), false);
		scene.idle(15);
		scene.world().modifyBlock(leverPos, setStateValue(POWERED, false), false);
		scene.idle(15);
		scene.world().setKineticSpeed(builderGearDown, 16);
		scene.world().setKineticSpeed(builderGearUp, -32);

		scene.world().moveSection(builderPiston, util.vector().of(2, 0, 0), 32);
		scene.world().moveSection(layer2, util.vector().of(2, 0, 0), 32);
		scene.idle(40);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("When grabbing layers from built-up blocks, the outermost layer will always be grabbed")
			.colored(PonderPalette.RED)
			.pointAt(util.vector().topOf(6, 1, 1));
		scene.idle(20);

		scene.world().setKineticSpeed(builderGearDown, -16);
		scene.world().setKineticSpeed(builderGearUp, 32);
		scene.world().moveSection(builderPiston, util.vector().of(-2, 0, 0), 32);
		scene.world().moveSection(layer2, util.vector().of(-2, 0, 0), 32);
		scene.idle(40);

		scene.world().setKineticSpeed(builderGearDown, 16);
		scene.world().setKineticSpeed(builderGearUp, -32);
		scene.world().moveSection(builderPiston, util.vector().of(2, 0, 0), 32);
		scene.world().moveSection(layer2, util.vector().of(2, 0, 0), 32);
		scene.idle(40);

		scene.world().modifyBlock(leverPos, setStateValue(POWERED, true), false);
		scene.effects().createRedstoneParticles(leverPos, 0xFF0000, 10);
		scene.world().modifyBlock(headPos, setStateValue(ATTACHED, false), false);
		scene.idle(15);
		scene.world().modifyBlock(leverPos, setStateValue(POWERED, false), false);
		scene.idle(15);
		scene.world().setKineticSpeed(builderGearDown, -16);
		scene.world().setKineticSpeed(builderGearUp, 32);
		scene.world().moveSection(builderPiston, util.vector().of(-2, 0, 0), 32);
		scene.idle(60);

		scene.markAsFinished();
	}

	public static void makingQuickFiringBreeches(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_crafting/making_quick_firing_breeches", "Creating a Quick-Firing Breech");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		scene.idle(20);

		BlockPos breechPos = util.grid().at(2, 1, 2);
		scene.world().showSection(util.select().fromTo(breechPos, util.grid().at(2, 1, 4)), Direction.DOWN);
		scene.idle(20);

		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("Use a Quick-Firing Mechanism to convert a Sliding Breech into a Quick-Firing Breech.")
			.pointAt(util.vector().centerOf(breechPos));

		scene.idle(20);

		scene.overlay().showControls(util.vector().topOf(breechPos), Pointing.DOWN, 60).withItem(new ItemStack(CBCBlocks.CAST_IRON_SLIDING_BREECH));
		scene.idle(80);
		scene.overlay().showControls(util.vector().topOf(breechPos), Pointing.DOWN, 60).rightClick().withItem(new ItemStack(CBCBlocks.quickfiringMechanism()));
		scene.idle(80);
		scene.world().modifyBlock(breechPos, state -> CBCBlocks.quickfiringFor(state.getBlock(), state), true);
		scene.idle(60);

		scene.world().modifyBlock(breechPos, state -> CBCBlocks.slidingFor(state.getBlock(), state), false);

		Selection deployerGearDown = util.select().position(3, 0, 5);
		Selection deployerGearUp = util.select().fromTo(4, 1, 2, 4, 1, 5);
		scene.world().showSection(deployerGearDown, Direction.WEST);
		scene.idle(5);
		scene.world().showSection(deployerGearUp, Direction.WEST);
		scene.idle(15);

		BlockPos deployerPos = util.grid().at(4, 1, 2);
		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Deployers can also be used to create Quick-Firing Breeches.")
			.pointAt(util.vector().centerOf(deployerPos))
			.colored(PonderPalette.BLUE);
		scene.idle(20);

		ItemStack mechanism = new ItemStack(CBCBlocks.quickfiringMechanism());
		Selection deployer = util.select().position(deployerPos);
		scene.overlay().showControls(util.vector().topOf(deployerPos), Pointing.DOWN, 40).withItem(mechanism);
		scene.idle(30);
		scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class, tag -> tag.store("HeldItem", ItemStack.OPTIONAL_CODEC, mechanism));
		scene.idle(15);

		scene.world().setKineticSpeed(deployerGearDown, -16);
		scene.world().setKineticSpeed(deployerGearUp, 32);
		scene.world().moveDeployer(deployerPos, 1, 25);
		scene.idle(25);

		scene.world().modifyBlock(breechPos, state -> CBCBlocks.quickfiringFor(state.getBlock(), state), true);

		scene.world().moveDeployer(deployerPos, 0, 25);
		scene.idle(25);

		scene.world().hideSection(deployerGearDown, Direction.EAST);
		scene.idle(5);
		scene.world().hideSection(deployerGearUp, Direction.EAST);
		scene.idle(15);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Wrench a Quick-Firing Breech to revert it back to a Sliding Breech.")
			.pointAt(util.vector().centerOf(breechPos));

		scene.idle(20);

		scene.overlay().showControls(util.vector().topOf(breechPos), Pointing.DOWN, 60).rightClick().withItem(new ItemStack(AllItems.WRENCH)).rightClick();

		scene.idle(80);

		scene.world().modifyBlock(breechPos, state -> CBCBlocks.slidingFor(state.getBlock(), state), true);

		scene.idle(20);

		scene.markAsFinished();
	}

	public static void weldingCannons(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("cannon_crafting/cannon_welder", "Using the Cannon Welder");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		scene.world().showSection(util.select().fromTo(1, 1, 2, 3, 1, 2), Direction.DOWN);
		scene.idle(20);
		scene.world().setBlock(util.grid().at(3, 1, 2), CBCBlocks.CAST_IRON_CANNON_END.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.idle(5);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.CAST_IRON_CANNON_CHAMBER.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.idle(5);
		scene.world().setBlock(util.grid().at(1, 1, 2), CBCBlocks.CAST_IRON_CANNON_BARREL.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.idle(20);
		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("Cast iron, bronze and steel cannon blocks placed in survival will not connect to each other.")
			.pointAt(util.vector().centerOf(2, 1, 2))
			.placeNearTarget();
		Vec3 seam1 = util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.EAST);
		Vec3 seam2 = util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.WEST);
		scene.addInstruction(new HighlightValueBoxInstruction(seam1, util.vector().of(1 / 8f, 0.5, 0.5), 50));
		scene.addInstruction(new HighlightValueBoxInstruction(seam2, util.vector().of(1 / 8f, 0.5, 0.5), 50));
		scene.idle(75);

		scene.overlay().showText(50)
			.attachKeyFrame()
			.text("The Cannon Welder can quickly connect two cannon blocks at a time.");
		scene.idle(75);
		scene.overlay().showText(80)
			.text("Right-click two adjacent cannon blocks to weld them together.");
		scene.idle(20);
		AABB weld1 = new AABB(util.grid().at(3, 1, 2));
		AABB weld2 = weld1.expandTowards(-1, 0, 0);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.BLUE, weld1, weld1, 5);
		scene.idle(1);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.BLUE, weld1, weld2, 30);
		scene.idle(10);
		scene.overlay().showControls(seam1.add(0, 0.5, 0), Pointing.DOWN, 20).rightClick().withItem(PonderStuff.item("cannon_welder").getDefaultInstance());
		scene.idle(10);
		scene.effects().emitParticles(util.vector().centerOf(3, 1, 2), scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.LAVA, Vec3.ZERO), 5, 1);
		scene.world().modifyBlockEntityNBT(util.select().position(3, 1, 2), BlockEntity.class, weld(Direction.WEST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(2, 1, 2), BlockEntity.class, weld(Direction.EAST), true);
		scene.idle(40);

		AABB weld3 = new AABB(util.grid().at(2, 1, 2));
		AABB weld4 = weld3.expandTowards(-1, 0, 0);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.BLUE, weld3, weld3, 5);
		scene.idle(1);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.BLUE, weld3, weld4, 30);
		scene.idle(10);
		scene.overlay().showControls(seam2.add(0, 0.5, 0), Pointing.DOWN, 20).rightClick().withItem(PonderStuff.item("cannon_welder").getDefaultInstance());
		scene.idle(10);
		scene.effects().emitParticles(util.vector().centerOf(2, 1, 2), scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.LAVA, Vec3.ZERO), 5, 1);
		scene.world().modifyBlockEntityNBT(util.select().position(2, 1, 2), BlockEntity.class, weld(Direction.WEST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(1, 1, 2), BlockEntity.class, weld(Direction.EAST), true);
		scene.idle(40);

		scene.overlay().showText(140)
			.attachKeyFrame()
			.text("The cannon blocks must align, connect, have the same material, and have the same cannon type.")
			.colored(PonderPalette.BLUE);
		scene.idle(10);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.CAST_IRON_CANNON_CHAMBER.defaultBlockState().setValue(FACING, Direction.SOUTH), true);
		scene.overlay().showOutlineWithText(util.select().fromTo(2, 1, 2, 3, 1, 2), 120)
			.text("Invalid")
			.colored(PonderPalette.RED)
			.placeNearTarget();
		scene.idle(30);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.CAST_IRON_CANNON_END.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.idle(30);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.BRONZE_CANNON_CHAMBER.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.idle(30);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.CAST_IRON_AUTOCANNON_RECOIL_SPRING.defaultBlockState().setValue(FACING, Direction.WEST), true);
		scene.idle(45);

		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("By default, the Cannon Welder cannot weld some cannon materials and/or types together.")
			.colored(PonderPalette.RED);
		scene.idle(30);
		scene.world().setBlock(util.grid().at(3, 1, 2), CBCBlocks.WROUGHT_IRON_CANNON_END.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.WROUGHT_IRON_CANNON_CHAMBER.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().setBlock(util.grid().at(1, 1, 2), CBCBlocks.WROUGHT_IRON_CANNON_CHAMBER.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.idle(5);
		scene.overlay().showOutline(PonderPalette.RED, new Object(), util.select().fromTo(1, 1, 2, 3, 1, 2), 50);
		scene.idle(30);
		scene.world().setBlock(util.grid().at(3, 1, 2), CBCBlocks.NETHERSTEEL_SCREW_BREECH.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.NETHERSTEEL_CANNON_CHAMBER.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().setBlock(util.grid().at(1, 1, 2), CBCBlocks.NETHERSTEEL_CANNON_BARREL.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.idle(15);

		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("The Cannon Welder can weld different types of cannon.")
			.pointAt(util.vector().centerOf(2, 1, 2))
			.placeNearTarget();
		scene.idle(20);
		scene.world().setBlock(util.grid().at(3, 1, 2), CBCBlocks.STEEL_AUTOCANNON_BREECH.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.STEEL_AUTOCANNON_RECOIL_SPRING.defaultBlockState().setValue(FACING, Direction.WEST), true);
		scene.world().setBlock(util.grid().at(1, 1, 2), CBCBlocks.STEEL_AUTOCANNON_BARREL.defaultBlockState().setValue(FACING, Direction.WEST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(3, 1, 2), BlockEntity.class, weld(Direction.WEST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(2, 1, 2), BlockEntity.class, weld(Direction.EAST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(2, 1, 2), BlockEntity.class, weld(Direction.WEST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(1, 1, 2), BlockEntity.class, weld(Direction.EAST), true);
		scene.idle(40);
		scene.world().setBlock(util.grid().at(3, 1, 2), CBCBlocks.CAST_IRON_CANNON_END.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().setBlock(util.grid().at(2, 1, 2), CBCBlocks.CAST_IRON_CANNON_CHAMBER.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().setBlock(util.grid().at(1, 1, 2), CBCBlocks.CAST_IRON_CANNON_BARREL.defaultBlockState().setValue(FACING, Direction.EAST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(3, 1, 2), BlockEntity.class, weld(Direction.WEST), true);
		scene.world().modifyBlockEntityNBT(util.select().position(2, 1, 2), BlockEntity.class, weld(Direction.EAST), true);
		scene.idle(40);

		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("Welding cannon blocks together can weaken certain types of cannon.")
			.colored(PonderPalette.RED)
			.pointAt(seam1)
			.placeNearTarget();
		scene.idle(75);
		scene.overlay().showText(60)
			.text("It is recommended to craft and move cannon pieces in their entirety instead.")
			.colored(PonderPalette.BLUE);
		scene.idle(80);

		scene.markAsFinished();
	}

	public static void quickFiringBreechLoading(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("cannon_kinetics/quick_firing_breech", "Loading a Quick-Firing Breech");
		scene.configureBasePlate(1, 0, 7);
		scene.showBasePlate();
		scene.idle(20);

		BlockPos breechPos = util.grid().at(4, 3, 2);
		Selection breechSel = util.select().position(breechPos);
		scene.world().modifyBlockEntityNBT(breechSel, QuickfiringBreechBlockEntity.class, compoundTag -> {
			compoundTag.putBoolean("InPonder", true);
		});

		scene.world().showSection(util.select().fromTo(breechPos, util.grid().at(4, 1, 4)), Direction.DOWN);
		scene.idle(20);

		scene.overlay().showText(60)
			.text("The Quick-Firing Breech allows fast reloading of assembled big cannons.")
			.pointAt(util.vector().centerOf(breechPos));
		scene.idle(80);

		BlockPos assembleLeverPos = util.grid().at(4, 1, 2);
		BlockPos fireLeverPos = util.grid().at(4, 1, 4);

		scene.overlay().showControls(util.vector().blockSurface(assembleLeverPos.west(), Direction.EAST), Pointing.LEFT, 40)
			.rightClick();

		scene.world().modifyBlock(assembleLeverPos, state -> state.setValue(LeverBlock.POWERED, true), false);
		scene.effects().createRedstoneParticles(assembleLeverPos, 0xFF0000, 10);

		scene.idle(20);

		scene.overlay().showText(60)
			.text("The Quick-Firing Breech can be opened and closed by right clicking the side of the breech.")
			.pointAt(util.vector().centerOf(breechPos));
		scene.idle(30);
		scene.overlay().showControls(util.vector().blockSurface(breechPos.east(), Direction.WEST), Pointing.RIGHT, 40)
			.rightClick();
		scene.idle(40);
		animateQFBHack(scene, breechSel, false);
		scene.idle(35);

		scene.overlay().showText(60)
			.text("First, load the projectile by right clicking the back of the open breech.")
			.pointAt(util.vector().centerOf(breechPos));
		scene.idle(80);

		scene.overlay().showControls(util.vector().blockSurface(breechPos.west(), Direction.EAST), Pointing.LEFT, 40)
			.withItem(new ItemStack(CBCBlocks.SOLID_SHOT))
			.rightClick();
		scene.idle(60);

		scene.overlay().showText(60)
			.text("Then load the propellant and close the breech.")
			.pointAt(util.vector().centerOf(breechPos));
		scene.idle(80);

		scene.overlay().showText(60)
			.text("Big Cartridges are recommended for faster reloading.")
			.colored(PonderPalette.BLUE)
			.pointAt(util.vector().centerOf(breechPos));
		scene.idle(30);
		scene.overlay().showControls(util.vector().blockSurface(breechPos.west(), Direction.EAST), Pointing.LEFT, 30)
			.withItem(BigCartridgeBlockItem.withPower(CBCBlocks.BIG_CARTRIDGE.asItem(), 4))
			.rightClick();
		scene.idle(40);

		scene.overlay().showControls(util.vector().blockSurface(breechPos.east(), Direction.WEST), Pointing.RIGHT,20).rightClick();
		animateQFBHack(scene, breechSel, true);
		scene.idle(35);

		scene.overlay().showText(40)
			.attachKeyFrame()
			.text("The big cannon can then be fired.");
		scene.idle(60);

		scene.rotateCameraY(180.0f);
		scene.idle(20);

		scene.overlay().showControls(util.vector().blockSurface(fireLeverPos, Direction.WEST), Pointing.RIGHT, 40)
			.rightClick();
		scene.idle(60);

		scene.world().modifyBlock(fireLeverPos, state -> state.setValue(LeverBlock.POWERED, true), false);
		scene.effects().createRedstoneParticles(fireLeverPos, 0xFF0000, 10);
		scene.effects().emitParticles(util.vector().of(4, 2.5, 5.1), scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.CAMPFIRE_COSY_SMOKE, util.vector().of(0d, 0d, 1d)), 1, 10);
		scene.idle(60);

		scene.rotateCameraY(180.0f);
		scene.idle(20);

		scene.overlay().showText(60)
			.text("Remaining munitions such as spent Big Cartridge cases will be automatically ejected.")
			.colored(PonderPalette.GREEN)
			.pointAt(util.vector().centerOf(breechPos))
			.attachKeyFrame();

		animateQFBHack(scene, breechSel, false);

		scene.overlay().showControls(util.vector().blockSurface(breechPos.east(), Direction.EAST), Pointing.RIGHT, 40)
			.rightClick();
		scene.idle(60);
		animateQFBHack(scene, breechSel, true);
		scene.idle(40);

		scene.markAsFinished();
	}

	public static void addingTracers(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("munitions/adding_tracers", "Adding tracers to big cannon projectiles");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		BlockPos munitionPos = util.grid().at(2, 1, 3);
		Selection munitionSel = util.select().position(munitionPos);
		scene.idle(20);
		scene.world().showSection(munitionSel, Direction.NORTH);
		scene.idle(30);

		scene.overlay().showText(80)
			.text("In addition to autocannon munitions, tracers can also be added to big cannon projectiles.")
			.pointAt(util.vector().centerOf(2, 1, 3));
		scene.idle(40);

		scene.overlay().showControls(util.vector().blockSurface(munitionPos, Direction.NORTH), Pointing.DOWN, 60)
			.rightClick()
			.withItem(new ItemStack(ProjectileBlock.tracerTip()));
		scene.idle(20);
        scene.world().modifyBlock(munitionPos, state -> state.setValue(ProjectileBlock.TRACER, true), false);
		scene.idle(55);

		scene.overlay().showText(50)
			.text("Unlike fuzing, tracer tips can be applied to any side of the projectile block.")
			.colored(PonderPalette.BLUE);
		scene.idle(65);

		Selection kineticSel = util.select().fromTo(2, 1, 1, 5, 1, 1);
		Selection largeCog = util.select().position(5, 0, 2);
		scene.world().showSection(kineticSel, Direction.WEST);
		scene.world().showSection(largeCog, Direction.WEST);

		scene.world().modifyBlock(munitionPos, state -> state.setValue(ProjectileBlock.TRACER, false), false);
		BlockPos deployerPos = util.grid().at(2, 1, 1);
		scene.world().modifyBlockEntityNBT(util.select().position(deployerPos), DeployerBlockEntity.class, tag -> tag.store("HeldItem", ItemStack.OPTIONAL_CODEC, new ItemStack(ProjectileBlock.tracerTip())));

		scene.world().setKineticSpeed(kineticSel, 32.0f);
		scene.world().setKineticSpeed(largeCog, -16.0f);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("As with fuzing, tracer application can be automated with Deployers.")
			.pointAt(util.vector().centerOf(deployerPos));
		scene.idle(90);
		scene.world().moveDeployer(deployerPos, 1, 25);
		scene.idle(26);
		scene.world().modifyBlockEntityNBT(util.select().position(deployerPos), DeployerBlockEntity.class, tag -> tag.store("HeldItem", ItemStack.OPTIONAL_CODEC, ItemStack.EMPTY));
        scene.world().modifyBlock(munitionPos, state -> state.setValue(ProjectileBlock.TRACER, true), false);
		scene.world().moveDeployer(deployerPos, -1, 25);
		scene.idle(46);

		scene.markAsFinished();
	}

	private static <T extends Comparable<T>> UnaryOperator<BlockState> setStateValue(Property<T> property, T value) {
		return state -> state.hasProperty(property) ? state.setValue(property, value) : state;
	}

	private static Consumer<CompoundTag> weld(Direction dir) {
		return tag -> {
			for (String key : new String[]{"Welds", "Connections"}) {
				ListTag faces = tag.getListOrEmpty(key).copy();
				faces.add(StringTag.valueOf(dir.getSerializedName()));
				tag.put(key, faces);
			}
		};
	}

	private static void animateQFBHack(SceneBuilder scene, Selection breechSel, boolean close) {
		for (int i = 0; i <= 5; i++) {
			int step = i;
			scene.world().modifyBlockEntityNBT(breechSel, QuickfiringBreechBlockEntity.class, tag -> {
				tag.putBoolean("InPonder", true);
				tag.putInt("OpenDirection", 0);
				tag.putInt("OpenProgress", close ? 5 - step : step);
			});
			scene.idle(1);
		}
	}
}
