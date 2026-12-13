package dev.priyme.legitcrystalmacro.util;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Team;

public final class TargetFilter {
   private TargetFilter() {
   }

   public static boolean isValidTarget(MinecraftClient var0, Entity var1) {
      return isValidTarget(var0, var1, MacroConfig.get());
   }

   public static boolean isValidTarget(MinecraftClient var0, Entity var1, MacroConfig var2) {
      return matchesFilter(var0, var1, var2, false);
   }

   public static boolean isValidTargetIncludingDead(MinecraftClient var0, Entity var1, MacroConfig var2) {
      return matchesFilter(var0, var1, var2, true);
   }

   private static boolean matchesFilter(MinecraftClient var0, Entity var1, MacroConfig var2, boolean var3) {
      if (var0 == null || var0.player == null || var1 == null) {
         return false;
      } else if (var1 == var0.player) {
         return false;
      } else if (!var1.isRemoved() && (var3 || var1.isAlive())) {
         if (var1 instanceof ArmorStandEntity) {
            return false;
         } else if (!(var1 instanceof LivingEntity var4)) {
            return false;
         } else if (var2 == null) {
            return true;
         } else if (var1 instanceof PlayerEntity var5) {
            if (!var2.targetPlayers) {
               return false;
            } else if (var5.isSpectator()) {
               return false;
            } else if (FriendUtil.isFriend(var5.getName().getString())) {
               return false;
            } else if (!var2.targetInvisible && var5.isInvisible()) {
               return false;
            } else {
               return var2.targetTeams && isTeammate(var0, var5) ? false : !var2.targetAntiBot || !isBot(var0, var5);
            }
         } else if (!var2.targetInvisible && var4.isInvisible()) {
            return false;
         } else if (var1 instanceof HostileEntity) {
            return var2.targetHostiles;
         } else if (var1 instanceof PassiveEntity || var1 instanceof AnimalEntity || var1 instanceof AmbientEntity) {
            return var2.targetPassives;
         } else {
            return var1 instanceof MobEntity ? var2.targetHostiles : var2.targetPlayers || var2.targetHostiles || var2.targetPassives;
         }
      } else {
         return false;
      }
   }

   private static boolean isTeammate(MinecraftClient var0, PlayerEntity var1) {
      if (var0.player.isTeammate(var1)) {
         return true;
      } else {
         Team var2 = var0.player.getScoreboardTeam();
         Team var3 = var1.getScoreboardTeam();
         if (var2 != null && var3 != null && var2.isEqual(var3)) {
            return true;
         } else {
            EquipmentSlot[] var4 = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

            for (EquipmentSlot var8 : var4) {
               ItemStack var9 = var0.player.getEquippedStack(var8);
               ItemStack var10 = var1.getEquippedStack(var8);
               if (var9 != null && !var9.isEmpty() && var10 != null && !var10.isEmpty()) {
                  DyedColorComponent var11 = (DyedColorComponent)var9.get(DataComponentTypes.DYED_COLOR);
                  DyedColorComponent var12 = (DyedColorComponent)var10.get(DataComponentTypes.DYED_COLOR);
                  if (var11 != null && var12 != null && var11.rgb() == var12.rgb()) {
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   private static boolean isBot(MinecraftClient var0, PlayerEntity var1) {
      UUID var2 = var1.getUuid();
      if (var2 == null) {
         return true;
      } else if (var2.version() == 2) {
         return true;
      } else {
         if (var0.getNetworkHandler() != null) {
            PlayerListEntry var3 = var0.getNetworkHandler().getPlayerListEntry(var2);
            if (var3 == null) {
               return true;
            }

            if (var3.getLatency() < 0) {
               return true;
            }
         }

         String var4 = var1.getName().getString();
         return var4 != null && !var4.isEmpty() && !var4.contains(" ")
            ? var1.isInvisible()
               && var1.getVelocity().lengthSquared() < 1.0E-4
               && var1.isOnGround()
               && var0.getNetworkHandler() != null
               && var0.getNetworkHandler().getPlayerListEntry(var2) == null
            : true;
      }
   }
}
