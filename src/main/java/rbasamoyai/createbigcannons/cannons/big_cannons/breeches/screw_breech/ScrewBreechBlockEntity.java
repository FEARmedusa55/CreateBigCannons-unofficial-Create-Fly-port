package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.screw_breech;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class ScrewBreechBlockEntity extends KineticBlockEntity implements IBigCannonBlockEntity {
    private BigCannonBehavior cannonBehavior;
    private float openProgress;

    public ScrewBreechBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.SCREW_BREECH, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(this.cannonBehavior = new BigCannonBehavior(this, this::canLoadBlock));
    }

    /** Loaded from the barrel side only. */
    @Override
    public boolean canLoadBlock(StructureBlockInfo info) {
        return false;
    }

    @Override
    public BigCannonBehavior cannonBehavior() {
        return this.cannonBehavior;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getSpeed() == 0) return;
        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        this.openProgress = Mth.clamp(this.openProgress + convertToDirection(this.getOpeningSpeed(), facing), 0.0f, 1.0f);
        if (this.level == null || this.level.isClientSide()) return;

        BigCannonEnd shown = this.getBlockState().getValue(ScrewBreechBlock.OPEN);
        Direction barrel = facing.getOpposite();
        BigCannonEnd wanted = this.openProgress <= 0 ? BigCannonEnd.CLOSED
                : this.openProgress >= 1 ? BigCannonEnd.OPEN : BigCannonEnd.PARTIAL;
        if (shown == wanted) return;
        // closed joins the breech to the barrel, open separates them, and in between nothing changes
        boolean connected = wanted == BigCannonEnd.CLOSED
                || wanted == BigCannonEnd.PARTIAL && this.cannonBehavior.isConnectedTo(barrel);
        this.level.setBlock(this.worldPosition, this.getBlockState().setValue(ScrewBreechBlock.OPEN, wanted), 3);
        this.cannonBehavior.setConnectedFace(barrel, connected);
        this.notifyUpdate();
        if (this.level.getBlockEntity(this.worldPosition.relative(barrel)) instanceof IBigCannonBlockEntity other) {
            other.cannonBehavior().setConnectedFace(barrel.getOpposite(), connected);
            other.cannonBehavior().blockEntity.notifyUpdate();
        }
    }

    public float getOpeningSpeed() {
        return this.getSpeed() / 512.0f;
    }

    public float getRenderedBlockOffset(float partialTicks) {
        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        return Mth.clamp(this.openProgress + this.getOpeningSpeed() * convertToDirection(partialTicks, facing), 0.0f, 1.0f);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putFloat("Progress", this.openProgress);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.openProgress = view.getFloatOr("Progress", 0);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && state.getBlock() instanceof BigCannonBlock cannon) {
            cannon.onRemoveCannon(state, this.level, pos);
        }
        super.preRemoveSideEffects(pos, state);
    }

    /** A cannon's section in an assembled cannon reaches clients as this tag, which has to name its type to be rebuilt there. */
    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        net.minecraft.nbt.CompoundTag tag = super.getUpdateTag(registries);
        tag.putString("id", net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.getType()).toString());
        return tag;
    }
}
