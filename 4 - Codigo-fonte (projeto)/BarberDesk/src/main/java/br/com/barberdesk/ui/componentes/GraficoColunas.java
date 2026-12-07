package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.model.ItemRelatorio;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.ToolTipManager;

/** Gráfico de colunas para a evolução do faturamento no período (por dia ou por mês). */
public class GraficoColunas extends JComponent {
   private static final int ESQ = 74, BASE = 26, TOPO = 12;
   private List<ItemRelatorio> itens = new ArrayList<>();
   private double media;

   public GraficoColunas() {
      ToolTipManager.sharedInstance().registerComponent(this);
   }

   public void setItens(List<ItemRelatorio> l) {
      this.itens = l;
      this.media = l.isEmpty() ? 0 : l.stream().mapToDouble(GraficoColunas::v).sum() / l.size();
      revalidate();
      repaint();
   }

   private static double v(ItemRelatorio it) {
      return it.valor() == null ? 0 : it.valor().doubleValue();
   }

   private double maximo() {
      double m = itens.stream().mapToDouble(GraficoColunas::v).max().orElse(1);
      if (m <= 0) return 1;
      double p = Math.pow(10, Math.floor(Math.log10(m)));
      for (double f : new double[]{1, 2, 2.5, 5, 10}) {
         if (f * p >= m) return f * p;
      }
      return m;
   }

   private int indiceEm(int x) {
      if (itens.isEmpty()) return -1;
      double larg = (getWidth() - ESQ - 6.0) / itens.size();
      int i = (int) ((x - ESQ) / larg);
      return x < ESQ || i < 0 || i >= itens.size() ? -1 : i;
   }

   @Override
   public String getToolTipText(MouseEvent e) {
      int i = indiceEm(e.getX());
      if (i < 0) return null;
      ItemRelatorio it = itens.get(i);
      return it.rotulo() + ": " + UI.dinheiro(it.valor() == null ? BigDecimal.ZERO : it.valor()) + " · " + it.quantidade() + " pagamento(s)";
   }

   @Override
   public Dimension getPreferredSize() {
      return new Dimension(600, 220);
   }

   @Override
   protected void paintComponent(Graphics g0) {
      Graphics2D g = (Graphics2D) g0.create();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
      if (itens.isEmpty()) {
         g.setColor(Theme.SUAVE);
         g.drawString("Sem pagamentos aprovados no período selecionado.", 4, 30);
         g.dispose();
         return;
      }
      int w = getWidth(), h = getHeight();
      int areaH = h - BASE - TOPO;
      double max = maximo();
      g.setFont(Theme.fonte(0, 11f));
      FontMetrics fm = g.getFontMetrics();
      // grade horizontal
      for (int k = 0; k <= 4; k++) {
         int y = TOPO + areaH - (int) (areaH * k / 4.0);
         g.setColor(new Color(0xEEF0F3));
         g.drawLine(ESQ, y, w - 6, y);
         String r = UI.dinheiro(BigDecimal.valueOf(max * k / 4.0));
         g.setColor(Theme.SUAVE);
         g.drawString(r, ESQ - 8 - fm.stringWidth(r), y + 4);
      }
      double larg = (w - ESQ - 6.0) / itens.size();
      int barra = (int) Math.max(3, Math.min(42, larg * 0.62));
      int passoRotulo = Math.max(1, (int) Math.ceil(fm.stringWidth("00/00") * 1.6 / larg));
      for (int i = 0; i < itens.size(); i++) {
         ItemRelatorio it = itens.get(i);
         int bh = (int) Math.round(areaH * v(it) / max);
         int x = (int) (ESQ + i * larg + (larg - barra) / 2);
         int y = TOPO + areaH - bh;
         if (bh > 0) {
            g.setPaint(new GradientPaint(0, y, Theme.DOURADO, 0, TOPO + areaH, Theme.DOURADO_ESCURO));
            g.fillRoundRect(x, y, barra, bh + 4, 6, 6);
         }
         if (i % passoRotulo == 0) {
            g.setColor(Theme.SUAVE);
            String r = it.rotulo();
            g.drawString(r, (int) (ESQ + i * larg + larg / 2 - fm.stringWidth(r) / 2.0), h - 6);
         }
      }
      // fundo das barras sobre o eixo
      g.setColor(Theme.CARD);
      g.fillRect(ESQ, TOPO + areaH + 1, w - ESQ, 4);
      g.setColor(Theme.BORDA);
      g.drawLine(ESQ, TOPO + areaH, w - 6, TOPO + areaH);
      // linha da média
      if (media > 0) {
         int ym = TOPO + areaH - (int) Math.round(areaH * media / max);
         g.setColor(Theme.SIDEBAR);
         g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{5f, 4f}, 0f));
         g.drawLine(ESQ, ym, w - 6, ym);
         String t = "média " + UI.dinheiro(BigDecimal.valueOf(media));
         g.setFont(Theme.fonte(1, 11f));
         int tw = g.getFontMetrics().stringWidth(t);
         g.setColor(new Color(255, 255, 255, 220));
         g.fillRoundRect(w - 10 - tw - 8, ym - 16, tw + 8, 15, 6, 6);
         g.setColor(Theme.SIDEBAR);
         g.drawString(t, w - 10 - tw - 4, ym - 5);
      }
      g.dispose();
   }
}
