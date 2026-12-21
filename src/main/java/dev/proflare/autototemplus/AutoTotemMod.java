package dev.proflare.autototemplus;

//? if >=26 {
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.HashedStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.Identifier;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
*///?}
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import dev.faststats.ErrorTracker;
import dev.faststats.FastStatsContext;
import dev.faststats.data.Metric;
import dev.faststats.fabric.FastStatsFabric;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

public class AutoTotemMod implements ClientModInitializer {

    public static final ErrorTracker ERROR_TRACKER = ErrorTracker.contextAware()
            .addExclusionRule((thread, error) -> {
                for (StackTraceElement element : error.getStackTrace()) {
                    if (element.getClassName().startsWith("dev.proflare.autototemplus")) {
                        return false;
                    }
                }
                return true;
            });
    private static final AtomicInteger TOTEM_SWAPS = new AtomicInteger();
    private static FastStatsContext faststatsContext;

    //? if >=26 {
    public static KeyMapping toggleKey;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("autototem", "general")
    );
    //?} else {
    /*public static KeyBinding toggleKey;
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(
            Identifier.of("autototem", "general")
    );
    *///?}

    private int tickCounter = 0;
    public static boolean totemPopDetected = false;

    private static <T> Callable<T> reported(String id, Callable<T> source) {
        return () -> {
            T value = source.call();
            if (value == null) {
                ERROR_TRACKER.trackError("Metric returned null: " + id);
            }
            return value;
        };
    }

    //? if >=26 {
    private enum Phase { IDLE, SWAP_IN_1, SWAP_IN_2, EQUIP, SWAP_BACK_1, SWAP_BACK_2, RESTORE_HOTBAR }

    private Phase phase = Phase.IDLE;
    private int totemSlot = -1;
    private int scratchHotbarSlot = -1;
    private int targetHotbarSlot = -1;
    private int originalHotbarSlot = -1;
    private boolean usedScratch = false;
    //?}

    @Override
    public void onInitializeClient() {
        AutoTotemConfig.load();
        AutoTotemConfig.CONFIG_SAVES.set(0);

        if (AutoTotemConfig.telemetryEnabled) {
            faststatsContext = FastStatsFabric.builder("autototem")
                    .errorTrackerService(ERROR_TRACKER)
                    .metrics(factory -> factory
                            .addMetric(Metric.number("totem_swaps", reported("totem_swaps", TOTEM_SWAPS::get)))
                            .addMetric(Metric.number("config_saves", reported("config_saves", AutoTotemConfig.CONFIG_SAVES::get)))
                            .addMetric(Metric.bool("cfg_enabled", reported("cfg_enabled", () -> AutoTotemConfig.enabled)))
                            .addMetric(Metric.bool("cfg_on_demand_swap", reported("cfg_on_demand_swap", () -> AutoTotemConfig.onDemandSwap)))
                            .addMetric(Metric.bool("cfg_pause_in_inventory", reported("cfg_pause_in_inventory", () -> AutoTotemConfig.pauseDuringInventory)))
                            .addMetric(Metric.number("cfg_tick_delay", reported("cfg_tick_delay", () -> AutoTotemConfig.tickDelay)))
                            .onFlush(() -> {
                                TOTEM_SWAPS.set(0);
                                AutoTotemConfig.CONFIG_SAVES.set(0);
                            })
                            .create())
                    .build();

            ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
                if (faststatsContext != null) {
                    faststatsContext.shutdown();
                }
            });
        }

        //? if >=26 {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autototem.toggle",
                //? if >=26.3 {
                /*InputConstants.Type.KEYBOARD,
                *///?} else {
                InputConstants.Type.KEYSYM,
                //?}
                InputConstants.KEY_R,
                CATEGORY
        ));
        //?} else {
        /*toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autototem.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));
        *///?}

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            //? if >=26 {
            if (client.player == null || client.level == null) return;
            //?} else {
            /*if (client.player == null || client.world == null) return;
            *///?}

            //? if >=26 {
            while (toggleKey.consumeClick()) {
            //?} else {
            /*while (toggleKey.wasPressed()) {
            *///?}
                AutoTotemConfig.enabled = !AutoTotemConfig.enabled;
                AutoTotemConfig.save();
                //? if >=26 {
                client.player.sendSystemMessage(
                        Component.literal("Auto Totem: " + (AutoTotemConfig.enabled ? "\u00a7aEnabled" : "\u00a7cDisabled"))
                );
                //?} else {
                /*client.player.sendMessage(
                        Text.literal("Auto Totem: " + (AutoTotemConfig.enabled ? "\u00a7aEnabled" : "\u00a7cDisabled")), false
                );
                *///?}
            }

            //? if >=26 {
            if (phase != Phase.IDLE) {
                advanceSwap(client);
                return;
            }
            //?}

            if (!AutoTotemConfig.enabled) return;

            tickCounter++;
            if (AutoTotemConfig.onDemandSwap) {
                if (!totemPopDetected) return;
            } else {
                if (tickCounter < AutoTotemConfig.tickDelay) return;
                tickCounter = 0;

                //? if >=26 {
                if (client.player.getInventory().getItem(Inventory.SLOT_OFFHAND).is(Items.TOTEM_OF_UNDYING)) return;
                //?} else {
                /*if (client.player.getInventory().getStack(PlayerInventory.OFF_HAND_SLOT).isOf(Items.TOTEM_OF_UNDYING)) return;
                *///?}
            }

            //? if >=26 {
            //? if <26.2 {
            /*if (AutoTotemConfig.pauseDuringInventory && client.screen instanceof InventoryScreen) return;
            *///?} else {
            if (AutoTotemConfig.pauseDuringInventory && client.gui.screen() instanceof InventoryScreen) return;
            //?}
            //?} else {
            /*if (AutoTotemConfig.pauseDuringInventory && client.currentScreen instanceof InventoryScreen) return;
            *///?}

            totemPopDetected = false;
            beginEquip(client);
        });
    }

    //? if >=26 {
    private void beginEquip(Minecraft client) {
        Inventory inv = client.player.getInventory();

        int foundSlot = -1;
        for (int slot = 0; slot < 36; slot++) {
            if (inv.getItem(slot).is(Items.TOTEM_OF_UNDYING)) {
                foundSlot = slot;
                break;
            }
        }
        if (foundSlot == -1) {
            return;
        }

        TOTEM_SWAPS.incrementAndGet();
        totemSlot = foundSlot;
        originalHotbarSlot = inv.getSelectedSlot();

        if (Inventory.isHotbarSlot(totemSlot)) {

            usedScratch = false;
            targetHotbarSlot = totemSlot;
            phase = Phase.EQUIP;
            client.player.connection.send(new ServerboundSetCarriedItemPacket(targetHotbarSlot));
            return;
        }

        int emptySlot = -1;
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).isEmpty()) {
                emptySlot = i;
                break;
            }
        }

        if (emptySlot != -1) {

            usedScratch = false;
            targetHotbarSlot = emptySlot;
            phase = Phase.SWAP_IN_1;
            sendPickupClick(client, totemSlot);
            return;
        }

        usedScratch = true;
        scratchHotbarSlot = (originalHotbarSlot + 4) % 9;
        targetHotbarSlot = scratchHotbarSlot;
        phase = Phase.SWAP_IN_1;
        sendPickupClick(client, totemSlot);
    }

    private void advanceSwap(Minecraft client) {
        switch (phase) {
            case SWAP_IN_1 -> {
                sendPickupClick(client, targetHotbarSlot);
                phase = Phase.SWAP_IN_2;
            }
            case SWAP_IN_2 -> {
                sendPickupClick(client, totemSlot);
                sendSetCarried(client, targetHotbarSlot);
                phase = Phase.EQUIP;
            }
            case EQUIP -> {
                client.player.connection.send(new ServerboundPlayerActionPacket(
                        ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                        BlockPos.ZERO,
                        Direction.DOWN
                ));
                phase = usedScratch ? Phase.SWAP_BACK_1 : Phase.RESTORE_HOTBAR;
            }
            case SWAP_BACK_1 -> {
                sendPickupClick(client, targetHotbarSlot);
                phase = Phase.SWAP_BACK_2;
            }
            case SWAP_BACK_2 -> {
                sendPickupClick(client, totemSlot);
                sendPickupClick(client, targetHotbarSlot);
                sendSetCarried(client, targetHotbarSlot);
                phase = Phase.RESTORE_HOTBAR;
            }
            case RESTORE_HOTBAR -> {
                sendSetCarried(client, originalHotbarSlot);
                phase = Phase.IDLE;
                totemSlot = -1;
                scratchHotbarSlot = -1;
                targetHotbarSlot = -1;
                originalHotbarSlot = -1;
                usedScratch = false;
            }
            default -> phase = Phase.IDLE;
        }
    }

    private void sendSetCarried(Minecraft client, int hotbarSlot) {
        client.player.connection.send(new ServerboundSetCarriedItemPacket(hotbarSlot));
    }

    private void sendPickupClick(Minecraft client, int inventorySlot) {
        Inventory inv = client.player.getInventory();
        int containerSlot = inventoryToContainerSlot(inventorySlot);
        client.player.connection.send(new ServerboundContainerClickPacket(
                client.player.containerMenu.containerId,
                client.player.containerMenu.getStateId(),
                (short) containerSlot,
                (byte) 0,
                ContainerInput.PICKUP,
                Int2ObjectMaps.emptyMap(),
                HashedStack.create(inv.getItem(inventorySlot), client.player.connection.decoratedHashOpsGenenerator())
        ));
    }

    private int inventoryToContainerSlot(int inventorySlot) {
        if (Inventory.isHotbarSlot(inventorySlot)) {
            return 36 + inventorySlot;
        }
        if (inventorySlot == Inventory.SLOT_OFFHAND) {
            return 45;
        }
        return inventorySlot;
    }
    //?} else {
    /*private void beginEquip(MinecraftClient client) {
        PlayerInventory inv = client.player.getInventory();

        int foundSlot = -1;
        for (int slot = 0; slot < 36; slot++) {
            if (inv.getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) {
                foundSlot = slot;
                break;
            }
        }
        if (foundSlot == -1) {
            return;
        }

        TOTEM_SWAPS.incrementAndGet();
        int totemContainerSlot = inventoryToContainerSlot(foundSlot);
        int offhandContainerSlot = inventoryToContainerSlot(PlayerInventory.OFF_HAND_SLOT);

        sendPickupClick(client, totemContainerSlot);
        sendPickupClick(client, offhandContainerSlot);
        sendPickupClick(client, totemContainerSlot);
    }

    private void sendPickupClick(MinecraftClient client, int containerSlot) {
        ClientPlayerInteractionManager gameMode = client.interactionManager;
        int syncId = client.player.playerScreenHandler.syncId;
        gameMode.clickSlot(syncId, containerSlot, 0, SlotActionType.PICKUP, client.player);
    }

    private int inventoryToContainerSlot(int inventorySlot) {
        if (PlayerInventory.isValidHotbarIndex(inventorySlot)) {
            return 36 + inventorySlot;
        }
        if (inventorySlot == PlayerInventory.OFF_HAND_SLOT) {
            return 45;
        }
        return inventorySlot;
    }
    *///?}
}
