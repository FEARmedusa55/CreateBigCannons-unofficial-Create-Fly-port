package rbasamoyai.createbigcannons.munitions.autocannon;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** How much autocannon fire each block has taken. Forgotten when the server stops. */
final class BlockWear {
    private static final Map<ServerLevel, Map<BlockPos, Double>> WORN = new WeakHashMap<>();

    static void damage(ServerLevel level, BlockPos pos, BlockState state, double amount, double toughness) {
        Map<BlockPos, Double> worn = WORN.computeIfAbsent(level, l -> new HashMap<>());
        BlockPos key = pos.immutable();
        double total = worn.getOrDefault(key, 0.0) + Math.max(amount, 0);
        int crack = key.hashCode();
        if (total >= toughness) {
            worn.remove(key);
            level.destroyBlockProgress(crack, key, -1);
            level.destroyBlock(key, false);
        } else {
            worn.put(key, total);
            level.destroyBlockProgress(crack, key, (int) (total / toughness * 10));
        }
    }

    private BlockWear() {
    }
}
