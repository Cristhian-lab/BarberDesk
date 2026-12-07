package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.RelatorioDAO;
import br.com.barberdesk.model.ItemRelatorio;
import br.com.barberdesk.model.StatusPagamento;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Card;
import br.com.barberdesk.ui.componentes.Csv;
import br.com.barberdesk.ui.componentes.GraficoBarras;
import br.com.barberdesk.ui.componentes.GraficoColunas;
import br.com.barberdesk.ui.componentes.GraficoPizza;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.Pagina;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

/** Tela "Financeiro": indicadores, evolução do faturamento e gráficos de pizza do período. */
public class RelatoriosPage extends JPanel implements Pagina {
   private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");
   private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/yy");

   private final JFormattedTextField de = Campos.data(LocalDate.now().withDayOfMonth(1));
   private final JFormattedTextField ate = Campos.data(LocalDate.now());

   private final JLabel kFaturamento = valor(), sFaturamento = sub();
   private final JLabel kReceber = valor(), sReceber = sub();
   private final JLabel kTicket = valor(), sTicket = sub();
   private final JLabel kMediaDia = valor(), sMediaDia = sub();
   private final JLabel kAtendimentos = valor(), sAtendimentos = sub();
   private final JLabel kPerdas = valor(), sPerdas = sub();
   private final JLabel kCancelamento = valor(), sCancelamento = sub();
   private final JLabel kMelhorDia = valor(), sMelhorDia = sub();

   private final GraficoColunas gEvolucao = new GraficoColunas();
   private final JLabel tituloEvolucao = Theme.titulo("Evolução do faturamento", 15.0F);
   private final GraficoPizza pFormas = new GraficoPizza();
   private final GraficoPizza pBarbeiros = new GraficoPizza();
   private final GraficoPizza pServicos = new GraficoPizza();
   private final GraficoPizza pStatusPag = new GraficoPizza();
   private final GraficoPizza pStatusAg = new GraficoPizza();
   private final GraficoBarras gServicos = new GraficoBarras();
   private final GraficoBarras gClientes = new GraficoBarras();

   private List<ItemRelatorio> porBarbeiro = List.of();
   private List<ItemRelatorio> porServico = List.of();
   private List<ItemRelatorio> porForma = List.of();
   private List<ItemRelatorio> porStatusPag = List.of();
   private List<ItemRelatorio> porStatusAg = List.of();
   private List<ItemRelatorio> clientes = List.of();
   private List<ItemRelatorio> evolucao = List.of();

