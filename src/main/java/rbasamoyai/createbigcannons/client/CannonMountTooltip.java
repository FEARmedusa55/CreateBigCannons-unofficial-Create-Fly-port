package rbasamoyai.createbigcannons.client;

import rbasamoyai.createbigcannons.cannon_control.contraption.MountedAutocannonContraption;
import rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount.FixedCannonMountBlockEntity;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.ExtendsCannonMount;
import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.client.content.contraptions.IDisplayAssemblyExceptions;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.TooltipBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;

/**
 * What goggles show on a cannon mount. The mount's inner block entities share its type, so this is
 * made for them too and shows nothing there.
 */
class CannonMountTooltip extends TooltipBehaviour<SmartBlockEntity>
        implements IHaveGoggleInformation, IDisplayAssemblyExceptions {
    private static final String PREFIX = CreateBigCannons.MOD_ID + ".goggles.cannon_mount.";

    CannonMountTooltip(SmartBlockEntity be) {
        super(be);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PitchOrientedContraptionEntity cannon;
        if (this.blockEntity instanceof CannonMountBlockEntity mount) {
            this.addStress(mount, tooltip);
            cannon = mount.getContraption();
        } else if (this.blockEntity instanceof ExtendsCannonMount extension && extension.getCannonMount() != null) {
            cannon = extension.getCannonMount().getContraption();
        } else if (this.blockEntity instanceof FixedCannonMountBlockEntity fixed) {
            cannon = fixed.getContraption();
        } else {
            return false;
        }
        if (cannon == null) {
            CreateLang.builder().add(Component.translatable(PREFIX + "no_cannon_present")).forGoggles(tooltip);
            return true;
        }
        var direction = cannon.getInitialOrientation();
        boolean flip = (direction.getAxisDirection() == net.minecraft.core.Direction.AxisDirection.POSITIVE)
                != (direction.getAxis() == net.minecraft.core.Direction.Axis.X);
        float pitch = flip ? -cannon.pitch : cannon.pitch;
        if (Math.abs(pitch) < 1e-1f) pitch = 0;
        angle(tooltip, "yaw", Mth.positiveModulo(cannon.yaw, 360));
        angle(tooltip, "pitch", Mth.wrapDegrees(pitch));
        if (cannon.getContraption() instanceof MountedAutocannonContraption autocannon) {
            int rate = autocannon.roundsPerMinute(cannon.level());
            CreateLang.builder().add(Component.translatable(PREFIX + "autocannon_rate_of_fire").withStyle(ChatFormatting.GRAY)
                            .append(Component.translatable(PREFIX + "autocannon_rate_of_fire.value", rate).withStyle(ChatFormatting.WHITE)))
                    .forGoggles(tooltip);
        }
        return true;
    }

    private void addStress(CannonMountBlockEntity mount, List<Component> tooltip) {
        KineticBlockEntity pitch = mount.getPitchInterface();
        KineticBlockEntity yaw = mount.getYawInterface();
        float total = pitch.calculateStressApplied() * Math.abs(pitch.getTheoreticalSpeed())
                + yaw.calculateStressApplied() * Math.abs(yaw.getTheoreticalSpeed());
        if (Mth.equal(total, 0)) return;
        CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.translate("tooltip.stressImpact").style(ChatFormatting.GRAY).forGoggles(tooltip);
        CreateLang.number(total).translate("generic.unit.stress").style(ChatFormatting.AQUA).space()
                .add(CreateLang.translate("gui.goggles.at_current_speed").style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 1);
    }

    private static void angle(List<Component> tooltip, String key, float degrees) {
        CreateLang.builder().add(Component.translatable(PREFIX + key).withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(String.format(Locale.ROOT, "%.1f\u00ba", degrees)).withStyle(ChatFormatting.WHITE)))
                .forGoggles(tooltip);
    }

    @Override
    public @Nullable AssemblyException getLastAssemblyException() {
        if (this.blockEntity instanceof FixedCannonMountBlockEntity fixed) return fixed.getLastAssemblyException();
        return this.blockEntity instanceof CannonMountBlockEntity mount ? mount.getLastAssemblyException() : null;
    }
}
