package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.model.ItemRelatorio;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

public class GraficoBarras extends JComponent {
   private static final int ALT_LINHA = 38;
   private List<ItemRelatorio> itens = new ArrayList<>();
   private boolean porQuantidade;

   public void setItens(List<ItemRelatorio> var1, boolean var2) {
      this.itens = var1;
      this.porQuantidade = var2;
      this.revalidate();
      this.repaint();
   }

   private double valor(ItemRelatorio var1) {
      return this.porQuantidade ? var1.quantidade() : (var1.valor() == null ? 0.0 : var1.valor().doubleValue());
   }

   private String texto(ItemRelatorio var1) {
      return this.porQuantidade
         ? var1.quantidade() + "x  ·  " + UI.dinheiro(var1.valor())
         : UI.dinheiro(var1.valor() == null ? BigDecimal.ZERO : var1.valor()) + "  ·  " + var1.quantidade() + "x";
   }

   @Override
   public Dimension getPreferredSize() {
      return new Dimension(320, Math.max(90, this.itens.size() * 38 + 8));
   }

   @Override
   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = (Graphics2D)var1.create();
      var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
      if (this.itens.isEmpty()) {
         var2.setColor(Theme.SUAVE);
         var2.drawString("Sem dados no período selecionado.", 4, 30);
         var2.dispose();
      } else {
         double var3 = this.itens.stream().mapToDouble(this::valor).max().orElse(1.0);
         if (var3 <= 0.0) {
            var3 = 1.0;
         }

         var2.setFont(Theme.fonte(1, 12.0F));
         FontMetrics var5 = var2.getFontMetrics();
         int var6 = Math.min(150, this.itens.stream().mapToInt(var1x -> var5.stringWidth(var1x.rotulo())).max().orElse(60) + 12);
         int var7 = this.itens.stream().mapToInt(var2x -> var5.stringWidth(this.texto(var2x))).max().orElse(60) + 12;
         int var8 = Math.max(40, this.getWidth() - var6 - var7 - 8);

         for (int var9 = 0; var9 < this.itens.size(); var9++) {
            ItemRelatorio var10 = this.itens.get(var9);
            int var11 = var9 * 38 + 4;
            var2.setColor(Theme.TEXTO);
            var2.setFont(Theme.fonte(1, 12.0F));
            var2.drawString(var10.rotulo(), 0, var11 + 19);
            var2.setColor(new Color(15856372));
            var2.fillRoundRect(var6, var11 + 6, var8, 18, 18, 18);
            int var12 = (int)Math.max(8.0, var8 * this.valor(var10) / var3);
            var2.setPaint(new GradientPaint(var6, 0.0F, Theme.DOURADO, var6 + var12, 0.0F, Theme.DOURADO_ESCURO));
            var2.fillRoundRect(var6, var11 + 6, var12, 18, 18, 18);
            var2.setColor(Theme.SUAVE);
            var2.setFont(Theme.fonte(0, 12.0F));
            var2.drawString(this.texto(var10), var6 + var8 + 10, var11 + 19);
         }

         var2.dispose();
      }
   }
}
