package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.macro.NoSlowMacro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerEntity.class})
public abstract class NoSlowMixin {
   @Redirect(
      method = {"applyMovementSpeedFactors"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"
      )
   )
   private boolean noSlowRedirectIsUsingItem(ClientPlayerEntity var1) {
      MacroConfig var2 = MacroConfig.get();
      return NoSlowMacro.isEnabled(var2) && !var1.hasVehicle() && !var1.isDead() && !var1.isSleeping() ? false : var1.isUsingItem();
   }

   @Inject(
      method = {"tickMovement"},
      at = {@At("HEAD")}
   )
   private void onPreTickMovement(CallbackInfo var1) {
      MacroConfig var2 = MacroConfig.get();
      if (NoSlowMacro.isEnabled(var2)) {
         NoSlowMacro.tick(MinecraftClient.getInstance(), var2);
      }
   }

   @Inject(
      method = {"tickMovement"},
      at = {@At("RETURN")}
   )
   private void onPostTickMovement(CallbackInfo var1) {
      MacroConfig var2 = MacroConfig.get();
      if (NoSlowMacro.isEnabled(var2)) {
         NoSlowMacro.tickSprint(MinecraftClient.getInstance(), var2);
      }
   }
}
