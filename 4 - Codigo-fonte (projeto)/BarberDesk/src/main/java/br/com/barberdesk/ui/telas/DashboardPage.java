package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.AgendamentoDAO;
import br.com.barberdesk.dao.ClienteDAO;
import br.com.barberdesk.dao.PagamentoDAO;
import br.com.barberdesk.dao.ServicoDAO;
import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.ui.MainFrame;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Card;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.Pagina;
import br.com.barberdesk.ui.componentes.Tabela;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class DashboardPage extends JPanel implements Pagina {
   private final MainFrame janela;
   private final JLabel kpiHoje = new JLabel("0");
   private final JLabel kpiClientes = new JLabel("0");
   private final JLabel kpiServicos = new JLabel("0");
   private final JLabel kpiFaturamento = new JLabel("R$ 0,00");
   private final Tabela proximos = new Tabela("Data", "Horário", "Cliente", "Serviço", "Barbeiro", "Status");
   private final Map<StatusAgendamento, JLabel> resumoHoje = new EnumMap<>(StatusAgendamento.class);
   private List<Agendamento> listaProximos = List.of();

   public DashboardPage(final MainFrame var1) {
      super(new BorderLayout(0, 20));
      this.janela = var1;
      this.setOpaque(false);
      JPanel var2 = new JPanel(new GridLayout(1, 4, 18, 0));
      var2.setOpaque(false);
      var2.add(this.kpi(Icone.Tipo.AGENDA, "Agendamentos hoje", this.kpiHoje));
      var2.add(this.kpi(Icone.Tipo.CLIENTES, "Clientes cadastrados", this.kpiClientes));
      var2.add(this.kpi(Icone.Tipo.TESOURA, "Serviços ativos", this.kpiServicos));
      var2.add(
         var1.getUsuario().isAdmin()
            ? this.kpi(Icone.Tipo.DINHEIRO, "Faturamento do mês", this.kpiFaturamento)
            : this.kpi(Icone.Tipo.BARBEIRO, "Meus agendamentos hoje", this.kpiFaturamento)
      );
      Card var3 = new Card(new BorderLayout(0, 12));
      JPanel var4 = new JPanel(new BorderLayout());
      var4.setOpaque(false);
      var4.add(Theme.titulo("Próximos agendamentos", 16.0F), "West");
      JButton var5 = Theme.botao("Ver todos", Icone.Tipo.DIREITA, Theme.Estilo.FANTASMA);
      var5.setHorizontalTextPosition(2);
      var5.addActionListener(var1x -> var1.navegar("agendamentos"));
      var4.add(var5, "East");
      var3.add(var4, "North");
      var3.add(this.proximos.comRolagem(), "Center");
      this.proximos.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseClicked(MouseEvent var1x) {
            int var2x = DashboardPage.this.proximos.linhaSelecionada();
            if (var1x.getClickCount() == 2 && var2x >= 0) {
               var1.abrirAgendamento(DashboardPage.this.listaProximos.get(var2x), null, null, null);
            }
         }
      });
      Card var6 = new Card(null);
      var6.setLayout(new BoxLayout(var6, 1));
      var6.setPreferredSize(new Dimension(290, 0));
      JLabel var7 = Theme.titulo("Hoje na barbearia", 16.0F);
      var7.setAlignmentX(0.0F);
      var6.add(var7);
      var6.add(Box.createVerticalStrut(16));

      for (StatusAgendamento var11 : StatusAgendamento.values()) {
         JLabel var12 = new JLabel("0");
         var12.setFont(Theme.fonte(1, 18.0F));
         this.resumoHoje.put(var11, var12);
         var6.add(this.linhaStatus(var11, var12));
         var6.add(Box.createVerticalStrut(10));
      }

      var6.add(Box.createVerticalGlue());
      JButton var13 = Theme.botao("Abrir agenda do dia", Icone.Tipo.GRADE, Theme.Estilo.SECUNDARIO);
      var13.setAlignmentX(0.0F);
      var13.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
      var13.addActionListener(var1x -> var1.navegar("agenda"));
      var6.add(var13);
      JPanel var14 = new JPanel(new BorderLayout(18, 0));
      var14.setOpaque(false);
      var14.add(var3, "Center");
      var14.add(var6, "East");
      this.add(var2, "North");
      this.add(var14, "Center");
   }

   @Override
   public void aoExibir() {
      UI.executar(
         this,
         () -> {
            AgendamentoDAO var1 = new AgendamentoDAO();
            this.kpiHoje.setText(String.valueOf(var1.contarHoje()));
            this.kpiClientes.setText(String.valueOf(new ClienteDAO().contar()));
            this.kpiServicos.setText(String.valueOf(new ServicoDAO().contarAtivos()));
            LocalDate var2 = LocalDate.now();
            List<Agendamento> var3 = var1.doDia(var2);
            if (this.janela.getUsuario().isAdmin()) {
               this.kpiFaturamento.setText(UI.dinheiro(new PagamentoDAO().totalAprovado(var2.withDayOfMonth(1), var2)));
            } else {
               Integer var4 = this.janela.getUsuario().getBarbeiroId();
               this.kpiFaturamento
                  .setText(
                     String.valueOf(
                        var3.stream()
                           .filter(var1x -> var4 != null && var1x.getBarbeiroId() == var4 && var1x.getStatus() != StatusAgendamento.CANCELADO)
                           .count()
                     )
                  );
            }

            this.listaProximos = var1.proximos(12);
            this.proximos.modelo().setRowCount(0);

            for (Agendamento var5 : this.listaProximos) {
               this.proximos
                  .modelo()
                  .addRow(
                     new Object[]{var5.getData(), var5.getHoraInicio(), var5.getClienteNome(), var5.getServicos(), var5.getBarbeiroNome(), var5.getStatus()}
                  );
            }

            this.resumoHoje.values().forEach(var0 -> var0.setText("0"));

            for (Agendamento var9 : var3) {
               JLabel var6 = this.resumoHoje.get(var9.getStatus());
               var6.setText(String.valueOf(Integer.parseInt(var6.getText()) + 1));
            }
         }
      );
   }

   private JPanel linhaStatus(StatusAgendamento var1, JLabel var2) {
      final Color[] var3 = Theme.coresStatus(var1);
      JPanel var4 = new JPanel(new BorderLayout());
      var4.setOpaque(false);
      var4.setAlignmentX(0.0F);
      var4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
      JLabel var5 = new JLabel(var1.toString()) {
         @Override
         protected void paintComponent(Graphics var1) {
            Graphics2D var2x = (Graphics2D)var1.create();
            var2x.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var2x.setColor(var3[0]);
            var2x.fillOval(0, this.getHeight() / 2 - 5, 10, 10);
            var2x.dispose();
            super.paintComponent(var1);
         }
      };
      var5.setBorder(new EmptyBorder(0, 20, 0, 0));
      var5.setFont(Theme.fonte(0, 13.5F));
      var2.setForeground(var3[0]);
      var4.add(var5, "West");
      var4.add(var2, "East");
      return var4;
   }

   private Card kpi(Icone.Tipo var1, String var2, JLabel var3) {
      Card var4 = new Card(new BorderLayout(14, 0));
      JLabel var5 = new JLabel(new Icone(var1, 24, Theme.DOURADO_ESCURO)) {
         @Override
         protected void paintComponent(Graphics var1) {
            Graphics2D var2x = (Graphics2D)var1.create();
            var2x.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var2x.setColor(Theme.DOURADO_CLARO);
            var2x.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 14, 14);
            var2x.dispose();
            super.paintComponent(var1);
         }
      };
      var5.setPreferredSize(new Dimension(50, 50));
      JPanel var6 = new JPanel();
      var6.setLayout(new BoxLayout(var6, 1));
      var6.setOpaque(false);
      var6.add(Theme.suave(var2));
      var6.add(Box.createVerticalStrut(4));
      var3.setFont(Theme.fonte(1, 24.0F));
      var3.setForeground(Theme.TEXTO);
      var6.add(var3);
      JPanel var7 = new JPanel(new BorderLayout());
      var7.setOpaque(false);
      var7.add(var5, "North");
      var4.add(var7, "West");
      var4.add(var6, "Center");
      return var4;
   }
}
