package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Tabela extends JTable {
   public Tabela(String... var1) {
      super(new DefaultTableModel(var1, 0) {
         @Override
         public boolean isCellEditable(int var1, int var2) {
            return false;
         }

         @Override
         public Class<?> getColumnClass(int var1) {
            for (int var2 = 0; var2 < this.getRowCount(); var2++) {
               Object var3 = this.getValueAt(var2, var1);
               if (var3 != null) {
                  return var3.getClass();
               }
            }

            return Object.class;
         }
      });
      this.setAutoCreateRowSorter(true);
      this.setFillsViewportHeight(true);
      this.getTableHeader().setReorderingAllowed(false);
      this.getTableHeader().setFont(Theme.fonte(1, 12.0F));
      Tabela.Renderer var2 = new Tabela.Renderer();
      this.setDefaultRenderer(Object.class, var2);
      this.setDefaultRenderer(Number.class, var2);
      this.setDefaultRenderer(Boolean.class, var2);
   }

   public DefaultTableModel modelo() {
      return (DefaultTableModel)this.getModel();
   }

   public int linhaSelecionada() {
      int var1 = this.getSelectedRow();
      return var1 < 0 ? -1 : this.convertRowIndexToModel(var1);
   }

   public JScrollPane comRolagem() {
      JScrollPane var1 = new JScrollPane(this);
      var1.getViewport().setBackground(Color.WHITE);
      var1.setBorder(null);
      return var1;
   }

   private static class Renderer extends DefaultTableCellRenderer {
      private Color[] selo;

      Renderer() {
         this.setBorder(new EmptyBorder(0, 12, 0, 12));
      }

      @Override
      public Component getTableCellRendererComponent(JTable var1, Object var2, boolean var3, boolean var4, int var5, int var6) {
         super.getTableCellRendererComponent(var1, UI.formatar(var2), var3, false, var5, var6);
         this.setHorizontalAlignment(2);
         this.setBorder(new EmptyBorder(0, 12, 0, 12));
         this.selo = Theme.coresStatus(var2);
         this.setForeground(Theme.TEXTO);
         this.setFont(var1.getFont());
         this.setToolTipText(var2 instanceof String var7 && var7.length() > 30 ? var7 : null);
         return this;
      }

      @Override
      protected void paintComponent(Graphics var1) {
         if (this.selo == null) {
            super.paintComponent(var1);
         } else {
            Graphics2D var2 = (Graphics2D)var1.create();
            var2.setColor(this.getBackground());
            var2.fillRect(0, 0, this.getWidth(), this.getHeight());
            var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            var2.setFont(Theme.fonte(1, 11.5F));
            FontMetrics var3 = var2.getFontMetrics();
            int var4 = var3.stringWidth(this.getText()) + 22;
            byte var5 = 22;
            int var6 = (this.getHeight() - var5) / 2;
            var2.setColor(this.selo[1]);
            var2.fillRoundRect(12, var6, var4, var5, var5, var5);
            var2.setColor(this.selo[0]);
            var2.fillOval(20, var6 + var5 / 2 - 3, 6, 6);
            var2.drawString(this.getText(), 30, var6 + (var5 + var3.getAscent() - var3.getDescent()) / 2);
            var2.dispose();
         }
      }
   }
}
