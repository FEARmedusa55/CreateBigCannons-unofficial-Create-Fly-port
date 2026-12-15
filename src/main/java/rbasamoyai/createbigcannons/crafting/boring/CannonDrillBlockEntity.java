package rbasamoyai.createbigcannons.crafting.boring;

import com.zurrtum.create.AllClientHandle;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.contraptions.ContraptionCollider;
import com.zurrtum.create.content.contraptions.ControlledContraptionEntity;
import com.zurrtum.create.content.contraptions.bearing.BearingContraption;
import com.zurrtum.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.zurrtum.create.content.contraptions.piston.LinearActuatorBlockEntity;
import com.zurrtum.create.content.contraptions.piston.MechanicalPistonBlock;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/**
 * The moving drill. It only bores parts that are spinning on a mechanical bearing facing it, needs water, and
 * must turn at least as fast as that lathe. A part is done when the bit has gone the whole way through it.
 */
public class CannonDrillBlockEntity extends LinearActuatorBlockEntity {

    public static final TagKey<Block> PASS_THROUGH =
            TagKey.create(Registries.BLOCK, CreateBigCannons.resource("drill_can_pass_through"));

    public enum Problem { NONE, DRY_BORE, TOO_WEAK }

    public final SingleVariantStorage<FluidVariant> water = new SingleVariantStorage<>() {
        @Override
        protected FluidVariant getBlankVariant() {
            return FluidVariant.blank();
        }

        @Override
        protected long getCapacity(FluidVariant variant) {
            return FluidConstants.BUCKET;
        }

        @Override
        protected boolean canInsert(FluidVariant variant) {
            return variant.isOf(Fluids.WATER);
        }

        @Override
        protected void onFinalCommit() {
            CannonDrillBlockEntity.this.setChanged();
            CannonDrillBlockEntity.this.waterChanged = true;
        }
    };

    protected int extensionLength;
    private boolean waterChanged;
    private float boreSpeed;
    private float addedStress;
    private Problem problem = Problem.NONE;
    /** The part the bit is partway through. */
    private @Nullable BlockPos boringPos;

