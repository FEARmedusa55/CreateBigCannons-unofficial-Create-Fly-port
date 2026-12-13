package rbasamoyai.createbigcannons.crafting.casting;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.Direction;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCFluids;

/**
 * Casts stack into a column. The middle block of each layer knows its mould; the lowest middle block
 * holds the metal for the whole column and runs the cooling.
 */
public class CannonCastBlockEntity extends SmartBlockEntity {
    private static final int MAX_HEIGHT = 32;
    private static final long DROPLETS = 81;

    private String shape = "";
    private BlockPos centerOffset = BlockPos.ZERO;
    private int progress;
    private boolean removing;

    public final SingleVariantStorage<FluidVariant> tank = new SingleVariantStorage<>() {
        @Override
        protected FluidVariant getBlankVariant() {
            return FluidVariant.blank();
        }

        @Override
        protected long getCapacity(FluidVariant variant) {
            return CannonCastBlockEntity.this.capacity();
        }

        @Override
        protected boolean canInsert(FluidVariant variant) {
            return CBCFluids.metalOf(variant.getFluid()) != null;
        }

        @Override
        protected boolean canExtract(FluidVariant variant) {
            return false;
        }

        @Override
        protected void onFinalCommit() {
            CannonCastBlockEntity.this.notifyUpdate();
            CannonCastBlockEntity.this.updateComparators();
        }
    };

    private void updateComparators() {
        if (this.level == null) return;
        for (CannonCastBlockEntity layer : this.column()) {
            for (BlockPos around : BlockPos.betweenClosed(layer.worldPosition.offset(-1, 0, -1), layer.worldPosition.offset(1, 0, 1))) {
                if (this.level.getBlockEntity(around) instanceof CannonCastBlockEntity) {
                    this.level.updateNeighbourForOutputSignal(around, CBCBlocks.CANNON_CAST);
                }
            }
        }
    }

    public CannonCastBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_CAST, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
    }

    public void setShape(String shape) {
        this.shape = shape;
        this.notifyUpdate();
    }

    public void setCenter(BlockPos center) {
        this.centerOffset = center.subtract(this.worldPosition);
        this.notifyUpdate();
    }

    public boolean isCenter() {
        return !this.shape.isEmpty();
    }

    private CannonCastBlockEntity centerAt(BlockPos pos) {
        return this.level != null && this.level.getBlockEntity(pos) instanceof CannonCastBlockEntity cast && cast.isCenter()
                ? cast : null;
    }

    /** The lowest middle block of this column. */
    public CannonCastBlockEntity controller() {
        CannonCastBlockEntity at = this.isCenter() ? this : this.centerAt(this.worldPosition.offset(this.centerOffset));
        if (at == null) return this;
        for (int i = 0; i < MAX_HEIGHT; ++i) {
            CannonCastBlockEntity below = at.centerAt(at.worldPosition.below());
            if (below == null) break;
            at = below;
        }
        return at;
    }

    private List<CannonCastBlockEntity> column() {
        List<CannonCastBlockEntity> list = new ArrayList<>();
        CannonCastBlockEntity at = this;
        while (at != null && list.size() < MAX_HEIGHT) {
            list.add(at);
            at = at.centerAt(at.worldPosition.above());
        }
        return list;
    }

    private long capacity() {
        long total = 0;
        for (CannonCastBlockEntity layer : this.column()) {
            if (layer.isCenter()) total += CastingTable.millibuckets(layer.shape) * DROPLETS;
        }
        return total;
    }

    /** Pipes may fill the column from any of its blocks. */
    public Storage<FluidVariant> storage() {
        return this.controller().tank;
    }

    public float fillFraction() {
        CannonCastBlockEntity controller = this.controller();
        long capacity = controller.capacity();
        return capacity == 0 ? 0 : (float) controller.tank.amount / capacity;
    }

    public float castFraction() {
        CannonCastBlockEntity controller = this.controller();
        return controller.progress / (float) controller.castingTime();
    }

    private int castingTime() {
        return "nethersteel".equals(CBCFluids.metalOf(this.tank.variant.getFluid())) ? 600 : 400;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null || this.level.isClientSide() || !this.isCenter() || this.controller() != this) return;
        String metal = CBCFluids.metalOf(this.tank.variant.getFluid());
        // the column has to stand on something, and every mould has to make something from this metal
        boolean cooling = metal != null && this.tank.amount >= this.capacity()
                && !this.level.getBlockState(this.worldPosition.below()).canBeReplaced()
                && this.column().stream().allMatch(layer -> CastingTable.result(layer.shape, metal) != null);
        if (!cooling) {
            this.progress = 0;
            return;
        }
        if (++this.progress % 20 == 0) this.notifyUpdate();
        if (this.progress >= this.castingTime()) this.finish(metal);
    }

    private void finish(String metal) {
        List<CannonCastBlockEntity> layers = this.column();
        for (CannonCastBlockEntity layer : layers) layer.removing = true;
        BlockPos base = this.worldPosition;
        for (int y = 0; y < layers.size(); ++y) {
            CannonCastBlockEntity layer = layers.get(y);
            BlockPos pos = base.above(y);
            Block result = CastingTable.result(layer.shape, metal);
            boolean large = CastingTable.large(layer.shape);
            BlockState state = result.defaultBlockState();
            // ends are closed away from the barrel above them
            if (state.hasProperty(DirectionalBlock.FACING)) {
                state = state.setValue(DirectionalBlock.FACING,
                        layer.shape.equals("cannon_end") ? Direction.DOWN : Direction.UP);
            }
            this.level.setBlock(pos, state, Block.UPDATE_ALL);
            if (!large) continue;
            for (BlockPos around : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
                if (around.equals(pos)) continue;
                if (this.level.getBlockEntity(around) instanceof CannonCastBlockEntity part) part.removing = true;
                this.level.setBlock(around, CBCBlocks.FINISHED_CANNON_CAST.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        this.level.playSound(null, base, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1, 1);
    }

    /** Breaking any block of a layer crumbles the whole layer, and what was poured into it is lost. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide() && !this.removing) {
            BlockPos center = pos.offset(this.centerOffset);
            for (BlockPos around : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
                if (!around.equals(pos) && this.level.getBlockEntity(around) instanceof CannonCastBlockEntity other
                        && around.offset(other.centerOffset).equals(center)) {
                    other.removing = true;
                    this.level.setBlock(around, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putString("Shape", this.shape);
        view.putLong("Center", this.centerOffset.asLong());
        view.putInt("Progress", this.progress);
        if (!this.tank.variant.isBlank()) view.store("Fluid", FluidVariant.CODEC, this.tank.variant);
        view.putLong("Amount", this.tank.amount);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.shape = view.getStringOr("Shape", "");
        this.centerOffset = BlockPos.of(view.getLongOr("Center", 0));
        this.progress = view.getIntOr("Progress", 0);
        this.tank.variant = view.read("Fluid", FluidVariant.CODEC).orElse(FluidVariant.blank());
        this.tank.amount = view.getLongOr("Amount", 0);
    }
}
