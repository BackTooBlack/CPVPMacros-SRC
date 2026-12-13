package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.NameProtectUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerEntity.class})
public abstract class PlayerEntityMixin {
   @Inject(
      method = {"getDisplayName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetDisplayName(CallbackInfoReturnable<Text> var1) {
      MacroConfig var2 = MacroConfig.get();
      if (var2 != null && var2.playerNameProtectEnabled) {
         MinecraftClient var3 = MinecraftClient.getInstance();
         PlayerEntity var4 = (PlayerEntity)(Object)this;
         if (NameProtectUtil.isLocalPlayer(var4, var4.getGameProfile(), var3)) {
            String var5 = NameProtectUtil.getPlayerName(var4, var4.getGameProfile(), var3);
            String var6 = NameProtectUtil.protectName(var5);
            Text var7 = NameProtectUtil.protectText((Text)var1.getReturnValue(), var5, var6);
            var1.setReturnValue(var7);
         }
      }
   }

   @Inject(
      method = {"getName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetName(CallbackInfoReturnable<Text> var1) {
      MacroConfig var2 = MacroConfig.get();
      if (var2 != null && var2.playerNameProtectEnabled) {
         MinecraftClient var3 = MinecraftClient.getInstance();
         PlayerEntity var4 = (PlayerEntity)(Object)this;
         if (NameProtectUtil.isLocalPlayer(var4, var4.getGameProfile(), var3)) {
            String var5 = NameProtectUtil.getPlayerName(var4, var4.getGameProfile(), var3);
            String var6 = NameProtectUtil.protectName(var5);
            var1.setReturnValue(Text.literal(var6));
         }
      }
   }
}
