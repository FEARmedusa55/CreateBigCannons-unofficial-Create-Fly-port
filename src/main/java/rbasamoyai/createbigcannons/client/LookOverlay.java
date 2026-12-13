package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.AllItems;
import com.zurrtum.create.client.foundation.gui.RemovedGuiUtils;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.content.equipment.goggles.GogglesItem;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannon_control.carriage.CannonCarriageEntity;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.crafting.IncompleteBreechBlock;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.fluid_shell.FluidShellBlockEntity;

/**
 * The look-at box for what Create's own goggle overlay cannot reach: blocks without a Create block
 * entity (shells, incomplete breeches) and the carriage, which is an entity.
 */
final class LookOverlay {
    static void register() {
        HudElementRegistry.addLast(CreateBigCannons.resource("look_overlay"), LookOverlay::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        List<Component> lines = lines(client);
        if (lines.isEmpty()) return;
        int width = 0;
        for (Component line : lines) width = Math.max(width, client.font.width(line));
        int x = Math.min(graphics.guiWidth() / 2 + 20, graphics.guiWidth() - width - 20);
        int y = graphics.guiHeight() / 2;
        RemovedGuiUtils.drawHoveringText(graphics, lines, x, y, graphics.guiWidth(), graphics.guiHeight(), -1, client.font);
        if (GogglesItem.isWearingGoggles(client.player)) graphics.item(new ItemStack(AllItems.GOGGLES), x + 10, y - 16);
    }

    static List<Component> lines(Minecraft client) {
        List<Component> lines = new ArrayList<>();
        boolean goggles = GogglesItem.isWearingGoggles(client.player);
        if (client.hitResult instanceof EntityHitResult hit) {
            Entity entity = hit.getEntity();
            if (entity instanceof PitchOrientedContraptionEntity && entity.getVehicle() != null) entity = entity.getVehicle();
            if (goggles && entity instanceof CannonCarriageEntity carriage && client.player.getVehicle() != carriage) {
                CannonInfo.add(lines, carriage.cannon());
            }
        } else if (client.hitResult instanceof BlockHitResult hit) {
            BlockState state = client.level.getBlockState(hit.getBlockPos());
            BlockEntity be = client.level.getBlockEntity(hit.getBlockPos());
            // what a breech still needs shows with or without goggles
            if (state.getBlock() instanceof IncompleteBreechBlock incomplete) parts(lines, incomplete, state);
            else if (goggles && be instanceof FuzedBlockEntity shell) shell(lines, shell);
        }
        return lines;
    }

    private static void parts(List<Component> lines, IncompleteBreechBlock block, BlockState state) {
        CreateLang.builder().add(Component.translatable("block." + CreateBigCannons.MOD_ID + ".incomplete_block.tooltip.requiredParts")
                .withStyle(ChatFormatting.GOLD)).forGoggles(lines);
        Item[] needed = block.requiredItems();
        int done = block.progress(state);
        for (int i = 0; i < needed.length; ++i) {
            var name = Component.literal(i == done ? "> " : "").append(new ItemStack(needed[i]).getHoverName())
                    .withStyle(i == done ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY);
            if (i < done) name.withStyle(ChatFormatting.STRIKETHROUGH);
            CreateLang.builder().add(name).forGoggles(lines, 1);
        }
    }

    private static void shell(List<Component> lines, FuzedBlockEntity shell) {
        String key = "block." + CreateBigCannons.MOD_ID + ".shell.tooltip.fuze";
        CreateLang.builder().add(Component.translatable(key).withStyle(ChatFormatting.YELLOW)).forGoggles(lines);
        ItemStack fuze = shell.getFuze();
        if (fuze.isEmpty()) {
            CreateLang.builder().add(Component.translatable(key + ".none").withStyle(ChatFormatting.DARK_GRAY)).forGoggles(lines, 1);
        } else {
            CreateLang.builder().add(Component.empty().append(fuze.getHoverName()).withStyle(ChatFormatting.GREEN)).forGoggles(lines, 1);
            Component setting = ShellTooltips.setting(fuze);
            if (setting != null) CreateLang.builder().add(setting.copy().withStyle(ChatFormatting.GRAY)).forGoggles(lines, 1);
        }
        if (shell instanceof FluidShellBlockEntity fluid) {
            Component content = fluid.tank.amount == 0 ? Component.literal("No fluid").withStyle(ChatFormatting.DARK_GRAY)
                    : FluidVariantRendering.getTooltip(fluid.tank.variant).get(0).copy()
                            .append(" " + fluid.tank.amount / 81 + " mB").withStyle(ChatFormatting.AQUA);
            CreateLang.builder().add(content.copy()).forGoggles(lines);
        }
    }
}
