package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Barbeiro;
import br.com.barberdesk.model.HorarioFuncionamento;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;

public class AgendaTimeline extends JComponent {
   private static final int TOPO = 12;
   private static final int ALT_CABECALHO = 46;
   private static final int ESQ = 62;
   private static final int LARG_MIN = 170;
   private final int pxHora;
   private LocalDate data = LocalDate.now();
   private HorarioFuncionamento horario;
   private List<Barbeiro> barbeiros = new ArrayList<>();
   private List<Agendamento> agendamentos = new ArrayList<>();
   private int propostaBarbeiro;
   private LocalTime propostaInicio;
   private LocalTime propostaFim;
   private boolean propostaConflito;
   private JComponent cabecalho;
   private BiConsumer<Barbeiro, LocalTime> aoClicarVazio;
   private Consumer<Agendamento> aoClicarAgendamento;

   public AgendaTimeline(int var1) {
      this.pxHora = var1;
      this.setOpaque(true);
      ToolTipManager.sharedInstance().registerComponent(this);
      this.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseClicked(MouseEvent var1) {
            if (var1.getClickCount() == 2) {
               Agendamento var2 = AgendaTimeline.this.agendamentoEm(var1.getX(), var1.getY());
               if (var2 != null) {
                  if (AgendaTimeline.this.aoClicarAgendamento != null) {
                     AgendaTimeline.this.aoClicarAgendamento.accept(var2);
                  }
               } else {
                  int var3 = AgendaTimeline.this.coluna(var1.getX());
                  LocalTime var4 = AgendaTimeline.this.horaEm(var1.getY());
                  if (var3 >= 0 && var4 != null && AgendaTimeline.this.aoClicarVazio != null) {
                     AgendaTimeline.this.aoClicarVazio.accept(AgendaTimeline.this.barbeiros.get(var3), var4);
                  }
               }
            }
         }
      });
   }

   public void setDados(LocalDate var1, HorarioFuncionamento var2, List<Barbeiro> var3, List<Agendamento> var4) {
      this.data = var1;
      this.horario = var2;
      this.barbeiros = var3;
      this.agendamentos = var4.stream().filter(var0 -> var0.getStatus() != StatusAgendamento.CANCELADO).toList();
      this.revalidate();
      this.repaint();
      if (this.cabecalho != null) {
         this.cabecalho.revalidate();
         this.cabecalho.repaint();
      }
   }

   public JComponent cabecalho() {
      if (this.cabecalho == null) {
         this.cabecalho = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
               return new Dimension(AgendaTimeline.this.getPreferredSize().width, 46);
            }

            @Override
            protected void paintComponent(Graphics var1) {
               AgendaTimeline.this.pintarCabecalho((Graphics2D)var1, this.getWidth(), this.getHeight());
            }
         };
      }

      return this.cabecalho;
   }

   private void pintarCabecalho(Graphics2D var1, int var2, int var3) {
      var1.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var1.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
      var1.setColor(Color.WHITE);
      var1.fillRect(0, 0, var2, var3);
      var1.setColor(Theme.BORDA);
      var1.drawLine(0, var3 - 1, var2, var3 - 1);
      if (this.aberto()) {
         int var4 = this.larguraColuna();

         for (int var5 = 0; var5 < this.barbeiros.size(); var5++) {
            int var6 = 62 + var5 * var4;
            var1.setColor(Theme.DOURADO_CLARO);
            var1.fillOval(var6 + 10, 10, 26, 26);
            var1.setColor(Theme.DOURADO_ESCURO);
            var1.setFont(Theme.fonte(1, 11.0F));
            String var7 = UI.iniciais(this.barbeiros.get(var5).getNome());
            var1.drawString(var7, var6 + 23 - var1.getFontMetrics().stringWidth(var7) / 2, 27);
            var1.setColor(Theme.TEXTO);
            var1.setFont(Theme.fonte(1, 13.0F));
            var1.drawString(this.barbeiros.get(var5).getNome(), var6 + 44, 28);
         }
      }
   }

   public void setProposta(int var1, LocalTime var2, LocalTime var3, boolean var4) {
      this.propostaBarbeiro = var1;
      this.propostaInicio = var2;
      this.propostaFim = var3;
      this.propostaConflito = var4;
      this.repaint();
      this.rolarPara(var2);
   }

   public void rolarPara(LocalTime var1) {
      if (var1 != null) {
         SwingUtilities.invokeLater(() -> this.scrollRectToVisible(new Rectangle(0, Math.max(0, this.y(var1) - 60), 10, 160)));
      }
   }

   public void aoClicarVazio(BiConsumer<Barbeiro, LocalTime> var1) {
      this.aoClicarVazio = var1;
   }

   public void aoClicarAgendamento(Consumer<Agendamento> var1) {
      this.aoClicarAgendamento = var1;
   }

   private boolean aberto() {
      return this.horario != null && this.horario.isAtivo();
   }

   private LocalTime abre() {
      return this.aberto() ? this.horario.getHoraInicio() : LocalTime.of(8, 0);
   }

   private LocalTime fecha() {
      return this.aberto() ? this.horario.getHoraFim() : LocalTime.of(18, 0);
   }

   private int y(LocalTime var1) {
      return 12 + (int)Math.round((var1.toSecondOfDay() - this.abre().toSecondOfDay()) / 3600.0 * this.pxHora);
   }

   private int larguraColuna() {
      int var1 = Math.max(1, this.barbeiros.size());
      return Math.max(170, (this.getWidth() - 62 - 8) / var1);
   }

   private int coluna(int var1) {
      if (var1 >= 62 && !this.barbeiros.isEmpty()) {
         int var2 = (var1 - 62) / this.larguraColuna();
         return var2 < this.barbeiros.size() ? var2 : -1;
      } else {
         return -1;
      }
   }

   private LocalTime horaEm(int var1) {
      if (this.aberto() && var1 >= 12) {
         int var2 = (int)((var1 - 12) * 60.0 / this.pxHora);
         LocalTime var3 = this.abre().plusMinutes(var2 - var2 % 15);
         return var3.isBefore(this.fecha()) ? var3 : null;
      } else {
         return null;
      }
   }

   private Rectangle bloco(Agendamento var1) {
      int var2 = -1;

      for (int var3 = 0; var3 < this.barbeiros.size(); var3++) {
         if (this.barbeiros.get(var3).getId() == var1.getBarbeiroId()) {
            var2 = var3;
         }
      }

      if (var2 < 0) {
         return null;
      } else {
         int var5 = this.larguraColuna();
         int var4 = this.y(var1.getHoraInicio());
         return new Rectangle(62 + var2 * var5 + 5, var4 + 1, var5 - 10, Math.max(18, this.y(var1.getHoraFim()) - var4 - 2));
      }
   }

   private Agendamento agendamentoEm(int var1, int var2) {
      for (Agendamento var4 : this.agendamentos) {
         Rectangle var5 = this.bloco(var4);
         if (var5 != null && var5.contains(var1, var2)) {
            return var4;
         }
      }

      return null;
   }

   @Override
   public String getToolTipText(MouseEvent var1) {
      Agendamento var2 = this.agendamentoEm(var1.getX(), var1.getY());
      if (var2 == null) {
         LocalTime var3 = this.horaEm(var1.getY());
         return var3 != null && this.coluna(var1.getX()) >= 0 && this.aoClicarVazio != null ? "Duplo clique para agendar às " + var3.format(UI.HORA) : null;
      } else {
         return "<html><b>"
            + var2.getClienteNome()
            + "</b><br>"
            + var2.getServicos()
            + "<br>"
            + var2.getHoraInicio().format(UI.HORA)
            + " – "
            + var2.getHoraFim().format(UI.HORA)
            + " · "
            + UI.dinheiro(var2.getValorTotal())
            + "<br>Status: "
            + var2.getStatus()
            + (var2.getObservacoes() != null && !var2.getObservacoes().isBlank() ? "<br><i>" + var2.getObservacoes() + "</i>" : "")
            + "</html>";
      }
   }

   @Override
   public Dimension getPreferredSize() {
      int var1 = (int)Math.ceil((this.fecha().toSecondOfDay() - this.abre().toSecondOfDay()) / 3600.0);
      return new Dimension(62 + Math.max(1, this.barbeiros.size()) * 170 + 8, 12 + var1 * this.pxHora + 14);
   }

   @Override
   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = (Graphics2D)var1.create();
      var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
      var2.setColor(Color.WHITE);
      var2.fillRect(0, 0, this.getWidth(), this.getHeight());
      if (!this.aberto()) {
         var2.setFont(Theme.fonte(1, 15.0F));
         var2.setColor(Theme.SUAVE);
         String var10 = "Barbearia fechada neste dia";
         FontMetrics var11 = var2.getFontMetrics();
         var2.drawString(var10, (this.getWidth() - var11.stringWidth(var10)) / 2, 80);
         var2.dispose();
      } else {
         int var3 = this.larguraColuna();
         int var4 = this.y(this.fecha());
         var2.setFont(Theme.fonte(0, 11.0F));

         for (LocalTime var5 = this.abre(); !var5.isAfter(this.fecha()); var5 = var5.plusMinutes(30L)) {
            int var6 = this.y(var5);
            boolean var7 = var5.getMinute() == 0;
            var2.setColor(var7 ? new Color(15132908) : new Color(15987958));
            var2.drawLine(62, var6, 62 + var3 * this.barbeiros.size(), var6);
            if (var7) {
               var2.setColor(Theme.SUAVE);
               var2.drawString(var5.format(UI.HORA), 12, var6 + 4);
            }

            if (var5.equals(LocalTime.of(23, 30))) {
               break;
            }
         }

         var2.setColor(new Color(15659251));

         for (int var12 = 0; var12 < this.barbeiros.size(); var12++) {
            var2.drawLine(62 + var12 * var3, 0, 62 + var12 * var3, var4);
         }

         for (Agendamento var16 : this.agendamentos) {
            Rectangle var19 = this.bloco(var16);
            if (var19 != null) {
               Color[] var8 = Theme.coresStatus(var16.getStatus());
               var2.setColor(var8[1]);
               var2.fillRoundRect(var19.x, var19.y, var19.width, var19.height, 10, 10);
               var2.setColor(var8[0]);
               var2.fillRoundRect(var19.x, var19.y, 4, var19.height, 4, 4);
               Graphics2D var9 = (Graphics2D)var2.create(var19.x + 10, var19.y + 2, var19.width - 14, var19.height - 4);
               var9.setColor(var8[0]);
               var9.setFont(Theme.fonte(1, 11.0F));
               var9.drawString(var16.getHoraInicio().format(UI.HORA) + " – " + var16.getHoraFim().format(UI.HORA), 0, 13);
               if (var19.height > 34) {
                  var9.setColor(Theme.TEXTO);
                  var9.setFont(Theme.fonte(1, 12.0F));
                  var9.drawString(var16.getClienteNome(), 0, 29);
               }

               if (var19.height > 50) {
                  var9.setColor(Theme.SUAVE);
                  var9.setFont(Theme.fonte(0, 11.0F));
                  var9.drawString(var16.getServicos(), 0, 44);
               }

               var9.dispose();
            }
         }

         if (this.propostaInicio != null && this.propostaFim != null) {
            for (int var14 = 0; var14 < this.barbeiros.size(); var14++) {
               if (this.barbeiros.get(var14).getId() == this.propostaBarbeiro) {
                  int var17 = 62 + var14 * var3 + 3;
                  int var20 = this.y(this.propostaInicio);
                  int var21 = Math.max(16, this.y(this.propostaFim) - var20);
                  Color var22 = this.propostaConflito ? Theme.VERMELHO : Theme.DOURADO;
                  var2.setColor(new Color(var22.getRed(), var22.getGreen(), var22.getBlue(), 40));
                  var2.fillRoundRect(var17, var20, var3 - 6, var21, 10, 10);
                  var2.setColor(var22);
                  var2.setStroke(new BasicStroke(2.0F, 1, 1, 1.0F, new float[]{6.0F, 4.0F}, 0.0F));
                  var2.drawRoundRect(var17, var20, var3 - 6, var21, 10, 10);
                  var2.setFont(Theme.fonte(1, 11.0F));
                  var2.drawString(this.propostaConflito ? "Conflito de horário" : "Novo agendamento", var17 + 10, var20 + var21 - 6);
               }
            }
         }

         LocalTime var15 = LocalTime.now();
         if (this.data.equals(LocalDate.now()) && !var15.isBefore(this.abre()) && var15.isBefore(this.fecha())) {
            int var18 = this.y(var15);
            var2.setColor(Theme.VERMELHO);
            var2.setStroke(new BasicStroke(1.5F));
            var2.drawLine(58, var18, 62 + var3 * this.barbeiros.size(), var18);
            var2.fillOval(54, var18 - 4, 8, 8);
         }

         var2.dispose();
      }
   }
}
