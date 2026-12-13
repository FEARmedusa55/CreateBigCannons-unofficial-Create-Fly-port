package rbasamoyai.createbigcannons.munitions.big_cannon.grapeshot;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.munitions.BigCannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.AbstractBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.shrapnel.ShrapnelBurst;

/** The bag falls apart as it leaves the muzzle and only the shot inside flies on. */
public class GrapeshotBagProjectile extends AbstractBigCannonProjectile {
    public GrapeshotBagProjectile(EntityType<? extends GrapeshotBagProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        if (this.level() instanceof ServerLevel server) {
            ShrapnelBurst.spawnCone(CBCEntityTypes.GRAPESHOT_BURST, server, this.position(), this.getDeltaMovement(), 25, 0.15);
            this.discard();
        }
    }

    @Override
    public BlockState getRenderedBlockState() {
        return CBCBlocks.BAG_OF_GRAPESHOT.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.NORTH);
    }

    @Override
    protected BigCannonProjectileProperties properties() {
        return BigCannonProjectileProperties.BAG_OF_GRAPESHOT;
    }
}
