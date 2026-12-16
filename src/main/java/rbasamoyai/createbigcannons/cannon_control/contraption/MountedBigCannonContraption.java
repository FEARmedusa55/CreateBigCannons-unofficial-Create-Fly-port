package rbasamoyai.createbigcannons.cannon_control.contraption;

import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.effects.CBCEffects;
import net.minecraft.world.entity.Entity;
import com.zurrtum.create.content.contraptions.StructureTransform;
import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.munitions.big_cannon.drop_mortar_shell.DropMortarShellBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterialProperties;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCSounds;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCartridgeBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.PowderChargeBlock;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeEffect;
import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.content.contraptions.AssemblyException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;

/** A big cannon: the joined sections of one material, closed at one end and open at the other. */
public class MountedBigCannonContraption extends AbstractMountedCannonContraption {
    /** A shot has been fired since the breech was last opened, so it lets out smoke. */
    private boolean smoking;

    public boolean takeSmoke() {
        boolean was = this.smoking;
        this.smoking = false;
        return was;
    }

    /** Set on the client: the copy of a section that Create draws. */
    public static java.util.function.BiFunction<MountedBigCannonContraption, BlockPos, BlockEntity> clientBlockEntity = (cannon, pos) -> null;

    private BigCannonMaterial cannonMaterial;
    /** Block entities for the cannon's sections, built from the stored data when first needed. */
    private final Map<BlockPos, BlockEntity> cannonBlockEntities = new HashMap<>();

    @Override
    public boolean assemble(Level level, BlockPos pos) throws AssemblyException {
        BlockState startState = level.getBlockState(pos);
        if (!(startState.getBlock() instanceof BigCannonBlock startCannon)) return false;
        BigCannonMaterial material = startCannon.getCannonMaterial();
        Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, startCannon.getFacing(startState).getAxis());
        BigCannonEnd startEnd = startCannon.getOpeningType(level, startState, pos);

        List<BlockPos> sections = new ArrayList<>();
        sections.add(pos);
        Walk front = this.walk(level, pos, positive, material, startEnd, sections);
        this.frontExtensionLength = front.length;
        Walk back = this.walk(level, pos, positive.getOpposite(), material, startEnd, sections);
        this.backExtensionLength = back.length;

        if (front.end == back.end) throw invalidCannon();

