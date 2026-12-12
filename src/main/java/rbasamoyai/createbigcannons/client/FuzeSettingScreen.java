package rbasamoyai.createbigcannons.client;

import com.zurrtum.create.client.foundation.gui.AllIcons;
import com.zurrtum.create.client.foundation.gui.menu.AbstractSimiContainerScreen;
import com.zurrtum.create.client.foundation.gui.widget.IconButton;
import com.zurrtum.create.client.foundation.gui.widget.ScrollInput;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCMenuTypes;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeSettingMenu;

/** The original's slider screen for the timed and proximity fuzes. Scroll over the bar to change it. */
public class FuzeSettingScreen extends AbstractSimiContainerScreen<FuzeSettingMenu> {
    private static final Identifier TEXTURE = CreateBigCannons.resource("textures/gui/backgrounds1.png");

    private final boolean timed;
    private final ItemStack fuze;
    private ScrollInput input;
    private boolean synced;

    public FuzeSettingScreen(FuzeSettingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 179, 83);
        this.timed = menu.getType() == CBCMenuTypes.SET_TIMED_FUZE;
        this.fuze = inventory.player.getMainHandItem().copy();
    }

    @Override
    protected void init() {
        super.init();
        this.synced = false;
        this.input = new ScrollInput(this.leftPos + 36, this.topPos + 29, 102, 18)
                .withRange(this.timed ? 0 : 1, this.timed ? 101 : 34)
                .calling(state -> {
                    this.describe(state);
                    this.send(state);
                });
        this.addRenderableWidget(this.input);
        IconButton confirm = new IconButton(this.leftPos + this.imageWidth - 33, this.topPos + this.imageHeight - 24,
                AllIcons.I_CONFIRM);
        confirm.withCallback(this::onClose);
        this.addRenderableWidget(confirm);
        this.sync();
    }

    /** The timed fuze is set in steps of 5 ticks, the proximity fuze in blocks. */
    private int toValue(int state) {
        return this.timed ? Math.max(1, state * 5) : state;
    }

    private void describe(int state) {
        int value = this.toValue(state);
        this.input.titled(this.timed
                ? Component.translatable("createbigcannons.gui.set_timed_fuze.time", value / 20, value % 20)
                : Component.translatable("createbigcannons.gui.set_proximity_fuze.distance", value));
    }

    private void send(int state) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, this.toValue(state));
    }

    private void sync() {
        int value = this.menu.value();
        if (this.synced || value <= 0) return;
        this.synced = true;
        int state = this.timed ? Mth.clamp(value / 5, 0, 100) : Mth.clamp(value, 1, 33);
        this.input.setState(state);
        this.describe(state);
    }

    /** Container screens do not pass scrolling on to their widgets. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return this.input.isMouseOver(mouseX, mouseY) && this.input.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
                || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.sync();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(graphics, mouseX, mouseY, partialTicks);
        blit(graphics, this.leftPos, this.topPos, 0, this.timed ? 0 : 84, 179, 83);
        graphics.centeredText(this.font, this.title, this.leftPos + this.imageWidth / 2 - 4, this.topPos + 3, -1);
        int state = this.input.getState();
        if (this.timed) {
            blit(graphics, this.leftPos + 34 + state, this.topPos + 21, 179, 0, 7, 26);
        } else {
            int offset = state >= 32 ? 100 : (int) Math.ceil(state * (100 / 31.0) - 100 / 31.0);
            blit(graphics, this.leftPos + 32 + offset, this.topPos + 21, 179, 84, 9, 26);
        }
        graphics.item(this.fuze, this.leftPos + 185, this.topPos + 56);
    }

    private static void blit(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, u, v, width, height, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    }
}
