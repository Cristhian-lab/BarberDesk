package br.com.barberdesk.ui.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D.Double;
import javax.swing.Icon;

public class Icone implements Icon {
   private final Icone.Tipo tipo;
   private final int tamanho;
   private final Color cor;

   public Icone(Icone.Tipo var1, int var2, Color var3) {
      this.tipo = var1;
      this.tamanho = var2;
      this.cor = var3;
   }

   @Override
   public int getIconWidth() {
      return this.tamanho;
   }

   @Override
   public int getIconHeight() {
      return this.tamanho;
   }

   @Override
   public void paintIcon(Component var1, Graphics var2, int var3, int var4) {
      Graphics2D var5 = (Graphics2D)var2.create();
      var5.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var5.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
      var5.translate(var3, var4);
      var5.scale(this.tamanho / 20.0, this.tamanho / 20.0);
      var5.setColor(this.cor);
      var5.setStroke(new BasicStroke(1.7F, 1, 1));
      this.desenhar(var5);
      var5.dispose();
   }

   private void desenhar(Graphics2D var1) {
      switch (this.tipo) {
         case INICIO:
            var1.draw(caminho(3.0, 9.5, 10.0, 3.5, 17.0, 9.5));
            var1.draw(caminho(5.0, 8.0, 5.0, 17.0, 15.0, 17.0, 15.0, 8.0));
            var1.draw(caminho(8.5, 17.0, 8.5, 12.5, 11.5, 12.5, 11.5, 17.0));
            break;
         case AGENDA:
            var1.draw(rr(3.0, 4.5, 14.0, 12.5, 3.0));
            var1.draw(linha(3.0, 8.5, 17.0, 8.5));
            var1.draw(linha(7.0, 2.5, 7.0, 6.0));
            var1.draw(linha(13.0, 2.5, 13.0, 6.0));
            var1.fill(new Double(6.0, 11.0, 2.0, 2.0));
            var1.fill(new Double(9.0, 11.0, 2.0, 2.0));
            var1.fill(new Double(12.0, 11.0, 2.0, 2.0));
            break;
         case GRADE:
            var1.draw(rr(3.0, 3.0, 14.0, 14.0, 3.0));
            var1.draw(linha(10.0, 3.0, 10.0, 17.0));
            var1.draw(linha(3.0, 8.0, 17.0, 8.0));
            var1.draw(linha(3.0, 12.5, 17.0, 12.5));
            break;
         case CLIENTES:
            var1.draw(new Double(4.0, 3.5, 6.0, 6.0));
            var1.draw(new java.awt.geom.Arc2D.Double(1.5, 11.0, 11.0, 10.0, 0.0, 180.0, 0));
            var1.draw(new java.awt.geom.Arc2D.Double(11.0, 4.0, 5.0, 5.0, -90.0, 270.0, 0));
            var1.draw(new java.awt.geom.Arc2D.Double(12.0, 11.0, 7.0, 9.0, 0.0, 120.0, 0));
            break;
         case TESOURA:
            var1.draw(new Double(2.5, 3.0, 5.0, 5.0));
            var1.draw(new Double(2.5, 12.0, 5.0, 5.0));
            var1.draw(linha(7.0, 7.5, 17.0, 14.5));
            var1.draw(linha(7.0, 12.5, 17.0, 5.5));
            break;
         case BARBEIRO:
            var1.draw(new Double(6.5, 2.5, 7.0, 7.0));
            var1.draw(new java.awt.geom.Arc2D.Double(3.0, 11.5, 14.0, 12.0, 0.0, 180.0, 0));
            break;
         case RELOGIO:
         case HISTORICO:
            var1.draw(new Double(2.5, 2.5, 15.0, 15.0));
            var1.draw(caminho(10.0, 6.0, 10.0, 10.0, 13.0, 12.0));
            break;
         case DINHEIRO:
            var1.draw(rr(2.0, 5.0, 16.0, 10.0, 2.5));
            var1.draw(new Double(7.5, 7.5, 5.0, 5.0));
            var1.draw(linha(5.0, 8.0, 5.0, 12.0));
            var1.draw(linha(15.0, 8.0, 15.0, 12.0));
            break;
         case GRAFICO:
            var1.draw(linha(3.0, 17.0, 17.0, 17.0));
            var1.draw(linha(6.0, 14.0, 6.0, 10.0));
            var1.draw(linha(10.0, 14.0, 10.0, 5.0));
            var1.draw(linha(14.0, 14.0, 14.0, 8.0));
            break;
         case CONFIG:
            var1.draw(new Double(7.0, 7.0, 6.0, 6.0));

            for (int var2 = 0; var2 < 8; var2++) {
               double var3 = (Math.PI / 4) * var2;
               var1.draw(linha(10.0 + Math.cos(var3) * 5.0, 10.0 + Math.sin(var3) * 5.0, 10.0 + Math.cos(var3) * 7.5, 10.0 + Math.sin(var3) * 7.5));
            }
            break;
         case SAIR:
            var1.draw(caminho(9.0, 3.0, 4.0, 3.0, 4.0, 17.0, 9.0, 17.0));
            var1.draw(linha(8.0, 10.0, 17.0, 10.0));
            var1.draw(caminho(14.0, 7.0, 17.0, 10.0, 14.0, 13.0));
            break;
         case BUSCA:
            var1.draw(new Double(3.0, 3.0, 10.0, 10.0));
            var1.draw(linha(11.5, 11.5, 17.0, 17.0));
            break;
         case MAIS:
            var1.draw(linha(10.0, 4.0, 10.0, 16.0));
            var1.draw(linha(4.0, 10.0, 16.0, 10.0));
            break;
         case EDITAR:
            var1.draw(caminho(4.0, 16.0, 4.5, 12.5, 13.0, 4.0, 16.0, 7.0, 7.5, 15.5, 4.0, 16.0));
            var1.draw(linha(11.0, 6.0, 14.0, 9.0));
            break;
         case LIXO:
            var1.draw(linha(3.0, 6.0, 17.0, 6.0));
            var1.draw(caminho(8.0, 6.0, 8.0, 3.5, 12.0, 3.5, 12.0, 6.0));
            var1.draw(caminho(5.0, 6.0, 6.0, 17.0, 14.0, 17.0, 15.0, 6.0));
            break;
         case CHECK:
            var1.draw(caminho(4.0, 10.5, 8.0, 14.5, 16.0, 5.5));
            break;
         case X:
            var1.draw(linha(5.0, 5.0, 15.0, 15.0));
            var1.draw(linha(15.0, 5.0, 5.0, 15.0));
            break;
         case DOWNLOAD:
            var1.draw(linha(10.0, 3.0, 10.0, 13.0));
            var1.draw(caminho(6.0, 9.0, 10.0, 13.0, 14.0, 9.0));
            var1.draw(caminho(3.0, 14.0, 3.0, 17.0, 17.0, 17.0, 17.0, 14.0));
            break;
         case UPLOAD:
            var1.draw(linha(10.0, 13.0, 10.0, 3.0));
            var1.draw(caminho(6.0, 7.0, 10.0, 3.0, 14.0, 7.0));
            var1.draw(caminho(3.0, 14.0, 3.0, 17.0, 17.0, 17.0, 17.0, 14.0));
            break;
         case ESQUERDA:
            var1.draw(caminho(12.5, 4.0, 6.5, 10.0, 12.5, 16.0));
            break;
         case DIREITA:
            var1.draw(caminho(7.5, 4.0, 13.5, 10.0, 7.5, 16.0));
            break;
         case CHAVE:
            var1.draw(new Double(2.5, 7.0, 6.0, 6.0));
            var1.draw(caminho(8.5, 10.0, 17.0, 10.0, 17.0, 13.0));
            var1.draw(linha(14.0, 10.0, 14.0, 12.5));
            break;
         case POSTE:
            this.desenharPoste(var1);
      }
   }

