package rbasamoyai.createbigcannons.client.ponder;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.zurrtum.create.content.kinetics.deployer.DeployerBlockEntity;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock;
import com.zurrtum.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.zurrtum.create.client.foundation.ponder.CreateSceneBuilder;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.ponder.api.ParticleEmitter;
import com.zurrtum.create.client.ponder.api.PonderPalette;
import com.zurrtum.create.client.ponder.api.element.ElementLink;
import com.zurrtum.create.client.ponder.api.element.WorldSectionElement;
import com.zurrtum.create.client.ponder.api.scene.SceneBuilder;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import com.zurrtum.create.client.ponder.api.scene.Selection;
import com.zurrtum.create.client.ponder.foundation.instruction.FadeOutOfSceneInstruction;
import com.zurrtum.create.client.ponder.foundation.instruction.HighlightValueBoxInstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastBlockEntity;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastMouldBlock;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCFluids;
import rbasamoyai.createbigcannons.index.CBCItems;

public class CannonCraftingScenes {
	public static void cannonCasting(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_crafting/cannon_casting", "Cannon Casting");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		scene.world().modifyBlockEntityNBT(util.select().fromTo(2, 2, 2, 2, 3, 2), CannonCastBlockEntity.class, setUnfinishedCannonShape(CannonCastShape.MEDIUM));

		scene.idle(15);
		int placeDelay = 3;
		scene.world().showSection(util.select().position(3, 1, 1), Direction.DOWN);
		scene.idle(placeDelay);
		scene.world().showSection(util.select().position(2, 1, 1), Direction.DOWN);
		scene.idle(placeDelay);
		scene.world().showSection(util.select().position(1, 1, 1), Direction.DOWN);
		scene.idle(placeDelay);
		scene.world().showSection(util.select().position(1, 1, 2), Direction.DOWN);
		scene.idle(placeDelay);
		scene.world().showSection(util.select().position(1, 1, 3), Direction.DOWN);
		scene.idle(placeDelay);
		scene.world().showSection(util.select().position(2, 1, 3), Direction.DOWN);
		scene.idle(placeDelay);
		scene.world().showSection(util.select().position(3, 1, 3), Direction.DOWN);
		scene.idle(placeDelay);
		scene.world().showSection(util.select().position(3, 1, 2), Direction.DOWN);
		scene.idle(placeDelay + 15);

		Vec3 castCenter = util.vector().centerOf(2, 1, 2);
		scene.overlay().showText(60)
			.text("Cannon Casts are the first block recipe for cannon blocks.")
			.pointAt(castCenter);
		scene.idle(80);

		scene.overlay().showText(60)
			.text("Use a cannon mould to build a cast layer.")
			.pointAt(castCenter);
		scene.idle(40);

		scene.overlay().showControls(util.vector().topOf(2, 1, 2), Pointing.DOWN, 10).withItem(new ItemStack(PonderStuff.block("medium_cast_mould")));
		scene.idle(15);
		scene.world().showSection(util.select().position(2, 1, 2), null);
		scene.idle(30);

		scene.overlay().showControls(util.vector().topOf(2, 1, 2), Pointing.DOWN, 10).withItem(new ItemStack(CBCBlocks.CASTING_SAND));
		scene.idle(15);
		scene.world().modifyBlock(util.grid().at(2, 1, 2), setStateValue(CannonCastMouldBlock.SAND, true), false);
		ParticleEmitter mouldSandEmitter = scene.effects().simpleParticleEmitter(new BlockParticleOption(ParticleTypes.BLOCK, CBCBlocks.CASTING_SAND.defaultBlockState()), util.vector().of(0, 1, 0));
		scene.effects().emitParticles(castCenter.add(0, 1, 0), mouldSandEmitter, 10, 1);
		scene.idle(30);

		scene.overlay().showControls(util.vector().topOf(2, 1, 2), Pointing.DOWN, 10).rightClick();
		scene.idle(15);
		scene.world().hideSection(util.select().fromTo(1, 1, 1, 3, 1, 3), null);
		ElementLink<WorldSectionElement> cast = scene.world().showIndependentSectionImmediately(util.select().fromTo(1, 2, 1, 3, 2, 3));
		scene.world().moveSection(cast, util.vector().of(0, -1, 0), 0);
		scene.idle(30);

		Selection deployerGearDown = util.select().position(5, 0, 1);
		Selection deployerGearUp = util.select().position(5, 1, 0);
		Selection deployerGearReverse = util.select().fromTo(2, 2, 0, 5, 2, 0);
		scene.world().showSection(deployerGearDown, Direction.NORTH);
		scene.idle(5);
		scene.world().showSection(deployerGearUp, Direction.DOWN);
		scene.idle(5);
		scene.world().showSection(deployerGearReverse, Direction.DOWN);
		scene.idle(30);

		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("Deployers can also interact with cannon casts.")
			.colored(PonderPalette.BLUE)
			.pointAt(util.vector().centerOf(2, 2, 0));
		scene.idle(20);

		ElementLink<WorldSectionElement> reusedFirstLayer = scene.world().showIndependentSection(util.select().fromTo(1, 1, 1, 3, 1, 3).substract(util.select().position(2, 1, 2)), Direction.DOWN);
		scene.world().moveSection(reusedFirstLayer, util.vector().of(0, 1, 0), 0);
		scene.idle(30);

		BlockPos deployerPos = util.grid().at(2, 2, 0);
		Selection deployer = util.select().position(deployerPos);
		scene.overlay().showControls(util.vector().topOf(2, 2, 0), Pointing.DOWN, 10).withItem(new ItemStack(PonderStuff.block("medium_cast_mould")));
		scene.idle(15);
		scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class, putItemInDeployer(new ItemStack(PonderStuff.block("medium_cast_mould")), scene));
		scene.idle(10);

