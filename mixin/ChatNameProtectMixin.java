package dev.priyme.legitcrystalmacro.mixin;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.NameProtectUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({ChatHud.class})
public abstract class ChatNameProtectMixin {
   @ModifyVariable(
      method = {"addMessage(Lnet/minecraft/text/Text;)V", "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private Text maskDisplayedMessage(Text var1) {
      MacroConfig var2 = MacroConfig.get();
      if (var2 != null && var2.playerNameProtectEnabled) {
         String var3 = NameProtectUtil.getPlayerName(null, null, MinecraftClient.getInstance());
         return NameProtectUtil.protectText(var1, var3, NameProtectUtil.protectName(var3));
      } else {
         return var1;
      }
   }
}
