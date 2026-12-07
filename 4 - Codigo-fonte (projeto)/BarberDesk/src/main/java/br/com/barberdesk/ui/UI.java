package br.com.barberdesk.ui;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class UI {
   public static final Locale BR = new Locale("pt", "BR");
   public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
   public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

   private UI() {
   }

   public static boolean executar(Component var0, UI.Acao var1) {
      Window var2 = var0 == null ? null : SwingUtilities.getWindowAncestor(var0);
      if (var2 != null) {
         var2.setCursor(Cursor.getPredefinedCursor(3));
      }

      boolean var4;
      try {
         var1.executar();
         return true;
      } catch (Exception var8) {
         erro(var0, var8);
         var4 = false;
      } finally {
         if (var2 != null) {
            var2.setCursor(Cursor.getDefaultCursor());
         }
      }

      return var4;
   }

   public static void erro(Component var0, Throwable var1) {
      if (!(var1 instanceof IllegalArgumentException) && !(var1 instanceof IllegalStateException)) {
         String var4;
         if (var1 instanceof SQLException var3) {
            var4 = switch (var3.getErrorCode()) {
               case 1062 -> "Já existe um registro com estes dados (telefone, e-mail ou nome repetido).";
               case 1451 -> "Este registro está vinculado a agendamentos ou pagamentos e não pode ser excluído.\nDica: use \"Desativar\" para mantê-lo no histórico.";
               case 1452 -> "Registro relacionado não encontrado.";
               case 3819, 4025 -> "Valor inválido para o banco de dados (verifique preço, duração e horários).";
               default -> "Erro no banco de dados:\n" + var3.getMessage();
            };
         } else {
            var4 = "Erro inesperado: " + var1;
            var1.printStackTrace();
         }

         JOptionPane.showMessageDialog(var0, var4, "Erro", 0);
      } else {
         String var2 = var1.getMessage();
         JOptionPane.showMessageDialog(var0, var2, "Atenção", 2);
      }
   }

   public static void info(Component var0, String var1) {
      JOptionPane.showMessageDialog(var0, var1, "BarberDesk", 1);
   }

   public static boolean confirmar(Component var0, String var1) {
      return JOptionPane.showConfirmDialog(var0, var1, "Confirmar", 0, 3) == 0;
   }

   public static String dinheiro(BigDecimal var0) {
      return String.format(BR, "R$ %,.2f", var0 == null ? BigDecimal.ZERO : var0);
   }

   public static String formatar(Object var0) {
      if (var0 == null) {
         return "";
      } else if (var0 instanceof LocalDate var5) {
         return var5.format(DATA);
      } else if (var0 instanceof LocalTime var4) {
         return var4.format(HORA);
      } else if (var0 instanceof LocalDateTime var3) {
         return var3.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
      } else if (var0 instanceof BigDecimal var2) {
         return dinheiro(var2);
      } else if (var0 instanceof Boolean var1) {
         return var1 ? "Ativo" : "Inativo";
      } else {
         return var0.toString();
      }
   }

   public static String iniciais(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String[] var1 = var0.trim().split("\\s+");
         return (var1[0].substring(0, 1) + (var1.length > 1 ? var1[var1.length - 1].substring(0, 1) : "")).toUpperCase();
      } else {
         return "?";
      }
   }

   public interface Acao {
      void executar() throws Exception;
   }
}