        boolean frontIsOpen = front.end == BigCannonEnd.OPEN;
        this.initialOrientation = frontIsOpen ? positive : positive.getOpposite();
        this.startPos = (frontIsOpen ? back.endPos : front.endPos).subtract(pos);
        this.cannonMaterial = material;
        for (BlockPos section : sections) {
            if (level.getBlockEntity(section) instanceof IBigCannonBlockEntity cannon
                    && IBigCannonBlockEntity.isLoaderPart(cannon.cannonBehavior().block().state())) {
                throw new AssemblyException(Component.translatable(
                        "exception.createbigcannons.cannon_mount.cannonLoaderInsideDuringAssembly",
                        section.getX(), section.getY(), section.getZ()));
            }
        }
        this.anchor = pos;
        this.bounds = new AABB(BlockPos.ZERO);
        for (BlockPos section : sections) {
            this.addBlock(level, section, this.capture(level, section));
        }
        this.bounds = this.createBoundsFromExtensionLengths();
        this.startMoving(level);
        return true;
    }

    private record Walk(int length, BigCannonEnd end, BlockPos endPos) {
    }

    /** Follows joined sections one way until a closed end or a gap. */
    private Walk walk(Level level, BlockPos from, Direction direction, BigCannonMaterial material,
                      BigCannonEnd startEnd, List<BlockPos> sections) throws AssemblyException {
        BlockPos current = from;
        BigCannonEnd end = startEnd;
        int length = 0;
        while (this.isConnectedToCannon(level, current, direction, material)) {
            current = current.relative(direction);
            sections.add(current);
            length++;
            BlockState state = level.getBlockState(current);
            end = ((BigCannonBlock) state.getBlock()).getOpeningType(level, state, current);
            if (sections.size() > MAX_CANNON_LENGTH) throw cannonTooLarge();
            if (end != BigCannonEnd.OPEN) break;
        }
        return new Walk(length, end, end == BigCannonEnd.OPEN ? current : current.relative(direction.getOpposite()));
    }

    private boolean isConnectedToCannon(Level level, BlockPos from, Direction direction, BigCannonMaterial material) {
        BlockPos next = from.relative(direction);
        return level.getBlockState(next).getBlock() instanceof BigCannonBlock cannon
                && cannon.getCannonMaterial() == material
                && level.getBlockEntity(next) instanceof IBigCannonBlockEntity nextBe
                && level.getBlockEntity(from) instanceof IBigCannonBlockEntity fromBe
                && nextBe.cannonBehavior().isConnectedTo(direction.getOpposite())
                && fromBe.cannonBehavior().isConnectedTo(direction);
    }

    /** The section at this position of the assembled cannon, or null. */
    public @Nullable IBigCannonBlockEntity cannonAt(Level level, BlockPos localPos) {
        BlockEntity be = this.cannonBlockEntities.get(localPos);
        if (be == null) {
            StructureBlockInfo info = this.getBlocks().get(localPos);
            if (info == null || info.nbt() == null) return null;
            be = BlockEntity.loadStatic(localPos, info.state(), info.nbt(), level.registryAccess());
            if (be == null) return null;
            this.cannonBlockEntities.put(localPos.immutable(), be);
        }
        return be instanceof IBigCannonBlockEntity cannon ? cannon : null;
    }

    /** Puts a changed section back into the contraption, so it is kept and placed back correctly. */
    public void saveCannonAt(Level level, PitchOrientedContraptionEntity entity, BlockPos localPos) {
        BlockEntity be = this.cannonBlockEntities.get(localPos);
        StructureBlockInfo info = this.getBlocks().get(localPos);
        if (be == null || info == null) return;
        CompoundTag tag = be.saveWithFullMetadata(level.registryAccess());
        tag.remove("x");
        tag.remove("y");
        tag.remove("z");
        this.getBlocks().put(info.pos(), new StructureBlockInfo(info.pos(), info.state(), tag));
        if (level instanceof ServerLevel) {
            rbasamoyai.createbigcannons.network.CannonSectionPayload payload =
                    new rbasamoyai.createbigcannons.network.CannonSectionPayload(entity.getId(), localPos.immutable(), tag.copy());
            for (net.minecraft.server.level.ServerPlayer player
                    : net.fabricmc.fabric.api.networking.v1.PlayerLookup.tracking(entity)) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, payload);
            }
        }
    }

    /** A section's new data from the server: the next look at it rebuilds it. */
    public void applySectionData(BlockPos localPos, CompoundTag data) {
        StructureBlockInfo info = this.getBlocks().get(localPos);
        if (info == null) return;
        this.getBlocks().put(info.pos(), new StructureBlockInfo(info.pos(), info.state(), data));
        this.cannonBlockEntities.remove(localPos);
    }

    /** Whether munitions can pass this block in the given direction. */
    public boolean isOpenAlong(Level level, BlockPos localPos, Direction direction) {
        StructureBlockInfo info = this.getBlocks().get(localPos);
        if (info == null || !(info.state().getBlock() instanceof BigCannonBlock block)) return false;
        IBigCannonBlockEntity cannon = this.cannonAt(level, localPos);
        return cannon != null && block.getOpeningType(info.state(), (BlockEntity) cannon) == BigCannonEnd.OPEN
                && block.getFacing(info.state()).getAxis() == direction.getAxis();
    }

    public int getMaxSafeCharges() {
        StructureBlockInfo breech = this.getBlocks().get(this.startPos.relative(this.initialOrientation.getOpposite()));
        if (breech == null) return 0;
        int materialStrength = this.cannonMaterial.properties().maxSafePropellantStress();
        int strength = Math.min(materialStrength, CBCBlocks.breechStrength(breech.state().getBlock(), materialStrength));
        boolean welded = this.getBlocks().values().stream()
                .anyMatch(info -> info.nbt() != null && !info.nbt().getListOrEmpty("Welds").isEmpty());
        if (welded) strength -= this.cannonMaterial.properties().weldStressPenalty();
        return Math.max(strength, 0);
    }

    @Override
    public void onFirePowered(ServerLevel level, PitchOrientedContraptionEntity entity, boolean powered, int strength) {
        if (powered) this.fireShot(level, entity);
    }

    /** Runs down the barrel from the breech, burning charges and picking up the projectile. */
    public void fireShot(ServerLevel level, PitchOrientedContraptionEntity entity) {
        if (this.isDropMortar()) return;
        RandomSource random = level.getRandom();
        BlockPos currentPos = this.startPos;
        int count = 0;
        int maxSafeCharges = this.getMaxSafeCharges();
        float spreadReduction = this.cannonMaterial.properties().spreadReductionPerBarrel();
        float minimumSpread = this.cannonMaterial.properties().minimumSpread();
        boolean airGap = false;
        int propellants = 0;

        float charges = 0;
        float recoil = 0;
        float stress = 0;
        float spread = 0;
        int barrelTravelled = 0;

        StructureBlockInfo loaded = null;
        AbstractBigCannonProjectile projectile = null;

        IBigCannonBlockEntity cannon;
        while ((cannon = this.cannonAt(level, currentPos)) != null) {
            BigCannonBehavior behavior = cannon.cannonBehavior();
            StructureBlockInfo contained = behavior.block();
            StructureBlockInfo section = this.getBlocks().get(currentPos);
            Block block = contained.state().getBlock();

            if (contained.state().isAir()) {
                if (count == 0) return;
                if (projectile == null) {
                    airGap = true;
                    charges = Math.max(charges - 1, 0);
                } else {
                    ++barrelTravelled;
                    if (section.state().is(CBCBlocks.REDUCES_SPREAD)) spread = Math.max(spread - spreadReduction, minimumSpread);
                    if (projectile.canSquib() && this.cannonMaterial.properties().mayGetStuck(charges, barrelTravelled)
                            && random.nextFloat() <= CBCDefaults.SQUIB_CHANCE) {
                        this.squib(level, entity, currentPos, loaded);
                        this.playMisfire(level, entity, currentPos, section, 10);
                        return;
                    }
                }
            } else if (block instanceof PowderChargeBlock charge) {
                if (count == 0 && !charge.canBeIgnited(contained.state())) return;
                ++propellants;
                float multiplier = charge.powerMultiplier(contained.state());
                charges += multiplier * CBCDefaults.CHARGE_STRENGTH;
                recoil = Math.max(0, multiplier * CBCDefaults.CHARGE_RECOIL);
                stress += multiplier * CBCDefaults.CHARGE_STRESS;
                spread += multiplier * CBCDefaults.CHARGE_SPREAD;
                behavior.removeBlock();
                this.saveCannonAt(level, entity, currentPos);
                boolean thin = !section.state().is(CBCBlocks.THICK_TUBING);
                if (thin && random.nextFloat() <= CBCDefaults.BARREL_CHARGE_BURST_CHANCE
                        || stress > maxSafeCharges && random.nextFloat() <= CBCDefaults.OVERLOAD_BURST_CHANCE) {
                    this.fail(currentPos, level, entity, (int) charges);
                    return;
                }
                if (airGap && random.nextFloat() <= CBCDefaults.INTERRUPTED_IGNITION_CHANCE) {
                    this.playMisfire(level, entity, currentPos, section, 5);
                    return;
                }
                airGap = false;
            } else if (block instanceof BigCartridgeBlock cartridge) {
                if (count == 0 && !cartridge.canBeIgnited(contained, this.initialOrientation)) return;
                // the original's propellant compatibility limits: no big cartridge may sit ahead of other propellant,
                // and one that cannot catch (empty, damp or crosswise) bursts the cannon too
                if (propellants++ > 0 || !cartridge.canBeIgnited(contained, this.initialOrientation)) {
                    this.fail(currentPos, level, entity, (int) charges);
                    return;
                }
                int power = BigCartridgeBlock.powerOf(contained);
                float multiplier = cartridge.powerMultiplier(contained.state()) * power;
                charges += multiplier * CBCDefaults.BIG_CARTRIDGE_STRENGTH;
                recoil += multiplier * CBCDefaults.BIG_CARTRIDGE_RECOIL;
                stress += multiplier * CBCDefaults.BIG_CARTRIDGE_STRESS;
                spread += multiplier * CBCDefaults.BIG_CARTRIDGE_SPREAD;
                // the bag stays in the cannon, empty
                behavior.loadBlock(BigCartridgeBlock.spent(contained));
                this.saveCannonAt(level, entity, currentPos);
                boolean thin = !section.state().is(CBCBlocks.THICK_TUBING);
                if (thin && random.nextFloat() <= CBCDefaults.BARREL_CHARGE_BURST_CHANCE
                        || stress > maxSafeCharges && random.nextFloat() <= CBCDefaults.OVERLOAD_BURST_CHANCE) {
                    this.fail(currentPos, level, entity, (int) charges);
                    return;
                }
                if (airGap && random.nextFloat() <= CBCDefaults.INTERRUPTED_IGNITION_CHANCE) {
                    this.playMisfire(level, entity, currentPos, section, 5);
                    return;
                }
                airGap = false;
            } else if (block instanceof ProjectileBlock shell && projectile == null) {
                if (airGap && random.nextFloat() <= CBCDefaults.INTERRUPTED_IGNITION_CHANCE) {
                    this.playMisfire(level, entity, currentPos, section, 5);
                    return;
                }
                loaded = contained;
                behavior.removeBlock();
                this.saveCannonAt(level, entity, currentPos);
                if (section.state().is(CBCBlocks.REDUCES_SPREAD)) spread = Math.max(spread - spreadReduction, minimumSpread);
                projectile = shell.createProjectile(level, contained);
                charges += projectile.addedChargePower();
                if (charges <= 0 || charges < projectile.minimumChargePower()) {
                    this.squib(level, entity, currentPos, loaded);
                    return;
                }
                airGap = false;
            } else {
                // a second projectile, or anything else in the way
                this.fail(currentPos, level, entity, (int) charges);
                return;
            }
            currentPos = currentPos.relative(this.initialOrientation);
            if (section.state().getBlock() instanceof BigCannonBlock tube
                    && tube.getDefaultOpeningType() == BigCannonEnd.OPEN) {
                ++count;
            }
        }

        StructureBlockInfo beyond = this.getBlocks().get(currentPos);
        if (projectile != null && beyond != null && !beyond.state().isAir()) {
            this.fail(currentPos, level, entity, (int) charges);
            return;
        }
        if (charges < minimumSpread) charges = minimumSpread;

        Vec3 spawnPos = entity.toGlobalVector(Vec3.atCenterOf(currentPos.relative(this.initialOrientation)), 0);
        Vec3 centre = entity.toGlobalVector(Vec3.atCenterOf(BlockPos.ZERO), 0);
        Vec3 direction = spawnPos.subtract(centre).normalize();
        spawnPos = spawnPos.subtract(direction.scale(2));

        if (projectile != null) {
            projectile.setPos(spawnPos);
            projectile.shoot(direction.x, direction.y, direction.z, charges, spread);
            projectile.setOrientation(projectile.getDeltaMovement());
            projectile.addUntouchableEntity(entity, 1);
            if (!projectile.shattersOnFiring(charges)) level.addFreshEntity(projectile);
            recoil += projectile.addedRecoil();
        }

        ControlPitchContraption controller = entity.getController();
        if (controller != null) controller.onRecoil(direction.scale(-recoil), centre, entity);
        this.smoking = true;
        this.playBlast(level, spawnPos, direction, charges);
    }

    /** Leaves the projectile stuck where it got to. */
    private void squib(Level level, PitchOrientedContraptionEntity entity, BlockPos pos,
                       @Nullable StructureBlockInfo projectile) {
        IBigCannonBlockEntity cannon = this.cannonAt(level, pos);
        if (cannon == null || projectile == null) return;
        cannon.cannonBehavior().loadBlock(projectile);
        this.saveCannonAt(level, entity, pos);
    }

    private void playMisfire(ServerLevel level, PitchOrientedContraptionEntity entity, BlockPos pos,
                             StructureBlockInfo section, float volume) {
        Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(pos.relative(this.initialOrientation)), 0);
        level.playSound(null, at.x, at.y, at.z, section.state().getSoundType().getBreakSound(), SoundSource.BLOCKS, volume, 0);
    }

    /** Muzzle smoke and flame, and a bang that shakes whoever it reaches. */
    private void playBlast(ServerLevel level, Vec3 muzzle, Vec3 direction, float charges) {
        float soundPower = Mth.clamp(charges / 16f, 0, 1);
        float tone = 2 + soundPower * -8 + level.getRandom().nextFloat() * 4f - 2f;
        float pitch = (float) Mth.clamp(Math.pow(2, tone / 12f), 0, 2);
        Vec3 mouth = muzzle.add(direction);
        CBCEffects.send(level, CBCParticles.BIG_CANNON_PLUME, mouth, direction, Math.max(4, charges * 2), charges, 0);
        CBCEffects.send(level, CBCParticles.CANNON_BLAST_WAVE, mouth, Vec3.ZERO, 16 * (10 + soundPower * 30), charges * 6,
                Math.round(pitch * 100));
    }

    /** A burst cannon: weak materials split where they failed, others shatter completely. */
    private void fail(BlockPos localPos, ServerLevel level, PitchOrientedContraptionEntity entity, int charges) {
        Vec3 point = entity.toGlobalVector(Vec3.atCenterOf(localPos), 1);
        float scale = CBCDefaults.FAILURE_EXPLOSION_POWER;
        if (this.cannonMaterial.properties().failureMode() == BigCannonMaterialProperties.FailureMode.RUPTURE) {
            int reach = Mth.ceil(scale);
            BlockPos start = localPos.relative(this.initialOrientation.getOpposite(), reach);
            for (int i = 0; i < reach * 2 + 1; ++i) {
                BlockPos pos = start.relative(this.initialOrientation, i);
                this.getBlocks().remove(pos);
                this.cannonBlockEntities.remove(pos);
            }
            ControlPitchContraption controller = entity.getController();
            if (controller != null) controller.disassemble();
            level.explode(null, point.x, point.y, point.z, 2 * scale + 1, Level.ExplosionInteraction.NONE);
        } else {
            this.getBlocks().clear();
            this.cannonBlockEntities.clear();
            entity.discard();
            level.explode(null, point.x, point.y, point.z, charges * scale, Level.ExplosionInteraction.BLOCK);
        }
    }

    private static final int MORTAR_DELAY = 5;
    private int mortarDelay;
    private ItemStack mortarRound = ItemStack.EMPTY;

    private long lastTrigger;

    @Override
    public void pullTrigger(ServerLevel level, PitchOrientedContraptionEntity entity) {
        // one shot per press: the key is reported every tick it is held
        long now = level.getGameTime();
        if (now - this.lastTrigger > 2) this.fireShot(level, entity);
        this.lastTrigger = now;
    }

    public boolean isDropMortar() {
        StructureBlockInfo breech = this.blocks.get(this.startPos.relative(this.initialOrientation.getOpposite()));
        return breech != null && breech.state().getBlock() instanceof BigCannonBlock cannon
                && cannon.getCannonShape() == CannonCastShape.DROP_MORTAR_END;
    }

    private boolean barrelEmpty(Level level) {
        IBigCannonBlockEntity cannon;
        for (BlockPos pos = this.startPos; (cannon = this.cannonAt(level, pos)) != null; pos = pos.relative(this.initialOrientation)) {
            if (!cannon.cannonBehavior().block().state().isAir()) return false;
        }
        return true;
    }

    /** Lets go of a shell at the mouth of a drop mortar. It fires a moment later. */
    public boolean dropMortarRound(Level level, ItemStack stack) {
        if (!this.isDropMortar() || !this.mortarRound.isEmpty() || !this.barrelEmpty(level)) return false;
        this.mortarRound = stack.copyWithCount(1);
        this.mortarDelay = MORTAR_DELAY;
        return true;
    }

    @Override
    public void tick(Level level, PitchOrientedContraptionEntity entity) {
        super.tick(level, entity);
        BlockPos breechPos = this.startPos.relative(this.initialOrientation.getOpposite());
        if (this.cannonAt(level, breechPos) instanceof rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity breech
                && breech.isMoving()) {
            breech.tickAnimation();
            if (!breech.isMoving() && !level.isClientSide()) this.saveCannonAt(level, entity, breechPos);
        }
        if (level.isClientSide() && clientBlockEntity.apply(this, breechPos)
                instanceof rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlockEntity shown
                && shown.isMoving()) {
            shown.tickAnimation();
        }
        if (level instanceof ServerLevel server && this.mortarDelay > 0 && --this.mortarDelay == 0) {
            this.fireMortarRound(server, entity);
        }
    }

    private void fireMortarRound(ServerLevel level, PitchOrientedContraptionEntity entity) {
        ItemStack stack = this.mortarRound;
        this.mortarRound = ItemStack.EMPTY;
        if (!(Block.byItem(stack.getItem()) instanceof DropMortarShellBlock shell) || !this.barrelEmpty(level)) return;
        BlockPos end = this.startPos;
        while (this.cannonAt(level, end) != null) end = end.relative(this.initialOrientation);

        Vec3 spawnPos = entity.toGlobalVector(Vec3.atCenterOf(end.relative(this.initialOrientation)), 0);
        Vec3 centre = entity.toGlobalVector(Vec3.atCenterOf(BlockPos.ZERO), 0);
        Vec3 direction = spawnPos.subtract(centre).normalize();
        spawnPos = spawnPos.subtract(direction.scale(2));

        AbstractBigCannonProjectile projectile = shell.dropped(level, stack);
        projectile.setPos(spawnPos);
        projectile.shoot(direction.x, direction.y, direction.z, 6, 1);
        projectile.setOrientation(projectile.getDeltaMovement());
        projectile.addUntouchableEntity(entity, 1);
        level.addFreshEntity(projectile);
        ControlPitchContraption controller = entity.getController();
        if (controller != null) controller.onRecoil(direction.scale(-0.1), centre, entity);
        CBCEffects.send(level, CBCParticles.DROP_MORTAR_PLUME, spawnPos.add(direction), direction, 1, 0, 0);
        this.playBlast(level, spawnPos, direction, 2);
    }

    /** A shell still waiting to fire comes back out when the mortar is taken apart. */
    @Override
    public void addPassengersToWorld(Level level, StructureTransform transform, List<Entity> seatedEntities) {
        super.addPassengersToWorld(level, transform, seatedEntities);
        if (!level.isClientSide() && !this.mortarRound.isEmpty()) {
            Block.popResource(level, this.anchor.above(), this.mortarRound);
            this.mortarRound = ItemStack.EMPTY;
        }
    }

    @Override
    public float getWeightForStress() {
        if (this.cannonMaterial == null) return this.blocks.size();
        return this.blocks.size() * this.cannonMaterial.properties().weight();
    }

    @Override
    public void write(ValueOutput view, boolean spawnPacket) {
        super.write(view, spawnPacket);
        if (this.cannonMaterial != null) view.store("CannonMaterial", Identifier.CODEC, this.cannonMaterial.name());
        if (!this.mortarRound.isEmpty()) view.store("MortarRound", ItemStack.CODEC, this.mortarRound);
        view.putInt("MortarDelay", this.mortarDelay);
    }

    @Override
    public void read(Level level, ValueInput view, boolean spawnData) {
        super.read(level, view, spawnData);
        this.cannonMaterial = view.read("CannonMaterial", Identifier.CODEC)
                .map(BigCannonMaterial::fromNameOrNull)
                .orElse(CBCBigCannonMaterials.CAST_IRON);
        this.mortarRound = view.read("MortarRound", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.mortarDelay = view.getIntOr("MortarDelay", 0);
    }

    @Override
    public ContraptionType getType() {
        return CBCContraptionTypes.MOUNTED_CANNON;
    }
}