   private void desenharPoste(Graphics2D var1) {
      Shape var2 = rr(6.5, 3.5, 7.0, 13.0, 2.0);
      var1.setColor(Color.WHITE);
      var1.fill(var2);
      Shape var3 = var1.getClip();
      var1.clip(var2);

      for (int var4 = -3; var4 < 6; var4++) {
         var1.setColor(var4 % 2 == 0 ? new Color(12597547) : new Color(2046602));
         java.awt.geom.Path2D.Double var5 = new java.awt.geom.Path2D.Double();
         double var6 = 3.5 + var4 * 3.2;
         var5.moveTo(6.5, var6 + 3.0);
         var5.lineTo(13.5, var6);
         var5.lineTo(13.5, var6 + 1.6);
         var5.lineTo(6.5, var6 + 4.6);
         var5.closePath();
         var1.fill(var5);
      }

      var1.setClip(var3);
      var1.setColor(this.cor);
      var1.fill(rr(5.5, 1.5, 9.0, 2.5, 1.2));
      var1.fill(rr(5.5, 16.0, 9.0, 2.5, 1.2));
   }

   private static Shape rr(double var0, double var2, double var4, double var6, double var8) {
      return new java.awt.geom.RoundRectangle2D.Double(var0, var2, var4, var6, var8 * 2.0, var8 * 2.0);
   }

   private static Shape linha(double var0, double var2, double var4, double var6) {
      return new java.awt.geom.Line2D.Double(var0, var2, var4, var6);
   }

   private static Shape caminho(double... var0) {
      java.awt.geom.Path2D.Double var1 = new java.awt.geom.Path2D.Double();
      var1.moveTo(var0[0], var0[1]);

      for (byte var2 = 2; var2 < var0.length; var2 += 2) {
         var1.lineTo(var0[var2], var0[var2 + 1]);
      }

      return var1;
   }

   public static enum Tipo {
      INICIO,
      AGENDA,
      GRADE,
      CLIENTES,
      TESOURA,
      BARBEIRO,
      RELOGIO,
      DINHEIRO,
      GRAFICO,
      CONFIG,
      SAIR,
      BUSCA,
      MAIS,
      EDITAR,
      LIXO,
      CHECK,
      X,
      DOWNLOAD,
      UPLOAD,
      ESQUERDA,
      DIREITA,
      HISTORICO,
      CHAVE,
      POSTE;
   }
}
