package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Dialog.ModalityType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class Formulario extends JDialog {
   private final JPanel corpo = new JPanel();
   private final JButton btnSalvar;
   private UI.Acao aoSalvar;
   private boolean salvo;

   /** Janela dona do formulário; aceita null (ex.: tela de conexão aberta antes do login). */
   private static java.awt.Window janelaDe(Component c) {
      if (c == null) {
         return null;
      }
      return c instanceof java.awt.Window ? (java.awt.Window)c : SwingUtilities.getWindowAncestor(c);
   }

   public Formulario(Component var1, String var2, String var3) {
      super(janelaDe(var1), var2, ModalityType.APPLICATION_MODAL);
      this.setIconImages(br.com.barberdesk.ui.Logo.iconesJanela());
      JPanel var4 = new JPanel(new BorderLayout());
      var4.setBackground(Color.WHITE);
      JPanel var5 = new JPanel();
      var5.setLayout(new BoxLayout(var5, 1));
      var5.setOpaque(false);
      var5.setBorder(new EmptyBorder(22, 26, 10, 26));
      var5.add(Theme.titulo(var2, 19.0F));
      if (var3 != null) {
         var5.add(Box.createVerticalStrut(4));
         var5.add(Theme.suave(var3));
      }

      this.corpo.setLayout(new BoxLayout(this.corpo, 1));
      this.corpo.setOpaque(false);
      this.corpo.setBorder(new EmptyBorder(8, 26, 8, 26));
      JPanel var6 = new JPanel(new FlowLayout(2, 10, 0));
      var6.setOpaque(false);
      var6.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDA), new EmptyBorder(14, 20, 14, 20)));
      JButton var7 = Theme.botao("Cancelar", null, Theme.Estilo.SECUNDARIO);
      this.btnSalvar = Theme.botao("Salvar", Icone.Tipo.CHECK, Theme.Estilo.PRIMARIO);
      var7.addActionListener(var1x -> this.dispose());
      this.btnSalvar.addActionListener(var1x -> this.salvar());
      var6.add(var7);
      var6.add(this.btnSalvar);
      var4.add(var5, "North");
      var4.add(this.corpo, "Center");
      var4.add(var6, "South");
      this.setContentPane(var4);
      this.getRootPane().setDefaultButton(this.btnSalvar);
      this.getRootPane().registerKeyboardAction(var1x -> this.dispose(), KeyStroke.getKeyStroke(27, 0), 2);
   }

   public void textoBotaoSalvar(String var1) {
      this.btnSalvar.setText(var1);
   }

   public <C extends JComponent> C campo(String var1, C var2) {
      JLabel var3 = new JLabel(var1);
      var3.setFont(Theme.fonte(1, 12.0F));
      var3.setForeground(Theme.TEXTO);
      var3.setAlignmentX(0.0F);
      this.corpo.add(var3);
      this.corpo.add(Box.createVerticalStrut(6));
      var2.setAlignmentX(0.0F);
      if (!(var2 instanceof JScrollPane)) {
         var2.setMaximumSize(new Dimension(Integer.MAX_VALUE, var2.getPreferredSize().height));
      }

      this.corpo.add(var2);
      this.corpo.add(Box.createVerticalStrut(14));
      return (C)var2;
   }

   public void dupla(String var1, JComponent var2, String var3, JComponent var4) {
      JPanel var5 = new JPanel();
      var5.setLayout(new BoxLayout(var5, 0));
      var5.setOpaque(false);
      var5.setAlignmentX(0.0F);
      var5.add(this.coluna(var1, var2));
      var5.add(Box.createHorizontalStrut(14));
      var5.add(this.coluna(var3, var4));
      this.corpo.add(var5);
      this.corpo.add(Box.createVerticalStrut(14));
   }

   private JPanel coluna(String var1, JComponent var2) {
      JPanel var3 = new JPanel();
      var3.setLayout(new BoxLayout(var3, 1));
      var3.setOpaque(false);
      JLabel var4 = new JLabel(var1);
      var4.setFont(Theme.fonte(1, 12.0F));
      var4.setAlignmentX(0.0F);
      var2.setAlignmentX(0.0F);
      var2.setMaximumSize(new Dimension(Integer.MAX_VALUE, var2.getPreferredSize().height));
      var3.add(var4);
      var3.add(Box.createVerticalStrut(6));
      var3.add(var2);
      return var3;
   }

   public void adicionar(JComponent var1) {
      var1.setAlignmentX(0.0F);
      this.corpo.add(var1);
      this.corpo.add(Box.createVerticalStrut(14));
   }

   public JTextField texto(String var1, String var2) {
      JTextField var3 = new JTextField(var2 == null ? "" : var2, 26);
      return this.campo(var1, var3);
   }

   public JPasswordField senha(String var1) {
      JPasswordField var2 = new JPasswordField(26);
      var2.putClientProperty("JPasswordField.showRevealButton", true);
      return this.campo(var1, var2);
   }

   public JTextArea area(String var1, String var2) {
      JTextArea var3 = new JTextArea(var2 == null ? "" : var2, 3, 26);
      var3.setLineWrap(true);
      var3.setWrapStyleWord(true);
      JScrollPane var4 = new JScrollPane(var3);
      var4.setBorder(BorderFactory.createLineBorder(Theme.BORDA));
      var4.setPreferredSize(new Dimension(300, 74));
      var4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
      this.campo(var1, var4);
      return var3;
   }

   public JFormattedTextField data(String var1, LocalDate var2) {
      return this.campo(var1, Campos.data(var2));
   }

   public JFormattedTextField hora(String var1, LocalTime var2) {
      return this.campo(var1, Campos.hora(var2));
   }

   public JFormattedTextField telefone(String var1, String var2) {
      return this.campo(var1, Campos.telefone(var2));
   }

   public JCheckBox check(String var1, boolean var2) {
      JCheckBox var3 = new JCheckBox(var1, var2);
      var3.setOpaque(false);
      this.adicionar(var3);
      return var3;
   }

   public <T> JComboBox<T> combo(String var1, List<T> var2, T var3) {
      JComboBox var4 = new JComboBox(new Vector(var2));
      if (var3 != null) {
         var4.setSelectedItem(var3);
      }

      return this.campo(var1, var4);
   }

   public boolean exibir(UI.Acao var1) {
      this.aoSalvar = var1;
      this.pack();
      this.setSize(Math.max(this.getWidth(), 460), this.getHeight());
      this.setResizable(false);
      this.setLocationRelativeTo(this.getOwner());
      this.setVisible(true);
      return this.salvo;
   }

   private void salvar() {
      if (UI.executar(this, this.aoSalvar)) {
         this.salvo = true;
         this.dispose();
      }
   }
}
