package dev.priyme.legitcrystalmacro.mixin;

import com.mojang.authlib.GameProfile;
import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.util.NameProtectUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListEntry.class})
public abstract class PlayerListEntryMixin {
   @Shadow
   public abstract GameProfile getProfile();

   @Inject(
      method = {"getDisplayName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetDisplayName(CallbackInfoReturnable<Text> var1) {
      MacroConfig var2 = MacroConfig.get();
      if (var2 != null && var2.playerNameProtectEnabled) {
         MinecraftClient var3 = MinecraftClient.getInstance();
         if (this.getProfile() != null && NameProtectUtil.isLocalPlayer(null, this.getProfile(), var3)) {
            String var4 = NameProtectUtil.getProfileName(this.getProfile());
            String var5 = NameProtectUtil.protectName(var4);
            Text var6 = (Text)var1.getReturnValue();
            if (var6 != null) {
               var1.setReturnValue(NameProtectUtil.protectText(var6, var4, var5));
            } else {
               var1.setReturnValue(Text.literal(var5));
            }
         }
      }
   }
}
