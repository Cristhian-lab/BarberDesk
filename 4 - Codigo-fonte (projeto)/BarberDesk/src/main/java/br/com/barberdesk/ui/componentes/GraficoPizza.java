package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.model.ItemRelatorio;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.ToolTipManager;

/**
 * Gráfico de pizza (rosca) com legenda e percentual de cada fatia.
 * Passe o mouse sobre uma fatia para destacá-la.
 */
public class GraficoPizza extends JComponent {
   public static final Color[] PALETA = {
      new Color(0xC9A45C), // dourado (marca)
      new Color(0x1F2937), // grafite
      new Color(0x2E7D6B), // verde
      new Color(0x3B6EA8), // azul
      new Color(0xB4553A), // terracota
      new Color(0x7A5AA6), // roxo
      new Color(0x9AA3AF)  // cinza (outros)
   };
   private static final int MAX_FATIAS = 6;

   private List<ItemRelatorio> itens = new ArrayList<>();
   private boolean porQuantidade;
   private int destaque = -1;
   private double total;

   public GraficoPizza() {
      ToolTipManager.sharedInstance().registerComponent(this);
      MouseAdapter mouse = new MouseAdapter() {
         @Override
         public void mouseMoved(MouseEvent e) {
            int i = fatiaEm(e.getX(), e.getY());
            if (i != destaque) {
               destaque = i;
               repaint();
            }
         }

         @Override
         public void mouseExited(MouseEvent e) {
            destaque = -1;
            repaint();
         }
      };
      addMouseListener(mouse);
      addMouseMotionListener(mouse);
   }

   /** @param porQuantidade true = fatias pela quantidade; false = pelo valor em R$. */
   public void setItens(List<ItemRelatorio> lista, boolean porQuantidade) {
      this.porQuantidade = porQuantidade;
      List<ItemRelatorio> l = new ArrayList<>();
      for (ItemRelatorio it : lista) {
         if (valor(it) > 0) l.add(it);
      }
      if (l.size() > MAX_FATIAS) {
         long q = 0;
         BigDecimal v = BigDecimal.ZERO;
         for (ItemRelatorio it : l.subList(MAX_FATIAS - 1, l.size())) {
            q += it.quantidade();
            v = v.add(it.valor() == null ? BigDecimal.ZERO : it.valor());
         }
         l = new ArrayList<>(l.subList(0, MAX_FATIAS - 1));
         l.add(new ItemRelatorio("Outros", q, v));
      }
      this.itens = l;
      this.total = l.stream().mapToDouble(this::valor).sum();
      this.destaque = -1;
      revalidate();
      repaint();
   }

   private double valor(ItemRelatorio it) {
      return porQuantidade ? it.quantidade() : (it.valor() == null ? 0 : it.valor().doubleValue());
   }

   private String textoValor(ItemRelatorio it) {
      return porQuantidade ? it.quantidade() + "x" : UI.dinheiro(it.valor() == null ? BigDecimal.ZERO : it.valor());
   }

   private String textoTotal() {
      return porQuantidade ? String.valueOf((long) total) : UI.dinheiro(BigDecimal.valueOf(total));
   }

   private int diametro() {
      return Math.max(80, Math.min(getHeight() - 16, Math.min(190, getWidth() / 2 - 10)));
   }

   private int fatiaEm(int x, int y) {
      if (itens.isEmpty() || total <= 0) return -1;
      int d = diametro();
      double cx = 8 + d / 2.0, cy = getHeight() / 2.0;
      double dx = x - cx, dy = y - cy, dist = Math.hypot(dx, dy);
      if (dist > d / 2.0 || dist < d * 0.29) {
         // fora da rosca: verifica a legenda
         if (x >= d + 28 && y >= topoLegenda()) {
            int i = (y - topoLegenda()) / 24;
            if (i < itens.size()) return i;
         }
         return -1;
      }
      double ang = Math.toDegrees(Math.atan2(-dy, dx));
      double desdeTopo = (90 - ang + 360) % 360; // sentido horário a partir do topo
      double acum = 0;
      for (int i = 0; i < itens.size(); i++) {
         acum += valor(itens.get(i)) / total * 360;
         if (desdeTopo <= acum) return i;
      }
      return itens.size() - 1;
   }

   private int topoLegenda() {
      return Math.max(4, getHeight() / 2 - itens.size() * 24 / 2);
   }

   @Override
   public String getToolTipText(MouseEvent e) {
      int i = fatiaEm(e.getX(), e.getY());
      if (i < 0) return null;
      ItemRelatorio it = itens.get(i);
      return String.format(UI.BR, "%s: %s (%.1f%%) · %dx", it.rotulo(),
         UI.dinheiro(it.valor() == null ? BigDecimal.ZERO : it.valor()), valor(it) / total * 100, it.quantidade());
   }

