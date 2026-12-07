package br.com.barberdesk;

import br.com.barberdesk.config.BancoEmbutido;
import br.com.barberdesk.ui.LoginFrame;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.Logo;
import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;

public class Main {
   public static void main(String[] var0) {
      SwingUtilities.invokeLater(() -> {
         Theme.instalar();
         if (!BancoEmbutido.disponivel()) {
            LoginFrame.abrir();
         } else {
            JWindow var0x = splash();
            new Thread(() -> {
               try {
                  BancoEmbutido.iniciar();
                  SwingUtilities.invokeLater(() -> {
                     var0x.dispose();
                     LoginFrame.abrir();
                  });
               } catch (Exception var2) {
                  SwingUtilities.invokeLater(() -> {
                     var0x.dispose();
                     JOptionPane.showMessageDialog(null, var2.getMessage(), "BarberDesk", 0);
                     System.exit(1);
                  });
               }
            }, "inicia-banco").start();
         }
      });
   }

   private static JWindow splash() {
      JWindow var0 = new JWindow();
      JPanel var1 = new JPanel(new BorderLayout(0, 12));
      var1.setBackground(Theme.SIDEBAR);
      var1.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
      JLabel var2 = new JLabel("BarberDesk", Logo.icone(72), 0);
      var2.setIconTextGap(14);
      var2.setFont(Theme.fonte(1, 26.0F));
      var2.setForeground(Color.WHITE);
      JLabel var3 = new JLabel("Iniciando o banco de dados...", 0);
      var3.setForeground(Theme.SIDEBAR_TEXTO);
      var1.add(var2, "Center");
      var1.add(var3, "South");
      var0.setContentPane(var1);
      var0.setIconImages(Logo.iconesJanela());
      var0.setSize(400, 200);
      var0.setLocationRelativeTo(null);
      var0.setVisible(true);
      return var0;
   }
}