   public RelatoriosPage() {
      super(new BorderLayout(0, 18));
      this.setOpaque(false);

      JPanel titulo = new JPanel();
      titulo.setLayout(new BoxLayout(titulo, BoxLayout.Y_AXIS));
      titulo.setOpaque(false);
      titulo.add(Theme.titulo("Financeiro", 22.0F));
      titulo.add(Box.createVerticalStrut(4));
      titulo.add(Theme.suave("Faturamento, recebimentos e desempenho da barbearia no período."));

      JPanel periodo = new JPanel();
      periodo.setLayout(new BoxLayout(periodo, BoxLayout.X_AXIS));
      periodo.setOpaque(false);
      JButton bMes = Theme.botao("Este mês", null, Theme.Estilo.FANTASMA);
      JButton b30 = Theme.botao("30 dias", null, Theme.Estilo.FANTASMA);
      JButton bAno = Theme.botao("Este ano", null, Theme.Estilo.FANTASMA);
      bMes.addActionListener(e -> this.periodo(LocalDate.now().withDayOfMonth(1)));
      b30.addActionListener(e -> this.periodo(LocalDate.now().minusDays(29L)));
      bAno.addActionListener(e -> this.periodo(LocalDate.now().withDayOfYear(1)));
      JButton gerar = Theme.botao("Gerar", Icone.Tipo.GRAFICO, Theme.Estilo.PRIMARIO);
      gerar.addActionListener(e -> this.aoExibir());
      JButton exportar = Theme.botao("Exportar CSV", Icone.Tipo.DOWNLOAD, Theme.Estilo.SECUNDARIO);
      exportar.addActionListener(e -> this.exportar());
      this.de.setMaximumSize(new Dimension(110, 36));
      this.ate.setMaximumSize(new Dimension(110, 36));
      for (Component c : new Component[]{
         bMes, b30, bAno, Box.createHorizontalStrut(12), Theme.suave("De "), this.de, Box.createHorizontalStrut(8),
         Theme.suave("Até "), this.ate, Box.createHorizontalStrut(10), gerar, Box.createHorizontalStrut(8), exportar
      }) {
         periodo.add(c);
      }

      JPanel topo = new JPanel(new BorderLayout());
      topo.setOpaque(false);
      topo.add(titulo, BorderLayout.WEST);
      topo.add(periodo, BorderLayout.EAST);

      // ---- indicadores ----
      JPanel kpis = grade(2, 4);
      kpis.add(this.kpi(Icone.Tipo.DINHEIRO, "Faturamento recebido", this.kFaturamento, this.sFaturamento));
      kpis.add(this.kpi(Icone.Tipo.RELOGIO, "A receber (pendente)", this.kReceber, this.sReceber));
      kpis.add(this.kpi(Icone.Tipo.TESOURA, "Ticket médio", this.kTicket, this.sTicket));
      kpis.add(this.kpi(Icone.Tipo.GRAFICO, "Média por dia", this.kMediaDia, this.sMediaDia));
      kpis.add(this.kpi(Icone.Tipo.CHECK, "Atendimentos concluídos", this.kAtendimentos, this.sAtendimentos));
      kpis.add(this.kpi(Icone.Tipo.X, "Estornos e cancelamentos", this.kPerdas, this.sPerdas));
      kpis.add(this.kpi(Icone.Tipo.AGENDA, "Taxa de cancelamento", this.kCancelamento, this.sCancelamento));
      kpis.add(this.kpi(Icone.Tipo.INICIO, "Melhor dia", this.kMelhorDia, this.sMelhorDia));

      // ---- evolução ----
      Card evol = new Card(new BorderLayout(0, 12));
      JPanel cabEvol = new JPanel(new BorderLayout());
      cabEvol.setOpaque(false);
      cabEvol.add(this.tituloEvolucao, BorderLayout.WEST);
      cabEvol.add(Theme.suave("Pagamentos aprovados  ·  linha tracejada = média"), BorderLayout.EAST);
      evol.add(cabEvol, BorderLayout.NORTH);
      this.gEvolucao.setPreferredSize(new Dimension(600, 230));
      evol.add(this.gEvolucao, BorderLayout.CENTER);

      // ---- pizzas ----
      JPanel pizzas = grade(2, 2);
      pizzas.add(this.cardGrafico("Formas de pagamento", "valor recebido por forma", this.pFormas));
      pizzas.add(this.cardGrafico("Faturamento por barbeiro", "participação de cada profissional", this.pBarbeiros));
      pizzas.add(this.cardGrafico("Receita por serviço", "atendimentos concluídos", this.pServicos));
      pizzas.add(this.cardGrafico("Situação dos pagamentos", "aprovado, pendente, estornado, cancelado", this.pStatusPag));

      JPanel rodape = grade(1, 3);
      rodape.add(this.cardGrafico("Situação dos agendamentos", "quantidade no período", this.pStatusAg));
      rodape.add(this.cardGrafico("Serviços mais realizados", "quantidade · receita", this.gServicos));
      rodape.add(this.cardGrafico("Melhores clientes", "top 5 por valor pago", this.gClientes));

      Conteudo corpo = new Conteudo();
      corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
      corpo.setOpaque(false);
      for (JComponent c : new JComponent[]{kpis, evol, pizzas, rodape}) {
         c.setAlignmentX(0.0F);
         corpo.add(c);
         corpo.add(Box.createVerticalStrut(18));
      }

      JScrollPane rolagem = new JScrollPane(corpo);
      rolagem.setBorder(BorderFactory.createEmptyBorder());
      rolagem.setOpaque(false);
      rolagem.getViewport().setOpaque(false);
      rolagem.getVerticalScrollBar().setUnitIncrement(18);
      rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

      this.add(topo, BorderLayout.NORTH);
      this.add(rolagem, BorderLayout.CENTER);
   }

