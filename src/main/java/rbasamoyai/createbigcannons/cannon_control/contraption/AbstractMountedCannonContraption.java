package rbasamoyai.createbigcannons.cannon_control.contraption;

import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.ControlPitchContraption;

public abstract class AbstractMountedCannonContraption extends Contraption {
    /** The original's default for its maximum cannon length setting. */
    public static final int MAX_CANNON_LENGTH = 64;

    protected Direction initialOrientation = Direction.NORTH;
    protected BlockPos startPos = BlockPos.ZERO;
    protected int backExtensionLength = 0;
    protected int frontExtensionLength = 0;

    public Direction initialOrientation() {
        return this.initialOrientation;
    }

    public abstract float getWeightForStress();

    /** The kind of cannon that starts at this block, or null. */
    public static AbstractMountedCannonContraption forBlock(BlockState state) {
        if (state.getBlock() instanceof AutocannonBaseBlock) return new MountedAutocannonContraption();
        return state.getBlock() instanceof BigCannonBlock ? new MountedBigCannonContraption() : null;
    }

    /** The rider's attack key, on a carriage or a hand-aimed cannon. */
    public void pullTrigger(ServerLevel level, PitchOrientedContraptionEntity entity) {
    }

    public void scrollFireRate(Level level, net.minecraft.world.entity.player.@org.jspecify.annotations.Nullable Player rider, int delta) {
    }

    /** The redstone into the mount's firing side changed. */
    public void onFirePowered(ServerLevel level, PitchOrientedContraptionEntity entity, boolean powered, int strength) {
    }

    public void tick(Level level, PitchOrientedContraptionEntity entity) {
        this.bounds = this.createBoundsFromExtensionLengths();
    }

    /** Networks and speeds are stale by the time the blocks are moved, so leave them out. */
    @Override
    protected CompoundTag getBlockEntityNBT(Level level, BlockPos pos) {
        CompoundTag tag = super.getBlockEntityNBT(level, pos);
        if (tag != null) {
            tag.remove("Network");
            tag.remove("Source");
            tag.remove("Speed");
        }
        return tag;
    }

    @Override
    public void write(ValueOutput view, boolean spawnPacket) {
        super.write(view, spawnPacket);
        view.store("InitialOrientation", Direction.CODEC, this.initialOrientation);
        view.putLong("LocalStartingPos", this.startPos.asLong());
        view.putInt("BackExtensionLength", this.backExtensionLength);
        view.putInt("FrontExtensionLength", this.frontExtensionLength);
    }

    @Override
    public void read(Level level, ValueInput view, boolean spawnData) {
        super.read(level, view, spawnData);
        this.initialOrientation = view.read("InitialOrientation", Direction.CODEC).orElse(Direction.NORTH);
        this.startPos = BlockPos.of(view.getLongOr("LocalStartingPos", 0));
        this.backExtensionLength = view.getIntOr("BackExtensionLength", 0);
        this.frontExtensionLength = view.getIntOr("FrontExtensionLength", 0);
    }

    @Override
    public boolean canBeStabilized(Direction direction, BlockPos pos) {
        return true;
    }

    public boolean canBeTurnedByController(ControlPitchContraption control) {
        return true;
    }

    public BlockPos getStartPos() {
        return this.startPos;
    }

    public AABB createBoundsFromExtensionLengths() {
        Direction positive = Direction.fromAxisAndDirection(this.initialOrientation.getAxis(), Direction.AxisDirection.POSITIVE);
        Vec3 normal = Vec3.atLowerCornerOf(positive.getUnitVec3i());
        if (this.entity != null) normal = this.entity.applyRotation(normal, 0);
        return new AABB(BlockPos.ZERO)
                .expandTowards(normal.scale(this.frontExtensionLength + 0.5))
                .expandTowards(normal.scale(-this.backExtensionLength - 0.5))
                .inflate(1);
    }

    public static AssemblyException cannonTooLarge() {
        return new AssemblyException(Component.translatable(
                "exception." + CreateBigCannons.MOD_ID + ".cannon_mount.cannonTooLarge", MAX_CANNON_LENGTH));
    }

    public static AssemblyException invalidCannon() {
        return new AssemblyException(Component.translatable("exception." + CreateBigCannons.MOD_ID + ".cannon_mount.invalidCannon"));
    }
}
