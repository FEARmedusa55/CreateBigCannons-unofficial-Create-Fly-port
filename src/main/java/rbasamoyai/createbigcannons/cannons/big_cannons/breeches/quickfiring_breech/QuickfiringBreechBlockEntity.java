package rbasamoyai.createbigcannons.cannons.big_cannons.breeches.quickfiring_breech;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.config.CBCDefaults;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/**
 * The lever and door of a quick-firing breech. It only opens on an assembled cannon: a placed one drops back to closed,
 * and the contraption ticks the one inside it.
 */
public class QuickfiringBreechBlockEntity extends SmartBlockEntity implements IBigCannonBlockEntity {
    private BigCannonBehavior cannonBehavior;
    private int openProgress;
    private int openDirection;
    /** Set by the tutorial, which moves the door itself. */
    private boolean inPonder;

    public QuickfiringBreechBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.QUICKFIRING_BREECH, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(this.cannonBehavior = new BigCannonBehavior(this, this::canLoadBlock));
    }

    /** Rounds go into the section beyond the breech, never into the breech itself. */
    @Override
    public boolean canLoadBlock(StructureBlockInfo info) {
        return false;
    }

    @Override
    public BigCannonBehavior cannonBehavior() {
        return this.cannonBehavior;
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putInt("OpenProgress", this.openProgress);
        view.putInt("OpenDirection", this.openDirection);
        if (this.inPonder) view.putBoolean("InPonder", true);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.openProgress = Math.max(view.getIntOr("OpenProgress", 0), 0);
        this.openDirection = Mth.clamp(view.getIntOr("OpenDirection", 0), -1, 1);
        this.inPonder = view.getBooleanOr("InPonder", false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.inPonder) return;
        // a placed breech is shut; the one in an assembled cannon is not ticked here
        this.openProgress = 0;
        this.openDirection = 0;
    }

    /** Called every tick by the assembled cannon, on both sides. */
    public void tickAnimation() {
        if (this.openDirection != 0) {
            this.openProgress = Mth.clamp(this.openProgress + this.openDirection, 0, openingTime());
            if (this.openProgress == 0 || this.openProgress == openingTime()) this.openDirection = 0;
        }
    }

    /** From the server, for the copy of this breech that is drawn. */
    public void applyAnimation(int progress, int direction) {
        this.openProgress = Math.max(progress, 0);
        this.openDirection = Mth.clamp(direction, -1, 1);
    }

    public boolean isOpen() {
        return this.openProgress >= openingTime();
    }

    public boolean isMoving() {
        return this.openDirection != 0;
    }

    /** 1 while it opens, -1 while it closes. */
    public int getOpenDirection() {
        return this.openDirection;
    }

    public void toggleOpening() {
        if (this.isMoving()) return;
        this.openDirection = this.isOpen() ? -1 : 1;
    }

    public float getOpenProgress(float partialTicks) {
        return Mth.clamp((this.openProgress + this.openDirection * partialTicks) / openingTime(), 0.0f, 1.0f);
    }

    public static int openingTime() {
        return Math.max(CBCDefaults.QUICKFIRING_BREECH_OPENING_TIME, 1);
    }

    /** A cannon's section in an assembled cannon reaches clients as this tag, which has to name its type to be rebuilt there. */
    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        net.minecraft.nbt.CompoundTag tag = super.getUpdateTag(registries);
        tag.putString("id", net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.getType()).toString());
        return tag;
    }
}