   private static JPanel grade(int linhas, int colunas) {
      JPanel p = new JPanel(new GridLayout(linhas, colunas, 18, 18));
      p.setOpaque(false);
      return p;
   }

   private static JLabel valor() {
      JLabel l = new JLabel("—");
      l.setFont(Theme.fonte(1, 22.0F));
      l.setForeground(Theme.TEXTO);
      return l;
   }

   private static JLabel sub() {
      JLabel l = Theme.suave(" ");
      l.setFont(Theme.fonte(0, 12.0F));
      return l;
   }

   private Card kpi(Icone.Tipo icone, String rotulo, JLabel valor, JLabel sub) {
      Card c = new Card(new BorderLayout(0, 4), 14);
      JLabel r = Theme.suave(rotulo);
      r.setIcon(new Icone(icone, 15, Theme.DOURADO_ESCURO));
      r.setIconTextGap(6);
      c.add(r, BorderLayout.NORTH);
      c.add(valor, BorderLayout.CENTER);
      c.add(sub, BorderLayout.SOUTH);
      return c;
   }

   private Card cardGrafico(String titulo, String legenda, JComponent grafico) {
      Card c = new Card(new BorderLayout(0, 12));
      JPanel cab = new JPanel();
      cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
      cab.setOpaque(false);
      cab.add(Theme.titulo(titulo, 15.0F));
      JLabel l = Theme.suave(legenda);
      l.setFont(Theme.fonte(0, 12.0F));
      cab.add(l);
      c.add(cab, BorderLayout.NORTH);
      c.add(grafico, BorderLayout.CENTER);
      return c;
   }

   private void periodo(LocalDate inicio) {
      Campos.definirData(this.de, inicio);
      Campos.definirData(this.ate, LocalDate.now());
      this.aoExibir();
   }

