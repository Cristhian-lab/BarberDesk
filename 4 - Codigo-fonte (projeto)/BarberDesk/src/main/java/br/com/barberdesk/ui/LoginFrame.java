package br.com.barberdesk.ui;

import br.com.barberdesk.config.Database;
import br.com.barberdesk.dao.ConfiguracaoDAO;
import br.com.barberdesk.dao.UsuarioDAO;
import br.com.barberdesk.model.Usuario;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {
   private final JTextField login = new JTextField(24);
   private final JPasswordField senha = new JPasswordField(24);
   private final JLabel erro = new JLabel(" ");
   private final JButton entrar = Theme.botao("Entrar", null, Theme.Estilo.PRIMARIO);

   public static void abrir() {
      while (true) {
         try {
            Database.inicializar();
         } catch (Exception var1) {
            if (!LoginFrame.ConexaoDialog.pedir(null, var1.getMessage())) {
               System.exit(0);
            }
            continue;
         }

         new LoginFrame().setVisible(true);
         return;
      }
   }

   public static Image imagemIcone() {
      return Logo.imagem(64);
   }

   public LoginFrame() {
      this.setTitle("BarberDesk - Login");
      this.setIconImages(Logo.iconesJanela());
      this.setDefaultCloseOperation(3);
      this.setSize(960, 600);
      this.setResizable(false);
      this.setLocationRelativeTo(null);
      JPanel var1 = new JPanel(new GridLayout(1, 2));
      var1.add(this.criarMarca());
      var1.add(this.criarFormulario());
      this.setContentPane(var1);
      this.getRootPane().setDefaultButton(this.entrar);
   }

   private JPanel criarMarca() {
      JPanel var1 = new JPanel() {
         @Override
         protected void paintComponent(Graphics var1) {
            Graphics2D var2 = (Graphics2D)var1.create();
            var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var2.setPaint(new GradientPaint(0.0F, 0.0F, new Color(1843756), this.getWidth(), this.getHeight(), new Color(856085)));
            var2.fillRect(0, 0, this.getWidth(), this.getHeight());
            var2.setColor(new Color(201, 164, 92, 18));
            var2.fillOval(-120, this.getHeight() - 260, 380, 380);
            var2.fillOval(this.getWidth() - 180, -140, 320, 320);
            var2.dispose();
         }
      };
      var1.setLayout(new BoxLayout(var1, 1));
      var1.setBorder(new EmptyBorder(0, 56, 0, 40));
      JLabel var2 = new JLabel(Logo.icone(150));
      JLabel var3 = new JLabel("BarberDesk");
      var3.setFont(Theme.fonte(1, 36.0F));
      var3.setForeground(Color.WHITE);
      JLabel var4 = new JLabel("<html>Gestão completa da sua barbearia:<br>agenda, clientes, serviços e caixa em um só lugar.</html>");
      var4.setFont(Theme.fonte(0, 14.0F));
      var4.setForeground(Theme.SIDEBAR_TEXTO);
      JLabel var5 = new JLabel();
      var5.setFont(Theme.fonte(1, 13.0F));
      var5.setForeground(Theme.DOURADO);
      UI.executar(null, () -> var5.setText("✦  " + new ConfiguracaoDAO().carregar().getNomeBarbearia()));

      for (Component var9 : new Component[]{var2, var3, var4, var5}) {
         ((JLabel)var9).setAlignmentX(0.0F);
      }

      var1.add(Box.createVerticalGlue());
      var1.add(var2);
      var1.add(Box.createVerticalStrut(18));
      var1.add(var3);
      var1.add(Box.createVerticalStrut(10));
      var1.add(var4);
      var1.add(Box.createVerticalStrut(26));
      var1.add(var5);
      var1.add(Box.createVerticalGlue());
      return var1;
   }

   private JPanel criarFormulario() {
      JPanel var1 = new JPanel(new BorderLayout());
      var1.setBackground(Color.WHITE);
      JPanel var2 = new JPanel();
      var2.setLayout(new BoxLayout(var2, 1));
      var2.setOpaque(false);
      var2.setBorder(new EmptyBorder(0, 64, 0, 64));
      JLabel var3 = Theme.titulo("Bem-vindo de volta", 26.0F);
      JLabel var4 = Theme.suave("Faça login para continuar");
      this.login.putClientProperty("JTextField.placeholderText", "E-mail ou telefone");
      this.login.putClientProperty("JTextField.leadingIcon", new Icone(Icone.Tipo.BARBEIRO, 16, Theme.SUAVE));
      this.senha.putClientProperty("JTextField.placeholderText", "Senha");
      this.senha.putClientProperty("JTextField.leadingIcon", new Icone(Icone.Tipo.CHAVE, 16, Theme.SUAVE));
      this.senha.putClientProperty("JPasswordField.showRevealButton", true);

      for (JTextField var8 : new JTextField[]{this.login, this.senha}) {
         var8.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
         var8.setPreferredSize(new Dimension(300, 42));
         var8.setFont(Theme.fonte(0, 14.0F));
      }

      this.entrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
      this.entrar.setFont(Theme.fonte(1, 14.0F));
      this.entrar.addActionListener(var1x -> this.autenticar());
      JButton var11 = Theme.botao("Esqueceu a senha?", null, Theme.Estilo.FANTASMA);
      var11.setForeground(Theme.DOURADO_ESCURO);
      var11.addActionListener(
         var1x -> UI.info(this, "Por segurança, a senha só pode ser redefinida pelo administrador\nem Configurações › Usuários › Redefinir senha.")
      );
      this.erro.setForeground(Theme.VERMELHO);
      this.erro.setFont(Theme.fonte(1, 12.0F));
      JLabel var12 = Theme.suave("<html>Primeiro acesso: henrique@barbearia.com  ·  senha 123456</html>");
      var12.setFont(Theme.fonte(0, 11.5F));

      for (Component var10 : new Component[]{var3, var4, this.login, this.senha, this.erro, this.entrar, var11, var12}) {
         ((JComponent)var10).setAlignmentX(0.0F);
      }

      var2.add(Box.createVerticalGlue());
      var2.add(var3);
      var2.add(Box.createVerticalStrut(6));
      var2.add(var4);
      var2.add(Box.createVerticalStrut(30));
      var2.add(this.login);
      var2.add(Box.createVerticalStrut(12));
      var2.add(this.senha);
      var2.add(Box.createVerticalStrut(8));
      var2.add(this.erro);
      var2.add(Box.createVerticalStrut(8));
      var2.add(this.entrar);
      var2.add(Box.createVerticalStrut(8));
      var2.add(var11);
      var2.add(Box.createVerticalGlue());
      var2.add(var12);
      var2.add(Box.createVerticalStrut(22));
      var1.add(var2, "Center");
      return var1;
   }

   private void autenticar() {
      if (!this.login.getText().isBlank() && this.senha.getPassword().length != 0) {
         UI.executar(this, () -> {
            Usuario var1 = new UsuarioDAO().autenticar(this.login.getText(), new String(this.senha.getPassword()));
            if (var1 == null) {
               this.erro.setText("Usuário ou senha inválidos.");
               this.senha.setText("");
               this.senha.requestFocusInWindow();
            } else {
               this.dispose();
               new MainFrame(var1).setVisible(true);
            }
         });
      } else {
         this.erro.setText("Informe o e-mail (ou telefone) e a senha.");
      }
   }

   public static final class ConexaoDialog {
      private ConexaoDialog() {
      }

      public static boolean pedir(Component var0, String var1) {
         Formulario var2 = new Formulario(
            var0,
            "Conexão com o MySQL",
            "<html><body style='width:420px'>Não foi possível conectar ao banco de dados.<br>Verifique se o MySQL (XAMPP/WAMP) está ligado."
               + (var1 == null ? "" : "<br><font color='#B91C1C'>" + var1.replace("<", "&lt;") + "</font>")
               + "</html>"
         );
         JTextField var3 = var2.texto("Servidor", Database.get("db.host"));
         JTextField var4 = var2.texto("Porta", Database.get("db.port"));
         JTextField var5 = var2.texto("Nome do banco", Database.get("db.name"));
         JTextField var6 = var2.texto("Usuário", Database.get("db.user"));
         JPasswordField var7 = var2.senha("Senha");
         var7.setText(Database.get("db.password"));
         var2.textoBotaoSalvar("Conectar");
         return var2.exibir(() -> {
            Database.configurar(var3.getText(), var4.getText(), var5.getText(), var6.getText(), new String(var7.getPassword()));
            Database.inicializar();
         });
      }
   }
}
