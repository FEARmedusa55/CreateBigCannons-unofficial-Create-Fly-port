package rbasamoyai.createbigcannons.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;

/** A part made in place joins the ones it touches, as a placed one does. */
public final class JoinMadePart {
    public static void join(Level level, BlockPos pos) {
        BigCannonBlock.onPlace(level, pos);
        AutocannonBaseBlock.connect(level, pos);
    }

    private JoinMadePart() {
    }
}
