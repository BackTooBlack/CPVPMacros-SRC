package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.macro.JumpResetMacro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class JumpResetDamageMixin {
   @Inject(
      method = {"onEntityDamage"},
      at = {@At("TAIL")}
   )
   private void jumpResetDamage(EntityDamageS2CPacket var1, CallbackInfo var2) {
      MinecraftClient var3 = MinecraftClient.getInstance();
      if (var3.player != null && var3.world != null && var1.entityId() == var3.player.getId()) {
         JumpResetMacro.onDamage(var1.createDamageSource(var3.world));
      }
   }
}
