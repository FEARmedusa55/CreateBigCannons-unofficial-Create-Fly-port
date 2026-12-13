package rbasamoyai.createbigcannons.cannon_control.contraption;

import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBreechBlock;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.effects.CBCEffects;
import com.zurrtum.create.api.contraption.ContraptionType;
import com.zurrtum.create.content.contraptions.AssemblyException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonMaterial;
import rbasamoyai.createbigcannons.index.CBCContraptionTypes;
import rbasamoyai.createbigcannons.index.CBCSounds;
import rbasamoyai.createbigcannons.munitions.autocannon.AbstractAutocannonProjectile;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmo;

/** A mounted autocannon: fires as long as the mount's firing side is powered, faster the stronger. */
public class MountedAutocannonContraption extends AbstractMountedCannonContraption {
    private static final int MAX_LENGTH = 64;

    private AutocannonMaterial material = AutocannonMaterial.CAST_IRON;
    private boolean handAimed;
    private int trigger;
    /** Block entities for the parts, built from the stored data when first needed. */
    private final Map<BlockPos, BlockEntity> parts = new HashMap<>();

    @Override
    public boolean assemble(Level level, BlockPos pos) throws AssemblyException {
        BlockState start = level.getBlockState(pos);
        if (!(start.getBlock() instanceof AutocannonBaseBlock startBlock)) return false;
        this.material = startBlock.material();
        Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, start.getValue(AutocannonBaseBlock.FACING).getAxis());

        List<BlockPos> line = new ArrayList<>();
        line.add(pos);
        this.frontExtensionLength = this.walk(level, pos, positive, line);
        this.backExtensionLength = this.walk(level, pos, positive.getOpposite(), line);

