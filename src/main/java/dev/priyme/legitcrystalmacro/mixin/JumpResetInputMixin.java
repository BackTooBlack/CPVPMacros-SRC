package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.macro.JumpResetMacro;
import dev.priyme.legitcrystalmacro.macro.SprintResetMacro;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class JumpResetInputMixin {
   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void tapResetInput(CallbackInfo var1) {
      SprintResetMacro.tick(MinecraftClient.getInstance(), MacroConfig.get());
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void jumpResetInput(CallbackInfo var1) {
      if (JumpResetMacro.shouldJump(MinecraftClient.getInstance())) {
         Input var2 = (Input)(Object)this;
         var2.jump();
      }
   }
}
