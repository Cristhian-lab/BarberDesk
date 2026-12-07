package br.com.barberdesk.ui.prototipos;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class Tela1_BoxLayoutProtagonista extends JFrame {
   public Tela1_BoxLayoutProtagonista() {
      this.setTitle("Equipe 06 - Protagonista: BoxLayout (Novo Agendamento BarberDesk)");
      this.setSize(450, 520);
      this.setDefaultCloseOperation(3);
      this.setLocationRelativeTo(null);
      JPanel var1 = new JPanel();
      var1.setLayout(new BoxLayout(var1, 1));
      var1.setBorder(new EmptyBorder(20, 25, 20, 25));
      var1.setBackground(new Color(244, 246, 249));
      JLabel var2 = new JLabel("Novo Agendamento - BarberDesk");
      var2.setFont(new Font("SansSerif", 1, 18));
      var2.setForeground(new Color(30, 41, 59));
      var2.setAlignmentX(0.0F);
      JLabel var3 = new JLabel("Nome do Cliente:");
      var3.setFont(new Font("SansSerif", 1, 13));
      var3.setAlignmentX(0.0F);
      JTextField var4 = new JTextField("Joao Silva");
      var4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
      var4.setAlignmentX(0.0F);
      JLabel var5 = new JLabel("Selecione o Barbeiro:");
      var5.setFont(new Font("SansSerif", 1, 13));
      var5.setAlignmentX(0.0F);
      String[] var6 = new String[]{"Henrique (Admin / Barbeiro)", "Kaua (Barbeiro)"};
      JComboBox var7 = new JComboBox<>(var6);
      var7.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
      var7.setAlignmentX(0.0F);
      JLabel var8 = new JLabel("Servico Desejado:");
      var8.setFont(new Font("SansSerif", 1, 13));
      var8.setAlignmentX(0.0F);
      String[] var9 = new String[]{"Corte Masculino (40 min) - R$ 30,00", "Barba (30 min) - R$ 20,00", "Corte + Barba (60 min) - R$ 45,00"};
      JComboBox var10 = new JComboBox<>(var9);
      var10.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
      var10.setAlignmentX(0.0F);
      JLabel var11 = new JLabel("Horario do Atendimento (HH:mm):");
      var11.setFont(new Font("SansSerif", 1, 13));
      var11.setAlignmentX(0.0F);
      JTextField var12 = new JTextField("14:00");
      var12.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
      var12.setAlignmentX(0.0F);
      JCheckBox var13 = new JCheckBox("Marcar agendamento ja como CONFIRMADO");
      var13.setBackground(new Color(244, 246, 249));
      var13.setFont(new Font("SansSerif", 0, 13));
      var13.setSelected(true);
      var13.setAlignmentX(0.0F);
      JPanel var14 = new JPanel();
      var14.setLayout(new BoxLayout(var14, 0));
      var14.setBackground(new Color(244, 246, 249));
      var14.setAlignmentX(0.0F);
      JButton var15 = new JButton("Limpar Campos");
      JButton var16 = new JButton("Salvar Agendamento");
      var16.setBackground(new Color(35, 43, 56));
      var16.setForeground(Color.WHITE);
      var15.addActionListener(var3x -> {
         var4.setText("");
         var12.setText("");
         var13.setSelected(false);
      });
      var16.addActionListener(
         var5x -> JOptionPane.showMessageDialog(
            this,
            "Agendamento salvo com sucesso!\nCliente: "
               + var4.getText()
               + "\nBarbeiro: "
               + var7.getSelectedItem()
               + "\nServico: "
               + var10.getSelectedItem()
               + "\nHorario: "
               + var12.getText(),
            "Confirmacao BarberDesk",
            1
         )
      );
      var14.add(Box.createHorizontalGlue());
      var14.add(var15);
      var14.add(Box.createRigidArea(new Dimension(12, 0)));
      var14.add(var16);
      var1.add(var2);
      var1.add(Box.createVerticalStrut(20));
      var1.add(var3);
      var1.add(Box.createVerticalStrut(5));
      var1.add(var4);
      var1.add(Box.createVerticalStrut(15));
      var1.add(var5);
      var1.add(Box.createVerticalStrut(5));
      var1.add(var7);
      var1.add(Box.createVerticalStrut(15));
      var1.add(var8);
      var1.add(Box.createVerticalStrut(5));
      var1.add(var10);
      var1.add(Box.createVerticalStrut(15));
      var1.add(var11);
      var1.add(Box.createVerticalStrut(5));
      var1.add(var12);
      var1.add(Box.createVerticalStrut(15));
      var1.add(var13);
      var1.add(Box.createVerticalGlue());
      var1.add(var14);
      this.setContentPane(var1);
   }

   public static void main(String[] var0) {
      SwingUtilities.invokeLater(() -> new Tela1_BoxLayoutProtagonista().setVisible(true));
   }
}
