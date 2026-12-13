package rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The fixed mount's pitch and yaw adjustment, -45 to 45 degrees each. A block entity can only have one
 * value setting, so the two are rows of the same one, offset by 45.
 */
public class FixedMountAngles extends ServerScrollValueBehaviour {
    public static final int RANGE = 45;
    private int pitch;
    private int yaw;

    public FixedMountAngles(SmartBlockEntity be) {
        super(be);
        this.between(0, RANGE * 2);
        this.value = RANGE;
    }

    public int pitch() {
        return this.pitch;
    }

    public int yaw() {
        return this.yaw;
    }

    @Override
    public void setValueSettings(Player player, ValueSettings setting, boolean ctrlDown) {
        int angle = Math.clamp(setting.value() - RANGE, -RANGE, RANGE);
        if (setting.row() == 0) {
            this.pitch = angle;
        } else {
            this.yaw = angle;
        }
        this.value = this.pitch + RANGE;
        this.blockEntity.setChanged();
        this.blockEntity.sendData();
        this.playFeedbackSound(this);
    }

    @Override
    public void write(ValueOutput view, boolean clientPacket) {
        view.putInt("PitchAdjustment", this.pitch);
        view.putInt("YawAdjustment", this.yaw);
    }

    @Override
    public void read(ValueInput view, boolean clientPacket) {
        this.pitch = view.getIntOr("PitchAdjustment", 0);
        this.yaw = view.getIntOr("YawAdjustment", 0);
        this.value = this.pitch + RANGE;
    }
}
