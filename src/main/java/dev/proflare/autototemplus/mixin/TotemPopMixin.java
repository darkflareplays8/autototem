package dev.proflare.autototemplus.mixin;

import dev.proflare.autototemplus.AutoTotemConfig;
import dev.proflare.autototemplus.AutoTotemMod;
//? if >=26 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//?} else {
/*import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26 {
@Mixin({LocalPlayer.class, GameRenderer.class})
public class TotemPopMixin {

    @Inject(method = "displayItemActivation", at = @At("TAIL"), require = 0)
    private void autototemplus$onDisplayItemActivation(ItemStack stack, CallbackInfo ci) {
        if (!AutoTotemConfig.enabled || !AutoTotemConfig.onDemandSwap) return;
        if (!stack.is(Items.TOTEM_OF_UNDYING)) return;

        LocalPlayer self = Minecraft.getInstance().player;
        if (self == null) return;
        boolean hasFireRes = self.hasEffect(MobEffects.FIRE_RESISTANCE);
        boolean hasRegen = self.hasEffect(MobEffects.REGENERATION);
        if (!hasFireRes || !hasRegen) return;

        AutoTotemMod.totemPopDetected = true;
    }
}
//?} else {
/*@Mixin(GameRenderer.class)
public class TotemPopMixin {

    @Inject(method = "showFloatingItem", at = @At("TAIL"))
    private void autototemplus$onShowFloatingItem(ItemStack stack, CallbackInfo ci) {
        if (!AutoTotemConfig.enabled || !AutoTotemConfig.onDemandSwap) return;
        if (!stack.isOf(Items.TOTEM_OF_UNDYING)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        boolean hasFireRes = client.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE);
        boolean hasRegen = client.player.hasStatusEffect(StatusEffects.REGENERATION);
        if (!hasFireRes || !hasRegen) return;

        AutoTotemMod.totemPopDetected = true;
    }
}
*///?}
