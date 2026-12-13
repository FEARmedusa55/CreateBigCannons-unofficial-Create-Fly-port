package rbasamoyai.createbigcannons.munitions.big_cannon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

/** A shell: it does nothing special until its fuze says so. */
public abstract class FuzedBigCannonProjectile extends AbstractBigCannonProjectile {
    private ItemStack fuze = ItemStack.EMPTY;
    private boolean detonated;

    protected FuzedBigCannonProjectile(EntityType<? extends FuzedBigCannonProjectile> type, Level level) {
        super(type, level);
    }

    public void setFuze(ItemStack fuze) {
        this.fuze = fuze.copy();
    }

    /** Whether the fuze sits in the base, where impact and proximity fuzes cannot sense anything. */
    protected boolean baseFuze() {
        return false;
    }

    protected abstract void detonate(ServerLevel level, Vec3 at);

    private void goOff(Vec3 at) {
        if (this.detonated || !(this.level() instanceof ServerLevel server)) return;
        this.detonated = true;
        this.removeNextTick = true;
        this.detonate(server, at);
    }

    /** For a placed shell that goes off where it is. */
    public void detonateInPlace() {
        this.goOff(this.position());
        this.discard();
    }

    private @Nullable FuzeItem activeFuze() {
        return !this.level().isClientSide() && !this.detonated && !this.isRemoved()
                && this.fuze.getItem() instanceof FuzeItem item ? item : null;
    }

    @Override
    public void tick() {
        super.tick();
        FuzeItem item = this.activeFuze();
        if (item != null && item.onProjectileTick(this.fuze, this)) {
            this.goOff(this.position());
            this.discard();
        }
    }

    @Override
    protected boolean onClip(Vec3 start, Vec3 end) {
        FuzeItem item = this.activeFuze();
        Vec3 at = item == null ? null : item.onProjectileClip(this.fuze, this, start, end, this.baseFuze());
        if (at == null) return false;
        this.goOff(at);
        return true;
    }

    @Override
    protected boolean onImpact(Vec3 location, ImpactResult result) {
        FuzeItem item = this.activeFuze();
        if (item == null || !item.onProjectileImpact(this.fuze, this, result, this.baseFuze())) return false;
        this.goOff(location);
        return true;
    }

    @Override
    protected boolean canLingerInGround() {
        return this.fuze.getItem() instanceof FuzeItem item && item.canLingerInGround(this.fuze);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        if (!this.fuze.isEmpty()) view.store("Fuze", ItemStack.CODEC, this.fuze);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        this.fuze = view.read("Fuze", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }
}
