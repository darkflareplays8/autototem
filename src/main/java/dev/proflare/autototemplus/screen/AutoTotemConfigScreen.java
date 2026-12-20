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

    private static final int CONTENT_TOP = 20;
    private static final int OFF_TOGGLE = 28;
    private static final int OFF_KEYBIND_TEXT = 52;
    private static final int OFF_PAUSE = 68;
    private static final int OFF_PAUSE_HINT = 92;
    private static final int OFF_ONDEMAND = 110;
    private static final int OFF_ONDEMAND_HINT = 134;
    private static final int OFF_TELEMETRY = 152;
    private static final int OFF_TELEMETRY_HINT = 176;
    private static final int OFF_TICKLABEL = 206;
    private static final int OFF_TICKBOX = 220;
    private static final int OFF_TICKHINT = 248;
    private static final int OFF_DONE = 274;
    private static final int CONTENT_BOTTOM_PAD = 10;
    private static final int CONTENT_TOTAL_HEIGHT = OFF_DONE + 20 + CONTENT_BOTTOM_PAD;
    private static final int SCROLL_STEP = 16;

    private final Screen parent;
    private int scrollOffset = 0;
    private int maxScroll = 0;
    //? if >=26 {
    private EditBox tickDelayBox;
    private Button toggleButton;
    private Button pauseInventoryButton;
    private Button onDemandSwapButton;
    private Button telemetryButton;
    private Button doneButton;
    //?} else {
    /*private TextFieldWidget tickDelayBox;
    private ButtonWidget toggleButton;
    private ButtonWidget pauseInventoryButton;
    private ButtonWidget onDemandSwapButton;
    private ButtonWidget telemetryButton;
    private ButtonWidget doneButton;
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
        scrollOffset = 0;
        int centerX = this.width / 2;

        //? if >=26 {
        toggleButton = Button.builder(
                getToggleLabel(),
                btn -> {
                    AutoTotemConfig.enabled = !AutoTotemConfig.enabled;
                    btn.setMessage(getToggleLabel());
                    AutoTotemConfig.save();
                }
        ).bounds(centerX - 100, 0, 200, 20).build();
        this.addRenderableWidget(toggleButton);

        pauseInventoryButton = Button.builder(
                getPauseInventoryLabel(),
                btn -> {
                    AutoTotemConfig.pauseDuringInventory = !AutoTotemConfig.pauseDuringInventory;
                    btn.setMessage(getPauseInventoryLabel());
                    AutoTotemConfig.save();
                }
        ).bounds(centerX - 100, 0, 200, 20).build();
        this.addRenderableWidget(pauseInventoryButton);

        onDemandSwapButton = Button.builder(
                getOnDemandSwapLabel(),
                btn -> {
                    AutoTotemConfig.onDemandSwap = !AutoTotemConfig.onDemandSwap;
                    btn.setMessage(getOnDemandSwapLabel());
                    AutoTotemConfig.save();
                }
        ).bounds(centerX - 100, 0, 200, 20).build();
        this.addRenderableWidget(onDemandSwapButton);

        telemetryButton = Button.builder(
                getTelemetryLabel(),
                btn -> {
                    AutoTotemConfig.telemetryEnabled = !AutoTotemConfig.telemetryEnabled;
                    btn.setMessage(getTelemetryLabel());
                    AutoTotemConfig.save();
                }
        ).bounds(centerX - 100, 0, 200, 20).build();
        this.addRenderableWidget(telemetryButton);

        tickDelayBox = new EditBox(
                this.font,
                centerX - 25,
                0,
                50,
                20,
                Component.literal("Check Interval")
        );
        tickDelayBox.setMaxLength(3);
        tickDelayBox.setValue(String.valueOf(AutoTotemConfig.tickDelay));
        this.addRenderableWidget(tickDelayBox);

        doneButton = Button.builder(
                Component.literal("Done"),
                btn -> {
                    saveTickDelay();
                    closeToParent();
                }
        ).bounds(centerX - 75, 0, 150, 20).build();
        this.addRenderableWidget(doneButton);
        //?} else {
        /*toggleButton = ButtonWidget.builder(
                getToggleLabel(),
                btn -> {
                    AutoTotemConfig.enabled = !AutoTotemConfig.enabled;
                    btn.setMessage(getToggleLabel());
                    AutoTotemConfig.save();
                }
        ).dimensions(centerX - 100, 0, 200, 20).build();
        this.addDrawableChild(toggleButton);

        pauseInventoryButton = ButtonWidget.builder(
                getPauseInventoryLabel(),
                btn -> {
                    AutoTotemConfig.pauseDuringInventory = !AutoTotemConfig.pauseDuringInventory;
                    btn.setMessage(getPauseInventoryLabel());
                    AutoTotemConfig.save();
                }
        ).dimensions(centerX - 100, 0, 200, 20).build();
        this.addDrawableChild(pauseInventoryButton);

        onDemandSwapButton = ButtonWidget.builder(
                getOnDemandSwapLabel(),
                btn -> {
                    AutoTotemConfig.onDemandSwap = !AutoTotemConfig.onDemandSwap;
                    btn.setMessage(getOnDemandSwapLabel());
                    AutoTotemConfig.save();
                }
        ).dimensions(centerX - 100, 0, 200, 20).build();
        this.addDrawableChild(onDemandSwapButton);

        telemetryButton = ButtonWidget.builder(
                getTelemetryLabel(),
                btn -> {
                    AutoTotemConfig.telemetryEnabled = !AutoTotemConfig.telemetryEnabled;
                    btn.setMessage(getTelemetryLabel());
                    AutoTotemConfig.save();
                }
        ).dimensions(centerX - 100, 0, 200, 20).build();
        this.addDrawableChild(telemetryButton);

        tickDelayBox = new TextFieldWidget(
                this.textRenderer,
                centerX - 25,
                0,
                50,
                20,
                Text.literal("Check Interval")
        );
        tickDelayBox.setMaxLength(3);
        tickDelayBox.setText(String.valueOf(AutoTotemConfig.tickDelay));
        this.addDrawableChild(tickDelayBox);

        doneButton = ButtonWidget.builder(
                Text.literal("Done"),
                btn -> {
                    saveTickDelay();
                    closeToParent();
                }
        ).dimensions(centerX - 75, 0, 150, 20).build();
        this.addDrawableChild(doneButton);
        *///?}

        repositionWidgets();
    }

    private int y(int offset) {
        return CONTENT_TOP + offset - scrollOffset;
    }

    private void repositionWidgets() {
        maxScroll = Math.max(0, CONTENT_TOP + CONTENT_TOTAL_HEIGHT - this.height);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        int centerX = this.width / 2;
        toggleButton.setPosition(centerX - 100, y(OFF_TOGGLE));
        pauseInventoryButton.setPosition(centerX - 100, y(OFF_PAUSE));
        onDemandSwapButton.setPosition(centerX - 100, y(OFF_ONDEMAND));
        telemetryButton.setPosition(centerX - 100, y(OFF_TELEMETRY));
        tickDelayBox.setPosition(centerX - 25, y(OFF_TICKBOX));
        doneButton.setPosition(centerX - 75, y(OFF_DONE));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (maxScroll <= 0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.round(verticalAmount * SCROLL_STEP)));
        repositionWidgets();
        return true;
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

    private Component getOnDemandSwapLabel() {
        return Component.literal("On-Demand Swap: ")
                .append(Component.literal(AutoTotemConfig.onDemandSwap ? "\u00a7aOn" : "\u00a7cOff"));
    }

    private Component getTelemetryLabel() {
        return Component.literal("FastStats Telemetry: ")
                .append(Component.literal(AutoTotemConfig.telemetryEnabled ? "\u00a7aOn" : "\u00a7cOff"));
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

    private Text getOnDemandSwapLabel() {
        return Text.literal("On-Demand Swap: ")
                .append(Text.literal(AutoTotemConfig.onDemandSwap ? "\u00a7aOn" : "\u00a7cOff"));
    }

    private Text getTelemetryLabel() {
        return Text.literal("FastStats Telemetry: ")
                .append(Text.literal(AutoTotemConfig.telemetryEnabled ? "\u00a7aOn" : "\u00a7cOff"));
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

        graphics.text(this.font, Component.literal("Auto Totem+ Config"), centerX - this.font.width("Auto Totem+ Config") / 2, y(0), 0xFFFFFFFF, false);

        String keyName = AutoTotemMod.toggleKey != null ? AutoTotemMod.toggleKey.getTranslatedKeyMessage().getString() : "?";
        Component keybindLine = Component.literal("Toggle Key: \u00a7e" + keyName);
        graphics.text(this.font, keybindLine, centerX - this.font.width(keybindLine.getString()) / 2, y(OFF_KEYBIND_TEXT), 0xFFAAAAAA, false);

        String pauseWarning = AutoTotemConfig.pauseDuringInventory
                ? "\u00a77Prevents conflicts while you're moving items by hand"
                : "\u00a7cKnown to duplicate/misplace totems while inventory is open";
        graphics.text(this.font, Component.literal(pauseWarning), centerX - this.font.width(pauseWarning) / 2, y(OFF_PAUSE_HINT), 0xFF888888, false);

        String onDemandHint = AutoTotemConfig.onDemandSwap
                ? "\u00a77Refills the instant a totem pops, ignores Check Interval"
                : "\u00a77Refills on a timer, every Check Interval ticks";
        graphics.text(this.font, Component.literal(onDemandHint), centerX - this.font.width(onDemandHint) / 2, y(OFF_ONDEMAND_HINT), 0xFF888888, false);

        String telemetryHint = "\u00a77Crash reports, launches, playtime - takes effect on restart";
        graphics.text(this.font, Component.literal(telemetryHint), centerX - this.font.width(telemetryHint) / 2, y(OFF_TELEMETRY_HINT), 0xFF888888, false);

        graphics.text(this.font, Component.literal("Check Interval (ticks)"), centerX - this.font.width("Check Interval (ticks)") / 2, y(OFF_TICKLABEL), 0xFFAAAAAA, false);
        graphics.text(this.font, Component.literal("\u00a77How often to scan inventory (20 ticks = 1 second)"), centerX - this.font.width("\u00a77How often to scan inventory (20 ticks = 1 second)") / 2, y(OFF_TICKHINT), 0xFF888888, false);

        if (maxScroll > 0) {
            int trackX = this.width - 8;
            int trackTop = CONTENT_TOP;
            int trackBottom = this.height - 10;
            int trackHeight = trackBottom - trackTop;
            int thumbHeight = Math.max(20, trackHeight * this.height / (CONTENT_TOP + CONTENT_TOTAL_HEIGHT));
            int thumbY = trackTop + (trackHeight - thumbHeight) * scrollOffset / maxScroll;
            graphics.fill(trackX, trackTop, trackX + 4, trackBottom, 0x55FFFFFF);
            graphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, 0xFFAAAAAA);
        }
    }
    //?} else {
    /*private void renderLabels(DrawContext graphics) {
        int centerX = this.width / 2;

        graphics.drawTextWithShadow(this.textRenderer, Text.literal("Auto Totem+ Config"), centerX - this.textRenderer.getWidth("Auto Totem+ Config") / 2, y(0), 0xFFFFFFFF);

        String keyName = AutoTotemMod.toggleKey != null ? AutoTotemMod.toggleKey.getBoundKeyLocalizedText().getString() : "?";
        Text keybindLine = Text.literal("Toggle Key: \u00a7e" + keyName);
        graphics.drawTextWithShadow(this.textRenderer, keybindLine, centerX - this.textRenderer.getWidth(keybindLine.getString()) / 2, y(OFF_KEYBIND_TEXT), 0xFFAAAAAA);

        String pauseWarning = AutoTotemConfig.pauseDuringInventory
                ? "\u00a77Prevents conflicts while you're moving items by hand"
                : "\u00a7cKnown to duplicate/misplace totems while inventory is open";
        graphics.drawTextWithShadow(this.textRenderer, Text.literal(pauseWarning), centerX - this.textRenderer.getWidth(pauseWarning) / 2, y(OFF_PAUSE_HINT), 0xFF888888);

        String onDemandHint = AutoTotemConfig.onDemandSwap
                ? "\u00a77Refills the instant a totem pops, ignores Check Interval"
                : "\u00a77Refills on a timer, every Check Interval ticks";
        graphics.drawTextWithShadow(this.textRenderer, Text.literal(onDemandHint), centerX - this.textRenderer.getWidth(onDemandHint) / 2, y(OFF_ONDEMAND_HINT), 0xFF888888);

        String telemetryHint = "\u00a77Crash reports, launches, playtime - takes effect on restart";
        graphics.drawTextWithShadow(this.textRenderer, Text.literal(telemetryHint), centerX - this.textRenderer.getWidth(telemetryHint) / 2, y(OFF_TELEMETRY_HINT), 0xFF888888);

        graphics.drawTextWithShadow(this.textRenderer, Text.literal("Check Interval (ticks)"), centerX - this.textRenderer.getWidth("Check Interval (ticks)") / 2, y(OFF_TICKLABEL), 0xFFAAAAAA);
        graphics.drawTextWithShadow(this.textRenderer, Text.literal("\u00a77How often to scan inventory (20 ticks = 1 second)"), centerX - this.textRenderer.getWidth("\u00a77How often to scan inventory (20 ticks = 1 second)") / 2, y(OFF_TICKHINT), 0xFF888888);

        if (maxScroll > 0) {
            int trackX = this.width - 8;
            int trackTop = CONTENT_TOP;
            int trackBottom = this.height - 10;
            int trackHeight = trackBottom - trackTop;
            int thumbHeight = Math.max(20, trackHeight * this.height / (CONTENT_TOP + CONTENT_TOTAL_HEIGHT));
            int thumbY = trackTop + (trackHeight - thumbHeight) * scrollOffset / maxScroll;
            graphics.fill(trackX, trackTop, trackX + 4, trackBottom, 0x55FFFFFF);
            graphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, 0xFFAAAAAA);
        }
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
