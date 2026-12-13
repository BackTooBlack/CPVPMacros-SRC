package dev.priyme.legitcrystalmacro.macro;

import dev.priyme.legitcrystalmacro.config.MacroConfig;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.AbstractWindChargeEntity;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.item.WindChargeItem;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class TrajectoryPredictor {
   private static final boolean ENABLED = true;
   static final int TYPE_PROJECTILE = 0;
   static final int TYPE_THROWN = 1;
   static final int TYPE_ACCELERATING = 2;
   static final int TYPE_FIREWORK = 3;
   static final int TYPE_FIREWORK_ANGLED = 4;
   static final int TYPE_FISHING_BOBBER = 5;
   private static final Map<Entity, TrajectoryPredictor.Trajectory> trajectoryCache = new IdentityHashMap<>();
   private static Object lastPlayer = null;
   private static Object lastWorld = null;
   private static final TrajectoryPredictor.ProjectilePhysics ARROW_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.05, 0.99, 0.6, 0);
   private static final TrajectoryPredictor.ProjectilePhysics TRIDENT_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.05, 0.99, 0.99, 0);
   private static final TrajectoryPredictor.ProjectilePhysics THROWN_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.03, 0.99, 0.8, 1);
   private static final TrajectoryPredictor.ProjectilePhysics POTION_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.05, 0.99, 0.8, 1);
   private static final TrajectoryPredictor.ProjectilePhysics XP_BOTTLE_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.07, 0.99, 0.8, 1);
   private static final TrajectoryPredictor.ProjectilePhysics WIND_CHARGE_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.0, 1.0, 1.0, 2, 0.0);
   private static final TrajectoryPredictor.ProjectilePhysics FISHING_BOBBER_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.03, 0.92, 0.92, 5);
   private static final TrajectoryPredictor.ProjectilePhysics FIREWORK_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.0, 1.0, 1.0, 3);
   private static final TrajectoryPredictor.ProjectilePhysics FIREWORK_ANGLED_PHYSICS = new TrajectoryPredictor.ProjectilePhysics(0.0, 1.0, 1.0, 4);

   public static void clearCache() {
      trajectoryCache.clear();
      lastPlayer = null;
      lastWorld = null;
   }

   private TrajectoryPredictor() {
   }

   public static List<TrajectoryPredictor.TrajectoryResult> computeTrajectories(MinecraftClient var0, Camera var1, float var2) {
      if (var0 != null && (var0.player != lastPlayer || var0.world != lastWorld)) {
         trajectoryCache.clear();
         if (var0.player != null) {
            lastPlayer = var0.player;
         }

         if (var0.world != null) {
            lastWorld = var0.world;
         }
      }

      MacroConfig var3 = MacroConfig.get();
      if (var3 != null && var3.trajectoriesEnabled && var0 != null && var0.player != null && var0.world != null && var0.player.isAlive()) {
         ArrayList var4 = new ArrayList();
         Vec3d var5 = new Vec3d(var0.player.getX(), var0.player.getEyeY() - 0.1, var0.player.getZ());
         Vec3d var6 = var0.player.getRotationVec(1.0F);
         List<TrajectoryPredictor.ProjectilePath> var7 = computeProjectilePaths(var0.player.getMainHandStack(), var0, var1, var5, var6);
         if (var7.isEmpty()) {
            var7 = computeProjectilePaths(var0.player.getOffHandStack(), var0, var1, var5, var6);
         }

         Vec3d var8 = var0.player.getVelocity();
         Vec3d var9 = new Vec3d(var8.x, var0.player.isOnGround() ? 0.0 : var8.y, var8.z);
         int var10 = MathHelper.clamp(var3.trajectoriesMaxTicks, 30, 300);

         for (TrajectoryPredictor.ProjectilePath var12 : var7) {
            var4.add(simulateTrajectory(var0.world, var0.player, var12.position, var12.velocity.add(var9), var12.physics, var10, var3.trajectoriesColor));
         }

         Set var18 = Collections.newSetFromMap(new IdentityHashMap());
         if (var3.trajectoriesInFlight) {
            for (Entity var13 : var0.world.getEntities()) {
               if (var13.isAlive() && !var13.isRemoved() && !(var13.getVelocity().lengthSquared() < 1.0E-6)) {
                  TrajectoryPredictor.ProjectilePhysics var14 = getEntityPhysics(var13);
                  if (var14 != null) {
                     Vec3d var15 = new Vec3d(var13.getX(), var13.getY(), var13.getZ());
                     var18.add(var13);
                     Vec3d var16 = var13.getVelocity();
                     TrajectoryPredictor.Trajectory var17 = trajectoryCache.get(var13);
                     if (var17 == null
                        || var17.age != var13.age
                        || !var17.position.equals(var15)
                        || !var17.velocity.equals(var16)
                        || var17.maxTicks != var10
                        || var17.color != var3.trajectoriesInFlightColor) {
                        var17 = new TrajectoryPredictor.Trajectory(
                           var13.age,
                           var15,
                           var16,
                           var10,
                           var3.trajectoriesInFlightColor,
                           simulateTrajectory(var0.world, var13, var15, var16, var14, var10, var3.trajectoriesInFlightColor)
                        );
                        trajectoryCache.put(var13, var17);
                     }

                     var4.add(var17.result);
                  }
               }
            }
         }

         trajectoryCache.keySet().retainAll(var18);
         return var4;
      } else {
         return List.of();
      }
   }

   private static List<TrajectoryPredictor.ProjectilePath> computeProjectilePaths(ItemStack var0, MinecraftClient var1, Camera var2, Vec3d var3, Vec3d var4) {
      Item var5 = var0.getItem();
      ArrayList var6 = new ArrayList();
      if (var5 instanceof BowItem) {
         if (!var1.player.isUsingItem()) {
            return var6;
         }

         float var7 = BowItem.getPullProgress(var1.player.getItemUseTime());
         if (var7 >= 0.1F) {
            var6.add(new TrajectoryPredictor.ProjectilePath(var3, var4.multiply(3.0 * var7), ARROW_PHYSICS));
         }
      } else if (var5 instanceof CrossbowItem) {
         if (!CrossbowItem.isCharged(var0)) {
            return var6;
         }

         ChargedProjectilesComponent var18 = (ChargedProjectilesComponent)var0.get(DataComponentTypes.CHARGED_PROJECTILES);
         boolean var8 = var18 != null && var18.contains(Items.FIREWORK_ROCKET);
         Vec3d var9 = var4.multiply(var8 ? 1.6 : 3.15);
         TrajectoryPredictor.ProjectilePhysics var10 = var8 ? FIREWORK_ANGLED_PHYSICS : ARROW_PHYSICS;
         var6.add(new TrajectoryPredictor.ProjectilePath(var3, var9, var10));
         if (var18 != null && var18.getProjectiles().size() > 1) {
            var6.add(new TrajectoryPredictor.ProjectilePath(var3, var9.rotateY((float)Math.toRadians(10.0)), var10));
            var6.add(new TrajectoryPredictor.ProjectilePath(var3, var9.rotateY((float)Math.toRadians(-10.0)), var10));
         }
      } else if (var5 instanceof TridentItem) {
         if (var1.player.isUsingItem() && var1.player.getItemUseTime() >= 10) {
            var6.add(new TrajectoryPredictor.ProjectilePath(var3, var4.multiply(2.5), TRIDENT_PHYSICS));
         }
      } else if (var5 instanceof SnowballItem || var5 instanceof EggItem || var5 instanceof EnderPearlItem) {
         var6.add(new TrajectoryPredictor.ProjectilePath(var3, var4.multiply(1.5), THROWN_PHYSICS));
      } else if (var5 instanceof WindChargeItem) {
         var6.add(new TrajectoryPredictor.ProjectilePath(var3, var4.multiply(1.5), WIND_CHARGE_PHYSICS));
      } else if (var5 instanceof SplashPotionItem) {
         var6.add(new TrajectoryPredictor.ProjectilePath(var3, getVelocityFromRotation(var2.getPitch() - 20.0F, var2.getYaw()).multiply(0.5), POTION_PHYSICS));
      } else if (var5 instanceof ExperienceBottleItem) {
         var6.add(
            new TrajectoryPredictor.ProjectilePath(var3, getVelocityFromRotation(var2.getPitch() - 20.0F, var2.getYaw()).multiply(0.7), XP_BOTTLE_PHYSICS)
         );
      } else if (var5 instanceof FishingRodItem && var1.player.fishHook == null) {
         double var19 = Math.toRadians(var2.getPitch());
         double var20 = Math.toRadians(var2.getYaw());
         double var11 = Math.cos(var19);
         double var13 = Math.abs(var11) < 1.0E-6 ? (var19 < 0.0 ? 5.0 : -5.0) : MathHelper.clamp(-Math.sin(var19) / var11, -5.0, 5.0);
         Vec3d var15 = new Vec3d(-Math.sin(var20), var13, Math.cos(var20));
         double var16 = var15.length();
         if (var16 > 1.0E-6) {
            var15 = var15.multiply(0.6 / var16 + 0.5);
         }

         var6.add(new TrajectoryPredictor.ProjectilePath(var3, var15, FISHING_BOBBER_PHYSICS));
      }

      return var6;
   }

   static Vec3d getVelocityFromRotation(float var0, float var1) {
      double var2 = Math.toRadians(var0);
      double var4 = Math.toRadians(-var1);
      double var6 = Math.cos(var2);
      return new Vec3d(Math.sin(var4) * var6, -Math.sin(var2), Math.cos(var4) * var6);
   }

   private static TrajectoryPredictor.ProjectilePhysics getEntityPhysics(Entity var0) {
      if (var0 instanceof TridentEntity) {
         return TRIDENT_PHYSICS;
      } else if (var0 instanceof PersistentProjectileEntity) {
         return ARROW_PHYSICS;
      } else if (var0 instanceof SnowballEntity || var0 instanceof EggEntity || var0 instanceof EnderPearlEntity) {
         return THROWN_PHYSICS;
      } else if (var0 instanceof ExperienceBottleEntity) {
         return XP_BOTTLE_PHYSICS;
      } else if (var0 instanceof PotionEntity) {
         return POTION_PHYSICS;
      } else if (var0 instanceof AbstractWindChargeEntity var3) {
         return new TrajectoryPredictor.ProjectilePhysics(0.0, 1.0, 1.0, 2, var3.accelerationPower);
      } else if (var0 instanceof FishingBobberEntity) {
         return FISHING_BOBBER_PHYSICS;
      } else if (var0 instanceof ExplosiveProjectileEntity var2) {
         return new TrajectoryPredictor.ProjectilePhysics(0.0, 0.95, 0.8, 2, var2.accelerationPower);
      } else if (var0 instanceof FireworkRocketEntity var1) {
         return var1.wasShotAtAngle() ? FIREWORK_ANGLED_PHYSICS : FIREWORK_PHYSICS;
      } else {
         return null;
      }
   }

   private static TrajectoryPredictor.TrajectoryResult simulateTrajectory(
      World var0, Entity var1, Vec3d var2, Vec3d var3, TrajectoryPredictor.ProjectilePhysics var4, int var5, int var6
   ) {
      ArrayList var7 = new ArrayList(var5 + 1);
      var7.add(var2);
      boolean var8 = !var4.isFishingBobber() && var1.isTouchingWater();
      Entity var9 = var1 instanceof ProjectileEntity var10 ? var10.getOwner() : var1;

      for (int var25 = 0; var25 < var5; var25++) {
         TrajectoryPredictor.Segment var11 = var4.nextSegment(var2, var3, var8);
         Vec3d var12 = var11.start;
         Vec3d var13 = var11.end;
         if (Double.isFinite(var12.x)
            && Double.isFinite(var12.y)
            && Double.isFinite(var12.z)
            && !(Math.abs(var12.x) > 2.9999984E7)
            && !(Math.abs(var12.z) > 2.9999984E7)
            && !(var12.squaredDistanceTo(var2) > 4096.0)) {
            BlockHitResult var14 = var0.raycast(
               new RaycastContext(var2, var12, ShapeType.COLLIDER, var4.isFishingBobber() ? FluidHandling.ANY : FluidHandling.NONE, var1)
            );
            double var15 = var14.getType() == Type.MISS ? Double.MAX_VALUE : var2.squaredDistanceTo(var14.getPos());
            Entity var17 = null;
            Vec3d var18 = null;
            int var19 = var1 instanceof ProjectileEntity ? var1.age + var25 : var25;
            double var20 = MathHelper.clamp((var19 - 2) / 20.0, 0.0, 0.3);

            for (Entity var23 : var0.getOtherEntities(
               var1, new Box(var2, var12).expand(1.0), var1x -> var1x.canHit() && (var9 == null || !var9.isConnectedThroughVehicle(var1x))
            )) {
               Vec3d var24 = (Vec3d)var23.getBoundingBox().expand(var20).raycast(var2, var12).orElse(null);
               if (var24 != null && var2.squaredDistanceTo(var24) < var15) {
                  var15 = var2.squaredDistanceTo(var24);
                  var17 = var23;
                  var18 = var24;
               }
            }

            if (var18 != null) {
               var7.add(var18);
               return new TrajectoryPredictor.TrajectoryResult(var7, true, var17, var6);
            }

            if (var14.getType() != Type.MISS) {
               var7.add(var14.getPos());
               return new TrajectoryPredictor.TrajectoryResult(var7, true, null, var6);
            }

            if (!var4.isFishingBobber()) {
               var8 = var0.getFluidState(BlockPos.ofFloored(var12)).isIn(FluidTags.WATER);
            }

            var2 = var12;
            var3 = var13;
            var7.add(var12);
            if (!(var12.y < var0.getBottomY() - 20)) {
               continue;
            }
         }
         break;
      }

      return new TrajectoryPredictor.TrajectoryResult(var7, false, null, var6);
   }

   public static List<Vec3d> interpolatePath(List<Vec3d> var0) {
      if (var0.size() < 3) {
         return var0;
      } else {
         ArrayList var1 = new ArrayList();
         var1.add((Vec3d)var0.getFirst());

         for (int var2 = 0; var2 < var0.size() - 1; var2++) {
            Vec3d var3 = (Vec3d)var0.get(Math.max(0, var2 - 1));
            Vec3d var4 = (Vec3d)var0.get(var2);
            Vec3d var5 = (Vec3d)var0.get(var2 + 1);
            Vec3d var6 = (Vec3d)var0.get(Math.min(var0.size() - 1, var2 + 2));
            int var7 = Math.max(2, Math.min(10, (int)Math.ceil(var4.distanceTo(var5) / 0.18)));

            for (int var8 = 1; var8 <= var7; var8++) {
               double var9 = (double)var8 / var7;
               var1.add(
                  new Vec3d(
                     interpolateComponent(var3.x, var4.x, var5.x, var6.x, var9),
                     interpolateComponent(var3.y, var4.y, var5.y, var6.y, var9),
                     interpolateComponent(var3.z, var4.z, var5.z, var6.z, var9)
                  )
               );
            }
         }

         var1.set(var1.size() - 1, (Vec3d)var0.getLast());
         return var1;
      }
   }

   private static double interpolateComponent(double var0, double var2, double var4, double var6, double var8) {
      double var10 = 0.5
         * (
            2.0 * var2
               + (-var0 + var4) * var8
               + (2.0 * var0 - 5.0 * var2 + 4.0 * var4 - var6) * var8 * var8
               + (-var0 + 3.0 * var2 - 3.0 * var4 + var6) * var8 * var8 * var8
         );
      return MathHelper.clamp(var10, Math.min(var2, var4), Math.max(var2, var4));
   }

   private record ProjectilePath(Vec3d position, Vec3d velocity, TrajectoryPredictor.ProjectilePhysics physics) {
   }

   record ProjectilePhysics(double gravity, double airDrag, double waterDrag, int physicsType, double accelerationPower) {
      ProjectilePhysics(double var1, double var3, double var5, int var7) {
         this(var1, var3, var5, var7, 0.0);
      }

      boolean isFishingBobber() {
         return this.physicsType == 5;
      }

      TrajectoryPredictor.Segment nextSegment(Vec3d var1, Vec3d var2, boolean var3) {
         double var4 = var3 ? this.waterDrag : this.airDrag;
         if (this.physicsType == 0) {
            Vec3d var11 = var1.add(var2);
            Vec3d var12 = new Vec3d(var2.x * var4, var2.y * var4 - this.gravity, var2.z * var4);
            return new TrajectoryPredictor.Segment(var11, var12);
         } else if (this.physicsType == 1) {
            Vec3d var10 = new Vec3d(var2.x * var4, (var2.y - this.gravity) * var4, var2.z * var4);
            return new TrajectoryPredictor.Segment(var1.add(var10), var10);
         } else if (this.physicsType == 2) {
            Vec3d var9 = var2.lengthSquared() < 1.0E-10 ? Vec3d.ZERO : var2.normalize().multiply(this.accelerationPower);
            Vec3d var7 = var2.add(var9).multiply(var4);
            return new TrajectoryPredictor.Segment(var1.add(var7), var7);
         } else if (this.physicsType == 3) {
            Vec3d var8 = new Vec3d(var2.x * 1.15, var2.y + 0.04, var2.z * 1.15);
            return new TrajectoryPredictor.Segment(var1.add(var8), var8);
         } else if (this.physicsType == 4) {
            return new TrajectoryPredictor.Segment(var1.add(var2), var2);
         } else if (this.physicsType == 5) {
            Vec3d var6 = var2.add(0.0, -this.gravity, 0.0);
            return new TrajectoryPredictor.Segment(var1.add(var6), var6.multiply(var4));
         } else {
            return new TrajectoryPredictor.Segment(var1.add(var2), var2);
         }
      }

      Vec3d computeVelocity(Vec3d var1, boolean var2) {
         return this.nextSegment(Vec3d.ZERO, var1, var2).end;
      }
   }

   record Segment(Vec3d start, Vec3d end) {
   }

   private record Trajectory(int age, Vec3d position, Vec3d velocity, int maxTicks, int color, TrajectoryPredictor.TrajectoryResult result) {
   }

   public record TrajectoryResult(List<Vec3d> points, boolean hasHit, Entity hitEntity, int color) {
   }
}
