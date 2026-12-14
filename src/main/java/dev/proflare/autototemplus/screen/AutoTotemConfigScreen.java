package dev.proflare.autototemplus.screen;

import dev.proflare.autototemplus.AutoTotemConfig;
import dev.proflare.autototemplus.AutoTotemMod;
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//?} else {
/*import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
*///?}

public class AutoTotemConfigScreen extends Screen {

    private final Screen parent;
    //? if >=26 {
    private EditBox tickDelayBox;
    private Button toggleButton;
    private Button pauseInventoryButton;
    //?} else {
    /*private TextFieldWidget tickDelayBox;
    private ButtonWidget toggleButton;
    private ButtonWidget pauseInventoryButton;
    *///?}

    public AutoTotemConfigScreen(Screen parent) {
        //? if >=26 {
        super(Component.literal("Auto Totem+ Config"));
        //?} else {
        /*super(Text.literal("Auto Totem+ Config"));
        *///?}
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 50;

        //? if >=26 {
        toggleButton = Button.builder(
                getToggleLabel(),
                btn -> {
                    AutoTotemConfig.enabled = !AutoTotemConfig.enabled;
                    btn.setMessage(getToggleLabel());
                    AutoTotemConfig.save();
                }
        ).bounds(centerX - 100, startY, 200, 20).build();
        this.addRenderableWidget(toggleButton);

        pauseInventoryButton = Button.builder(
                getPauseInventoryLabel(),
                btn -> {
                    AutoTotemConfig.pauseDuringInventory = !AutoTotemConfig.pauseDuringInventory;
                    btn.setMessage(getPauseInventoryLabel());
                    AutoTotemConfig.save();
                }
        ).bounds(centerX - 100, startY + 28, 200, 20).build();
        this.addRenderableWidget(pauseInventoryButton);

        tickDelayBox = new EditBox(
                this.font,
                centerX - 25,
                startY + 83,
                50,
                20,
                Component.literal("Check Interval")
        );
        tickDelayBox.setMaxLength(3);
        tickDelayBox.setValue(String.valueOf(AutoTotemConfig.tickDelay));
        this.addRenderableWidget(tickDelayBox);

        this.addRenderableWidget(Button.builder(
                Component.literal("Done"),
                btn -> {
                    saveTickDelay();
                    closeToParent();
                }
        ).bounds(centerX - 75, startY + 128, 150, 20).build());
        //?} else {
        /*toggleButton = ButtonWidget.builder(
                getToggleLabel(),
                btn -> {
                    AutoTotemConfig.enabled = !AutoTotemConfig.enabled;
                    btn.setMessage(getToggleLabel());
                    AutoTotemConfig.save();
                }
        ).dimensions(centerX - 100, startY, 200, 20).build();
        this.addDrawableChild(toggleButton);

        pauseInventoryButton = ButtonWidget.builder(
                getPauseInventoryLabel(),
                btn -> {
                    AutoTotemConfig.pauseDuringInventory = !AutoTotemConfig.pauseDuringInventory;
                    btn.setMessage(getPauseInventoryLabel());
                    AutoTotemConfig.save();
                }
        ).dimensions(centerX - 100, startY + 28, 200, 20).build();
        this.addDrawableChild(pauseInventoryButton);

        tickDelayBox = new TextFieldWidget(
                this.textRenderer,
                centerX - 25,
                startY + 83,
                50,
                20,
                Text.literal("Check Interval")
        );
        tickDelayBox.setMaxLength(3);
        tickDelayBox.setText(String.valueOf(AutoTotemConfig.tickDelay));
        this.addDrawableChild(tickDelayBox);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Done"),
                btn -> {
                    saveTickDelay();
                    closeToParent();
                }
        ).dimensions(centerX - 75, startY + 128, 150, 20).build());
        *///?}
    }

    //? if >=26 {
    private Component getToggleLabel() {
        return Component.literal("Auto Totem: ")
                .append(Component.literal(AutoTotemConfig.enabled ? "\u00a7aEnabled" : "\u00a7cDisabled"));
    }

    private Component getPauseInventoryLabel() {
        return Component.literal("Pause in Inventory: ")
                .append(Component.literal(AutoTotemConfig.pauseDuringInventory
                        ? "\u00a7aOn"
                        : "\u00a7cOff \u00a77(buggy if off!)"));
    }
    //?} else {
    /*private Text getToggleLabel() {
        return Text.literal("Auto Totem: ")
                .append(Text.literal(AutoTotemConfig.enabled ? "\u00a7aEnabled" : "\u00a7cDisabled"));
    }

    private Text getPauseInventoryLabel() {
        return Text.literal("Pause in Inventory: ")
                .append(Text.literal(AutoTotemConfig.pauseDuringInventory
                        ? "\u00a7aOn"
                        : "\u00a7cOff \u00a77(buggy if off!)"));
    }
    *///?}

