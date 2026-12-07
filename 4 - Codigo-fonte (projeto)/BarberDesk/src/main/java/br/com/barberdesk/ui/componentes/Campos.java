package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.ui.UI;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JFormattedTextField;
import javax.swing.JFormattedTextField.AbstractFormatter;
import javax.swing.text.MaskFormatter;

public final class Campos {
   private static final DateTimeFormatter DATA_ESTRITA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

   private Campos() {
   }

   private static JFormattedTextField mascara(String var0, int var1) {
      try {
         MaskFormatter var2 = new MaskFormatter(var0);
         var2.setPlaceholderCharacter('_');
         JFormattedTextField var3 = new JFormattedTextField((AbstractFormatter)var2);
         var3.setFocusLostBehavior(3);
         var3.setColumns(var1);
         return var3;
      } catch (ParseException var4) {
         throw new IllegalStateException(var4);
      }
   }

   private static boolean vazio(String var0) {
      return var0.chars().noneMatch(Character::isDigit);
   }

   public static JFormattedTextField data(LocalDate var0) {
      JFormattedTextField var1 = mascara("##/##/####", 9);
      var1.putClientProperty("JTextField.placeholderText", "dd/mm/aaaa");
      definirData(var1, var0);
      return var1;
   }

   public static LocalDate lerData(JFormattedTextField var0, String var1) {
      String var2 = var0.getText();
      if (vazio(var2)) {
         return null;
      } else {
         try {
            return LocalDate.parse(var2, DATA_ESTRITA);
         } catch (DateTimeParseException var4) {
            throw new IllegalArgumentException(var1 + ": data inválida (" + var2 + "). Use dd/mm/aaaa.");
         }
      }
   }

   public static void definirData(JFormattedTextField var0, LocalDate var1) {
      var0.setText(var1 == null ? "" : var1.format(UI.DATA));
   }

   public static JFormattedTextField hora(LocalTime var0) {
      JFormattedTextField var1 = mascara("##:##", 5);
      var1.setText(var0 == null ? "" : var0.format(UI.HORA));
      return var1;
   }

   public static LocalTime lerHora(JFormattedTextField var0, String var1) {
      String var2 = var0.getText();
      if (vazio(var2)) {
         return null;
      } else {
         try {
            return LocalTime.parse(var2, UI.HORA);
         } catch (DateTimeParseException var4) {
            throw new IllegalArgumentException(var1 + ": horário inválido (" + var2 + "). Use hh:mm.");
         }
      }
   }

   public static JFormattedTextField telefone(String var0) {
      JFormattedTextField var1 = mascara("(##) #####-####", 15);
      if (var0 != null && !var0.isBlank()) {
         var1.setText(var0);
      }

      return var1;
   }

   public static String lerTelefone(JFormattedTextField var0) {
      String var1 = var0.getText();
      return vazio(var1) ? null : var1;
   }

   public static BigDecimal lerDinheiro(String var0, String var1) {
      String var2 = var0 == null ? "" : var0.replace("R$", "").replace(" ", "").trim();
      if (var2.isEmpty()) {
         throw new IllegalArgumentException("Informe o " + var1.toLowerCase() + ".");
      } else {
         if (var2.contains(",")) {
            var2 = var2.replace(".", "").replace(",", ".");
         }

         try {
            return new BigDecimal(var2).setScale(2, RoundingMode.HALF_UP);
         } catch (NumberFormatException var4) {
            throw new IllegalArgumentException(var1 + " inválido: " + var0);
         }
      }
   }

   public static String textoDinheiro(BigDecimal var0) {
      return var0 == null ? "" : String.format(UI.BR, "%.2f", var0);
   }
}
