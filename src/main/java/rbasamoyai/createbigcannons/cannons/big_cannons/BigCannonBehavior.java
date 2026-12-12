package rbasamoyai.createbigcannons.cannons.big_cannons;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Rotation;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonMunitionBlock;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.cannons.CannonBehavior;

/** A barrel section's connections, plus whatever block has been loaded into it. */
public class BigCannonBehavior extends CannonBehavior {
    public static final BehaviourType<BigCannonBehavior> TYPE = new BehaviourType<>();
    public static final StructureBlockInfo EMPTY = new StructureBlockInfo(BlockPos.ZERO, Blocks.AIR.defaultBlockState(), null);

    protected Optional<StructureBlockInfo> containedBlockInfo = Optional.empty();
    protected final Predicate<StructureBlockInfo> predicate;

    public BigCannonBehavior(SmartBlockEntity be, Predicate<StructureBlockInfo> predicate) {
        super(be);
        this.predicate = predicate;
    }

    public StructureBlockInfo block() {
        return this.containedBlockInfo.orElse(EMPTY);
    }

    public boolean canLoadBlock(StructureBlockInfo info) {
        return this.predicate.test(info);
    }

    public boolean tryLoadingBlock(StructureBlockInfo info) {
        if (!this.canLoadBlock(info)) return false;
        this.loadBlock(info);
        return true;
    }

    public void loadBlock(StructureBlockInfo info) {
        this.containedBlockInfo = Optional.ofNullable(info);
    }

    public void removeBlock() {
        this.loadBlock(null);
    }

    /** A turned cannon turns what is loaded in it. */
    @Override
    protected void onRotate(Direction.Axis rotationAxis, Rotation rotation) {
        this.containedBlockInfo.ifPresent(info -> {
            if (info.state().getBlock() instanceof BigCannonMunitionBlock munition) {
                this.loadBlock(new StructureBlockInfo(info.pos(),
                        munition.onCannonRotate(info.state(), rotationAxis, rotation), info.nbt()));
            }
        });
        super.onRotate(rotationAxis, rotation);
    }

    @Override
    public void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        this.containedBlockInfo.filter(info -> !info.state().isAir()).ifPresent(info -> {
            view.putLong("Pos", info.pos().asLong());
            view.store("State", BlockState.CODEC, info.state());
            if (info.nbt() != null) view.store("Data", CompoundTag.CODEC, info.nbt());
        });
    }

    @Override
    public void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.containedBlockInfo = view.read("State", BlockState.CODEC).map(state -> new StructureBlockInfo(
                BlockPos.of(view.getLongOr("Pos", 0)), state, view.read("Data", CompoundTag.CODEC).orElse(null)));
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }
}
