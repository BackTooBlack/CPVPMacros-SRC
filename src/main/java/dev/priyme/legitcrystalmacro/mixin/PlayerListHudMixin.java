package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.NameProtectUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListHud.class})
public abstract class PlayerListHudMixin {
   @Inject(
      method = {"getPlayerName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetPlayerName(PlayerListEntry var1, CallbackInfoReturnable<Text> var2) {
      MacroConfig var3 = MacroConfig.get();
      if (var3 != null && var3.playerNameProtectEnabled) {
         MinecraftClient var4 = MinecraftClient.getInstance();
         if (var1 != null && var1.getProfile() != null && NameProtectUtil.isLocalPlayer(null, var1.getProfile(), var4)) {
            String var5 = NameProtectUtil.getProfileName(var1.getProfile());
            String var6 = NameProtectUtil.protectName(var5);
            Text var7 = (Text)var2.getReturnValue();
            if (var7 != null) {
               var2.setReturnValue(NameProtectUtil.protectText(var7, var5, var6));
            } else {
               var2.setReturnValue(Text.literal(var6));
            }
         }
      }
   }
}