    public CannonDrillBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_DRILL, pos, state);
    }

    public Problem problem() {
        return this.problem;
    }

    /** Millibuckets of water held. */
    public long waterAmount() {
        return this.water.amount * 1000 / FluidConstants.BUCKET;
    }

    /** Pipes join on the two faces that are neither the shaft's nor the ends. */
    public boolean acceptsPipe(Direction side) {
        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        boolean alongFirst = this.getBlockState().getValue(CannonDrillBlock.AXIS_ALONG_FIRST_COORDINATE);
        Direction.Axis pipe = switch (facing.getAxis()) {
            case X -> alongFirst ? Direction.Axis.Z : Direction.Axis.Y;
            case Y -> alongFirst ? Direction.Axis.Z : Direction.Axis.X;
            case Z -> alongFirst ? Direction.Axis.Y : Direction.Axis.X;
        };
        return side.getAxis() == pipe;
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        this.extensionLength = view.getIntOr("ExtensionLength", 0);
        this.water.variant = view.read("Water", FluidVariant.CODEC).orElse(FluidVariant.blank());
        this.water.amount = view.getLongOr("WaterAmount", 0);
        this.boringPos = view.read("BoringPos", BlockPos.CODEC).orElse(null);
        this.problem = Problem.values()[view.getIntOr("Problem", 0)];
        super.read(view, clientPacket);
        this.boreSpeed = view.getFloatOr("BoreSpeed", 0);
        this.addedStress = view.getFloatOr("AddedStress", 0);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        view.putInt("ExtensionLength", this.extensionLength);
        if (!this.water.variant.isBlank()) view.store("Water", FluidVariant.CODEC, this.water.variant);
        view.putLong("WaterAmount", this.water.amount);
        if (this.boringPos != null) view.store("BoringPos", BlockPos.CODEC, this.boringPos);
        view.putInt("Problem", this.problem.ordinal());
        view.putFloat("BoreSpeed", this.boreSpeed);
        view.putFloat("AddedStress", this.addedStress);
        super.write(view, clientPacket);
    }

    @Override
    protected void assemble() throws AssemblyException {
        if (!(this.level.getBlockState(this.worldPosition).getBlock() instanceof CannonDrillBlock)) return;
        this.problem = Problem.NONE;

        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        CannonDrillingContraption contraption = new CannonDrillingContraption(facing, this.getMovementSpeed() < 0);
        if (!contraption.assemble(this.level, this.worldPosition)) return;

        Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, facing.getAxis());
        Direction movement = this.getSpeed() > 0 ^ facing.getAxis() != Direction.Axis.Z ? positive : positive.getOpposite();
        BlockPos anchor = contraption.anchor.relative(facing, contraption.initialExtensionProgress);
        if (ContraptionCollider.isCollidingWithWorld(this.level, contraption, anchor.relative(movement), movement)) return;

        this.extensionLength = contraption.extensionLength;
        float resultingOffset = contraption.initialExtensionProgress + Math.signum(this.getMovementSpeed()) * 0.5f;
        if (resultingOffset <= 0 || resultingOffset >= this.extensionLength) return;

        // do not start into something on the lathe that cannot be drilled
        if (movement == facing) {
            Lathe lathe = this.latheAt(contraption, contraption.bitCell(contraption.initialExtensionProgress + 1), null);
            if (lathe != null && blocksDrill(lathe.block().state())) return;
        }

        this.running = true;
        this.offset = contraption.initialExtensionProgress;
        this.sendData();
        this.clientOffsetDiff = 0;

        contraption.removeBlocksFromWorld(this.level, BlockPos.ZERO.relative(facing, contraption.initialExtensionProgress));
        this.movedContraption = ControlledContraptionEntity.create(this.level, this, contraption);
        this.resetContraptionToOffset();
        this.forceMove = true;
        this.level.addFreshEntity(this.movedContraption);

        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(this.level, this.worldPosition);
    }

    @Override
    public void disassemble() {
        if (!this.running && this.movedContraption == null) return;
        if (!this.remove) {
            this.level.setBlock(this.worldPosition,
                    this.getBlockState().setValue(CannonDrillBlock.STATE, MechanicalPistonBlock.PistonState.EXTENDED),
                    Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
        }
        if (this.movedContraption != null) {
            this.resetContraptionToOffset();
            this.movedContraption.disassemble();
            AllSoundEvents.CONTRAPTION_DISASSEMBLE.playOnServer(this.level, this.worldPosition);
        }
        this.running = false;
        this.movedContraption = null;
        this.stopBoring();
        this.sendData();
        if (this.remove) {
            this.level.levelEvent(2001, this.worldPosition, Block.getId(this.getBlockState()));
            this.level.gameEvent(null, GameEvent.BLOCK_DESTROY, this.worldPosition);
            CannonDrillBlock.destroyExtensionPoles(this.level, this.worldPosition, this.getBlockState(), true);
        }
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        this.boreSpeed = 0;
        this.setAddedStress(0);
        this.problem = Problem.NONE;
    }

    @Override
    public void tick() {
        if (this.level instanceof ServerLevel server) {
            if (this.running && !this.waitingForSpeedChange && this.movedContraption != null) this.bore(server);
            if (this.waterChanged && server.getGameTime() % 5 == 0) {
                this.waterChanged = false;
                this.sendData();
            }
        }
        super.tick();
    }

    /** The lathe filling this cell, if there is one on this drill's line. */
    private @Nullable Lathe latheAt(CannonDrillingContraption drill, BlockPos cell,
                                    @Nullable ControlledContraptionEntity self) {
        Direction facing = drill.orientation();
        for (ControlledContraptionEntity entity : this.level.getEntitiesOfClass(ControlledContraptionEntity.class,
                new AABB(cell).inflate(2), e -> e != self)) {
            if (!(entity.getContraption() instanceof BearingContraption contraption) || entity.isPassenger()
                    || contraption.getFacing() != facing.getOpposite()) continue;
            BlockPos anchor = BlockPos.containing(entity.position().add(0.5, 0.5, 0.5));
            if (!(this.level.getBlockEntity(anchor.relative(facing)) instanceof MechanicalBearingBlockEntity bearing)) {
                continue;
            }
            BlockPos local = cell.subtract(anchor);
            if (contraption.getBlocks().containsKey(local)) return new Lathe(entity, contraption, bearing, local);
        }
        return null;
    }

    private record Lathe(ControlledContraptionEntity entity, BearingContraption contraption,
                         MechanicalBearingBlockEntity bearing, BlockPos local) {
        StructureBlockInfo block() {
            return this.contraption.getBlocks().get(this.local);
        }
    }

    private static boolean blocksDrill(BlockState state) {
        return !BoringResult.canBore(state) && !state.is(PASS_THROUGH);
    }

    private void bore(ServerLevel server) {
        CannonDrillingContraption drill = (CannonDrillingContraption) this.movedContraption.getContraption();
        Direction facing = drill.orientation();
        this.finishUpTo(server, this.offset);
        int modifier = facing.getAxisDirection().getStep() * (facing.getAxis() == Direction.Axis.Z ? -1 : 1);
        if (this.getSpeed() * -modifier <= 0) {
            this.stopBoring();
            return;
        }

        BlockPos cell = drill.bitCell(Mth.floor(this.offset + 1.0E-3f) + 1);
        Lathe lathe = this.latheAt(drill, cell, this.movedContraption instanceof ControlledContraptionEntity c ? c : null);
        if (lathe == null) {
            this.stopBoring();
            return;
        }
        BlockState state = lathe.block().state();
        if (!BoringResult.canBore(state)) {
            this.stopBoring();
            if (blocksDrill(state)) this.halt();
            return;
        }
        this.boringPos = cell;
        if (lathe.contraption().stalled) return;

        float latheSpeed = Math.abs(lathe.bearing().getSpeed());
        if (latheSpeed == 0) {
            this.boreSpeed = 0;
            this.setAddedStress(0);
            return;
        }
        if (latheSpeed > Math.abs(this.getSpeed())) {
            this.fail(Problem.TOO_WEAK);
            return;
        }
        if (this.problem != Problem.NONE) return;

        // half a millibucket a tick for every RPM of the lathe
        long needed = (long) (latheSpeed * 0.5f) * (FluidConstants.BUCKET / 1000);
        boolean start = this.boreSpeed == 0;
        if (needed > 0) {
            long drained = 0;
            if (!this.water.variant.isBlank()) {
                try (Transaction transaction = Transaction.openOuter()) {
                    drained = this.water.extract(this.water.variant, needed, transaction);
                    transaction.commit();
                }
            }
            if (drained < needed) {
                this.fail(Problem.DRY_BORE);
                server.playSound(null, cell, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1, 2);
                server.sendParticles(ParticleTypes.SMOKE, cell.getX() + 0.5 - facing.getStepX() * 0.5,
                        cell.getY() + 0.5 - facing.getStepY() * 0.5, cell.getZ() + 0.5 - facing.getStepZ() * 0.5,
                        10, 0, 0, 0, 0.02);
                return;
            }
        }

        float weight = state.getBlock() instanceof BigCannonBlock cannon
                ? cannon.getCannonMaterial().properties().weight() : 1;
        float degreesPerTick = latheSpeed * 0.3f;
        this.boreSpeed = degreesPerTick / 512 / (weight == 0 ? 1 : weight) * Math.signum(this.getSpeed());
        this.setAddedStress(weight);
        if (start) this.sendData();
        if (server.getGameTime() % 4 == 0) {
            server.playSound(null, cell, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1,
                    Math.min(latheSpeed / 128, 2));
        }
    }

    /** Turns the part being bored into its result once the bit has passed all the way through it. */
    private void finishUpTo(ServerLevel server, float reached) {
        if (this.boringPos == null || this.movedContraption == null) return;
        CannonDrillingContraption drill = (CannonDrillingContraption) this.movedContraption.getContraption();
        Direction facing = drill.orientation();
        BlockPos at = drill.bitCell(Mth.floor(reached + 1.0E-3f));
        int past = (at.get(facing.getAxis()) - this.boringPos.get(facing.getAxis()))
                * facing.getAxisDirection().getStep();
        if (past < 0) return;

        BlockPos pos = this.boringPos;
        this.boringPos = null;
        Lathe lathe = this.latheAt(drill, pos,
                this.movedContraption instanceof ControlledContraptionEntity c ? c : null);
        if (lathe == null || lathe.contraption().stalled) return;
        StructureBlockInfo info = lathe.block();
        if (!BoringResult.canBore(info.state())) return;

        BlockState bored = BoringResult.of(info.state());
        CompoundTag data = BoringResult.data(lathe.contraption().getBlocks(), lathe.local(), bored);
        lathe.contraption().getBlocks().put(lathe.local(), new StructureBlockInfo(lathe.local(), bored, data));
        lathe.entity().setBlock(lathe.local(), new StructureBlockInfo(lathe.local(), bored, data));
        lathe.contraption().invalidateColliders();
        lathe.bearing().notifyUpdate();

        Identifier unbored = BuiltInRegistries.BLOCK.getKey(info.state().getBlock());
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
                CreateBigCannons.resource("boring_scrap/" + unbored.getPath()));
        LootParams params = new LootParams.Builder(server)
                .withParameter(LootContextParams.BLOCK_STATE, info.state())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .create(LootContextParamSets.BLOCK);
        server.getServer().reloadableRegistries().getLootTable(key).getRandomItems(params)
                .forEach(stack -> Block.popResource(server, pos, stack));
        server.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1, 1);
    }

    private void fail(Problem failure) {
        if (this.problem == failure) return;
        this.problem = failure;
        this.boreSpeed = 0;
        this.setAddedStress(0);
        this.movedContraption.setContraptionMotion(Vec3.ZERO);
        this.forceMove = true;
        this.sendData();
    }

    private void stopBoring() {
        this.boringPos = null;
        this.boreSpeed = 0;
        this.setAddedStress(0);
    }

    /** Something on the lathe that cannot be drilled: stop as against a wall. */
    private void halt() {
        this.movedContraption.setContraptionMotion(Vec3.ZERO);
        this.offset = this.getGridOffset(this.offset);
        this.resetContraptionToOffset();
        this.collided();
    }

    private void setAddedStress(float stress) {
        if (this.addedStress == stress) return;
        this.addedStress = stress;
        if (this.level != null && !this.level.isClientSide() && this.hasNetwork()) {
            this.getOrCreateNetwork().updateStressFor(this, this.calculateStressApplied());
            this.sendData();
        }
    }

    @Override
    public float calculateStressApplied() {
        return this.lastStressApplied = super.calculateStressApplied() + this.addedStress;
    }

    @Override
    protected void tryDisassemble() {
        if (this.level instanceof ServerLevel server && !this.remove) this.finishUpTo(server, this.offset);
        super.tryDisassemble();
    }

    @Override
    protected void collided() {
        super.collided();
        if (!this.running && this.getMovementSpeed() > 0) this.assembleNextTick = true;
    }

    @Override
    protected int getExtensionRange() {
        return this.extensionLength;
    }

    @Override
    protected int getInitialOffset() {
        return this.movedContraption == null ? 0
                : ((CannonDrillingContraption) this.movedContraption.getContraption()).initialExtensionProgress;
    }

    @Override
    public float getMovementSpeed() {
        float movementSpeed = this.problem != Problem.NONE ? 0
                : Mth.clamp(this.boreSpeed != 0 ? this.boreSpeed : convertToLinear(this.getSpeed()), -0.49f, 0.49f);
        if (this.level.isClientSide()) movementSpeed *= AllClientHandle.INSTANCE.getServerSpeed();
        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        int modifier = facing.getAxisDirection().getStep() * (facing.getAxis() == Direction.Axis.Z ? -1 : 1);
        movementSpeed = movementSpeed * -modifier + this.clientOffsetDiff / 2.0f;

        movementSpeed = Mth.clamp(movementSpeed, -this.offset, this.getExtensionRange() - this.offset);
        if (this.sequencedOffsetLimit >= 0) {
            movementSpeed = (float) Mth.clamp(movementSpeed, -this.sequencedOffsetLimit, this.sequencedOffsetLimit);
        }
        return movementSpeed;
    }

    @Override
    protected Vec3 toMotionVector(float speed) {
        return Vec3.atLowerCornerOf(this.getBlockState().getValue(BlockStateProperties.FACING).getUnitVec3i()).scale(speed);
    }

    @Override
    protected Vec3 toPosition(float offset) {
        return Vec3.atLowerCornerOf(this.getBlockState().getValue(BlockStateProperties.FACING).getUnitVec3i())
                .scale(offset)
                .add(Vec3.atLowerCornerOf(this.movedContraption.getContraption().anchor));
    }
}
