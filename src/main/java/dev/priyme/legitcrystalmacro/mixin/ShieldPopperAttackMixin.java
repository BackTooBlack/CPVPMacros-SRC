package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.macro.AutoMaceMacro;
import dev.priyme.legitcrystalmacro.macro.LungeMacro;
import dev.priyme.legitcrystalmacro.macro.MaceSwapMacro;
import dev.priyme.legitcrystalmacro.macro.ShieldBreakerMacro;
import dev.priyme.legitcrystalmacro.macro.ShieldPopperMacro;
import dev.priyme.legitcrystalmacro.macro.SpearReachMacro;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MinecraftClient.class})
public abstract class ShieldPopperAttackMixin {
   @Inject(
      method = {"doAttack"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cpvp$onManualAttack(CallbackInfoReturnable<Boolean> var1) {
      if (!StunSlamFeature.isActive() && !MaceSwapMacro.isSwapActive() && (!SpearReachMacro.isActive() || SpearReachMacro.isSwinging())) {
         if (!LungeMacro.isLunging()
            && !LungeMacro.isAttacking()
            && !SpearReachMacro.isActive()
            && !StunSlamFeature.isActive()
            && !ShieldBreakerMacro.isActive()
            && !AutoMaceMacro.isSwapping()
            && !MaceSwapMacro.isSwapActive()
            && !BreachSwapFeature.isActive()
            && ShieldPopperMacro.isManualPopStarted(MinecraftClient.getInstance(), MacroConfig.get())) {
            var1.setReturnValue(true);
         }
      } else {
         var1.setReturnValue(true);
      }
   }
}