   @Override
   public Dimension getPreferredSize() {
      return new Dimension(380, 210);
   }

   @Override
   protected void paintComponent(Graphics g0) {
      Graphics2D g = (Graphics2D) g0.create();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
      if (itens.isEmpty() || total <= 0) {
         g.setColor(Theme.SUAVE);
         g.drawString("Sem dados no período selecionado.", 4, 30);
         g.dispose();
         return;
      }
      int d = diametro();
      int x = 8, y = (getHeight() - d) / 2;
      double inicio = 90;
      for (int i = 0; i < itens.size(); i++) {
         double ext = valor(itens.get(i)) / total * 360;
         Color c = cor(i);
         int off = i == destaque ? 5 : 0;
         double meio = Math.toRadians(inicio - ext / 2);
         int ox = (int) Math.round(Math.cos(meio) * off), oy = (int) Math.round(-Math.sin(meio) * off);
         g.setColor(destaque >= 0 && i != destaque ? atenuar(c) : c);
         g.fill(new Arc2D.Double(x + ox, y + oy, d, d, inicio, -ext, Arc2D.PIE));
         inicio -= ext;
      }
      // separadores brancos entre as fatias
      if (itens.size() > 1) {
         g.setColor(Theme.CARD);
         g.setStroke(new BasicStroke(2f));
         inicio = 90;
         for (ItemRelatorio it : itens) {
            double r = Math.toRadians(inicio);
            g.drawLine(x + d / 2, y + d / 2, (int) (x + d / 2 + Math.cos(r) * d / 2), (int) (y + d / 2 - Math.sin(r) * d / 2));
            inicio -= valor(it) / total * 360;
         }
      }
      // furo da rosca + total no centro
      double furo = d * 0.58;
      g.setColor(Theme.CARD);
      g.fill(new Ellipse2D.Double(x + (d - furo) / 2, y + (d - furo) / 2, furo, furo));
      String centro1, centro2;
      if (destaque >= 0) {
         centro1 = String.format(UI.BR, "%.0f%%", valor(itens.get(destaque)) / total * 100);
         centro2 = cortar(itens.get(destaque).rotulo(), g.getFontMetrics(Theme.fonte(0, 11f)), (int) furo - 10);
      } else {
         centro1 = textoTotal();
         centro2 = "total";
      }
      g.setFont(Theme.fonte(1, porQuantidade || destaque >= 0 ? 17f : 13f));
      FontMetrics fm = g.getFontMetrics();
      g.setColor(Theme.TEXTO);
      g.drawString(centro1, x + d / 2 - fm.stringWidth(centro1) / 2, y + d / 2 + 2);
      g.setFont(Theme.fonte(0, 11f));
      fm = g.getFontMetrics();
      g.setColor(Theme.SUAVE);
      g.drawString(centro2, x + d / 2 - fm.stringWidth(centro2) / 2, y + d / 2 + 18);

      // legenda
      int lx = x + d + 20, ly = topoLegenda();
      int larg = getWidth() - lx - 4;
      for (int i = 0; i < itens.size(); i++) {
         ItemRelatorio it = itens.get(i);
         int yy = ly + i * 24;
         g.setColor(cor(i));
         g.fillRoundRect(lx, yy + 4, 12, 12, 4, 4);
         String pct = String.format(UI.BR, "%.0f%%", valor(it) / total * 100);
         g.setFont(Theme.fonte(1, 12f));
         fm = g.getFontMetrics();
         int wPct = fm.stringWidth(pct);
         g.setColor(Theme.TEXTO);
         g.drawString(pct, lx + larg - wPct, yy + 15);
         g.setFont(Theme.fonte(i == destaque ? 1 : 0, 12f));
         fm = g.getFontMetrics();
         String val = "  " + textoValor(it);
         int wVal = fm.stringWidth(val);
         int espacoRot = larg - wPct - 18 - wVal - 8;
         if (espacoRot < 50) {
            val = "";
            espacoRot = larg - wPct - 26;
         }
         String rot = cortar(it.rotulo(), fm, espacoRot);
         g.setColor(Theme.TEXTO);
         g.drawString(rot, lx + 18, yy + 15);
         g.setColor(Theme.SUAVE);
         g.drawString(val, lx + 18 + fm.stringWidth(rot), yy + 15);
      }
      g.dispose();
   }

   private static Color cor(int i) {
      return PALETA[i % PALETA.length];
   }

   private static Color atenuar(Color c) {
      return new Color(c.getRed(), c.getGreen(), c.getBlue(), 90);
   }

   private static String cortar(String s, FontMetrics fm, int max) {
      if (s == null || max <= 0) return "";
      if (fm.stringWidth(s) <= max) return s;
      while (s.length() > 1 && fm.stringWidth(s + "…") > max) s = s.substring(0, s.length() - 1);
      return s + "…";
   }
}
