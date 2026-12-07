package br.com.barberdesk.dao;

import br.com.barberdesk.config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

final class Jdbc {
   private Jdbc() {
   }

   static <T> List<T> lista(String var0, Jdbc.Mapper<T> var1, Object... var2) throws SQLException {
      ArrayList var15;
      try (
         Connection var3 = Database.getConnection();
         PreparedStatement var4 = var3.prepareStatement(var0);
      ) {
         bind(var4, var2);
         ArrayList var5 = new ArrayList();

         try (ResultSet var6 = var4.executeQuery()) {
            while (var6.next()) {
               var5.add(var1.map(var6));
            }
         }

         var15 = var5;
      }

      return var15;
   }

   static <T> T um(String var0, Jdbc.Mapper<T> var1, Object... var2) throws SQLException {
      List var3 = lista(var0, var1, var2);
      return (T)(var3.isEmpty() ? null : var3.get(0));
   }

   static int inteiro(String var0, Object... var1) throws SQLException {
      Integer var2 = um(var0, var0x -> var0x.getInt(1), var1);
      return var2 == null ? 0 : var2;
   }

   static BigDecimal decimal(String var0, Object... var1) throws SQLException {
      BigDecimal var2 = um(var0, var0x -> var0x.getBigDecimal(1), var1);
      return var2 == null ? BigDecimal.ZERO : var2;
   }

   static int executar(String var0, Object... var1) throws SQLException {
      int var3;
      try (Connection var2 = Database.getConnection()) {
         var3 = executar(var2, var0, var1);
      }

      return var3;
   }

   static int executar(Connection var0, String var1, Object... var2) throws SQLException {
      int var4;
      try (PreparedStatement var3 = var0.prepareStatement(var1)) {
         bind(var3, var2);
         var4 = var3.executeUpdate();
      }

      return var4;
   }

   static int inserir(Connection var0, String var1, Object... var2) throws SQLException {
      int var5;
      try (PreparedStatement var3 = var0.prepareStatement(var1, 1)) {
         bind(var3, var2);
         var3.executeUpdate();

         try (ResultSet var4 = var3.getGeneratedKeys()) {
            var5 = var4.next() ? var4.getInt(1) : 0;
         }
      }

      return var5;
   }

   static int inserir(String var0, Object... var1) throws SQLException {
      int var3;
      try (Connection var2 = Database.getConnection()) {
         var3 = inserir(var2, var0, var1);
      }

      return var3;
   }

   static void transacao(Jdbc.Transacao var0) throws SQLException {
      try (Connection var1 = Database.getConnection()) {
         var1.setAutoCommit(false);

         try {
            var0.executar(var1);
            var1.commit();
         } catch (RuntimeException | SQLException var5) {
            var1.rollback();
            throw var5;
         }
      }
   }

   private static void bind(PreparedStatement var0, Object... var1) throws SQLException {
      for (int var2 = 0; var2 < var1.length; var2++) {
         Object var3 = var1[var2];
         if (var3 instanceof Enum var4) {
            var3 = var4.name();
         }

         if (var3 instanceof String var5 && var5.isBlank()) {
            var3 = null;
         }

         var0.setObject(var2 + 1, var3);
      }
   }

   static LocalDate data(ResultSet var0, String var1) throws SQLException {
      return var0.getObject(var1, LocalDate.class);
   }

   static LocalTime hora(ResultSet var0, String var1) throws SQLException {
      return var0.getObject(var1, LocalTime.class);
   }

   static LocalDateTime dataHora(ResultSet var0, String var1) throws SQLException {
      return var0.getObject(var1, LocalDateTime.class);
   }

   interface Mapper<T> {
      T map(ResultSet var1) throws SQLException;
   }

   interface Transacao {
      void executar(Connection var1) throws SQLException;
   }
}
