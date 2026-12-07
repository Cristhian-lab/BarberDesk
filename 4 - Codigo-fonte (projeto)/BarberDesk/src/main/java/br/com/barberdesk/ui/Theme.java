package br.com.barberdesk.ui;

import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.model.StatusPagamento;
import br.com.barberdesk.ui.componentes.Icone;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;

public final class Theme {
   public static final Color SIDEBAR = new Color(1316895);
   public static final Color SIDEBAR_HOVER = new Color(1975342);
   public static final Color SIDEBAR_ATIVO = new Color(2501945);
   public static final Color SIDEBAR_TEXTO = new Color(10726585);
   public static final Color DOURADO = new Color(13214812);
   public static final Color DOURADO_CLARO = new Color(16183005);
   public static final Color DOURADO_ESCURO = new Color(10254902);
   public static final Color FUNDO = new Color(16053751);
   public static final Color CARD = Color.WHITE;
   public static final Color BORDA = new Color(15001580);
   public static final Color TEXTO = new Color(1843496);
   public static final Color SUAVE = new Color(7041664);
   public static final Color VERDE = new Color(292951);
   public static final Color VERMELHO = new Color(12131356);

   private Theme() {
   }

   public static void instalar() {
      FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#C9A45C"));
      FlatLightLaf.setup();
      UIManager.put("defaultFont", UIManager.getFont("defaultFont").deriveFont(13.0F));
      UIManager.put("Button.arc", 10);
      UIManager.put("Component.arc", 10);
      UIManager.put("TextComponent.arc", 10);
      UIManager.put("CheckBox.arc", 6);
      UIManager.put("Component.focusWidth", 1);
      UIManager.put("Component.innerFocusWidth", 0);
      UIManager.put("Component.focusColor", DOURADO);
      UIManager.put("Component.focusedBorderColor", DOURADO);
      UIManager.put("ScrollBar.thumbArc", 999);
      UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
      UIManager.put("ScrollBar.width", 10);
      UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
      UIManager.put("Table.rowHeight", 42);
      UIManager.put("Table.showHorizontalLines", true);
      UIManager.put("Table.showVerticalLines", false);
      UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
      UIManager.put("Table.gridColor", new Color(15659251));
      UIManager.put("Table.selectionBackground", DOURADO_CLARO);
      UIManager.put("Table.selectionForeground", TEXTO);
      UIManager.put("Table.selectionInactiveBackground", DOURADO_CLARO);
      UIManager.put("Table.selectionInactiveForeground", TEXTO);
      UIManager.put("TableHeader.height", 40);
      UIManager.put("TableHeader.background", Color.WHITE);
      UIManager.put("TableHeader.foreground", SUAVE);
      UIManager.put("TableHeader.separatorColor", Color.WHITE);
      UIManager.put("TableHeader.bottomSeparatorColor", BORDA);
      UIManager.put("TabbedPane.underlineColor", DOURADO);
      UIManager.put("TabbedPane.tabHeight", 42);
      UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
      UIManager.put("ToolTip.background", SIDEBAR);
      UIManager.put("ToolTip.foreground", Color.WHITE);
      UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
      UIManager.put("Panel.background", FUNDO);
      UIManager.put("OptionPane.background", Color.WHITE);
      UIManager.put("OptionPane.messageArea.background", Color.WHITE);
      FlatLaf.updateUI();
   }

   public static Font fonte(int var0, float var1) {
      return UIManager.getFont("defaultFont").deriveFont(var0, var1);
   }

   public static JButton botao(String var0, Icone.Tipo var1, Theme.Estilo var2) {
      JButton var3 = new JButton(var0);

      Color var4 = switch (var2) {
         case PRIMARIO -> SIDEBAR;
         case PERIGO -> VERMELHO;
         default -> TEXTO;
      };
      if (var1 != null) {
         var3.setIcon(new Icone(var1, 16, var4));
         var3.setIconTextGap(8);
      }

      var3.setFont(fonte(1, 13.0F));
      var3.setMargin(new Insets(8, 14, 8, 16));
      var3.setCursor(Cursor.getPredefinedCursor(12));
      var3.setFocusable(var2 != Theme.Estilo.FANTASMA);

      var3.putClientProperty("FlatLaf.style", switch (var2) {
         case PRIMARIO -> "background:#C9A45C; foreground:#14181F; hoverBackground:#D6B574; pressedBackground:#B38E48; borderWidth:0; focusWidth:0";
         case PERIGO -> "background:#FFFFFF; foreground:#B91C1C; borderColor:#F3C4C4; hoverBackground:#FEF2F2; focusWidth:0";
         case SECUNDARIO -> "background:#FFFFFF; foreground:#1C2128; borderColor:#DADDE3; hoverBackground:#F7F7F8; focusWidth:0";
         case FANTASMA -> "focusWidth:0; toolbar.hoverBackground:#EEF0F3";
      });
      if (var2 == Theme.Estilo.FANTASMA) {
         var3.putClientProperty("JButton.buttonType", "toolBarButton");
      }

      return var3;
   }

   public static JLabel titulo(String var0, float var1) {
      JLabel var2 = new JLabel(var0);
      var2.setFont(fonte(1, var1));
      var2.setForeground(TEXTO);
      return var2;
   }

   public static JLabel suave(String var0) {
      JLabel var1 = new JLabel(var0);
      var1.setForeground(SUAVE);
      return var1;
   }

   public static Color[] coresStatus(Object var0) {
      if (var0 instanceof StatusAgendamento var3) {
         return switch (var3) {
            case PENDENTE -> new Color[]{new Color(11817737), new Color(16708551)};
            case CONFIRMADO -> new Color[]{new Color(1920728), new Color(14412542)};
            case CONCLUIDO -> new Color[]{VERDE, new Color(13761253)};
            case CANCELADO -> new Color[]{VERMELHO, new Color(16704226)};
         };
      } else if (var0 instanceof StatusPagamento var2) {
         return switch (var2) {
            case PENDENTE -> new Color[]{new Color(11817737), new Color(16708551)};
            case APROVADO -> new Color[]{VERDE, new Color(13761253)};
            case CANCELADO -> new Color[]{VERMELHO, new Color(16704226)};
            case ESTORNADO -> new Color[]{new Color(7153881), new Color(15591934)};
         };
      } else if (var0 instanceof Boolean var1) {
         return var1 ? new Color[]{VERDE, new Color(13761253)} : new Color[]{new Color(4937059), new Color(15067115)};
      } else {
         return null;
      }
   }

   public static enum Estilo {
      PRIMARIO,
      SECUNDARIO,
      PERIGO,
      FANTASMA;
   }
}