    private void saveTickDelay() {
        try {
            //? if >=26 {
            int val = Integer.parseInt(tickDelayBox.getValue());
            //?} else {
            /*int val = Integer.parseInt(tickDelayBox.getText());
            *///?}
            AutoTotemConfig.tickDelay = Math.max(0, Math.min(100, val));
        } catch (NumberFormatException ignored) {}
        AutoTotemConfig.save();
    }

    private void closeToParent() {
        //? if >=26 {
        //? if <26.2 {
        /*this.minecraft.setScreen(parent);
        *///?} else {
        this.minecraft.gui.setScreen(parent);
        //?}
        //?} else {
        /*this.client.setScreen(parent);
        *///?}
    }

    //? if >=26 {
    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        renderLabels(graphics);
    }
    *///?} else {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        renderLabels(graphics);
    }
    //?}
    //?} else {
    /*@Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        renderLabels(context);
    }
    *///?}

    //? if >=26 {
    private void renderLabels(GuiGraphicsExtractor graphics) {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 50;

        graphics.text(this.font, Component.literal("Auto Totem+ Config"), centerX - this.font.width("Auto Totem+ Config") / 2, startY - 30, 0xFFFFFFFF, false);

        String keyName = AutoTotemMod.toggleKey != null ? AutoTotemMod.toggleKey.getTranslatedKeyMessage().getString() : "?";
        Component keybindLine = Component.literal("Toggle Key: \u00a7e" + keyName);
        graphics.text(this.font, keybindLine, centerX - this.font.width(keybindLine.getString()) / 2, startY + 22, 0xFFAAAAAA, false);

        String pauseWarning = AutoTotemConfig.pauseDuringInventory
                ? "\u00a77Prevents conflicts while you're moving items by hand"
                : "\u00a7cKnown to duplicate/misplace totems while inventory is open";
        graphics.text(this.font, Component.literal(pauseWarning), centerX - this.font.width(pauseWarning) / 2, startY + 50, 0xFF888888, false);

        graphics.text(this.font, Component.literal("Check Interval (ticks)"), centerX - this.font.width("Check Interval (ticks)") / 2, startY + 71, 0xFFAAAAAA, false);
        graphics.text(this.font, Component.literal("\u00a77How often to scan inventory (20 ticks = 1 second)"), centerX - this.font.width("\u00a77How often to scan inventory (20 ticks = 1 second)") / 2, startY + 108, 0xFF888888, false);
    }
    //?} else {
    /*private void renderLabels(DrawContext graphics) {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 50;

        graphics.drawTextWithShadow(this.textRenderer, Text.literal("Auto Totem+ Config"), centerX - this.textRenderer.getWidth("Auto Totem+ Config") / 2, startY - 30, 0xFFFFFFFF);

        String keyName = AutoTotemMod.toggleKey != null ? AutoTotemMod.toggleKey.getBoundKeyLocalizedText().getString() : "?";
        Text keybindLine = Text.literal("Toggle Key: \u00a7e" + keyName);
        graphics.drawTextWithShadow(this.textRenderer, keybindLine, centerX - this.textRenderer.getWidth(keybindLine.getString()) / 2, startY + 22, 0xFFAAAAAA);

        String pauseWarning = AutoTotemConfig.pauseDuringInventory
                ? "\u00a77Prevents conflicts while you're moving items by hand"
                : "\u00a7cKnown to duplicate/misplace totems while inventory is open";
        graphics.drawTextWithShadow(this.textRenderer, Text.literal(pauseWarning), centerX - this.textRenderer.getWidth(pauseWarning) / 2, startY + 50, 0xFF888888);

        graphics.drawTextWithShadow(this.textRenderer, Text.literal("Check Interval (ticks)"), centerX - this.textRenderer.getWidth("Check Interval (ticks)") / 2, startY + 71, 0xFFAAAAAA);
        graphics.drawTextWithShadow(this.textRenderer, Text.literal("\u00a77How often to scan inventory (20 ticks = 1 second)"), centerX - this.textRenderer.getWidth("\u00a77How often to scan inventory (20 ticks = 1 second)") / 2, startY + 108, 0xFF888888);
    }
    *///?}

    //? if >=26 {
    @Override
    public void onClose() {
        saveTickDelay();
        closeToParent();
    }
    //?} else {
    /*@Override
    public void close() {
        saveTickDelay();
        closeToParent();
    }
    *///?}
}
