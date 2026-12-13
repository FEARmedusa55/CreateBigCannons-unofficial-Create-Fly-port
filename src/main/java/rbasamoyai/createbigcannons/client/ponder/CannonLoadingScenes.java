package rbasamoyai.createbigcannons.client.ponder;

import com.google.common.collect.Lists;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.kinetics.deployer.DeployerBlockEntity;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmBlockEntity.Phase;
import com.zurrtum.create.client.foundation.ponder.CreateSceneBuilder;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.client.ponder.api.ParticleEmitter;
import com.zurrtum.create.client.ponder.api.PonderPalette;
import com.zurrtum.create.client.ponder.api.element.ElementLink;
import com.zurrtum.create.client.ponder.api.element.WorldSectionElement;
import com.zurrtum.create.client.ponder.api.scene.SceneBuilder;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import com.zurrtum.create.client.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannon_loading.CannonLoaderBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBreechBlockEntity;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCDataComponents;
import rbasamoyai.createbigcannons.index.CBCItems;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;

public class CannonLoadingScenes {
	public static void loadingBigCannons(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cannon_loader/loading_big_cannons", "Loading Big Cannons");
		scene.configureBasePlate(0, 0, 9);
		scene.scaleSceneView(0.8f);
		scene.showBasePlate();

		BlockPos loaderPos = util.grid().at(4, 1, 2);
		BlockPos crankPos = util.grid().at(3, 1, 2);
		scene.world().modifyBlocks(util.select().position(loaderPos), state -> state.trySetValue(CannonLoaderBlock.MOVING, true), false);
		scene.world().showSection(util.select().fromTo(crankPos, loaderPos), Direction.DOWN);
		ElementLink<WorldSectionElement> ramrod = scene.world().showIndependentSection(util.select().fromTo(4, 2, 0, 4, 2, 3), Direction.DOWN);
		scene.world().moveSection(ramrod, util.vector().of(0, -1, 0), 0);
		scene.idle(20);

		ElementLink<WorldSectionElement> cannon = scene.world().showIndependentSection(util.select().fromTo(4, 3, 6, 4, 3, 8), Direction.DOWN);
		scene.world().moveSection(cannon, util.vector().of(0, -2, 0), 0);
		scene.idle(10);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Cannon Loaders work like Mechanical Pistons, using Piston Extension Poles to extend their range.")
			.pointAt(util.vector().centerOf(loaderPos));
		scene.idle(90);
		BlockPos headPos = util.grid().at(4, 2, 3);
		BlockPos headScenePos = headPos.below();
		scene.overlay().showText(80)
			.text("They must be outfitted with a head to be useful, such as a Ram Head or a Worm Head.")
			.pointAt(util.vector().centerOf(headScenePos));
		scene.idle(90);
		scene.overlay().showText(80)
			.text("Under normal circumstances, the Ram Head should be used.")
			.pointAt(util.vector().centerOf(headScenePos))
			.colored(PonderPalette.GREEN);
		scene.idle(100);

		scene.world().modifyBlock(headPos, state -> {
			Direction facing = state.getValue(BlockStateProperties.FACING);
			return CBCBlocks.WORM_HEAD.defaultBlockState().trySetValue(BlockStateProperties.FACING, facing);
		}, true);
		scene.overlay().showText(80)
			.text("However, the Worm Head can be attached if the cannon needs to be unjammed.")
			.pointAt(util.vector().centerOf(headScenePos))
			.colored(PonderPalette.BLUE);
		scene.idle(100);

		scene.world().modifyBlock(headPos, state -> {
			Direction facing = state.getValue(BlockStateProperties.FACING);
			return CBCBlocks.RAM_HEAD.defaultBlockState().trySetValue(BlockStateProperties.FACING, facing);
		}, true);
		scene.idle(20);

		scene.world().moveSection(cannon, util.vector().of(0, 2, 0), 30);
		scene.idle(15);
		BlockPos leverPos = new BlockPos(4, 1, 6);
		ElementLink<WorldSectionElement> cannonMount = scene.world().showIndependentSection(util.select().fromTo(leverPos, leverPos.south()), Direction.UP);
		scene.world().modifyBlock(leverPos, state -> state.trySetValue(LeverBlock.POWERED, true), false);
		scene.idle(40);
		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Before reloading a cannon, it must be disassembled.")
			.pointAt(util.vector().blockSurface(util.grid().at(4, 1, 7), Direction.NORTH));
		scene.idle(90);
		scene.world().modifyBlock(leverPos, state -> state.trySetValue(LeverBlock.POWERED, false), false);
		scene.idle(20);
		scene.world().hideIndependentSection(cannonMount, Direction.DOWN);
		scene.idle(10);
		scene.world().moveSection(cannon, util.vector().of(0, -2, 0), 30);
		scene.idle(40);

		scene.addKeyframe();
		ElementLink<WorldSectionElement> projectile = scene.world().showIndependentSection(util.select().position(4, 2, 4), Direction.DOWN);
		scene.world().moveSection(projectile, util.vector().of(0, -1, 0), 0);
		scene.idle(5);
		ElementLink<WorldSectionElement> powderCharge = scene.world().showIndependentSection(util.select().position(4, 2, 5), Direction.DOWN);
		scene.world().moveSection(powderCharge, util.vector().of(0, -1, 0), 0);
		scene.idle(25);

		AABB bb1 = new AABB(util.grid().at(4, 1, 0));
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb1, bb1, 1);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb1, bb1.expandTowards(0, 0, 8), 100);
		scene.idle(10);
		scene.overlay().showText(100)
			.text("When loading a cannon, the loader mechanism, munitions, and cannon must all be in line on the same axis.")
			.pointAt(util.vector().centerOf(4, 1, 4));
		scene.idle(110);


		scene.world().setKineticSpeed(util.select().position(loaderPos), 16.0f);
		scene.world().setKineticSpeed(util.select().position(crankPos), 16.0f);
		Vec3 loadMotion = util.vector().of(0, 0, 2);
		scene.world().moveSection(ramrod, loadMotion, 40);
		scene.world().moveSection(projectile, loadMotion, 40);
		scene.world().moveSection(powderCharge, loadMotion, 40);
		scene.idle(40);

		scene.world().setKineticSpeed(util.select().position(loaderPos), 0.0f);
		scene.world().setKineticSpeed(util.select().position(crankPos), 0.0f);
		scene.idle(10);
		scene.world().setKineticSpeed(util.select().position(loaderPos), -16.0f);
		scene.world().setKineticSpeed(util.select().position(crankPos), -16.0f);
		scene.world().moveSection(ramrod, loadMotion.reverse(), 40);
		scene.idle(40);

		scene.world().setKineticSpeed(util.select().position(loaderPos), 0.0f);
		scene.world().setKineticSpeed(util.select().position(crankPos), 0.0f);

		scene.idle(20);
		scene.markAsFinished();
	}

	public static void cannonLoads(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("munitions/cannon_loads", "Cannon Loads");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		Selection cannon = util.select().fromTo(0, 1, 2, 4, 1, 2);
		scene.world().showSection(cannon, Direction.DOWN);
		scene.idle(40);
		scene.overlay().showText(100).text("When loading a cannon, care must be taken to ensure that cannon loads are safe and effective.");
		scene.idle(110);

		scene.overlay().showText(80).text("A cannon's material has two main factors that can cause the cannon to fail; its minimum projectile velocity per barrel and its strength.").colored(PonderPalette.RED);
		scene.idle(90);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("The minimum projectile velocity per barrel determines how much power a projectile should have to not get stuck in a cannon.");
		scene.idle(90);

		Selection safeLoad = util.select().fromTo(0, 2, 2, 3, 2, 2);
		scene.world().showSection(safeLoad, Direction.UP);
		scene.overlay().showText(80).text("For example, the default minimum projectile velocity of cast iron is equivalent to 1 Powder Charge for every barrel.");
		scene.idle(20);

		AABB bb1 = new AABB(util.grid().at(3, 2, 2));
		AABB bb2 = new AABB(util.grid().at(1, 1, 2));
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb1, bb1, 20);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb2, bb2, 20);
		scene.idle(20);

		AABB bb3 = bb1.move(util.vector().of(-1, 0, 0));
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb1, bb3, 20);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb2, bb2.move(util.vector().of(-1, 0, 0)), 20);

		scene.idle(45);

		scene.overlay().showText(80).text("The barrel that the loaded projectile is in is also counted towards the barrels travelled.");
		scene.idle(120);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("The strength of a cannon determines the maximum amount of Powder Charges that can be loaded, after which the cannon has a chance to burst when firing.");
		scene.idle(90);

		scene.overlay().showText(80)
			.text("For example, cast iron is strong enough to safely handle 2 Powder Charges.");
		scene.idle(20);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb1, bb1, 20);
		scene.idle(20);
		scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, bb1, bb3, 20);
		scene.idle(70);
		scene.world().hideSection(safeLoad, Direction.UP);
		scene.idle(20);

		scene.overlay().showOutlineWithText(util.select().position(4, 1, 2), 60)
			.text("The strength of a cannon can be affected by its breech.")
			.colored(PonderPalette.RED)
			.placeNearTarget()
			.pointAt(util.vector().centerOf(4, 1, 2));
		scene.idle(90);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Unsafe loads in a cannon...")
			.colored(PonderPalette.RED);
		scene.idle(90);

		scene.overlay().showText(80)
			.text("...such as not loading enough Powder Charges...");
		ElementLink<WorldSectionElement> notEnoughCharges = scene.world().showIndependentSection(util.select().fromTo(2, 2, 1, 3, 2, 1), Direction.DOWN);
		scene.world().moveSection(notEnoughCharges, util.vector().of(0, 0, 1), 0);
		scene.idle(70);
		scene.world().hideIndependentSection(notEnoughCharges, Direction.UP);
		scene.idle(20);

		scene.overlay().showText(80)
			.text("...loading too many Powder Charges...");
		ElementLink<WorldSectionElement> tooManyCharges = scene.world().showIndependentSection(util.select().fromTo(0, 2, 4, 3, 2, 4), Direction.DOWN);
		scene.world().moveSection(tooManyCharges, util.vector().of(0, 0, -2), 0);
		scene.idle(70);
		scene.world().hideIndependentSection(tooManyCharges, Direction.UP);
		scene.idle(20);

		scene.overlay().showText(80)
			.text("...allowing a fired projectile to collide with another object in the barrel...");
		ElementLink<WorldSectionElement> obstructedLoad = scene.world().showIndependentSection(util.select().fromTo(0, 2, 3, 3, 2, 3), Direction.DOWN);
		scene.world().moveSection(obstructedLoad, util.vector().of(0, 0, -1), 0);
		scene.idle(70);
		scene.world().hideIndependentSection(obstructedLoad, Direction.DOWN);
		scene.idle(20);

		scene.overlay().showText(80).text("...can cause catastrophic failure and pose a major threat to the surrounding environment.").colored(PonderPalette.RED);
		scene.idle(20);
		scene.world().hideSection(cannon, null);
		scene.effects().emitParticles(util.vector().centerOf(2, 1, 2), scene.effects().simpleParticleEmitter(ParticleTypes.EXPLOSION_EMITTER, util.vector().of(0, 0, 0)), 1, 10);
		scene.idle(80);

		scene.markAsFinished();
	}

	public static void wetAmmoStorage(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("munitions/wet_ammo_storage", "Protecting Munitions with Waterlogging, and its Side Effects");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		Selection sel = util.select().fromTo(1, 1, 2, 3, 1, 2);
		scene.idle(15);
		scene.world().showSection(sel, Direction.DOWN);
		scene.idle(30);
		scene.overlay().showText(50)
			.text("Propellant blocks, as well as projectiles, are vulnerable to exploding from fire and other explosions.");
		scene.idle(65);
		scene.overlay().showText(70)
			.text("Shells and shot can be protected from fire and explosions by waterlogging them.")
			.pointAt(util.vector().centerOf(2, 1, 2));
		scene.idle(30);
		scene.world().modifyBlocks(sel, state -> state.trySetValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, true)
			.trySetValue(rbasamoyai.createbigcannons.munitions.big_cannon.propellant.PowderChargeBlock.DAMP, true), false);
		ParticleEmitter splashEmitter = scene.effects().simpleParticleEmitter(ParticleTypes.SPLASH, util.vector().of(0, 0.05, 0));
		Vec3 blockSurface1 = util.vector().centerOf(util.grid().at(1, 1, 2));
		Vec3 blockSurface2 = util.vector().centerOf(util.grid().at(2, 1, 2));
		Vec3 blockSurface3 = util.vector().centerOf(util.grid().at(3, 1, 2));
		scene.effects().emitParticles(blockSurface1.add(0, 0.5, 0), splashEmitter, 5, 2);
		scene.effects().emitParticles(blockSurface2.add(0, 0.5, 0), splashEmitter, 5, 2);
		scene.effects().emitParticles(blockSurface3.add(0, 0.5, 0), splashEmitter, 5, 2);
		scene.idle(55);

		scene.overlay().showOutline(PonderPalette.RED, new Object(), sel, 80);
		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Propellant blocks placed in water become damp.")
			.colored(PonderPalette.RED)
			.pointAt(util.vector().centerOf(2, 1, 2));

		ParticleEmitter moisture = scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.DRIPPING_WATER, util.vector().of(0, 1e-5, 0));
		for (int i = 0; i < 3; ++i) {
			scene.idle(30);
			if (i == 0)
				scene.world().modifyBlocks(sel, state -> state.trySetValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false), false);
			scene.effects().emitParticles(blockSurface1, moisture, 3, 2);
			scene.effects().emitParticles(blockSurface2, moisture, 3, 2);
			scene.effects().emitParticles(blockSurface3, moisture, 3, 2);
		}

		scene.idle(5);
		scene.overlay().showText(50)
			.attachKeyFrame()
			.text("Damp propellant is weaker and also fails to ignite if it is placed as the first propellant block in a big cannon.")
			.colored(PonderPalette.RED);
		scene.idle(30);
		scene.effects().emitParticles(blockSurface1, moisture, 3, 2);
		scene.effects().emitParticles(blockSurface2, moisture, 3, 2);
		scene.effects().emitParticles(blockSurface3, moisture, 3, 2);
		scene.idle(35);
		scene.overlay().showText(50)
			.text("To fix this, damp propellant must be left to dry, and cannot be dried in a furnace like wet sponges.")
			.colored(PonderPalette.BLUE);
		scene.idle(30);
		scene.effects().emitParticles(blockSurface1, moisture, 3, 2);
		scene.effects().emitParticles(blockSurface2, moisture, 3, 2);
		scene.effects().emitParticles(blockSurface3, moisture, 3, 2);
		scene.idle(35);

		scene.world().modifyBlocks(util.select().fromTo(0, 0, 0, 4, 0, 4), state -> {
			if (state.getBlock() == Blocks.SNOW_BLOCK)
				return Blocks.NETHERRACK.defaultBlockState();
			if (state.getBlock() == Blocks.CONCRETE.white())
				return Blocks.BLACKSTONE.defaultBlockState();
			return state;
		}, true);
		scene.idle(30);
		scene.overlay().showText(50)
			.attachKeyFrame()
			.text("However, propellant placed in hot places like the Nether will instantly dry, similar to wet sponges.")
			.colored(PonderPalette.GREEN);
		scene.idle(65);

		scene.markAsFinished();
	}

	public static void fuzingMunitions(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("munitions/fuzing_munitions", "Fuzing Munitions");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		BlockPos munitionPos = util.grid().at(2, 1, 3);
		Selection munitionSel = util.select().position(munitionPos);
		scene.idle(20);
		scene.world().showSection(munitionSel, Direction.NORTH);
		scene.idle(30);

		scene.overlay().showText(80)
			.text("Fuzes can be attached to certain projectiles to detonate them under certain conditions.")
			.pointAt(util.vector().centerOf(2, 1, 3));
		scene.idle(40);

		scene.overlay().showControls(util.vector().blockSurface(munitionPos, Direction.NORTH), Pointing.DOWN, 60)
			.withItem(new ItemStack(PonderStuff.item("impact_fuze")))
			.rightClick();
		scene.idle(20);
        setFuze(scene, munitionSel, new ItemStack(PonderStuff.item("impact_fuze")));
		scene.idle(50);

		scene.overlay().showText(100)
			.attachKeyFrame()
			.text("Right-click the projectile head with an empty hand to remove any fuzes present. Some shells are fuzed on the base instead.")
			.pointAt(util.vector().centerOf(2, 1, 3));
		scene.idle(20);
		scene.overlay().showControls(util.vector().blockSurface(munitionPos, Direction.NORTH), Pointing.DOWN, 60).rightClick();
		scene.idle(20);
        setFuze(scene, munitionSel, ItemStack.EMPTY);
		scene.idle(80);

		Selection kineticSel = util.select().fromTo(2, 1, 1, 5, 1, 1);
		Selection largeCog = util.select().position(5, 0, 2);
		scene.world().showSection(kineticSel, Direction.WEST);
		scene.world().showSection(largeCog, Direction.WEST);

		BlockPos deployerPos = util.grid().at(2, 1, 1);
		scene.world().modifyBlockEntityNBT(util.select().position(deployerPos), DeployerBlockEntity.class, tag -> tag.store("HeldItem", ItemStack.OPTIONAL_CODEC, new ItemStack(PonderStuff.item("timed_fuze"))));

		scene.world().setKineticSpeed(kineticSel, 32.0f);
		scene.world().setKineticSpeed(largeCog, -16.0f);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Fuzing projectiles can be automated with Deployers.")
			.pointAt(util.vector().centerOf(deployerPos));
		scene.idle(90);
		scene.world().moveDeployer(deployerPos, 1, 25);
		scene.idle(26);
		scene.world().modifyBlockEntityNBT(util.select().position(deployerPos), DeployerBlockEntity.class, tag -> tag.put("HeldItem", new CompoundTag()));
        setFuze(scene, munitionSel, new ItemStack(PonderStuff.item("timed_fuze")));
		scene.world().moveDeployer(deployerPos, -1, 25);
		scene.idle(46);

		scene.markAsFinished();
	}

	public static void handloadingTools(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("cannon_loader/handloading_tools", "Handloading Tools");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		scene.world().showSection(util.select().fromTo(2, 1, 2, 2, 1, 4), Direction.UP);
		scene.idle(30);

		scene.overlay().showText(100)
			.text("Handloading tools are convenient for loading big cannons.");
		scene.idle(40);

		scene.addKeyframe();

		ElementLink<WorldSectionElement> munition = scene.world().showIndependentSection(util.select().position(2, 1, 1), Direction.SOUTH);
		scene.idle(30);
		scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 1, 1), Direction.NORTH), Pointing.RIGHT, 30)
			.withItem(new ItemStack(PonderStuff.item("ram_rod")));
		scene.idle(40);
		scene.world().moveSection(munition, util.vector().of(0, 0, 1.2), 20);
		scene.idle(40);

		scene.addKeyframe();

		scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.NORTH), Pointing.RIGHT, 30)
			.withItem(new ItemStack(PonderStuff.item("worm")));
		scene.idle(40);
		scene.world().moveSection(munition, util.vector().of(0, 0, -1.2), 20);
		scene.idle(40);
		scene.world().hideIndependentSection(munition, Direction.UP);

		scene.overlay().showText(60)
			.text("Munitions can also be inserted directly into assembled big cannons.")
			.colored(PonderPalette.BLUE)
			.attachKeyFrame();
		scene.idle(30);
		scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.NORTH), Pointing.RIGHT, 30)
			.withItem(new ItemStack(CBCBlocks.POWDER_CHARGE));
		scene.idle(40);

		scene.overlay().showText(60)
			.text("Handloading tools can also interact with assembled big cannons.")
			.colored(PonderPalette.GREEN)
			.attachKeyFrame();
		scene.idle(30);
		scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.NORTH), Pointing.RIGHT, 30)
			.withItem(new ItemStack(PonderStuff.item("ram_rod")));
		scene.idle(50);

		scene.markAsFinished();
	}

	public static void usingAutocannonAmmoContainer(SceneBuilder scene, SceneBuildingUtil util) {
		scene.title("munitions/using_autocannon_ammo_container", "Using the Autocannon Ammo Container");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		Selection autocannon = util.select().fromTo(2, 1, 1, 2, 3, 4);
		Selection lever = util.select().position(2, 1, 1);
		BlockPos breechPos = util.grid().at(2, 3, 1);
		Selection breechSel = util.select().position(breechPos);

		ItemStack filledContainer = new ItemStack(CBCItems.AUTOCANNON_AMMO_CONTAINER);
        filledContainer.set(net.minecraft.core.component.DataComponents.CONTAINER, ItemContainerContents.fromItems(Lists.newArrayList(new ItemStack(CBCItems.MACHINE_GUN_ROUND, 64))));
		ItemStack emptyContainer = new ItemStack(CBCItems.AUTOCANNON_AMMO_CONTAINER);

		scene.world().showSection(autocannon, Direction.DOWN);
		scene.idle(30);

		scene.overlay().showText(60)
			.text("Autocannon Ammo Containers are a convenient way to store autocannon ammo and to load autocannons.")
			.pointAt(util.vector().centerOf(1, 3, 1));
		scene.idle(75);

		scene.overlay().showText(80)
			.text("Right-click a container on an Autocannon Breech to load it.");
		scene.idle(20);
		scene.overlay().showControls(util.vector().blockSurface(breechPos, Direction.UP), Pointing.DOWN, 30)
			.rightClick().withItem(filledContainer);
		scene.idle(20);
		scene.world().modifyBlockEntityNBT(breechSel, AutocannonBreechBlockEntity.class, tag -> {
			tag.store("Magazine", ItemStack.OPTIONAL_CODEC, filledContainer);
		});
		scene.idle(55);

		scene.overlay().showText(80)
			.text("To remove a container, right-click the breech with an empty hand.");
		scene.idle(20);
		scene.overlay().showControls(util.vector().blockSurface(breechPos, Direction.UP), Pointing.DOWN, 30)
			.rightClick();
		scene.idle(20);
		scene.world().modifyBlockEntityNBT(breechSel, AutocannonBreechBlockEntity.class, tag -> {
			tag.remove("Magazine");
		});
		scene.idle(55);

		scene.addKeyframe();
		scene.world().modifyBlockEntityNBT(breechSel, AutocannonBreechBlockEntity.class, tag -> {
			tag.store("Magazine", ItemStack.OPTIONAL_CODEC, emptyContainer);
		});
		scene.idle(15);
		scene.overlay().showText(80)
			.text("You can also swap out the container by right-clicking the breech with another container.")
			.colored(PonderPalette.BLUE);
		scene.idle(20);
		scene.overlay().showControls(util.vector().blockSurface(breechPos, Direction.UP), Pointing.DOWN, 30)
			.rightClick().withItem(filledContainer);
		scene.idle(20);
		scene.world().modifyBlockEntityNBT(breechSel, AutocannonBreechBlockEntity.class, tag -> {
			tag.store("Magazine", ItemStack.OPTIONAL_CODEC, filledContainer);
		});
		scene.idle(55);

		scene.addKeyframe();
		scene.world().toggleRedstonePower(lever);
		scene.effects().createRedstoneParticles(util.grid().at(2, 1, 1), 0xFF0000, 10);
		scene.idle(15);
		scene.overlay().showText(60)
			.text("You can also load an assembled autocannon with a container.");
		scene.idle(75);
		scene.overlay().showText(190)
			.text("On an autocannon with handles an empty hand takes the seat instead: sneak to remove the container.")
			.colored(PonderPalette.BLUE);
		scene.idle(15);

		scene.world().modifyBlockEntityNBT(breechSel, AutocannonBreechBlockEntity.class, tag -> {
			tag.store("Magazine", ItemStack.OPTIONAL_CODEC, emptyContainer);
		});
		scene.idle(15);
		scene.overlay().showControls(util.vector().blockSurface(breechPos, Direction.UP), Pointing.DOWN, 30)
			.rightClick();
		scene.idle(45);

		scene.world().modifyBlockEntityNBT(breechSel, AutocannonBreechBlockEntity.class, tag -> {
			tag.store("Magazine", ItemStack.OPTIONAL_CODEC, filledContainer);
		});
		scene.idle(15);
		scene.overlay().showControls(util.vector().blockSurface(breechPos, Direction.UP), Pointing.DOWN, 30)
			.rightClick().withItem(filledContainer);
		scene.idle(45);

		scene.world().modifyBlockEntityNBT(breechSel, AutocannonBreechBlockEntity.class, tag -> {
			tag.store("Magazine", ItemStack.OPTIONAL_CODEC, filledContainer);
		});
		scene.idle(15);
		scene.overlay().showControls(util.vector().blockSurface(breechPos, Direction.UP), Pointing.DOWN, 30)
			.rightClick().whileSneaking();
		scene.idle(55);

		scene.markAsFinished();
	}

	public static void fillingAutocannonAmmoContainer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("munitions/filling_autocannon_ammo_container", "Filling the Autocannon Ammo Container");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		BlockPos depot = util.grid().at(2, 1, 2);
		scene.world().showSection(util.select().position(depot), Direction.UP);
		scene.idle(30);

		scene.overlay().showText(60)
			.text("Autocannon Ammo Containers can be filled in-menu.");
		scene.idle(20);
		scene.overlay().showControls(util.vector().blockSurface(depot, Direction.UP), Pointing.DOWN, 30)
			.rightClick();
		scene.idle(55);
		scene.overlay().showText(70)
			.attachKeyFrame()
			.text("Right-click while holding one to open its nine slots.");
		scene.idle(80);

		scene.markAsFinished();
	}



	private static void setFuze(SceneBuilder scene, Selection munitions, ItemStack fuze) {
		scene.world().modifyBlockEntityNBT(munitions, rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity.class, tag -> {
			if (fuze.isEmpty()) tag.remove("Fuze");
			else tag.store("Fuze", ItemStack.CODEC, fuze);
		});
	}
}
