package rbasamoyai.createbigcannons.crafting.boring;

import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;

/**
 * Works through the unbored parts in front of it, nearest first, reaching past parts that are already
 * bored. The original's moving drill head, piston poles and water cooling are not ported.
 */
public class CannonDrillBlockEntity extends KineticBlockEntity {
    private static final int REACH = 16;
    /** Turns of work: 10 seconds at 32 RPM. */
    private static final float WORK = 32 * 200;
    private float progress;

    public CannonDrillBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.CANNON_DRILL, pos, state);
    }

    private BlockPos target() {
        Direction facing = this.getBlockState().getValue(CannonDrillBlock.FACING);
        for (int i = 1; i <= REACH; ++i) {
            BlockPos pos = this.worldPosition.relative(facing, i);
            BlockState state = this.level.getBlockState(pos);
            if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().startsWith("unbored_")) return pos;
            if (!(state.getBlock() instanceof BigCannonBlock || state.getBlock() instanceof AutocannonBaseBlock
                    || BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().startsWith("incomplete_"))) return null;
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level instanceof ServerLevel server) || this.getSpeed() == 0) return;
        BlockPos pos = this.target();
        if (pos == null) {
            this.progress = 0;
            return;
        }
        BlockState state = server.getBlockState(pos);
        this.progress += Math.abs(this.getSpeed());
        if (server.getGameTime() % 10 == 0) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5,
                    pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.1);
            server.playSound(null, pos, state.getSoundType().getHitSound(), SoundSource.BLOCKS, 1, 0.8f);
        }
        if (this.progress < WORK) return;
        this.progress = 0;
        this.bore(server, pos, state);
    }

    private void bore(ServerLevel level, BlockPos pos, BlockState state) {
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().substring("unbored_".length());
        boolean needsFinishing = name.endsWith("breech") || name.endsWith("recoil_spring");
        Block result = BuiltInRegistries.BLOCK.getValue(CreateBigCannons.resource((needsFinishing ? "incomplete_" : "") + name));
        BlockState bored = result.defaultBlockState();
        if (bored.hasProperty(DirectionalBlock.FACING)) {
            bored = bored.setValue(DirectionalBlock.FACING, state.getValue(DirectionalBlock.FACING));
        }
        level.setBlock(pos, bored, Block.UPDATE_ALL);
        rbasamoyai.createbigcannons.crafting.JoinMadePart.join(level, pos);
        level.playSound(null, pos, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1, 1);

        String scrap = name.contains("cast_iron") ? "cast_iron_nugget" : name.contains("bronze") ? "bronze_scrap"
                : name.contains("nethersteel") ? "nethersteel_nugget" : "steel_scrap";
        Item item = BuiltInRegistries.ITEM.getValue(CreateBigCannons.resource(scrap));
        Block.popResource(level, pos, new ItemStack(item, 3));
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putFloat("Progress", this.progress);
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.progress = view.getFloatOr("Progress", 0);
    }
}
