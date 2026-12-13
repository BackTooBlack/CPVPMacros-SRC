package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public abstract class MouseLockMixin {
   @Inject(
      method = {"changeLookDirection"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void legitcrystalmacro$lockLook(double var1, double var3, CallbackInfo var5) {
      MinecraftClient var6 = MinecraftClient.getInstance();
      if (var6 != null && (Object)this == var6.player && RotationUtil.isRotationLocked()) {
         var5.cancel();
      }
   }
}
