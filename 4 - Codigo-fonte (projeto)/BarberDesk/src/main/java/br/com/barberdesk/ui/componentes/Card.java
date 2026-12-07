package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.ui.Theme;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class Card extends JPanel {
   public Card(LayoutManager var1) {
      this(var1, 18);
   }

   public Card(LayoutManager var1, int var2) {
      super(var1);
      this.setOpaque(false);
      this.setBorder(new EmptyBorder(var2, var2 + 2, var2, var2 + 2));
   }

   @Override
   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = (Graphics2D)var1.create();
      var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var2.setColor(Theme.CARD);
      var2.fillRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 18, 18);
      var2.setColor(Theme.BORDA);
      var2.drawRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 18, 18);
      var2.dispose();
      super.paintComponent(var1);
   }
}
