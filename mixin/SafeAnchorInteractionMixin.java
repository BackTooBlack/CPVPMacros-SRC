package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.combat.CombatUtil;
import dev.priyme.legitcrystalmacro.macro.SafeAnchorMacro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class SafeAnchorInteractionMixin {
   @Inject(
      method = {"interactBlock"},
      at = {@At("HEAD")}
   )
   private void safeAnchorBeforeInteract(ClientPlayerEntity var1, Hand var2, BlockHitResult var3, CallbackInfoReturnable<ActionResult> var4) {
      SafeAnchorMacro.onBlockUse(MinecraftClient.getInstance(), var2, var3);
   }

   @Inject(
      method = {"interactBlock"},
      at = {@At("RETURN")}
   )
   private void safeAnchorAfterInteract(ClientPlayerEntity var1, Hand var2, BlockHitResult var3, CallbackInfoReturnable<ActionResult> var4) {
      CombatUtil.trackActionResult(MinecraftClient.getInstance(), (ActionResult)var4.getReturnValue());
      SafeAnchorMacro.onBlockUseResult(MinecraftClient.getInstance(), var2, var3, (ActionResult)var4.getReturnValue());
   }
}