		scene.world().setKineticSpeed(deployerGearDown, 16);
		scene.world().setKineticSpeed(deployerGearUp, -32);
		scene.world().setKineticSpeed(deployerGearReverse, 32);
		scene.world().moveDeployer(deployerPos, 1, 25);
		scene.idle(26);
		scene.world().modifyBlock(util.grid().at(2, 1, 2), setStateValue(CannonCastMouldBlock.SAND, false), false);
		scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class, putItemInDeployer(ItemStack.EMPTY, scene));
		ElementLink<WorldSectionElement> reusedFirstLayerCore = scene.world().showIndependentSectionImmediately(util.select().position(2, 1, 2));
		scene.world().moveSection(reusedFirstLayerCore, util.vector().of(0, 1, 0), 0);
		scene.world().moveDeployer(deployerPos, -1, 25);
		scene.idle(36);

		scene.overlay().showControls(util.vector().topOf(2, 2, 0), Pointing.DOWN, 10).withItem(new ItemStack(CBCBlocks.CASTING_SAND));
		scene.idle(15);
		scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class, putItemInDeployer(new ItemStack(CBCBlocks.CASTING_SAND), scene));
		scene.idle(10);
		scene.world().moveDeployer(deployerPos, 1, 25);
		scene.idle(26);
		scene.world().modifyBlock(util.grid().at(2, 1, 2), setStateValue(CannonCastMouldBlock.SAND, true), false);
		scene.effects().emitParticles(castCenter.add(0, 2, 0), mouldSandEmitter, 10, 1);
		scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class, putItemInDeployer(ItemStack.EMPTY, scene));
		scene.world().moveDeployer(deployerPos, -1, 25);
		scene.idle(36);

		scene.world().moveDeployer(deployerPos, 1, 25);
		scene.idle(26);
		scene.addInstruction(new FadeOutOfSceneInstruction<>(0, null, reusedFirstLayer));
		scene.addInstruction(new FadeOutOfSceneInstruction<>(0, null, reusedFirstLayerCore));
		ElementLink<WorldSectionElement> cast2 = scene.world().showIndependentSectionImmediately(util.select().fromTo(1, 3, 1, 3, 3, 3));
		scene.world().moveSection(cast2, util.vector().of(0, -1, 0), 0);
		scene.world().moveDeployer(deployerPos, -1, 25);
		scene.idle(36);
		scene.world().hideSection(deployerGearDown.add(deployerGearUp).add(deployerGearReverse), Direction.EAST);
		scene.idle(20);

		scene.addKeyframe();

		scene.world().showSection(util.select().fromTo(0, 1, 2, 0, 2, 2), Direction.DOWN);
		ElementLink<WorldSectionElement> upperLayer = scene.world().showIndependentSection(util.select().fromTo(0, 4, 2, 2, 4, 2), Direction.DOWN);
		scene.world().moveSection(upperLayer, util.vector().of(0, -1, 0), 0);
		Selection pumpGear = util.select().fromTo(2, 1, 5, 2, 4, 5);
		Selection pumpGear1 = util.select().position(1, 4, 5).add(util.select().position(1, 4, 3));
		Selection pumpGear2 = util.select().position(1, 4, 4).add(util.select().position(1, 4, 2));
		scene.world().showSectionAndMerge(pumpGear, Direction.DOWN, upperLayer);
		scene.idle(5);
		scene.world().showSectionAndMerge(pumpGear1, Direction.EAST, upperLayer);
		scene.idle(5);
		scene.world().showSectionAndMerge(util.select().position(1, 4, 4), Direction.EAST, upperLayer);
		scene.idle(30);

		scene.world().setKineticSpeed(pumpGear, 16);
		scene.world().setKineticSpeed(pumpGear1, -16);
		scene.world().setKineticSpeed(pumpGear2, 16);
		scene.world().propagatePipeChange(util.grid().at(1, 4, 2));
		scene.idle(15);

		scene.overlay().showText(60)
			.text("Fill the cast with molten metal to start the casting process.")
			.colored(PonderPalette.GREEN);
		scene.idle(20);

		BlockPos tankPos = util.grid().at(0, 1, 2);
		BlockPos castPos = util.grid().at(2, 2, 2);
		for (int i = 0; i < 24; ++i) {
			scene.world().modifyBlockEntity(tankPos, FluidTankBlockEntity.class, tank ->
				tank.getTankInventory().removeStack(0, 144 * 81));
			scene.idle(5);
		}
		scene.idle(40);

		scene.world().hideIndependentSection(upperLayer, Direction.UP);
		scene.world().hideSection(pumpGear, Direction.UP);
		scene.world().hideSection(util.select().fromTo(0, 1, 2, 0, 2, 2), Direction.UP);
		scene.idle(30);

		scene.rotateCameraY(90);
		scene.idle(15);
		Selection comparatorSel = util.select().fromTo(4, 1, 2, 5, 1, 2).add(util.select().position(5, 0, 2));
		scene.world().showSection(comparatorSel, Direction.DOWN);
		scene.world().modifyBlock(util.grid().at(4, 1, 2), setStateValue(ComparatorBlock.POWERED, true), false);
		scene.world().modifyBlockEntityNBT(util.select().position(5, 1, 2), NixieTubeBlockEntity.class, tag -> tag.putInt("RedstoneStrength", 14));
		scene.idle(20);
		Vec3 comparator = util.vector().centerOf(4, 1, 2);
		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("Cannon casts output a signal that can be read by comparators.")
			.pointAt(comparator);
		scene.idle(80);
		scene.overlay().showText(80)
			.text("They output a signal from 0 to 14 measuring how full the cast is, and 15 when the cast is finished.")
			.pointAt(comparator);
		scene.idle(100);
		scene.world().hideSection(comparatorSel, Direction.UP);
		scene.idle(30);
		scene.rotateCameraY(-90);
		scene.idle(15);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("After being completely filled up, the cannon cast takes some time to solidify.")
			.pointAt(util.vector().topOf(2, 2, 2));
		scene.idle(100);
		scene.overlay().showText(80)
			.text("Nethersteel takes longer to solidify than the other metals.")
			.colored(PonderPalette.RED);
		scene.idle(120);

		Selection innerCast = util.select().fromTo(2, 2, 2, 2, 3, 2);
		scene.world().setBlocks(util.select().fromTo(1, 2, 1, 3, 3, 3).substract(innerCast), CBCBlocks.FINISHED_CANNON_CAST.defaultBlockState(), false);
		scene.world().setBlocks(innerCast, PonderStuff.block("unbored_cast_iron_cannon_chamber").defaultBlockState().trySetValue(FACING, Direction.UP), false);
		scene.idle(20);

		scene.overlay().showText(80)
			.text("The finished cannon cast can be removed by breaking or interacting with it.")
			.pointAt(util.vector().blockSurface(util.grid().at(1, 2, 1), Direction.WEST));
		scene.idle(20);
		scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 2, 1), Direction.NORTH), Pointing.RIGHT, 20).leftClick();
		scene.idle(30);
		scene.world().setBlocks(util.select().fromTo(1, 3, 1, 3, 3, 3).substract(innerCast), Blocks.AIR.defaultBlockState(), true);
		scene.idle(80);

		deployerGearUp = util.select().fromTo(3, 1, 0, 5, 1, 0);
		BlockPos deployerPos1 = util.grid().at(3, 1, 0);
		scene.world().showSection(deployerGearDown, Direction.NORTH);
		scene.idle(5);
		scene.world().showSection(deployerGearUp, Direction.DOWN);
		scene.world().setKineticSpeed(deployerGearUp, -32);
		scene.idle(30);
		scene.overlay().showText(60)
			.text("It is possible to automate the removal of finished casts.")
			.colored(PonderPalette.BLUE)
			.pointAt(util.vector().centerOf(3, 1, 0));
		scene.idle(20);
		scene.world().moveDeployer(deployerPos1, 1, 25);
		scene.idle(26);
		scene.world().setBlocks(util.select().fromTo(1, 2, 1, 3, 2, 3).substract(innerCast), Blocks.AIR.defaultBlockState(), true);
		scene.world().moveDeployer(deployerPos1, -1, 25);
		scene.idle(36);

		scene.overlay().showText(60)
			.attachKeyFrame()
			.text("Smaller cannons such as autocannons shed the casting sand automatically.")
			.colored(PonderPalette.BLUE);
		scene.idle(80);

		scene.markAsFinished();
	}

	public static void incompleteCannonBlocks(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_crafting/incomplete_cannon_blocks", "Incomplete Cannon Blocks");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();
		scene.idle(20);

		scene.world().showSection(util.select().fromTo(2, 1, 1, 2, 1, 4), Direction.DOWN);
		scene.idle(20);

		BlockPos incompletePos = util.grid().at(2, 1, 2);
		scene.overlay().showText(60)
			.text("Some bored cannon blocks need additional items to be completed.")
			.pointAt(util.vector().centerOf(incompletePos));
		scene.idle(80);

		scene.overlay().showText(120)
			.text("These are usually cannon breech blocks.")
			.colored(PonderPalette.BLUE);
		scene.idle(20);

		scene.overlay().showControls(util.vector().topOf(incompletePos), Pointing.DOWN, 40).withItem(new ItemStack(PonderStuff.block("incomplete_cast_iron_sliding_breech")));
		scene.idle(60);

		scene.world().modifyBlock(util.grid().at(2, 1, 4), copyPropertyTo(FACING, CBCBlocks.STEEL_CANNON_BARREL.defaultBlockState()), true);
		scene.world().modifyBlock(util.grid().at(2, 1, 3), copyPropertyTo(FACING, CBCBlocks.STEEL_CANNON_CHAMBER.defaultBlockState()), true);
		scene.world().modifyBlock(incompletePos, copyPropertyTo(FACING, PonderStuff.block("incomplete_steel_screw_breech").defaultBlockState()), true);
		scene.overlay().showControls(util.vector().topOf(incompletePos), Pointing.DOWN, 40).withItem(new ItemStack(PonderStuff.block("incomplete_steel_screw_breech")));
		scene.idle(60);

		scene.world().modifyBlock(util.grid().at(2, 1, 4), copyPropertyTo(FACING, CBCBlocks.CAST_IRON_CANNON_BARREL.defaultBlockState()), true);
		scene.world().modifyBlock(util.grid().at(2, 1, 3), copyPropertyTo(FACING, CBCBlocks.CAST_IRON_CANNON_CHAMBER.defaultBlockState()), true);
		scene.world().modifyBlock(incompletePos, copyPropertyTo(FACING, PonderStuff.block("incomplete_cast_iron_sliding_breech").defaultBlockState().trySetValue(ALONG_FIRST, true)), true);
		scene.idle(20);

		scene.addKeyframe();

		scene.overlay().showText(60)
			.text("Use the listed items on the block to complete it.")
			.pointAt(util.vector().centerOf(incompletePos))
			.colored(PonderPalette.GREEN);
		scene.idle(20);

		scene.overlay().showControls(util.vector().topOf(incompletePos), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(AllBlocks.SHAFT));
		scene.idle(10);
		scene.world().modifyBlock(incompletePos, setStateValue(rbasamoyai.createbigcannons.crafting.IncompleteBreechBlock.Staged.STAGE, 1), false);
		scene.idle(40);

		Selection deployerGearDown = util.select().position(3, 0, 5);
		Selection deployerGearUp = util.select().fromTo(4, 1, 2, 4, 1, 5);
		scene.world().showSection(deployerGearDown, Direction.WEST);
		scene.idle(5);
		scene.world().showSection(deployerGearUp, Direction.WEST);
		scene.idle(15);

		BlockPos deployerPos = util.grid().at(4, 1, 2);
		scene.overlay().showText(80)
			.text("Deployers can also complete incomplete cannon blocks.")
			.pointAt(util.vector().centerOf(deployerPos))
			.colored(PonderPalette.BLUE);
		scene.idle(20);
		ItemStack breechblock = new ItemStack(PonderStuff.item("cast_iron_sliding_breechblock"));
		Selection deployer = util.select().position(deployerPos);
		scene.overlay().showControls(util.vector().topOf(deployerPos), Pointing.DOWN, 40).withItem(breechblock);
		scene.idle(30);
		scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class, tag -> tag.store("HeldItem", ItemStack.OPTIONAL_CODEC, breechblock));
		scene.idle(15);

		scene.world().setKineticSpeed(deployerGearDown, -16);
		scene.world().setKineticSpeed(deployerGearUp, 32);
		scene.world().moveDeployer(deployerPos, 1, 25);
		scene.idle(25);

		scene.world().modifyBlock(incompletePos, copyPropertyTo(FACING, CBCBlocks.CAST_IRON_SLIDING_BREECH.defaultBlockState().trySetValue(ALONG_FIRST, true)), false);

		scene.idle(10);
		scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class, tag -> tag.put("HeldItem", new CompoundTag()));
		scene.world().setKineticSpeed(deployerGearDown, 16);
		scene.world().setKineticSpeed(deployerGearUp, -32);
		scene.world().moveDeployer(deployerPos, -1, 25);
		scene.idle(35);

		scene.markAsFinished();
	}

	public static void cannonBoring(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_crafting/cannon_boring", "Boring Holes in Cast Cannons");
		scene.configureBasePlate(6, 0, 3);
		scene.world().showSection(util.select().cuboid(util.grid().zero(), util.grid().at(9, 0, 3)), Direction.UP);

		Selection latheGearDown = util.select().position(9, 0, 0);
		Selection latheGearUp = util.select().fromTo(9, 1, 1, 8, 1, 1);
		scene.world().showSection(latheGearDown, Direction.UP);
		scene.world().showSection(latheGearUp, Direction.UP);
		ElementLink<WorldSectionElement> cannonPiece = scene.world().showIndependentSection(util.select().fromTo(7, 1, 1, 5, 1, 1), Direction.UP);

		int rpm = -32 * 360;
		scene.world().setKineticSpeed(latheGearDown, 16);
		scene.world().setKineticSpeed(latheGearUp, -32);
		scene.world().rotateBearing(util.grid().at(8, 1, 1), rpm, 1200);
		scene.world().rotateSection(cannonPiece, rpm, 0, 0, 1200);
		scene.idle(10);

		Selection drillGearDown = util.select().position(4, 0, 3);
		Selection drillGearUp = util.select().fromTo(3, 1, 0, 3, 1, 3).add(util.select().position(3, 2, 2));
		scene.world().showSection(drillGearDown, Direction.NORTH);
		scene.world().showSection(drillGearUp, Direction.NORTH);
		ElementLink<WorldSectionElement> drillPiston = scene.world().showIndependentSection(util.select().fromTo(0, 3, 1, 4, 3, 1), Direction.NORTH);
		scene.world().moveSection(drillPiston, util.vector().of(0, -2, 0), 0);

		scene.idle(30);

		scene.overlay().showText(60)
			.text("Cannon Drills are used to bore out cast cannons.")
			.pointAt(util.vector().centerOf(3, 1, 1));
		scene.idle(60);

		drillGearUp.add(util.select().position(2, 2, 2));
		Selection pump = util.select().position(2, 2, 1);
		scene.world().showSection(util.select().fromTo(0, 1, 1, 2, 2, 2), Direction.DOWN);
		scene.world().showSection(util.select().position(3, 2, 1), Direction.DOWN);
		scene.idle(20);
		scene.world().setKineticSpeed(drillGearUp, -32);
		scene.world().setKineticSpeed(pump, 32);
		scene.idle(10);
		scene.overlay().showText(80)
			.text("In addition to rotational force, they require water to operate, and consume more as they speed up.")
			.pointAt(util.vector().topOf(0, 1, 2))
			.colored(PonderPalette.BLUE);
		scene.idle(80);

		scene.addKeyframe();

		scene.world().setKineticSpeed(drillGearDown, 16);
		scene.world().setKineticSpeed(drillGearUp, -32);
		scene.world().moveSection(drillPiston, util.vector().of(1, 0, 0), 8);
		scene.idle(8);

		scene.world().moveSection(drillPiston, util.vector().of(2, 0, 0), 213);
		scene.world().propagatePipeChange(util.grid().at(2, 2, 1));
		scene.idle(20);

		scene.overlay().showText(60)
			.text("The speed of the drill must match the speed of the lathe to do work.")
			.pointAt(util.vector().blockSurface(util.grid().at(5, 1, 1), Direction.WEST))
			.colored(PonderPalette.RED);
		scene.idle(87);

		scene.addKeyframe();

		scene.world().modifyBlock(util.grid().at(5, 1, 1), copyPropertyTo(FACING, CBCBlocks.CAST_IRON_CANNON_BARREL.defaultBlockState()), false);
		scene.idle(20);
		scene.overlay().showText(60)
			.text("Bored cannon blocks drop scrap items.")
			.pointAt(util.vector().centerOf(5, 1, 1))
			.colored(PonderPalette.GREEN);
		scene.idle(20);

		scene.overlay().showControls(util.vector().centerOf(5, 1, 1), Pointing.DOWN, 40).withItem(new ItemStack(PonderStuff.item("cast_iron_nugget")));
		scene.idle(67);

		scene.world().modifyBlock(util.grid().at(6, 1, 1), copyPropertyTo(FACING, CBCBlocks.CAST_IRON_CANNON_CHAMBER.defaultBlockState()), false);
		scene.idle(10);

		scene.world().setKineticSpeed(drillGearDown, -16);
		scene.world().setKineticSpeed(drillGearUp, 32);
		scene.world().moveSection(drillPiston, util.vector().of(-3, 0, 0), 24);
		scene.idle(20);

		scene.markAsFinished();
	}

	private static <T extends Comparable<T>> UnaryOperator<BlockState> copyPropertyTo(Property<T> property, BlockState newState) {
		return state -> state.hasProperty(property) && newState.hasProperty(property) ? newState.trySetValue(property, state.getValue(property)) : newState;
	}

	private static <T extends Comparable<T>> UnaryOperator<BlockState> setStateValue(Property<T> property, T value) {
		return state -> state.hasProperty(property) ? state.trySetValue(property, value) : state;
	}

	private static Consumer<CompoundTag> putItemInDeployer(ItemStack stack, SceneBuilder scene) {
		return tag -> tag.store("HeldItem", ItemStack.OPTIONAL_CODEC, stack);
	}

	private static Consumer<CompoundTag> setUnfinishedCannonShape(CannonCastShape shape) {
		return tag -> tag.putString("Shape", shape.id());
	}





	private static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction> FACING = BlockStateProperties.FACING;

	private static final BooleanProperty POWERED = BlockStateProperties.POWERED;


	private static final BooleanProperty ALONG_FIRST = DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;
}
