package rbasamoyai.createbigcannons.cannon_control.contraption;

import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBaseBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.drop_mortar_shell.DropMortarShellBlock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.equipment.manual_loading.HandloadingTool;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.content.contraptions.Contraption;
import com.zurrtum.create.content.contraptions.OrientedContraptionEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;

/** A contraption that pitches as well as turns, aimed by the block or entity that carries it. */
public class PitchOrientedContraptionEntity extends OrientedContraptionEntity {
    private BlockPos controllerPos;
    private boolean updatesOwnRotation;

    public PitchOrientedContraptionEntity(EntityType<? extends PitchOrientedContraptionEntity> type, Level level) {
        super(type, level);
    }

    public static PitchOrientedContraptionEntity create(Level level, Contraption contraption, Direction initialOrientation,
                                                        ControlPitchContraption.Block controller) {
        PitchOrientedContraptionEntity entity = new PitchOrientedContraptionEntity(CBCEntityTypes.PITCH_ORIENTED_CONTRAPTION, level);
        entity.setContraption(contraption);
        entity.setInitialOrientation(initialOrientation);
        entity.startAtInitialYaw();
        entity.updatesOwnRotation = true;
        entity.controllerPos = controller.getControllerBlockPos();
        return entity;
    }

    /** For a cannon carried by an entity: it finds what carries it by what it is riding. */
    public static PitchOrientedContraptionEntity create(Level level, Contraption contraption, Direction initialOrientation) {
        PitchOrientedContraptionEntity entity = new PitchOrientedContraptionEntity(CBCEntityTypes.PITCH_ORIENTED_CONTRAPTION, level);
        entity.setContraption(contraption);
        entity.setInitialOrientation(initialOrientation);
        entity.startAtInitialYaw();
        entity.updatesOwnRotation = true;
        return entity;
    }

    @Override
    protected void readAdditional(ValueInput view, boolean spawnPacket) {
        super.readAdditional(view, spawnPacket);
        view.read("ControllerRelative", BlockPos.CODEC)
                .ifPresent(relative -> this.controllerPos = relative.offset(this.blockPosition()));
        this.updatesOwnRotation = view.getBooleanOr("UpdatesOwnRotation", false);
    }

    @Override
    protected void writeAdditional(ValueOutput view, boolean spawnPacket) {
        super.writeAdditional(view, spawnPacket);
        if (this.controllerPos != null) {
            view.store("ControllerRelative", BlockPos.CODEC, this.controllerPos.subtract(this.blockPosition()));
        }
        view.putBoolean("UpdatesOwnRotation", this.updatesOwnRotation);
        // the super method only writes horizontal orientations
        view.store("InitialOrientation", Direction.CODEC, this.getInitialOrientation());
    }

    public @Nullable ControlPitchContraption getController() {
        if (this.controllerPos != null) {
            if (!this.level().isLoaded(this.controllerPos)) return null;
            return this.level().getBlockEntity(this.controllerPos) instanceof ControlPitchContraption controller ? controller : null;
        }
        return this.getVehicle() instanceof ControlPitchContraption controller ? controller : null;
    }

    @Override
    protected void tickContraption() {
        super.tickContraption();

        // a carriage sets these itself, or turning would not be drawn smoothly
        if (this.updatesOwnRotation && !(this.getVehicle() instanceof CannonCarriageEntity)) {
            this.prevYaw = this.yaw;
            this.prevPitch = this.pitch;
            this.xRotO = this.getXRot();
            this.yRotO = this.getYRot();
        }

        this.contraption.anchor = this.blockPosition();
        Level level = this.level();
        if (this.contraption instanceof AbstractMountedCannonContraption mounted) mounted.tick(level, this);

        ControlPitchContraption controller = this.getController();
        if (controller == null) {
            if (!level.isClientSide()) this.disassemble();
            return;
        }
        if (!controller.isAttachedTo(this)) {
            controller.attach(this);
            if (level.isClientSide()) this.setPos(this.getX(), this.getY(), this.getZ());
        }
    }

    public float maximumDepression() {
        ControlPitchContraption controller = this.getController();
        return controller != null ? controller.maximumDepression() : 90f;
    }

    public float maximumElevation() {
        ControlPitchContraption controller = this.getController();
        return controller != null ? controller.maximumElevation() : 90f;
    }

    @Override
    protected void onContraptionStalled() {
        ControlPitchContraption controller = this.getController();
        if (controller != null) controller.onStall();
        super.onContraptionStalled();
    }

    @Override
    public ContraptionRotationState getRotationState() {
        return new CBCContraptionRotationState(this);
    }

    @Override
    protected boolean updateOrientation(boolean rotationLock, boolean wasStalled, Entity riding, boolean isOnCoupling) {
        return false;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        float yawBefore = this.yaw;
        super.onSyncedDataUpdated(key);
        this.yaw = yawBefore;
    }

    @Override
    public Vec3 applyRotation(Vec3 localPos, float partialTicks) {
        localPos = VecHelper.rotate(localPos, this.getViewXRot(partialTicks), this.pitchAxis());
        localPos = VecHelper.rotate(localPos, this.getViewYRot(partialTicks), Direction.Axis.Y);
        localPos = VecHelper.rotate(localPos, this.getInitialYaw(), Direction.Axis.Y);
        return localPos;
    }

