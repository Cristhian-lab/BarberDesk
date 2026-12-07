package br.com.barberdesk.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {
   private static final int ITERACOES = 120000;
   private static final SecureRandom RANDOM = new SecureRandom();

   private PasswordUtil() {
   }

   public static String hash(String var0) {
      byte[] var1 = new byte[16];
      RANDOM.nextBytes(var1);
      Encoder var2 = Base64.getEncoder();
      return "pbkdf2$120000$" + var2.encodeToString(var1) + "$" + var2.encodeToString(pbkdf2(var0, var1, 120000));
   }

   public static boolean verificar(String var0, String var1) {
      if (var0 == null || var1 == null) {
         return false;
      } else if (var1.startsWith("pbkdf2$")) {
         String[] var2 = var1.split("\\$");
         if (var2.length != 4) {
            return false;
         } else {
            Decoder var3 = Base64.getDecoder();
            byte[] var4 = var3.decode(var2[3]);
            return MessageDigest.isEqual(var4, pbkdf2(var0, var3.decode(var2[2]), Integer.parseInt(var2[1])));
         }
      } else {
         return var1.matches("[0-9a-fA-F]{64}")
            ? MessageDigest.isEqual(sha256Hex(var0).getBytes(StandardCharsets.US_ASCII), var1.toLowerCase().getBytes(StandardCharsets.US_ASCII))
            : false;
      }
   }

   public static boolean precisaAtualizar(String var0) {
      return var0 == null || !var0.startsWith("pbkdf2$");
   }

   private static byte[] pbkdf2(String var0, byte[] var1, int var2) {
      try {
         PBEKeySpec var3 = new PBEKeySpec(var0.toCharArray(), var1, var2, 256);
         return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(var3).getEncoded();
      } catch (GeneralSecurityException var4) {
         throw new IllegalStateException(var4);
      }
   }

   private static String sha256Hex(String var0) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(var0.getBytes(StandardCharsets.UTF_8)));
      } catch (GeneralSecurityException var2) {
         throw new IllegalStateException(var2);
      }
   }
}