   @Override
   public void aoExibir() {
      UI.executar(this, () -> {
         LocalDate d1 = Campos.lerData(this.de, "Data inicial");
         LocalDate d2 = Campos.lerData(this.ate, "Data final");
         if (d1 == null || d2 == null) {
            throw new IllegalArgumentException("Informe o período (de / até).");
         }
         if (d2.isBefore(d1)) {
            throw new IllegalArgumentException("A data final deve ser depois da inicial.");
         }
         RelatorioDAO dao = new RelatorioDAO();
         long dias = ChronoUnit.DAYS.between(d1, d2) + 1;
         LocalDate a2 = d1.minusDays(1), a1 = a2.minusDays(dias - 1);

         BigDecimal fat = dao.faturamento(d1, d2);
         BigDecimal fatAnterior = dao.faturamento(a1, a2);
         int concluidos = dao.contarAgendamentos(d1, d2, "CONCLUIDO");
         int cancelados = dao.contarAgendamentos(d1, d2, "CANCELADO");
         int totalAg = dao.contarAgendamentos(d1, d2, null);

         this.porStatusPag = dao.pagamentosPorStatus(d1, d2);
         this.porStatusAg = dao.agendamentosPorStatus(d1, d2);
         this.porBarbeiro = dao.faturamentoPorBarbeiro(d1, d2);
         this.porServico = dao.servicosMaisRealizados(d1, d2);
         this.porForma = dao.faturamentoPorForma(d1, d2);
         this.clientes = dao.melhoresClientes(d1, d2);
         List<ItemRelatorio> diario = dao.faturamentoPorDia(d1, d2);

         // ---- indicadores ----
         this.kFaturamento.setText(UI.dinheiro(fat));
         variacao(this.sFaturamento, fat, fatAnterior);

         ItemRelatorio pend = status(this.porStatusPag, StatusPagamento.PENDENTE);
         this.kReceber.setText(UI.dinheiro(pend.valor()));
         this.sReceber.setText(pend.quantidade() + " pagamento(s) aguardando");

         long qtdAprov = status(this.porStatusPag, StatusPagamento.APROVADO).quantidade();
         this.kTicket.setText(qtdAprov == 0 ? "—" : UI.dinheiro(fat.divide(BigDecimal.valueOf(qtdAprov), 2, RoundingMode.HALF_UP)));
         this.sTicket.setText("por pagamento aprovado (" + qtdAprov + ")");

         this.kMediaDia.setText(UI.dinheiro(fat.divide(BigDecimal.valueOf(dias), 2, RoundingMode.HALF_UP)));
         this.sMediaDia.setText(dias + (dias == 1 ? " dia no período" : " dias no período"));

         this.kAtendimentos.setText(String.valueOf(concluidos));
         this.sAtendimentos.setText("de " + totalAg + " agendamento(s) no período");

         ItemRelatorio est = status(this.porStatusPag, StatusPagamento.ESTORNADO);
         ItemRelatorio can = status(this.porStatusPag, StatusPagamento.CANCELADO);
         this.kPerdas.setText(UI.dinheiro(est.valor().add(can.valor())));
         this.sPerdas.setText(est.quantidade() + " estorno(s)  ·  " + can.quantidade() + " cancelado(s)");

         this.kCancelamento.setText(totalAg == 0 ? "—" : String.format(UI.BR, "%.1f%%", cancelados * 100.0 / totalAg));
         this.sCancelamento.setText(cancelados + " agendamento(s) cancelado(s)");

         ItemRelatorio melhor = diario.stream().max((x, y) -> x.valor().compareTo(y.valor())).orElse(null);
         if (melhor == null) {
            this.kMelhorDia.setText("—");
            this.sMelhorDia.setText("sem pagamentos aprovados");
         } else {
            this.kMelhorDia.setText(LocalDate.parse(melhor.rotulo()).format(UI.DATA));
            this.sMelhorDia.setText(UI.dinheiro(melhor.valor()) + "  ·  " + melhor.quantidade() + " pagamento(s)");
         }

         // ---- gráficos ----
         this.evolucao = agrupar(diario, d1, d2);
         this.tituloEvolucao.setText(dias > 62 ? "Evolução do faturamento (por mês)" : "Evolução do faturamento (por dia)");
         this.gEvolucao.setItens(this.evolucao);
         this.pFormas.setItens(this.porForma, false);
         this.pBarbeiros.setItens(this.porBarbeiro, false);
         this.pServicos.setItens(this.porServico, false);
         this.pStatusPag.setItens(this.porStatusPag, false);
         this.pStatusAg.setItens(this.porStatusAg, true);
         this.gServicos.setItens(this.porServico, true);
         this.gClientes.setItens(this.clientes, false);
      });
   }

   /** Mostra a variação em relação ao período anterior de mesmo tamanho. */
   private static void variacao(JLabel l, BigDecimal atual, BigDecimal anterior) {
      if (anterior.signum() == 0) {
         l.setForeground(Theme.SUAVE);
         l.setText("sem faturamento no período anterior");
         return;
      }
      double pct = atual.subtract(anterior).doubleValue() * 100.0 / anterior.doubleValue();
      l.setForeground(pct >= 0 ? Theme.VERDE : Theme.VERMELHO);
      l.setText(String.format(UI.BR, "%s %.1f%% vs período anterior (%s)", pct >= 0 ? "▲" : "▼", Math.abs(pct), UI.dinheiro(anterior)));
   }

   private static ItemRelatorio status(List<ItemRelatorio> lista, StatusPagamento s) {
      for (ItemRelatorio it : lista) {
         if (it.rotulo().equals(s.toString())) {
            return new ItemRelatorio(it.rotulo(), it.quantidade(), it.valor() == null ? BigDecimal.ZERO : it.valor());
         }
      }
      return new ItemRelatorio(s.toString(), 0L, BigDecimal.ZERO);
   }

