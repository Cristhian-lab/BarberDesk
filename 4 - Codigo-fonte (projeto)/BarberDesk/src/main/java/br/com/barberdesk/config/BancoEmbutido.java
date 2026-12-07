package br.com.barberdesk.config;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.net.URISyntaxException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.TimeUnit;

public final class BancoEmbutido {
   private static final int PORTA = 3307;
   private static Process servidor;
   private static FileLock trava;

   private BancoEmbutido() {
   }

   private static Path pastaMariaDb() {
      try {
         Path var0 = Paths.get(BancoEmbutido.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         Path var1 = Files.isRegularFile(var0) ? var0.getParent() : var0;
         Path var2 = var1.resolve("mariadb");
         return Files.exists(var2.resolve("bin").resolve("mysqld.exe")) ? var2 : null;
      } catch (RuntimeException | URISyntaxException var3) {
         return null;
      }
   }

   public static boolean disponivel() {
      return pastaMariaDb() != null;
   }

   public static Path pastaDados() {
      String var0 = System.getenv("LOCALAPPDATA");
      if (var0 == null) {
         var0 = System.getProperty("user.home");
      }

      return Paths.get(var0, "BarberDesk", "dados");
   }

   public static void iniciar() throws IOException, InterruptedException {
      Path var0 = pastaMariaDb();
      if (var0 != null) {
         Database.usar("127.0.0.1", String.valueOf(3307), "root", "");
         Path var1 = pastaDados();
         Files.createDirectories(var1.getParent());
         FileChannel var2 = FileChannel.open(var1.getParent().resolve("barberdesk.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
         trava = var2.tryLock();
         if (trava == null) {
            throw new IOException("O BarberDesk já está aberto neste computador.");
         } else {
            Runtime.getRuntime().addShutdownHook(new Thread(BancoEmbutido::parar));
            if (!respondendo()) {
               Path var3 = var1.getParent().resolve("mariadb.log");
               if (!Files.exists(var1.resolve("mysql"))) {
                  Files.createDirectories(var1.getParent());
                  Process var4 = new ProcessBuilder(var0.resolve("bin").resolve("mariadb-install-db.exe").toString(), "--datadir=" + var1)
                     .redirectErrorStream(true)
                     .redirectOutput(var3.toFile())
                     .start();
                  if (var4.waitFor() != 0) {
                     throw new IOException("Falha ao preparar o banco de dados. Veja " + var3);
                  }
               }

               servidor = new ProcessBuilder(
                     var0.resolve("bin").resolve("mysqld.exe").toString(),
                     "--defaults-file=" + var1.resolve("my.ini"),
                     "--datadir=" + var1,
                     "--basedir=" + var0,
                     "--port=3307",
                     "--bind-address=127.0.0.1",
                     "--character-set-server=utf8mb4",
                     "--collation-server=utf8mb4_unicode_ci"
                  )
                  .redirectErrorStream(true)
                  .redirectOutput(Redirect.appendTo(var3.toFile()))
                  .start();

               for (int var5 = 0; var5 < 120; var5++) {
                  if (respondendo()) {
                     return;
                  }

                  if (!servidor.isAlive()) {
                     break;
                  }

                  Thread.sleep(250L);
               }

               throw new IOException("O banco de dados não iniciou. Veja o arquivo " + var3);
            }
         }
      }
   }

   private static boolean respondendo() {
      try {
         boolean var1;
         try (Connection var0 = DriverManager.getConnection(
               "jdbc:mysql://127.0.0.1:3307/?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=1000", "root", ""
            )) {
            var1 = true;
         }

         return var1;
      } catch (SQLException var5) {
         return false;
      }
   }

   public static void parar() {
      if (trava != null) {
         try (
            Connection var0 = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3307/?useSSL=false&allowPublicKeyRetrieval=true", "root", "");
            Statement var1 = var0.createStatement();
         ) {
            var1.execute("SHUTDOWN");
         } catch (SQLException var9) {
         }

         try {
            if (servidor != null && !servidor.waitFor(15L, TimeUnit.SECONDS)) {
               servidor.destroy();
            }
         } catch (InterruptedException var4) {
            Thread.currentThread().interrupt();
         }
      }
   }
}
