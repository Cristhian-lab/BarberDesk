package br.com.barberdesk.service;

import br.com.barberdesk.config.Database;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.util.Date;

public class BackupService {
   private static final String[] TABELAS = new String[]{
      "configuracao", "barbeiro", "usuario", "cliente", "servico", "horario_funcionamento", "agendamento", "agendamento_servico", "pagamento"
   };

   public int gerar(Path var1) throws SQLException, IOException {
      int var2 = 0;

      try (
         Connection var3 = Database.getConnection();
         Statement var4 = var3.createStatement();
         BufferedWriter var5 = Files.newBufferedWriter(var1, StandardCharsets.UTF_8);
      ) {
         var5.write("-- Backup BarberDesk gerado em " + LocalDateTime.now().withNano(0) + "\n");
         var5.write("SET FOREIGN_KEY_CHECKS = 0;\n");

         for (int var6 = TABELAS.length - 1; var6 >= 0; var6--) {
            var5.write("DELETE FROM " + TABELAS[var6] + ";\n");
         }

         for (String var9 : TABELAS) {
            try (ResultSet var10 = var4.executeQuery("SELECT * FROM " + var9)) {
               ResultSetMetaData var11 = var10.getMetaData();
               StringBuilder var12 = new StringBuilder();

               for (int var13 = 1; var13 <= var11.getColumnCount(); var13++) {
                  var12.append(var13 > 1 ? ", " : "").append(var11.getColumnName(var13));
               }

               while (var10.next()) {
                  StringBuilder var24 = new StringBuilder();

                  for (int var14 = 1; var14 <= var11.getColumnCount(); var14++) {
                     var24.append(var14 > 1 ? ", " : "").append(literal(var10.getObject(var14)));
                  }

                  var5.write("INSERT INTO " + var9 + " (" + var12 + ") VALUES (" + var24 + ");\n");
                  var2++;
               }
            }
         }

         var5.write("SET FOREIGN_KEY_CHECKS = 1;\n");
      }

      return var2;
   }

   public void restaurar(Path var1) throws SQLException, IOException {
      String var2 = Files.readString(var1, StandardCharsets.UTF_8);
      if (!var2.startsWith("-- Backup BarberDesk")) {
         throw new IllegalArgumentException("O arquivo escolhido não é um backup do BarberDesk.");
      } else {
         try (
            Connection var3 = Database.getConnection();
            Statement var4 = var3.createStatement();
         ) {
            var3.setAutoCommit(false);

            try {
               Database.executarScript(var4, var2);
               var3.commit();
            } catch (SQLException var15) {
               var3.rollback();
               throw var15;
            } finally {
               var4.execute("SET FOREIGN_KEY_CHECKS = 1");
            }
         }
      }
   }

   private static String literal(Object var0) {
      if (var0 == null) {
         return "NULL";
      } else if (var0 instanceof Boolean var2) {
         return var2 ? "1" : "0";
      } else if (var0 instanceof Number) {
         return var0.toString();
      } else {
         String var1 = !(var0 instanceof Temporal) && !(var0 instanceof Date) ? var0.toString() : var0.toString().replace('T', ' ');
         return "'" + var1.replace("\\", "\\\\").replace("'", "''").replace("\r", "\\r").replace("\n", "\\n") + "'";
      }
   }
}
