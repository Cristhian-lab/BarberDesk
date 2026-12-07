package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.ui.UI;
import java.awt.Component;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class Csv {
   private Csv() {
   }

   public static void exportar(Component var0, JTable var1, String var2) {
      ArrayList var3 = new ArrayList();
      ArrayList var4 = new ArrayList();

      for (int var5 = 0; var5 < var1.getColumnCount(); var5++) {
         var4.add(var1.getColumnName(var5));
      }

      var3.add(var4);

      for (int var8 = 0; var8 < var1.getRowCount(); var8++) {
         ArrayList var6 = new ArrayList();

         for (int var7 = 0; var7 < var1.getColumnCount(); var7++) {
            var6.add(var1.getValueAt(var8, var7));
         }

         var3.add(var6);
      }

      salvar(var0, var3, var2);
   }

   public static void salvar(Component var0, List<List<Object>> var1, String var2) {
      JFileChooser var3 = new JFileChooser();
      var3.setDialogTitle("Exportar para CSV");
      var3.setFileFilter(new FileNameExtensionFilter("Planilha CSV (*.csv)", "csv"));
      var3.setSelectedFile(new File(var2 + "_" + LocalDate.now() + ".csv"));
      if (var3.showSaveDialog(var0) == 0) {
         File var4 = var3.getSelectedFile();
         if (!var4.getName().toLowerCase().endsWith(".csv")) {
            var4 = new File(var4.getPath() + ".csv");
         }

         File var5 = var4;
         UI.executar(var0, () -> {
            escrever(var5, var1);
            UI.info(var0, "Arquivo exportado com sucesso:\n" + var5.getAbsolutePath());
         });
      }
   }

   private static void escrever(File var0, List<List<Object>> var1) throws IOException {
      try (BufferedWriter var2 = Files.newBufferedWriter(var0.toPath(), StandardCharsets.UTF_8)) {
         var2.write(65279);

         for (List var4 : var1) {
            StringBuilder var5 = new StringBuilder();

            for (int var6 = 0; var6 < var4.size(); var6++) {
               if (var6 > 0) {
                  var5.append(';');
               }

               var5.append(escapar(UI.formatar(var4.get(var6))));
            }

            var2.write(var5.append("\r\n").toString());
         }
      }
   }

   private static String escapar(String var0) {
      return !var0.contains(";") && !var0.contains("\"") && !var0.contains("\n") ? var0 : "\"" + var0.replace("\"", "\"\"") + "\"";
   }
}
