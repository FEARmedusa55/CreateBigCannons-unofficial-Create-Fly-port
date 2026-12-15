package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.sliding_breech;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.contraptions.ControlledContraptionEntity;
import com.zurrtum.create.content.contraptions.TranslatingContraption;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

public class SlidingBreechBlockEntity extends KineticBlockEntity implements IBigCannonBlockEntity {
    private BigCannonBehavior cannonBehavior;
    private float openProgress;
    private boolean canClose = true;

    public SlidingBreechBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.SLIDING_BREECH, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(this.cannonBehavior = new BigCannonBehavior(this, this::canLoadBlock));
    }

    @Override
    public BigCannonBehavior cannonBehavior() {
        return this.cannonBehavior;
    }

    public boolean isOpen() {
        return this.openProgress >= 1.0f;
    }

    @Override
    public boolean canLoadBlock(StructureBlockInfo info) {
        return this.isOpen() && IBigCannonBlockEntity.super.canLoadBlock(info);
    }

    public BigCannonEnd getOpeningType() {
        return BigCannonEnd.getOpeningType(this.openProgress);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getSpeed() == 0) return;
        float progress = this.getOpeningSpeed();
        boolean couldClose = this.canClose;
        this.canClose = this.canClose();
        if (progress > 0 || this.canClose) {
            this.openProgress = Mth.clamp(this.openProgress + progress, 0.0f, 1.0f);
        }
        if (couldClose != this.canClose) {
            this.notifyUpdate();
        }
    }

    /** The block cannot close on a loaded round or on a ramrod that is still inside it. */
    public boolean canClose() {
        if (!this.cannonBehavior.block().state().isAir()) return false;
        for (ControlledContraptionEntity entity : this.level.getEntitiesOfClass(ControlledContraptionEntity.class,
                new AABB(this.worldPosition))) {
            if (entity.getContraption() instanceof TranslatingContraption) return false;
        }
        return true;
    }

    public float getOpeningSpeed() {
        return this.getSpeed() > 0 || this.canClose ? this.getSpeed() / 512.0f : 0.0f;
    }

    public float getRenderedBlockOffset(float partialTicks) {
        return Mth.clamp(this.openProgress + this.getOpeningSpeed() * partialTicks, 0.0f, 1.0f);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putFloat("Progress", this.openProgress);
        if (clientPacket) view.putBoolean("CanClose", this.canClose);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.openProgress = view.getFloatOr("Progress", 0);
        if (clientPacket) this.canClose = view.getBooleanOr("CanClose", true);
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
