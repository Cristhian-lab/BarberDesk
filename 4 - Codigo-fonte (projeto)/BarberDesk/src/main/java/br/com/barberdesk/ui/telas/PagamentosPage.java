package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.AgendamentoDAO;
import br.com.barberdesk.dao.PagamentoDAO;
import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Pagamento;
import br.com.barberdesk.model.StatusPagamento;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.PaginaTabela;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JTextField;

public class PagamentosPage extends PaginaTabela<Pagamento> {
   private final JComboBox<Object> status = new JComboBox<>();
   private final JFormattedTextField de = Campos.data(LocalDate.now().withDayOfMonth(1));
   private final JFormattedTextField ate = Campos.data(null);

   public PagamentosPage() {
      super("Pagamentos", "Controle dos valores recebidos por atendimento.", "Nº", "Data", "Agend.", "Cliente", "Serviços", "Forma", "Valor", "Status");
      this.tabela.getColumnModel().getColumn(0).setMaxWidth(60);
      this.tabela.getColumnModel().getColumn(2).setMaxWidth(70);
      this.botaoTopo("Exportar CSV", Icone.Tipo.DOWNLOAD, Theme.Estilo.SECUNDARIO, () -> this.exportarCsv("pagamentos"));
      this.botaoTopo("Novo pagamento", Icone.Tipo.MAIS, Theme.Estilo.PRIMARIO, this::novo);
      this.status.addItem("Todos");

      for (StatusPagamento var4 : StatusPagamento.values()) {
         this.status.addItem(var4);
      }

      this.filtros.add(Theme.suave("Status"));
      this.filtros.add(Box.createHorizontalStrut(8));
      this.status.setMaximumSize(new Dimension(160, 36));
      this.filtros.add(this.status);
      this.filtro("De", this.de);
      this.filtro("Até", this.ate);
      JButton var5 = Theme.botao("Filtrar", Icone.Tipo.BUSCA, Theme.Estilo.SECUNDARIO);
      var5.addActionListener(var1 -> this.recarregar());
      this.filtro(null, var5);
      this.status.addActionListener(var1 -> this.recarregar());
      this.acaoSelecionado("Aprovar", Icone.Tipo.CHECK, Theme.Estilo.SECUNDARIO, var1 -> this.mudar(var1, StatusPagamento.APROVADO, StatusPagamento.PENDENTE));
      this.acaoSelecionado(
         "Estornar", Icone.Tipo.UPLOAD, Theme.Estilo.SECUNDARIO, var1 -> this.mudar(var1, StatusPagamento.ESTORNADO, StatusPagamento.APROVADO)
      );
      this.acaoSelecionado("Cancelar", Icone.Tipo.X, Theme.Estilo.PERIGO, var1 -> this.mudar(var1, StatusPagamento.CANCELADO, StatusPagamento.PENDENTE));
   }

   @Override
   protected List<Pagamento> carregar() throws Exception {
      StatusPagamento var1 = this.status.getSelectedItem() instanceof StatusPagamento var2 ? var2 : null;
      return new PagamentoDAO().listar(var1, Campos.lerData(this.de, "Data inicial"), Campos.lerData(this.ate, "Data final"));
   }

   protected Object[] linha(Pagamento var1) {
      return new Object[]{
         var1.getId(),
         var1.getDataPagamento(),
         "#" + var1.getAgendamentoId(),
         var1.getClienteNome(),
         var1.getServicos(),
         var1.getFormaPagamento(),
         var1.getValor(),
         var1.getStatus()
      };
   }

   @Override
   protected void atualizarResumo() {
      BigDecimal var1 = this.itens
         .stream()
         .filter(var0 -> var0.getStatus() == StatusPagamento.APROVADO)
         .map(Pagamento::getValor)
         .reduce(BigDecimal.ZERO, BigDecimal::add);
      BigDecimal var2 = this.itens
         .stream()
         .filter(var0 -> var0.getStatus() == StatusPagamento.PENDENTE)
         .map(Pagamento::getValor)
         .reduce(BigDecimal.ZERO, BigDecimal::add);
      this.resumo.setText(this.itens.size() + " pagamento(s)  ·  Recebido: " + UI.dinheiro(var1) + "  ·  A receber: " + UI.dinheiro(var2));
   }

   private void mudar(Pagamento var1, StatusPagamento var2, StatusPagamento var3) {
      if (var1.getStatus() != var3) {
         UI.info(
            this,
            "Só é possível marcar como "
               + var2.toString().toLowerCase()
               + " um pagamento "
               + var3.toString().toLowerCase()
               + ".\nEste está "
               + var1.getStatus().toString().toLowerCase()
               + "."
         );
      } else {
         if (UI.confirmar(this, "Marcar o pagamento #" + var1.getId() + " (" + UI.dinheiro(var1.getValor()) + ") como " + var2.toString().toLowerCase() + "?")
            && UI.executar(this, () -> new PagamentoDAO().atualizarStatus(var1.getId(), var2))) {
            this.recarregar();
         }
      }
   }

   private void novo() {
      ArrayList var1 = new ArrayList();
      if (UI.executar(this, () -> var1.addAll(new AgendamentoDAO().semPagamento()))) {
         if (var1.isEmpty()) {
            UI.info(this, "Todos os agendamentos já possuem pagamento registrado.");
         } else {
            Formulario var2 = new Formulario(this, "Novo pagamento", "Selecione o agendamento que está sendo pago.");
            JComboBox var3 = var2.combo("Agendamento *", var1, null);
            JTextField var4 = new JTextField(Campos.textoDinheiro(((Agendamento)var1.get(0)).getValorTotal()));
            JFormattedTextField var5 = Campos.data(LocalDate.now());
            var2.dupla("Valor (R$) *", var4, "Data *", var5);
            var3.addActionListener(var2x -> var4.setText(Campos.textoDinheiro(((Agendamento)var3.getSelectedItem()).getValorTotal())));
            JComboBox var6 = var2.combo("Forma de pagamento *", List.of(Pagamento.FORMAS), "Pix");
            JComboBox var7 = var2.combo("Situação", List.of(StatusPagamento.APROVADO, StatusPagamento.PENDENTE), StatusPagamento.APROVADO);
            if (var2.exibir(() -> {
               Pagamento var5x = new Pagamento();
               var5x.setAgendamentoId(((Agendamento)var3.getSelectedItem()).getId());
               var5x.setValor(Campos.lerDinheiro(var4.getText(), "Valor"));
               var5x.setDataPagamento(Campos.lerData(var5, "Data"));
               var5x.setFormaPagamento((String)var6.getSelectedItem());
               var5x.setStatus((StatusPagamento)var7.getSelectedItem());
               new PagamentoDAO().registrar(var5x);
            })) {
               this.recarregar();
            }
         }
      }
   }
}
