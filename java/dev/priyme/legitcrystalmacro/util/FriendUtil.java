package dev.priyme.legitcrystalmacro.util;

import java.util.HashSet;
import java.util.Set;

public final class FriendUtil {
   private static final Set<String> friends = new HashSet<>();

   private FriendUtil() {
   }

   public static boolean isFriend(String var0) {
      return var0 == null ? false : friends.contains(var0.toLowerCase());
   }

   public static void addFriend(String var0) {
      if (var0 != null) {
         friends.add(var0.toLowerCase());
      }
   }

   public static void removeFriend(String var0) {
      if (var0 != null) {
         friends.remove(var0.toLowerCase());
      }
   }
}
