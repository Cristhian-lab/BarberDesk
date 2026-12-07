package br.com.barberdesk.ui.prototipos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

public class Tela2_BoxLayoutCombinado extends JFrame {
   public Tela2_BoxLayoutCombinado() {
      this.setTitle("Equipe 06 - BoxLayout Combinado com BorderLayout e GridLayout (BarberDesk)");
      this.setSize(950, 560);
      this.setDefaultCloseOperation(3);
      this.setLocationRelativeTo(null);
      JPanel var1 = new JPanel(new BorderLayout(0, 0));
      JPanel var2 = new JPanel();
      var2.setLayout(new BoxLayout(var2, 1));
      var2.setBackground(new Color(35, 43, 56));
      var2.setPreferredSize(new Dimension(210, 560));
      var2.setBorder(new EmptyBorder(20, 15, 20, 15));
      JLabel var3 = new JLabel("BarberDesk");
      var3.setFont(new Font("SansSerif", 1, 20));
      var3.setForeground(Color.WHITE);
      var3.setAlignmentX(0.0F);
      var2.add(var3);
      var2.add(Box.createVerticalStrut(25));
      String[] var4 = new String[]{"Inicio (Dashboard)", "Agendamentos", "Clientes", "Servicos", "Barbeiros", "Pagamentos"};

      for (String var8 : var4) {
         JButton var9 = new JButton(var8);
         var9.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
         var9.setAlignmentX(0.0F);
         var9.setBackground(new Color(55, 66, 84));
         var9.setForeground(Color.WHITE);
         var9.setFocusPainted(false);
         var2.add(var9);
         var2.add(Box.createVerticalStrut(8));
      }

      var2.add(Box.createVerticalGlue());
      JButton var18 = new JButton("Sair do Sistema");
      var18.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
      var18.setAlignmentX(0.0F);
      var18.addActionListener(var0 -> System.exit(0));
      var2.add(var18);
      JPanel var19 = new JPanel(new BorderLayout(15, 15));
      var19.setBackground(new Color(242, 245, 248));
      var19.setBorder(new EmptyBorder(20, 20, 20, 20));
      JPanel var20 = new JPanel(new GridLayout(1, 3, 15, 0));
      var20.setOpaque(false);
      var20.add(this.criarCardKpi("Agendamentos Hoje", "5"));
      var20.add(this.criarCardKpi("Clientes Cadastrados", "24"));
      var20.add(this.criarCardKpi("Barbeiros Ativos", "2 (Henrique / Kaua)"));
      JPanel var21 = new JPanel();
      var21.setLayout(new BoxLayout(var21, 0));
      var21.setBackground(Color.WHITE);
      var21.setBorder(new EmptyBorder(10, 12, 10, 12));
      JLabel var22 = new JLabel("Buscar Cliente: ");
      JTextField var10 = new JTextField(15);
      var10.setMaximumSize(new Dimension(250, 32));
      JLabel var11 = new JLabel("Status: ");
      JComboBox var12 = new JComboBox<>(new String[]{"Todos", "Confirmado", "Pendente", "Concluido"});
      var12.setMaximumSize(new Dimension(150, 32));
      JButton var13 = new JButton("Filtrar Agenda");
      var13.setBackground(new Color(35, 43, 56));
      var13.setForeground(Color.WHITE);
      var21.add(var22);
      var21.add(var10);
      var21.add(Box.createRigidArea(new Dimension(15, 0)));
      var21.add(var11);
      var21.add(var12);
      var21.add(Box.createHorizontalGlue());
      var21.add(var13);
      String[] var14 = new String[]{"Horario", "Cliente", "Servico", "Barbeiro", "Valor", "Status"};
      Object[][] var15 = new Object[][]{
         {"10:00", "Joao Silva", "Corte + Barba", "Henrique", "R$ 45,00", "Confirmado"},
         {"11:30", "Carlos Santos", "Corte Masculino", "Kaua", "R$ 30,00", "Pendente"},
         {"14:00", "Pedro Lima", "Barba", "Henrique", "R$ 20,00", "Confirmado"},
         {"16:30", "Lucas Costa", "Corte Masculino", "Kaua", "R$ 30,00", "Pendente"}
      };
      JTable var16 = new JTable(new DefaultTableModel(var15, var14));
      var16.setRowHeight(30);
      JPanel var17 = new JPanel(new BorderLayout(0, 12));
      var17.setOpaque(false);
      var17.add(var21, "North");
      var17.add(new JScrollPane(var16), "Center");
      var19.add(var20, "North");
      var19.add(var17, "Center");
      var1.add(var2, "West");
      var1.add(var19, "Center");
      this.setContentPane(var1);
   }

   private JPanel criarCardKpi(String var1, String var2) {
      JPanel var3 = new JPanel();
      var3.setLayout(new BoxLayout(var3, 1));
      var3.setBackground(Color.WHITE);
      var3.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(218, 224, 233), 1), new EmptyBorder(15, 18, 15, 18)));
      JLabel var4 = new JLabel(var1);
      var4.setFont(new Font("SansSerif", 0, 13));
      var4.setForeground(new Color(100, 116, 139));
      JLabel var5 = new JLabel(var2);
      var5.setFont(new Font("SansSerif", 1, 20));
      var5.setForeground(new Color(30, 41, 59));
      var3.add(var4);
      var3.add(Box.createVerticalStrut(8));
      var3.add(var5);
      return var3;
   }

   public static void main(String[] var0) {
      SwingUtilities.invokeLater(() -> new Tela2_BoxLayoutCombinado().setVisible(true));
   }
}
