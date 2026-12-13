package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.macro.SprintResetMacro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class AttackResetMixin {
   @Unique
   private boolean cpvp$wasSprinting;

   @Inject(
      method = {"attackEntity"},
      at = {@At("HEAD")}
   )
   private void beforeAttack(PlayerEntity var1, Entity var2, CallbackInfo var3) {
      this.cpvp$wasSprinting = var1.isSprinting();
   }

   @Inject(
      method = {"attackEntity"},
      at = {@At("RETURN")}
   )
   private void afterAttack(PlayerEntity var1, Entity var2, CallbackInfo var3) {
      if (var2 instanceof LivingEntity && var2.isAlive()) {
         SprintResetMacro.startReset(MinecraftClient.getInstance(), this.cpvp$wasSprinting);
      }
   }
}
