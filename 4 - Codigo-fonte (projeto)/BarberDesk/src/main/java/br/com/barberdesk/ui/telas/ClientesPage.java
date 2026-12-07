package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.AgendamentoDAO;
import br.com.barberdesk.dao.ClienteDAO;
import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Cliente;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.ui.MainFrame;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Card;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.PaginaTabela;
import br.com.barberdesk.ui.componentes.Tabela;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.Dialog.ModalityType;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class ClientesPage extends PaginaTabela<Cliente> {
   private final JTextField busca;

   public ClientesPage(MainFrame var1) {
      super("Clientes", "Cadastro de clientes e histórico de atendimentos.", "Nome", "Telefone", "E-mail", "Nascimento", "Cliente desde", "Observações");
      this.botaoTopo("Exportar CSV", Icone.Tipo.DOWNLOAD, Theme.Estilo.SECUNDARIO, () -> this.exportarCsv("clientes"));
      this.botaoTopo("Novo cliente", Icone.Tipo.MAIS, Theme.Estilo.PRIMARIO, () -> {
         if (formulario(this, null) != null) {
            this.recarregar();
         }
      });
      this.busca = this.campoBusca("Buscar por nome, telefone ou e-mail...");
      this.acaoSelecionado("Histórico", Icone.Tipo.HISTORICO, Theme.Estilo.SECUNDARIO, var1x -> historico(this, var1x));
      this.acaoSelecionado("Editar", Icone.Tipo.EDITAR, Theme.Estilo.SECUNDARIO, var1x -> {
         if (formulario(this, var1x) != null) {
            this.recarregar();
         }
      });
      if (var1.getUsuario().isAdmin()) {
         this.acaoSelecionado("Excluir", Icone.Tipo.LIXO, Theme.Estilo.PERIGO, this::excluir);
      }
   }

   @Override
   protected List<Cliente> carregar() throws Exception {
      return new ClienteDAO().listar(this.busca.getText());
   }

   protected Object[] linha(Cliente var1) {
      return new Object[]{
         var1.getNome(),
         var1.getTelefone(),
         var1.getEmail(),
         var1.getDataNascimento(),
         var1.getDataCadastro() == null ? null : var1.getDataCadastro().toLocalDate(),
         var1.getObservacoes()
      };
   }

   protected void aoDuploClique(Cliente var1) {
      if (formulario(this, var1) != null) {
         this.recarregar();
      }
   }

   private void excluir(Cliente var1) {
      if (UI.confirmar(this, "Excluir o cliente " + var1.getNome() + "?") && UI.executar(this, () -> new ClienteDAO().excluir(var1.getId()))) {
         this.recarregar();
      }
   }

   static Cliente formulario(Component var0, Cliente var1) {
      Cliente var2 = var1 == null ? new Cliente() : var1;
      Formulario var3 = new Formulario(var0, var1 == null ? "Novo cliente" : "Editar cliente", "Campos com * são obrigatórios.");
      JTextField var4 = var3.texto("Nome *", var2.getNome());
      JFormattedTextField var5 = Campos.telefone(var2.getTelefone());
      JFormattedTextField var6 = Campos.data(var2.getDataNascimento());
      var3.dupla("Telefone *", var5, "Data de nascimento", var6);
      JTextField var7 = var3.texto("E-mail", var2.getEmail());
      JTextArea var8 = var3.area("Observações (preferências do cliente)", var2.getObservacoes());
      boolean var9 = var3.exibir(() -> {
         Cliente var6x = new Cliente();
         var6x.setId(var2.getId());
         var6x.setNome(var4.getText());
         var6x.setTelefone(Campos.lerTelefone(var5));
         var6x.setEmail(var7.getText().trim());
         var6x.setDataNascimento(Campos.lerData(var6, "Data de nascimento"));
         var6x.setObservacoes(var8.getText());
         new ClienteDAO().salvar(var6x);
         var2.setId(var6x.getId());
         var2.setNome(var6x.getNome());
         var2.setTelefone(var6x.getTelefone());
         var2.setEmail(var6x.getEmail());
         var2.setDataNascimento(var6x.getDataNascimento());
         var2.setObservacoes(var6x.getObservacoes());
      });
      return var9 ? var2 : null;
   }

   static void historico(Component var0, Cliente var1) {
      Tabela var2 = new Tabela("Data", "Horário", "Serviços", "Barbeiro", "Valor", "Status");
      ArrayList<Agendamento> var3 = new ArrayList<>();
      if (UI.executar(var0, () -> var3.addAll(new AgendamentoDAO().listar(null, null, null, null, null, var1.getId())))) {
         BigDecimal var4 = BigDecimal.ZERO;
         long var5 = 0L;

         for (Agendamento var8 : var3) {
            var2.modelo()
               .addRow(new Object[]{var8.getData(), var8.getHoraInicio(), var8.getServicos(), var8.getBarbeiroNome(), var8.getValorTotal(), var8.getStatus()});
            if (var8.getStatus() == StatusAgendamento.CONCLUIDO) {
               var5++;
               var4 = var4.add(var8.getValorTotal());
            }
         }

         String var14 = var3.stream()
            .filter(var0x -> var0x.getStatus() == StatusAgendamento.CONCLUIDO)
            .findFirst()
            .map(var0x -> UI.formatar(var0x.getData()))
            .orElse("—");
         JDialog var15 = new JDialog(SwingUtilities.getWindowAncestor(var0), "Histórico de " + var1.getNome(), ModalityType.APPLICATION_MODAL);
         JPanel var9 = new JPanel(new BorderLayout(0, 16));
         var9.setBorder(new EmptyBorder(20, 22, 20, 22));
         JPanel var10 = new JPanel(new BorderLayout());
         var10.setOpaque(false);
         var10.add(Theme.titulo(var1.getNome(), 20.0F), "North");
         var10.add(
            Theme.suave(var1.getTelefone() + (var1.getObservacoes() != null && !var1.getObservacoes().isBlank() ? "  ·  " + var1.getObservacoes() : "")),
            "South"
         );
         JPanel var11 = new JPanel(new GridLayout(1, 3, 14, 0));
         var11.setOpaque(false);
         var11.add(mini("Atendimentos concluídos", String.valueOf(var5)));
         var11.add(mini("Total gasto", UI.dinheiro(var4)));
         var11.add(mini("Último atendimento", var14));
         JPanel var12 = new JPanel(new BorderLayout(0, 14));
         var12.setOpaque(false);
         var12.add(var10, "North");
         var12.add(var11, "South");
         Card var13 = new Card(new BorderLayout());
         var13.add((Component)(var3.isEmpty() ? Theme.suave("Nenhum agendamento para este cliente.") : var2.comRolagem()), "Center");
         var9.add(var12, "North");
         var9.add(var13, "Center");
         var15.setContentPane(var9);
         var15.setSize(860, 560);
         var15.setLocationRelativeTo(var0);
         var15.setVisible(true);
      }
   }

   private static Card mini(String var0, String var1) {
      Card var2 = new Card(new BorderLayout(0, 4), 12);
      var2.add(Theme.suave(var0), "North");
      JLabel var3 = new JLabel(var1);
      var3.setFont(Theme.fonte(1, 18.0F));
      var2.add(var3, "Center");
      return var2;
   }
}
