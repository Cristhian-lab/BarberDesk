package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.ServicoDAO;
import br.com.barberdesk.model.Servico;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.PaginaTabela;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

public class ServicosPage extends PaginaTabela<Servico> {
   public ServicosPage() {
      super(
         "Serviços",
         "Preço e duração de cada serviço definem o valor e o término dos agendamentos (RN05/RN06).",
         "Nome",
         "Duração (min)",
         "Preço",
         "Descrição",
         "Status"
      );
      this.botaoTopo("Exportar CSV", Icone.Tipo.DOWNLOAD, Theme.Estilo.SECUNDARIO, () -> this.exportarCsv("servicos"));
      this.botaoTopo("Novo serviço", Icone.Tipo.MAIS, Theme.Estilo.PRIMARIO, () -> this.formulario(null));
      this.acaoSelecionado("Editar", Icone.Tipo.EDITAR, Theme.Estilo.SECUNDARIO, this::formulario);
      this.acaoSelecionado("Ativar / Desativar", Icone.Tipo.CHECK, Theme.Estilo.SECUNDARIO, var1 -> {
         if (UI.executar(this, () -> new ServicoDAO().definirAtivo(var1.getId(), !var1.isAtivo()))) {
            this.recarregar();
         }
      });
      this.acaoSelecionado("Excluir", Icone.Tipo.LIXO, Theme.Estilo.PERIGO, var1 -> {
         if (UI.confirmar(this, "Excluir o serviço " + var1.getNome() + "?") && UI.executar(this, () -> new ServicoDAO().excluir(var1.getId()))) {
            this.recarregar();
         }
      });
   }

   @Override
   protected List<Servico> carregar() throws Exception {
      return new ServicoDAO().listar(false);
   }

   protected Object[] linha(Servico var1) {
      return new Object[]{var1.getNome(), var1.getDuracao(), var1.getPreco(), var1.getDescricao(), var1.isAtivo()};
   }

   protected void aoDuploClique(Servico var1) {
      this.formulario(var1);
   }

   private void formulario(Servico var1) {
      Servico var2 = var1 == null ? new Servico() : var1;
      Formulario var3 = new Formulario(this, var1 == null ? "Novo serviço" : "Editar serviço", null);
      JTextField var4 = var3.texto("Nome *", var2.getNome());
      JSpinner var5 = new JSpinner(new SpinnerNumberModel(var2.getDuracao() > 0 ? var2.getDuracao() : 30, 5, 480, 5));
      JTextField var6 = new JTextField(Campos.textoDinheiro(var2.getPreco()));
      var3.dupla("Duração (minutos) *", var5, "Preço (R$) *", var6);
      JTextArea var7 = var3.area("Descrição", var2.getDescricao());
      JCheckBox var8 = var3.check("Serviço ativo (disponível para agendamento)", var2.isAtivo());
      if (var3.exibir(() -> {
         Servico var6x = new Servico();
         var6x.setId(var2.getId());
         var6x.setNome(var4.getText());
         var6x.setDuracao((Integer)var5.getValue());
         var6x.setPreco(Campos.lerDinheiro(var6.getText(), "Preço"));
         var6x.setDescricao(var7.getText());
         var6x.setAtivo(var8.isSelected());
         new ServicoDAO().salvar(var6x);
      })) {
         this.recarregar();
      }
   }
}
