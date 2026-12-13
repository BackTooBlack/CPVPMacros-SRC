package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.macro.NoSlowMacro;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public abstract class EntitySlowdownMixin {
   @Inject(
      method = {"slowMovement"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSlowMovement(BlockState var1, Vec3d var2, CallbackInfo var3) {
      MacroConfig var4 = MacroConfig.get();
      if (NoSlowMacro.isEnabled(var4)) {
         MinecraftClient var5 = MinecraftClient.getInstance();
         if (var5 != null && var5.player != null && (Object)this == var5.player && var1 != null && var1.isOf(Blocks.COBWEB)) {
            var3.cancel();
         }
      }
   }
}