        BlockPos breech = null;
        for (BlockPos part : line) {
            if (level.getBlockState(part).getBlock() instanceof AutocannonBaseBlock block && block.isBreech()) {
                if (breech != null) throw invalidCannon();
                breech = part;
            }
        }
        if (breech == null) {
            throw new AssemblyException(Component.translatable(
                    "exception." + CreateBigCannons.MOD_ID + ".cannon_mount.noAutocannonBreech"));
        }
        this.initialOrientation = level.getBlockState(breech).getValue(AutocannonBaseBlock.FACING);
        BlockPos behind = breech.relative(this.initialOrientation.getOpposite());
        if (line.size() < 2 || line.contains(behind)) throw invalidCannon();
        this.startPos = breech.subtract(pos);
        this.anchor = pos;
        this.bounds = new AABB(BlockPos.ZERO);
        for (BlockPos part : line) {
            this.addBlock(level, part, this.capture(level, part));
        }
        this.bounds = this.createBoundsFromExtensionLengths();
        this.startMoving(level);
        BlockState breechState = level.getBlockState(breech);
        this.handAimed = this.initialOrientation.getAxis().isHorizontal()
                && breechState.getValue(AutocannonBreechBlock.HANDLE);
        if (this.handAimed) this.getSeats().add(this.startPos.relative(this.initialOrientation.getOpposite()));
        AutocannonBreechBlockEntity assembled = this.breech(level);
        if (assembled != null) {
            assembled.setFireRate(0);
            this.saveBreech(level);
        }
        return true;
    }

    private int walk(Level level, BlockPos from, Direction direction, List<BlockPos> line) throws AssemblyException {
        BlockPos current = from;
        int length = 0;
        while (true) {
            BlockPos next = current.relative(direction);
            if (!(level.getBlockState(next).getBlock() instanceof AutocannonBaseBlock block) || block.material() != this.material
                    || !(level.getBlockEntity(next) instanceof AutocannonBlockEntity nextBe)
                    || !(level.getBlockEntity(current) instanceof AutocannonBlockEntity fromBe)
                    || !nextBe.cannonBehavior().isConnectedTo(direction.getOpposite())
                    || !fromBe.cannonBehavior().isConnectedTo(direction)) return length;
            current = next;
            line.add(current);
            if (++length > MAX_LENGTH) throw cannonTooLarge();
        }
    }

    /** The part at this position of the assembled cannon, or null. */
    private @Nullable AutocannonBlockEntity partAt(Level level, BlockPos localPos) {
        BlockEntity be = this.parts.get(localPos);
        if (be == null) {
            StructureBlockInfo info = this.getBlocks().get(localPos);
            if (info == null || info.nbt() == null) return null;
            be = BlockEntity.loadStatic(localPos, info.state(), info.nbt(), level.registryAccess());
            if (be == null) return null;
            this.parts.put(localPos.immutable(), be);
        }
        return be instanceof AutocannonBlockEntity part ? part : null;
    }

    private void save(Level level, BlockPos localPos) {
        BlockEntity be = this.parts.get(localPos);
        StructureBlockInfo info = this.getBlocks().get(localPos);
        if (be == null || info == null) return;
        CompoundTag tag = be.saveWithFullMetadata(level.registryAccess());
        tag.remove("x");
        tag.remove("y");
        tag.remove("z");
        this.getBlocks().put(info.pos(), new StructureBlockInfo(info.pos(), info.state(), tag));
    }

    public @Nullable AutocannonBreechBlockEntity breech(Level level) {
        return this.partAt(level, this.startPos) instanceof AutocannonBreechBlockEntity breech ? breech : null;
    }

    public void saveBreech(Level level) {
        this.save(level, this.startPos);
    }

    public boolean isHandAimed() {
        return this.handAimed;
    }

    /** Where the gunner sits: the block behind the breech, a quarter block further back. */
    public Vec3 gunnerSeat() {
        return Vec3.atCenterOf(this.startPos.relative(this.initialOrientation.getOpposite()))
                .add(Vec3.atLowerCornerOf(this.initialOrientation.getUnitVec3i()).scale(-0.25));
    }

    @Override
    public boolean canBeTurnedByController(ControlPitchContraption control) {
        return !this.handAimed;
    }

    @Override
    public void pullTrigger(ServerLevel level, PitchOrientedContraptionEntity entity) {
        this.trigger = 4;
    }

    @Override
    public void scrollFireRate(Level level, @Nullable Player rider, int delta) {
        AutocannonBreechBlockEntity breech = this.breech(level);
        if (breech == null) return;
        breech.setFireRate(Math.max(1, (breech.fireRate() == 0 ? 7 : breech.fireRate()) + delta));
        this.saveBreech(level);
        if (rider != null) {
            rider.sendOverlayMessage(Component.translatable("block.createbigcannons.cannon_carriage.hotbar.fireRate",
                    breech.roundsPerMinute()));
        }
    }

    private static @Nullable Player riderOf(PitchOrientedContraptionEntity entity) {
        Entity carrier = entity.getVehicle() != null ? entity.getVehicle() : entity;
        for (Entity passenger : carrier.getPassengers()) {
            if (passenger instanceof Player player) return player;
        }
        return null;
    }

    /** A rider on the hand-aimed breech points the cannon where they look. */
    private void followRider(PitchOrientedContraptionEntity entity) {
        Player rider = riderOf(entity);
        if (rider == null) return;
        boolean flip = (this.initialOrientation.getAxisDirection() == Direction.AxisDirection.POSITIVE)
                == (this.initialOrientation.getAxis() == Direction.Axis.X);
        float pitch = Mth.clamp(-rider.getXRot(), -entity.maximumDepression(), entity.maximumElevation());
        entity.pitch = flip ? pitch : -pitch;
        entity.yaw = Mth.wrapDegrees(rider.getYRot());
    }

    /** Out of the rider's inventory and into an empty breech. */
    private static void feed(AutocannonBreechBlockEntity breech, Player rider) {
        if (breech.hasRounds()) return;
        for (int i = 0; i < rider.getInventory().getContainerSize(); ++i) {
            ItemStack stack = rider.getInventory().getItem(i);
            if (!AutocannonAmmo.canFire(stack)) continue;
            breech.queue(stack.copyWithCount(1));
            if (!rider.isCreative()) stack.shrink(1);
            return;
        }
    }

    @Override
    public void onFirePowered(ServerLevel level, PitchOrientedContraptionEntity entity, boolean powered, int strength) {
        AutocannonBreechBlockEntity breech = this.breech(level);
        if (breech == null) return;
        if (this.handAimed) return;
        breech.setFireRate(powered ? strength : 0);
        this.saveBreech(level);
    }

    @Override
    public void tick(Level level, PitchOrientedContraptionEntity entity) {
        super.tick(level, entity);
        if (this.handAimed) this.followRider(entity);
        if (!(level instanceof ServerLevel server)) return;
        AutocannonBreechBlockEntity breech = this.breech(level);
        if (breech == null) return;
        // on a carriage or in the gunner's seat it fires only while the trigger is held
        boolean manual = this.handAimed || entity.getVehicle() != null;
        boolean held = this.trigger > 0;
        if (held) --this.trigger;
        if (manual && held) {
            if (breech.fireRate() == 0) breech.setFireRate(7);
            Player rider = riderOf(entity);
            if (rider != null) feed(breech, rider);
        }
        if (breech.readyToFire() && (!manual || held)) {
            this.fire(server, entity, breech);
            this.saveBreech(level);
        } else if (level.getGameTime() % 20 == 0) {
            this.saveBreech(level);
        }
    }

    private void fire(ServerLevel level, PitchOrientedContraptionEntity entity, AutocannonBreechBlockEntity breech) {
        ItemStack round = breech.takeRound();
        if (round.isEmpty()) return;
        breech.startCooldown();
        float speed = this.material.baseSpeed();
        float spread = this.material.baseSpread();
        int travelled = 0;
        BlockPos current = this.startPos.relative(this.initialOrientation);
        AutocannonBlockEntity part;
        while ((part = this.partAt(level, current)) != null) {
            if (!part.cannonBehavior().stuck().isEmpty()) {
                this.burst(level, entity, current);
                return;
            }
            if (++travelled <= this.material.maxSpeedIncreases()) speed += this.material.speedIncreasePerBarrel();
            spread = Math.max(spread - this.material.spreadReductionPerBarrel(), 0);
            if (travelled > this.material.maxBarrelLength()) {
                part.cannonBehavior().setStuck(round);
                this.save(level, current);
                Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(current), 0);
                level.playSound(null, at.x, at.y, at.z, this.getBlocks().get(current).state().getSoundType().getBreakSound(),
                        SoundSource.BLOCKS, 10, 0);
                return;
            }
            current = current.relative(this.initialOrientation);
        }

        Vec3 muzzle = entity.toGlobalVector(Vec3.atCenterOf(current), 0);
        Vec3 centre = entity.toGlobalVector(Vec3.atCenterOf(BlockPos.ZERO), 0);
        Vec3 direction = muzzle.subtract(centre).normalize();
        Vec3 spawn = muzzle.subtract(direction.scale(1.5));

        AbstractAutocannonProjectile projectile = AutocannonAmmo.projectile(round, level);
        if (projectile != null) {
            projectile.setPos(spawn);
            projectile.setLifetime(this.material.projectileLifetime());
            projectile.setTracer(AutocannonAmmo.isTracer(round));
            projectile.shoot(direction.x, direction.y, direction.z, speed, spread);
            projectile.setOrientation(projectile.getDeltaMovement());
            projectile.addUntouchableEntity(entity, 1);
            level.addFreshEntity(projectile);
        }
        this.eject(level, entity, AutocannonAmmo.spent(round));

        ControlPitchContraption controller = entity.getController();
        if (controller != null) controller.onRecoil(direction.scale(-this.material.baseRecoil()), centre, entity);
        boolean machineGun = AutocannonAmmo.isMachineGun(round);
        level.playSound(null, spawn.x, spawn.y, spawn.z, machineGun ? CBCSounds.FIRE_MACHINE_GUN : CBCSounds.FIRE_AUTOCANNON,
                SoundSource.BLOCKS, 8, machineGun ? 0.75f : 1);
        CBCEffects.send(level, CBCParticles.AUTOCANNON_PLUME, muzzle.subtract(direction.scale(0.4)), direction, 1, 0, 0);
    }

    /** The empty casing drops out under the breech. */
    private void eject(ServerLevel level, PitchOrientedContraptionEntity entity, ItemStack casing) {
        if (casing.isEmpty()) return;
        Direction out = this.initialOrientation.getAxis().isVertical() ? Direction.SOUTH : Direction.DOWN;
        Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(this.startPos.relative(out)), 0);
        ItemEntity item = new ItemEntity(level, at.x, at.y, at.z, casing);
        item.setDeltaMovement(0, 0, 0);
        item.setPickUpDelay(20);
        level.addFreshEntity(item);
    }

    /** A round that stuck in an overlong barrel wrecks it on the next shot. */
    private void burst(ServerLevel level, PitchOrientedContraptionEntity entity, BlockPos at) {
        Vec3 point = entity.toGlobalVector(Vec3.atCenterOf(at), 0);
        for (BlockPos pos = at; this.getBlocks().containsKey(pos); pos = pos.relative(this.initialOrientation)) {
            this.getBlocks().remove(pos);
            this.parts.remove(pos);
        }
        ControlPitchContraption controller = entity.getController();
        if (controller != null) controller.disassemble();
        level.explode(null, point.x, point.y, point.z, 2, Level.ExplosionInteraction.NONE);
    }

    public int roundsPerMinute(Level level) {
        AutocannonBreechBlockEntity breech = this.breech(level);
        return breech == null ? 0 : breech.roundsPerMinute();
    }

    @Override
    public float getWeightForStress() {
        return this.getBlocks().size() * this.material.weight();
    }

    @Override
    public void write(ValueOutput view, boolean spawnPacket) {
        super.write(view, spawnPacket);
        view.store("AutocannonMaterial", Identifier.CODEC, this.material.name());
        view.putBoolean("HandAimed", this.handAimed);
    }

    @Override
    public void read(Level level, ValueInput view, boolean spawnData) {
        super.read(level, view, spawnData);
        this.material = view.read("AutocannonMaterial", Identifier.CODEC).map(AutocannonMaterial::byName)
                .orElse(AutocannonMaterial.CAST_IRON);
        this.handAimed = view.getBooleanOr("HandAimed", false);
    }

    @Override
    public ContraptionType getType() {
        return CBCContraptionTypes.MOUNTED_AUTOCANNON;
    }
}
