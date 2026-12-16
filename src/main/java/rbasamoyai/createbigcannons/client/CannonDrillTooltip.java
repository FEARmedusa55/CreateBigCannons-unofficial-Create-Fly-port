package rbasamoyai.createbigcannons.client;

import java.util.List;

import com.zurrtum.create.client.catnip.lang.FontHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.LinearActuatorTooltipBehaviour;
import com.zurrtum.create.client.foundation.item.TooltipHelper;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillBlockEntity;

/** Stress, water and what stopped the drill. */
public class CannonDrillTooltip extends LinearActuatorTooltipBehaviour {
    public CannonDrillTooltip(CannonDrillBlockEntity be) {
        super(be);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        CannonDrillBlockEntity drill = (CannonDrillBlockEntity) this.blockEntity;
        CreateLang.text("Water").style(ChatFormatting.GRAY).forGoggles(tooltip);
        CreateLang.number(drill.waterAmount()).text(" / 1000 mB").style(ChatFormatting.AQUA).forGoggles(tooltip, 1);
        if (drill.problem() != CannonDrillBlockEntity.Problem.NONE) {
            CreateLang.builder("exception")
                    .translate("createbigcannons.cannon_drill.tooltip.encounteredProblem")
                    .style(ChatFormatting.GOLD)
                    .forGoggles(tooltip);
            String reason = drill.problem() == CannonDrillBlockEntity.Problem.DRY_BORE ? "dryBore" : "tooWeak";
            Component text = Component.translatable("exception.createbigcannons.cannon_drill.tooltip." + reason);
            TooltipHelper.cutTextComponent(text, FontHelper.Palette.GRAY_AND_WHITE)
                    .forEach(line -> CreateLang.builder().add(line.copy()).forGoggles(tooltip));
        }
        return true;
    }
}
