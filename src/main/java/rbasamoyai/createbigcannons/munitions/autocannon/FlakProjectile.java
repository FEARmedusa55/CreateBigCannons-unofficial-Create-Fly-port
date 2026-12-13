package rbasamoyai.createbigcannons.munitions.autocannon;

import rbasamoyai.createbigcannons.effects.CBCParticles;
import rbasamoyai.createbigcannons.effects.CBCEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.index.CBCSounds;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.ShellExplosions;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurst;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

/** A round with a fuze that bursts into fragments. */
public class FlakProjectile extends AbstractAutocannonProjectile {
    private ItemStack fuze = ItemStack.EMPTY;
    private boolean burst;

    public FlakProjectile(EntityType<? extends FlakProjectile> type, Level level) {
        super(type, level);
    }

    public void setFuze(ItemStack fuze) {
        this.fuze = fuze;
    }

    private boolean detonate(Vec3 at) {
        if (this.burst || !(this.level() instanceof ServerLevel server)) return false;
        this.burst = true;
        this.removeNextTick = true;
        ShellExplosions.explode(server, this, at, 1, 2.5f, CBCSounds.SHRAPNEL_SHELL_EXPLOSION, 4);
        CBCEffects.send(server, CBCParticles.FLAK_CLOUD, at, Vec3.ZERO, 1, 1, 0);
        ShrapnelBurst.spawnCone(CBCEntityTypes.FLAK_BURST, server, at, this.getDeltaMovement(), 15, 0.25);
        return true;
    }

    private FuzeItem fuzeItem() {
        return !this.level().isClientSide() && !this.burst && !this.isRemoved() && this.fuze.getItem() instanceof FuzeItem item
                ? item : null;
    }

    @Override
    public void tick() {
        super.tick();
        FuzeItem item = this.fuzeItem();
        if (item != null && item.onProjectileTick(this.fuze, this)) {
            this.detonate(this.position());
            this.discard();
        }
    }

    @Override
    protected boolean onClip(Vec3 start, Vec3 end) {
        FuzeItem item = this.fuzeItem();
        Vec3 at = item == null ? null : item.onProjectileClip(this.fuze, this, start, end, false);
        return at != null && this.detonate(at);
    }

    @Override
    protected boolean onImpact(Vec3 location, ImpactResult result) {
        FuzeItem item = this.fuzeItem();
        return item != null && item.onProjectileImpact(this.fuze, this, result, false) && this.detonate(location);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.FLAK_AUTOCANNON;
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
