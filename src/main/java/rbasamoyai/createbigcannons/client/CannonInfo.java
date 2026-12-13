package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.foundation.utility.CreateLang;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedAutocannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedBigCannonContraption;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;

/** What goggles say about an assembled cannon, on a mount or a carriage. */
final class CannonInfo {
    private static final String PREFIX = CreateBigCannons.MOD_ID + ".goggles.cannon_mount.";

    static void add(List<Component> tooltip, @Nullable PitchOrientedContraptionEntity cannon) {
        if (cannon == null) {
            CreateLang.builder().add(Component.translatable(PREFIX + "no_cannon_present")).forGoggles(tooltip);
            return;
        }
        Direction direction = cannon.getInitialOrientation();
        boolean flip = (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE)
                != (direction.getAxis() == Direction.Axis.X);
        float pitch = flip ? -cannon.pitch : cannon.pitch;
        if (Math.abs(pitch) < 1e-1f) pitch = 0;
        angle(tooltip, "yaw", Mth.positiveModulo(cannon.yaw, 360));
        angle(tooltip, "pitch", Mth.wrapDegrees(pitch));
        if (cannon.getContraption() instanceof MountedBigCannonContraption bigCannon) {
            line(tooltip, "cannon_strength", bigCannon.getMaxSafeCharges());
        } else if (cannon.getContraption() instanceof MountedAutocannonContraption autocannon) {
            line(tooltip, "autocannon_rate_of_fire", autocannon.roundsPerMinute(cannon.level()));
        }
    }

    private static void line(List<Component> tooltip, String key, int value) {
        CreateLang.builder().add(Component.translatable(PREFIX + key).withStyle(ChatFormatting.GRAY)
                        .append(Component.translatable(PREFIX + key + ".value", value).withStyle(ChatFormatting.WHITE)))
                .forGoggles(tooltip);
    }

    private static void angle(List<Component> tooltip, String key, float degrees) {
        CreateLang.builder().add(Component.translatable(PREFIX + key).withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(String.format(Locale.ROOT, "%.1fº", degrees)).withStyle(ChatFormatting.WHITE)))
                .forGoggles(tooltip);
    }
}
