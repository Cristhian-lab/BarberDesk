package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.AgendamentoDAO;
import br.com.barberdesk.dao.BarbeiroDAO;
import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Barbeiro;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.ui.MainFrame;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.PaginaTabela;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JTextField;

public class AgendamentosPage extends PaginaTabela<Agendamento> {
   private final MainFrame janela;
   private final JTextField busca;
   private final JFormattedTextField de = Campos.data(null);
   private final JFormattedTextField ate = Campos.data(null);
   private final JComboBox<Object> status = new JComboBox<>();
   private final JComboBox<Object> barbeiro = new JComboBox<>();

   public AgendamentosPage(MainFrame var1) {
      super(
         "Agendamentos",
         "Consulte, altere, confirme, conclua ou cancele os agendamentos.",
         "Nº",
         "Data",
         "Horário",
         "Cliente",
         "Serviços",
         "Barbeiro",
         "Valor",
         "Status"
      );
      this.janela = var1;
      this.tabela.getColumnModel().getColumn(0).setMaxWidth(60);
      this.tabela.getColumnModel().getColumn(7).setPreferredWidth(120);
      this.botaoTopo("Exportar CSV", Icone.Tipo.DOWNLOAD, Theme.Estilo.SECUNDARIO, () -> this.exportarCsv("agendamentos"));
      this.busca = this.campoBusca("Buscar cliente por nome ou telefone...");
      this.filtro("De", this.de);
      this.filtro("Até", this.ate);
      this.status.addItem("Todos");

      for (StatusAgendamento var5 : StatusAgendamento.values()) {
         this.status.addItem(var5);
      }

      this.filtro("Status", this.status);
      this.barbeiro.addItem("Todos");
      this.filtro("Barbeiro", this.barbeiro);
      JButton var6 = Theme.botao("Filtrar", Icone.Tipo.BUSCA, Theme.Estilo.SECUNDARIO);
      var6.addActionListener(var1x -> this.recarregar());
      this.filtro(null, var6);
      JButton var7 = Theme.botao("Limpar", null, Theme.Estilo.FANTASMA);
      var7.addActionListener(var1x -> {
         this.busca.setText("");
         this.de.setText("");
         this.ate.setText("");
         this.status.setSelectedIndex(0);
         this.barbeiro.setSelectedIndex(0);
         this.recarregar();
      });
      this.filtro(null, var7);
      this.status.addActionListener(var1x -> this.recarregar());
      this.barbeiro.addActionListener(var1x -> this.recarregar());
      this.acaoSelecionado("Editar", Icone.Tipo.EDITAR, Theme.Estilo.SECUNDARIO, var1x -> var1.abrirAgendamento(var1x, null, null, null));
      this.acaoSelecionado("Confirmar", Icone.Tipo.CHECK, Theme.Estilo.SECUNDARIO, var1x -> {
         if (AcoesAgendamento.confirmar(this, var1x)) {
            this.recarregar();
         }
      });
      this.acaoSelecionado("Registrar atendimento", Icone.Tipo.DINHEIRO, Theme.Estilo.SECUNDARIO, var1x -> {
         if (AcoesAgendamento.concluir(this, var1x)) {
            this.recarregar();
         }
      });
      this.acaoSelecionado("Cancelar", Icone.Tipo.X, Theme.Estilo.PERIGO, var1x -> {
         if (AcoesAgendamento.cancelar(this, var1x)) {
            this.recarregar();
         }
      });
      if (var1.getUsuario().isAdmin()) {
         this.acaoSelecionado("Excluir", Icone.Tipo.LIXO, Theme.Estilo.PERIGO, var1x -> {
            if (AcoesAgendamento.excluir(this, var1x)) {
               this.recarregar();
            }
         });
      }
   }

   @Override
   public void aoExibir() {
      Object var1 = this.barbeiro.getSelectedItem();
      UI.executar(this, () -> {
         List<Barbeiro> var2 = new BarbeiroDAO().listar(false);
         ActionListener[] var3 = this.barbeiro.getActionListeners();

         for (ActionListener var7 : var3) {
            this.barbeiro.removeActionListener(var7);
         }

         this.barbeiro.removeAllItems();
         this.barbeiro.addItem("Todos");

         for (Barbeiro var11 : var2) {
            this.barbeiro.addItem(var11);
         }

         this.barbeiro.setSelectedIndex(0);

         for (int var9 = 0; var9 < this.barbeiro.getItemCount(); var9++) {
            if (var1 instanceof Barbeiro var12 && this.barbeiro.getItemAt(var9) instanceof Barbeiro var14 && var14.getId() == var12.getId()) {
               this.barbeiro.setSelectedIndex(var9);
            }
         }

         for (ActionListener var17 : var3) {
            this.barbeiro.addActionListener(var17);
         }
      });
      super.aoExibir();
   }

   @Override
   protected List<Agendamento> carregar() throws Exception {
      StatusAgendamento var1 = this.status.getSelectedItem() instanceof StatusAgendamento var2 ? var2 : null;
      Integer var5 = this.barbeiro.getSelectedItem() instanceof Barbeiro var6 ? var6.getId() : null;
      return new AgendamentoDAO()
         .listar(this.busca.getText(), Campos.lerData(this.de, "Data inicial"), Campos.lerData(this.ate, "Data final"), var1, var5, null);
   }

   protected Object[] linha(Agendamento var1) {
      return new Object[]{
         var1.getId(),
         var1.getData(),
         var1.getHoraInicio(),
         var1.getClienteNome(),
         var1.getServicos(),
         var1.getBarbeiroNome(),
         var1.getValorTotal(),
         var1.getStatus()
      };
   }

   @Override
   protected void atualizarResumo() {
      BigDecimal var1 = this.itens
         .stream()
         .filter(var0 -> var0.getStatus() != StatusAgendamento.CANCELADO)
         .map(Agendamento::getValorTotal)
         .reduce(BigDecimal.ZERO, BigDecimal::add);
      this.resumo.setText(this.itens.size() + " agendamento(s)  ·  previsto: " + UI.dinheiro(var1));
      this.resumo.setToolTipText("Soma dos agendamentos listados, sem os cancelados");
   }

   protected void aoDuploClique(Agendamento var1) {
      this.janela.abrirAgendamento(var1, null, null, null);
   }
}
