package br.com.barberdesk.ui;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Logotipo oficial do BarberDesk (poste de barbearia).
 * A imagem fica em src/main/resources/br/com/barberdesk/img/logo.png
 * e é usada na janela de abertura, no login, no menu lateral e no ícone das janelas.
 */
public final class Logo {
   private static BufferedImage original;

   private Logo() {
   }

   public static synchronized BufferedImage imagem() {
      if (original == null) {
         try (InputStream in = Logo.class.getResourceAsStream("/br/com/barberdesk/img/logo.png")) {
            original = in == null ? null : ImageIO.read(in);
         } catch (Exception e) {
            original = null;
         }

         if (original == null) {
            original = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
         }
      }

      return original;
   }

   /** Logo redimensionada (quadrada) com boa qualidade. */
   public static BufferedImage imagem(int tamanho) {
      BufferedImage destino = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = destino.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.drawImage(imagem(), 0, 0, tamanho, tamanho, null);
      g.dispose();
      return destino;
   }

   public static ImageIcon icone(int tamanho) {
      return new ImageIcon(imagem(tamanho));
   }

   /** Ícones da janela (barra de título e barra de tarefas) em vários tamanhos. */
   public static List<Image> iconesJanela() {
      List<Image> lista = new ArrayList<>();
      for (int t : new int[]{16, 20, 24, 32, 40, 48, 64, 128, 256}) {
         lista.add(imagem(t));
      }
      return lista;
   }
}
