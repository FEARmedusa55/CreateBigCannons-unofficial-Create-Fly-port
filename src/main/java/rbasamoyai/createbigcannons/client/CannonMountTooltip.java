package rbasamoyai.createbigcannons.client;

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
            if (this.blockEntity instanceof KineticBlockEntity kinetic) stress(stressOf(kinetic), tooltip);
            cannon = extension.getCannonMount().getContraption();
        } else if (this.blockEntity instanceof FixedCannonMountBlockEntity fixed) {
            cannon = fixed.getContraption();
        } else {
            return false;
        }
        CannonInfo.add(tooltip, cannon);
        return true;
    }

    private void addStress(CannonMountBlockEntity mount, List<Component> tooltip) {
        KineticBlockEntity pitch = mount.getPitchInterface();
        KineticBlockEntity yaw = mount.getYawInterface();
        stress(stressOf(pitch) + stressOf(yaw), tooltip);
    }

    private static float stressOf(KineticBlockEntity be) {
        return be.calculateStressApplied() * Math.abs(be.getTheoreticalSpeed());
    }

    private static void stress(float total, List<Component> tooltip) {
        if (Mth.equal(total, 0)) return;
        CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.translate("tooltip.stressImpact").style(ChatFormatting.GRAY).forGoggles(tooltip);
        CreateLang.number(total).translate("generic.unit.stress").style(ChatFormatting.AQUA).space()
                .add(CreateLang.translate("gui.goggles.at_current_speed").style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 1);
    }

    @Override
    public @Nullable AssemblyException getLastAssemblyException() {
        if (this.blockEntity instanceof FixedCannonMountBlockEntity fixed) return fixed.getLastAssemblyException();
        return this.blockEntity instanceof CannonMountBlockEntity mount ? mount.getLastAssemblyException() : null;
    }
}
