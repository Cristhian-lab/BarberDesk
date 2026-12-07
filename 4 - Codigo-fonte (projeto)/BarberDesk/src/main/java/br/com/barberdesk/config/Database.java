package br.com.barberdesk.config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class Database {
   public static final Path CONFIG_LOCAL = Paths.get(System.getProperty("user.home"), ".barberdesk", "db.properties");
   private static final Properties props = new Properties();
   private static volatile boolean pronto;

   private Database() {
   }

   public static String get(String var0) {
      return props.getProperty(var0, "").trim();
   }

   public static synchronized void configurar(String var0, String var1, String var2, String var3, String var4) throws IOException {
      if (!var2.trim().matches("[A-Za-z0-9_]+")) {
         throw new IllegalArgumentException("Nome do banco deve conter apenas letras, números e _.");
      } else {
         props.setProperty("db.host", var0.trim());
         props.setProperty("db.port", var1.trim());
         props.setProperty("db.name", var2.trim());
         props.setProperty("db.user", var3.trim());
         props.setProperty("db.password", var4);
         Files.createDirectories(CONFIG_LOCAL.getParent());

         try (BufferedWriter var5 = Files.newBufferedWriter(CONFIG_LOCAL, StandardCharsets.UTF_8)) {
            props.store(var5, "Conexao BarberDesk");
         }

         pronto = false;
      }
   }

   public static synchronized void usar(String var0, String var1, String var2, String var3) {
      props.setProperty("db.host", var0);
      props.setProperty("db.port", var1);
      props.setProperty("db.user", var2);
      props.setProperty("db.password", var3);
      pronto = false;
   }

   public static Connection getConnection() throws SQLException {
      if (!pronto) {
         inicializar();
      }

      return DriverManager.getConnection(url(nomeBanco()), get("db.user"), get("db.password"));
   }

   public static synchronized void inicializar() throws SQLException {
      if (!pronto) {
         String var0 = nomeBanco();

         try (
            Connection var1 = DriverManager.getConnection(url(""), get("db.user"), get("db.password"));
            Statement var2 = var1.createStatement();
         ) {
            var2.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + var0 + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            var2.execute("USE `" + var0 + "`");
            String[] var3 = lerScript().split("-- @SEED", 2);
            executarScript(var2, var3[0]);

            try (ResultSet var4 = var2.executeQuery("SELECT COUNT(*) FROM usuario")) {
               var4.next();
               if (var4.getInt(1) == 0 && var3.length > 1) {
                  executarScript(var2, var3[1]);
               }
            }
         }

         pronto = true;
      }
   }

   public static void executarScript(Statement var0, String var1) throws SQLException {
      StringBuilder var2 = new StringBuilder();

      for (String var6 : var1.split("\\R")) {
         String var7 = var6.trim();
         if (!var7.isEmpty() && !var7.startsWith("--")) {
            var2.append(var6).append('\n');
         }
      }

      for (String var12 : var2.toString().split(";\\s*\\n")) {
         String var13 = var12.trim();
         if (var13.endsWith(";")) {
            var13 = var13.substring(0, var13.length() - 1);
         }

         String var8 = var13.toUpperCase();
         if (!var13.isEmpty() && !var8.startsWith("CREATE DATABASE") && !var8.startsWith("USE ")) {
            var0.execute(var13);
         }
      }
   }

   public static String descricaoConexao() {
      return get("db.user") + "@" + get("db.host") + ":" + get("db.port") + "/" + get("db.name");
   }

   private static String nomeBanco() {
      String var0 = get("db.name");
      if (!var0.matches("[A-Za-z0-9_]+")) {
         throw new IllegalStateException("Nome de banco inválido: " + var0);
      } else {
         return var0;
      }
   }

   private static String url(String var0) {
      return "jdbc:mysql://"
         + get("db.host")
         + ":"
         + get("db.port")
         + "/"
         + var0
         + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bahia&characterEncoding=UTF-8&connectTimeout=5000";
   }

   private static String lerScript() throws SQLException {
      try {
         String var1;
         try (InputStream var0 = Database.class.getResourceAsStream("/barberdesk.sql")) {
            if (var0 == null) {
               throw new SQLException("Arquivo barberdesk.sql não encontrado no projeto.");
            }

            var1 = new String(var0.readAllBytes(), StandardCharsets.UTF_8);
         }

         return var1;
      } catch (IOException var5) {
         throw new SQLException("Falha ao ler barberdesk.sql: " + var5.getMessage(), var5);
      }
   }

   static {
      try (InputStream var0 = Database.class.getResourceAsStream("/db.properties")) {
         if (var0 != null) {
            props.load(var0);
         }
      } catch (IOException var9) {
      }

      if (Files.exists(CONFIG_LOCAL)) {
         try (BufferedReader var10 = Files.newBufferedReader(CONFIG_LOCAL, StandardCharsets.UTF_8)) {
            props.load(var10);
         } catch (IOException var7) {
         }
      }

      for (String var3 : new String[]{"db.host", "db.port", "db.name", "db.user", "db.password"}) {
         if (System.getProperty(var3) != null) {
            props.setProperty(var3, System.getProperty(var3));
         }
      }

      props.putIfAbsent("db.host", "localhost");
      props.putIfAbsent("db.port", "3306");
      props.putIfAbsent("db.name", "barberdesk");
      props.putIfAbsent("db.user", "root");
      props.putIfAbsent("db.password", "");
   }
}
