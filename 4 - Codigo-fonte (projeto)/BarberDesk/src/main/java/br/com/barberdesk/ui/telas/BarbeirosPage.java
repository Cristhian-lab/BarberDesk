package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.BarbeiroDAO;
import br.com.barberdesk.model.Barbeiro;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.PaginaTabela;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JFormattedTextField;
import javax.swing.JTextField;

public class BarbeirosPage extends PaginaTabela<Barbeiro> {
   public BarbeirosPage() {
      super("Barbeiros", "Profissionais da barbearia. Barbeiros inativos não aparecem para novos agendamentos.", "Nome", "Telefone", "Especialidade", "Status");
      this.botaoTopo("Exportar CSV", Icone.Tipo.DOWNLOAD, Theme.Estilo.SECUNDARIO, () -> this.exportarCsv("barbeiros"));
      this.botaoTopo("Novo barbeiro", Icone.Tipo.MAIS, Theme.Estilo.PRIMARIO, () -> this.formulario(null));
      this.acaoSelecionado("Editar", Icone.Tipo.EDITAR, Theme.Estilo.SECUNDARIO, this::formulario);
      this.acaoSelecionado("Ativar / Desativar", Icone.Tipo.CHECK, Theme.Estilo.SECUNDARIO, var1 -> {
         if (UI.executar(this, () -> new BarbeiroDAO().definirAtivo(var1.getId(), !var1.isAtivo()))) {
            this.recarregar();
         }
      });
      this.acaoSelecionado("Excluir", Icone.Tipo.LIXO, Theme.Estilo.PERIGO, var1 -> {
         if (UI.confirmar(this, "Excluir o barbeiro " + var1.getNome() + "?") && UI.executar(this, () -> new BarbeiroDAO().excluir(var1.getId()))) {
            this.recarregar();
         }
      });
   }

   @Override
   protected List<Barbeiro> carregar() throws Exception {
      return new BarbeiroDAO().listar(false);
   }

   protected Object[] linha(Barbeiro var1) {
      return new Object[]{var1.getNome(), var1.getTelefone(), var1.getEspecialidade(), var1.isAtivo()};
   }

   protected void aoDuploClique(Barbeiro var1) {
      this.formulario(var1);
   }

   private void formulario(Barbeiro var1) {
      Barbeiro var2 = var1 == null ? new Barbeiro() : var1;
      Formulario var3 = new Formulario(this, var1 == null ? "Novo barbeiro" : "Editar barbeiro", null);
      JTextField var4 = var3.texto("Nome *", var2.getNome());
      JFormattedTextField var5 = var3.telefone("Telefone *", var2.getTelefone());
      JTextField var6 = var3.texto("Especialidade *", var2.getEspecialidade());
      JCheckBox var7 = var3.check("Barbeiro ativo", var2.isAtivo());
      if (var3.exibir(() -> {
         Barbeiro var5x = new Barbeiro();
         var5x.setId(var2.getId());
         var5x.setNome(var4.getText());
         var5x.setTelefone(Campos.lerTelefone(var5));
         var5x.setEspecialidade(var6.getText());
         var5x.setAtivo(var7.isSelected());
         new BarbeiroDAO().salvar(var5x);
      })) {
         this.recarregar();
      }
   }
}
