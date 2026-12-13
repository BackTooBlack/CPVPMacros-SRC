package dev.priyme.legitcrystalmacro.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class IntegrityUtil {
   private static final byte[] secretKey = "CPvP_Macros_v3.5_Integrity_Secret_Key_9f8d7c6b5a".getBytes(StandardCharsets.UTF_8);

   private IntegrityUtil() {
   }

   public static String sign(String var0) {
      try {
         Mac var1 = Mac.getInstance("HmacSHA256");
         SecretKeySpec var2 = new SecretKeySpec(secretKey, "HmacSHA256");
         var1.init(var2);
         byte[] var3 = var1.doFinal(var0.getBytes(StandardCharsets.UTF_8));
         return HexFormat.of().formatHex(var3);
      } catch (Exception var4) {
         throw new RuntimeException("Failed to compute HMAC signature", var4);
      }
   }

   public static boolean verifySignature(String var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = sign(var0);
         return MessageDigest.isEqual(var2.getBytes(StandardCharsets.UTF_8), var1.getBytes(StandardCharsets.UTF_8));
      } else {
         return false;
      }
   }
}
