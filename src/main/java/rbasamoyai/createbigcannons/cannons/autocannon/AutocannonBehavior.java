package rbasamoyai.createbigcannons.cannons.autocannon;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import rbasamoyai.createbigcannons.cannons.CannonBehavior;

/** Which parts this one is joined to, and a round stuck in it. */
public class AutocannonBehavior extends CannonBehavior {
    public static final BehaviourType<AutocannonBehavior> TYPE = new BehaviourType<>();
    private ItemStack stuck = ItemStack.EMPTY;

    public AutocannonBehavior(SmartBlockEntity be) {
        super(be);
    }

    public ItemStack stuck() {
        return this.stuck;
    }

    public void setStuck(ItemStack stack) {
        this.stuck = stack;
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    @Override
    public void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        if (!this.stuck.isEmpty()) view.store("Stuck", ItemStack.CODEC, this.stuck);
    }

    @Override
    public void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        this.stuck = view.read("Stuck", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }
}
