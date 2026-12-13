package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import dev.priyme.legitcrystalmacro.feature.BreachSwapFeature;
import dev.priyme.legitcrystalmacro.feature.StunSlamFeature;
import dev.priyme.legitcrystalmacro.util.InputUtil;
import dev.priyme.legitcrystalmacro.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

public final class SpearLungeMacro {
   private static boolean keyHeld;
   private static long nextLungeTime;
   private static Object lastPlayer;
   private static Object lastWorld;

   private SpearLungeMacro() {
   }

   public static void tick(MinecraftClient var0, MacroConfig var1) {
      if (var0.player != lastPlayer || var0.world != lastWorld) {
         reset();
         lastPlayer = var0.player;
         lastWorld = var0.world;
      }

      boolean var2 = var1 != null && var1.spearLungeKey >= 0 && InputUtil.isKeyDown(var0, var1.spearLungeKey);
      boolean var3 = var2 && !keyHeld;
      keyHeld = var2;
      if (var3
         && var1 != null
         && var1.spearLungeEnabled
         && RotationUtil.canInteract(var0)
         && !LungeMacro.isLunging()
         && !SpearReachMacro.isActive()
         && !StunSlamFeature.isActive()
         && !AutoMaceMacro.isSwapping()
         && !ShieldBreakerMacro.isActive()
         && !MaceSwapMacro.isSwapActive()
         && !ShieldPopperMacro.isActive()
         && !BreachSwapFeature.isActive()) {
         boolean var4 = var0.player.getMainHandStack().isOf(Items.TRIDENT);
         int var5 = var0.player.getHungerManager().getFoodLevel();
         if (var4 || !(var5 < var1.spearLungeMinHunger) && (var0.player.isCreative() || var5 >= 7)) {
            long var6 = System.currentTimeMillis();
            if (var6 >= nextLungeTime && LungeMacro.tryAttack(var0)) {
               nextLungeTime = var6 + var1.spearLungeCooldown;
            }
         }
      }
   }

   public static void reset() {
      keyHeld = false;
      nextLungeTime = 0L;
      lastWorld = null;
      lastPlayer = null;
   }
}