   /** Preenche os dias sem movimento com zero; em períodos longos agrupa por mês. */
   private static List<ItemRelatorio> agrupar(List<ItemRelatorio> diario, LocalDate d1, LocalDate d2) {
      boolean porMes = ChronoUnit.DAYS.between(d1, d2) + 1 > 62;
      Map<String, long[]> qtd = new LinkedHashMap<>();
      Map<String, BigDecimal> val = new LinkedHashMap<>();
      for (LocalDate d = porMes ? d1.withDayOfMonth(1) : d1; !d.isAfter(d2); d = porMes ? d.plusMonths(1) : d.plusDays(1)) {
         String k = d.format(porMes ? MES : DIA);
         qtd.put(k, new long[1]);
         val.put(k, BigDecimal.ZERO);
      }
      for (ItemRelatorio it : diario) {
         String k = LocalDate.parse(it.rotulo()).format(porMes ? MES : DIA);
         if (val.containsKey(k)) {
            qtd.get(k)[0] += it.quantidade();
            val.put(k, val.get(k).add(it.valor() == null ? BigDecimal.ZERO : it.valor()));
         }
      }
      List<ItemRelatorio> r = new ArrayList<>();
      val.forEach((k, v) -> r.add(new ItemRelatorio(k, qtd.get(k)[0], v)));
      return r;
   }

   private void exportar() {
      List<List<Object>> linhas = new ArrayList<>();
      linhas.add(List.of("Relatório financeiro BarberDesk", this.de.getText() + " a " + this.ate.getText()));
      linhas.add(List.of("Faturamento recebido", this.kFaturamento.getText(), this.sFaturamento.getText()));
      linhas.add(List.of("A receber (pendente)", this.kReceber.getText(), this.sReceber.getText()));
      linhas.add(List.of("Ticket médio", this.kTicket.getText()));
      linhas.add(List.of("Média por dia", this.kMediaDia.getText()));
      linhas.add(List.of("Atendimentos concluídos", this.kAtendimentos.getText()));
      linhas.add(List.of("Estornos e cancelamentos", this.kPerdas.getText(), this.sPerdas.getText()));
      linhas.add(List.of("Taxa de cancelamento", this.kCancelamento.getText()));
      linhas.add(List.of("Melhor dia", this.kMelhorDia.getText(), this.sMelhorDia.getText()));
      secao(linhas, "Evolução do faturamento", this.evolucao);
      secao(linhas, "Formas de pagamento", this.porForma);
      secao(linhas, "Faturamento por barbeiro", this.porBarbeiro);
      secao(linhas, "Receita por serviço", this.porServico);
      secao(linhas, "Situação dos pagamentos", this.porStatusPag);
      secao(linhas, "Situação dos agendamentos", this.porStatusAg);
      secao(linhas, "Melhores clientes", this.clientes);
      Csv.salvar(this, linhas, "financeiro");
   }

   private static void secao(List<List<Object>> linhas, String titulo, List<ItemRelatorio> itens) {
      linhas.add(List.of());
      linhas.add(List.of(titulo, "Quantidade", "Valor"));
      for (ItemRelatorio it : itens) {
         linhas.add(List.of(it.rotulo(), it.quantidade(), it.valor() == null ? BigDecimal.ZERO : it.valor()));
      }
   }

   /** Painel que acompanha a largura da tela e rola só na vertical. */
   private static class Conteudo extends JPanel implements Scrollable {
      @Override
      public Dimension getPreferredScrollableViewportSize() {
         return getPreferredSize();
      }

      @Override
      public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
         return 18;
      }

      @Override
      public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
         return r.height - 40;
      }

      @Override
      public boolean getScrollableTracksViewportWidth() {
         return true;
      }

      @Override
      public boolean getScrollableTracksViewportHeight() {
         return false;
      }
   }
}