    @Override
    public Vec3 reverseRotation(Vec3 localPos, float partialTicks) {
        localPos = VecHelper.rotate(localPos, -this.getInitialYaw(), Direction.Axis.Y);
        localPos = VecHelper.rotate(localPos, -this.getViewYRot(partialTicks), Direction.Axis.Y);
        localPos = VecHelper.rotate(localPos, -this.getViewXRot(partialTicks), this.pitchAxis());
        return localPos;
    }

    private Direction.Axis pitchAxis() {
        return this.getInitialOrientation().getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
    }

    public boolean canBeTurnedByController(ControlPitchContraption control) {
        return this.contraption instanceof AbstractMountedCannonContraption cannon && cannon.canBeTurnedByController(control);
    }

    @Override
    public void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (passenger instanceof Player && this.contraption instanceof MountedAutocannonContraption seated
                && seated.isHandAimed() && this.hasPassenger(passenger)) {
            Vec3 at = this.toGlobalVector(seated.gunnerSeat(), 1);
            move.accept(passenger, at.x, at.y, at.z);
            return;
        }
        super.positionRider(passenger, move);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 fallback = super.getDismountLocationForPassenger(passenger);
        ControlPitchContraption controller = this.getController();
        return controller != null ? controller.getDismountPositionForContraption(this) : fallback;
    }

    /** Loading by hand: a munition or loading tool used on an open end of the assembled cannon. */
    @Override
    public boolean handlePlayerInteraction(Player player, BlockPos localPos, Direction side, InteractionHand hand) {
        StructureBlockInfo info = this.contraption.getBlocks().get(localPos);
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && stack.isEmpty() && !player.isShiftKeyDown() && !player.isPassenger()
                && this.contraption instanceof MountedAutocannonContraption seated && seated.isHandAimed() && info != null) {
            if (!this.level().isClientSide()) this.addSittingPassenger(player, 0);
            return true;
        }
        if (hand == InteractionHand.MAIN_HAND && info != null && this.contraption instanceof MountedBigCannonContraption bigCannon
                && info.state().getBlock() instanceof rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech.QuickfiringBreechBlock quickfiring
                && quickfiring.interactWhileAssembled(player, localPos, side, hand, this.level(), bigCannon, this)) {
            return true;
        }
        if (hand == InteractionHand.MAIN_HAND && info != null
                && this.contraption instanceof MountedAutocannonContraption autocannon
                && info.state().getBlock() instanceof AutocannonBaseBlock) {
            AutocannonBreechBlockEntity breech = autocannon.breech(this.level());
            if (breech == null || !stack.isEmpty() && !breech.accepts(stack)) {
                return super.handlePlayerInteraction(player, localPos, side, hand);
            }
            if (!this.level().isClientSide()) {
                if (stack.isEmpty() ? breech.takeOut(player) : breech.insert(player, hand)) autocannon.saveBreech(this.level());
            }
            return true;
        }
        if (hand != InteractionHand.MAIN_HAND || info == null
                || !(this.contraption instanceof MountedBigCannonContraption cannon)
                || !(info.state().getBlock() instanceof BigCannonBlock block)
                || block.getFacing(info.state()).getAxis() != side.getAxis()) {
            return super.handlePlayerInteraction(player, localPos, side, hand);
        }
        Level level = this.level();
        if (Block.byItem(stack.getItem()) instanceof DropMortarShellBlock && cannon.isDropMortar()) {
            if (player.getCooldowns().isOnCooldown(stack)) return false;
            if (level.isClientSide()) return true;
            player.getCooldowns().addCooldown(stack, 40);
            if (cannon.dropMortarRound(level, stack)) {
                level.playSound(null, player.blockPosition(), SoundType.NETHERITE_BLOCK.getPlaceSound(), SoundSource.BLOCKS, 1, 1);
                if (!player.isCreative()) stack.shrink(1);
            }
            return true;
        }
        if (Block.byItem(stack.getItem()) instanceof BigCannonMunitionBlock munition) {
            if (level.isClientSide()) return true;
            IBigCannonBlockEntity section = cannon.cannonAt(level, localPos);
            if (section == null || section.cannonBehavior().isConnectedTo(side)) return false;
            StructureBlockInfo load = munition.getHandloadingInfo(stack, localPos, cannon.initialOrientation(), level.registryAccess());
            if (section.cannonBehavior().tryLoadingBlock(load)) {
                cannon.saveCannonAt(level, this, localPos);
                SoundType sound = load.state().getSoundType();
                level.playSound(null, player.blockPosition(), sound.getPlaceSound(), SoundSource.BLOCKS,
                        sound.getVolume(), sound.getPitch());
                if (!player.isCreative()) stack.shrink(1);
            }
            return true;
        }
        if (stack.getItem() instanceof HandloadingTool tool && !player.getCooldowns().isOnCooldown(stack)) {
            if (level.isClientSide()) return true;
            IBigCannonBlockEntity section = cannon.cannonAt(level, localPos);
            if (section == null || section.cannonBehavior().isConnectedTo(side)) return false;
            tool.onUseOnCannon(player, level, localPos, side, cannon, this);
            return true;
        }
        return super.handlePlayerInteraction(player, localPos, side, hand);
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }
}
