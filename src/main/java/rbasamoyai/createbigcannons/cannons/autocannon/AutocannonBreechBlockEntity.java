package rbasamoyai.createbigcannons.cannons.autocannon;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.index.CBCBlockEntities;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmoContainerItem;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmo;

/** Holds the rounds (up to five loose ones, or an ammo container) and times the shots. */
public class AutocannonBreechBlockEntity extends AutocannonBlockEntity {
    /** Ticks between shots for redstone strength 1 to 15: 10 to 300 rounds a minute. */
    private static final int[] FIRE_RATES = {120, 80, 60, 48, 40, 30, 24, 20, 15, 12, 10, 8, 6, 5, 4};
    private static final int QUEUE_LIMIT = 5;

    private final List<ItemStack> queue = new ArrayList<>();
    private ItemStack magazine = ItemStack.EMPTY;
    private int fireRate;
    private int cooldown;

    public AutocannonBreechBlockEntity(BlockPos pos, BlockState state) {
        super(CBCBlockEntities.AUTOCANNON_BREECH, pos, state);
    }

    public boolean accepts(ItemStack stack) {
        return stack.getItem() instanceof AutocannonAmmoContainerItem || AutocannonAmmo.canFire(stack);
    }

    /** Takes rounds or an ammo container out of the player's hand. */
    public boolean insert(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof AutocannonAmmoContainerItem) {
            ItemStack old = this.magazine;
            this.magazine = stack.copyWithCount(1);
            if (!player.isCreative()) stack.shrink(1);
            if (!old.isEmpty() && !player.addItem(old)) player.drop(old, false, net.minecraft.util.Prediction.SERVER_ONLY);
        } else {
            if (this.queue.size() >= QUEUE_LIMIT || !AutocannonAmmo.canFire(stack)) return false;
            while (this.queue.size() < QUEUE_LIMIT && !stack.isEmpty()) {
                this.queue.add(stack.copyWithCount(1));
                if (player.isCreative()) break;
                stack.shrink(1);
            }
        }
        this.click(player);
        return true;
    }

    /** Hands back the ammo container, or else one loose round. */
    public boolean takeOut(Player player) {
        ItemStack out;
        if (!this.magazine.isEmpty()) {
            out = this.magazine;
            this.magazine = ItemStack.EMPTY;
        } else if (!this.queue.isEmpty()) {
            out = this.queue.remove(this.queue.size() - 1);
        } else {
            return false;
        }
        if (!player.addItem(out)) player.drop(out, false, net.minecraft.util.Prediction.SERVER_ONLY);
        this.click(player);
        return true;
    }

    private void click(Player player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 1);
    }

    public void setFireRate(int strength) {
        this.fireRate = Mth.clamp(strength, 0, FIRE_RATES.length);
    }

    public int roundsPerMinute() {
        return this.fireRate < 1 ? 0 : 1200 / FIRE_RATES[this.fireRate - 1];
    }

    /** Counts down, and says whether a shot is due. */
    public boolean readyToFire() {
        if (this.cooldown > 0) --this.cooldown;
        return this.fireRate > 0 && this.cooldown <= 0 && (!this.queue.isEmpty() || !this.magazine.isEmpty());
    }

    public void startCooldown() {
        if (this.fireRate > 0) this.cooldown = FIRE_RATES[this.fireRate - 1];
    }

    public ItemStack takeRound() {
        if (!this.queue.isEmpty()) return this.queue.remove(0);
        if (this.magazine.isEmpty()) return ItemStack.EMPTY;
        net.minecraft.core.NonNullList<ItemStack> held = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
        this.magazine.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(held);
        for (ItemStack stack : held) {
            if (!AutocannonAmmo.canFire(stack)) continue;
            ItemStack round = stack.split(1);
            this.magazine.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(held));
            return round;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public List<ItemStack> contents() {
        List<ItemStack> list = super.contents();
        for (ItemStack stack : this.queue) list.add(stack.copy());
        if (!this.magazine.isEmpty()) list.add(this.magazine.copy());
        return list;
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putInt("FireRate", this.fireRate);
        view.putInt("Cooldown", this.cooldown);
        if (!this.magazine.isEmpty()) view.store("Magazine", ItemStack.CODEC, this.magazine);
        view.store("Queue", ItemStack.CODEC.listOf(), List.copyOf(this.queue));
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.fireRate = view.getIntOr("FireRate", 0);
        this.cooldown = view.getIntOr("Cooldown", 0);
        this.magazine = view.read("Magazine", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.queue.clear();
        view.read("Queue", ItemStack.CODEC.listOf()).ifPresent(this.queue::addAll);
    }
}
