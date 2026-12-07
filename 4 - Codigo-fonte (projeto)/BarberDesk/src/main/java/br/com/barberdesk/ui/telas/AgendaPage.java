package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.AgendamentoDAO;
import br.com.barberdesk.dao.BarbeiroDAO;
import br.com.barberdesk.dao.HorarioDAO;
import br.com.barberdesk.model.HorarioFuncionamento;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.ui.MainFrame;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.AgendaTimeline;
import br.com.barberdesk.ui.componentes.Card;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.Pagina;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class AgendaPage extends JPanel implements Pagina {
   private final MainFrame janela;
   private final AgendaTimeline timeline = new AgendaTimeline(84);
   private final JLabel lblData = Theme.titulo("", 16.0F);
   private final JLabel lblExpediente = Theme.suave("");
   private LocalDate data = LocalDate.now();

   public AgendaPage(MainFrame var1) {
      super(new BorderLayout(0, 18));
      this.janela = var1;
      this.setOpaque(false);
      JPanel var2 = new JPanel();
      var2.setLayout(new BoxLayout(var2, 1));
      var2.setOpaque(false);
      var2.add(Theme.titulo("Agenda do dia", 22.0F));
      var2.add(Box.createVerticalStrut(4));
      var2.add(Theme.suave("Horários ocupados e livres de cada barbeiro. Dê um duplo clique para agendar ou editar."));
      JButton var3 = Theme.botao(null, Icone.Tipo.ESQUERDA, Theme.Estilo.SECUNDARIO);
      JButton var4 = Theme.botao(null, Icone.Tipo.DIREITA, Theme.Estilo.SECUNDARIO);
      JButton var5 = Theme.botao("Hoje", null, Theme.Estilo.SECUNDARIO);
      var3.addActionListener(var1x -> this.irPara(this.data.minusDays(1L)));
      var4.addActionListener(var1x -> this.irPara(this.data.plusDays(1L)));
      var5.addActionListener(var1x -> this.irPara(LocalDate.now()));
      JPanel var6 = new JPanel();
      var6.setLayout(new BoxLayout(var6, 0));
      var6.setOpaque(false);
      var6.add(var3);
      var6.add(Box.createHorizontalStrut(6));
      var6.add(var5);
      var6.add(Box.createHorizontalStrut(6));
      var6.add(var4);
      JPanel var7 = new JPanel(new BorderLayout());
      var7.setOpaque(false);
      var7.add(var2, "West");
      var7.add(var6, "East");
      JPanel var8 = new JPanel(new BorderLayout());
      var8.setOpaque(false);
      JPanel var9 = new JPanel();
      var9.setLayout(new BoxLayout(var9, 0));
      var9.setOpaque(false);
      var9.add(new JLabel(new Icone(Icone.Tipo.AGENDA, 20, Theme.DOURADO_ESCURO)));
      var9.add(Box.createHorizontalStrut(10));
      var9.add(this.lblData);
      var9.add(Box.createHorizontalStrut(14));
      var9.add(this.lblExpediente);
      var8.add(var9, "West");
      var8.add(this.legenda(), "East");
      JScrollPane var10 = new JScrollPane(this.timeline);
      var10.setBorder(null);
      var10.setColumnHeaderView(this.timeline.cabecalho());
      var10.getVerticalScrollBar().setUnitIncrement(24);
      Card var11 = new Card(new BorderLayout(0, 14));
      var11.add(var8, "North");
      var11.add(var10, "Center");
      this.add(var7, "North");
      this.add(var11, "Center");
      this.timeline.aoClicarVazio((var2x, var3x) -> var1.abrirAgendamento(null, this.data, var3x, var2x.getId()));
      this.timeline.aoClicarAgendamento(var1x -> var1.abrirAgendamento(var1x, null, null, null));
   }

   private JPanel legenda() {
      JPanel var1 = new JPanel();
      var1.setLayout(new BoxLayout(var1, 0));
      var1.setOpaque(false);

      for (StatusAgendamento var5 : new StatusAgendamento[]{StatusAgendamento.PENDENTE, StatusAgendamento.CONFIRMADO, StatusAgendamento.CONCLUIDO}) {
         final Color var6 = Theme.coresStatus(var5)[0];
         JLabel var7 = new JLabel(var5.toString()) {
            @Override
            protected void paintComponent(Graphics var1) {
               Graphics2D var2 = (Graphics2D)var1.create();
               var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
               var2.setColor(var6);
               var2.fillRoundRect(0, this.getHeight() / 2 - 5, 10, 10, 4, 4);
               var2.dispose();
               super.paintComponent(var1);
            }
         };
         var7.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
         var7.setFont(Theme.fonte(0, 12.0F));
         var7.setForeground(Theme.SUAVE);
         var1.add(var7);
         var1.add(Box.createHorizontalStrut(16));
      }

      return var1;
   }

   private void irPara(LocalDate var1) {
      this.data = var1;
      this.aoExibir();
   }

   @Override
   public void aoExibir() {
      String var1 = this.data.format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", UI.BR));
      this.lblData.setText(Character.toUpperCase(var1.charAt(0)) + var1.substring(1));
      UI.executar(
         this,
         () -> {
            HorarioFuncionamento var1x = new HorarioDAO().doDia(this.data.getDayOfWeek().getValue());
            this.lblExpediente
               .setText(
                  var1x != null && var1x.isAtivo()
                     ? "Expediente: " + var1x.getHoraInicio().format(UI.HORA) + " às " + var1x.getHoraFim().format(UI.HORA)
                     : "Fechado"
               );
            this.timeline.setDados(this.data, var1x, new BarbeiroDAO().listar(true), new AgendamentoDAO().doDia(this.data));
            this.timeline.rolarPara(this.data.equals(LocalDate.now()) ? LocalTime.now() : (var1x == null ? null : var1x.getHoraInicio()));
         }
      );
   }
}
