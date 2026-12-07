package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.HorarioDAO;
import br.com.barberdesk.model.HorarioFuncionamento;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.PaginaTabela;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JFormattedTextField;

public class HorariosPage extends PaginaTabela<HorarioFuncionamento> {
   public HorariosPage() {
      super("Horários de funcionamento", "Agendamentos só são aceitos dentro destes horários (RN02).", "Dia", "Abertura", "Fechamento", "Status");
      this.acaoSelecionado("Editar horário", Icone.Tipo.EDITAR, Theme.Estilo.PRIMARIO, this::formulario);
   }

   @Override
   protected List<HorarioFuncionamento> carregar() throws Exception {
      return new HorarioDAO().listar();
   }

   protected Object[] linha(HorarioFuncionamento var1) {
      return new Object[]{var1.getDia(), var1.getHoraInicio(), var1.getHoraFim(), var1.isAtivo() ? "Aberto" : "Fechado"};
   }

   protected void aoDuploClique(HorarioFuncionamento var1) {
      this.formulario(var1);
   }

   private void formulario(HorarioFuncionamento var1) {
      Formulario var2 = new Formulario(this, "Horário de " + var1.getDia(), "Agendamentos já marcados não são alterados.");
      JFormattedTextField var3 = Campos.hora(var1.getHoraInicio());
      JFormattedTextField var4 = Campos.hora(var1.getHoraFim());
      var2.dupla("Abertura *", var3, "Fechamento *", var4);
      JCheckBox var5 = var2.check("Barbearia abre neste dia", var1.isAtivo());
      if (var2.exibir(() -> {
         HorarioFuncionamento var4x = new HorarioFuncionamento();
         var4x.setId(var1.getId());
         var4x.setHoraInicio(Campos.lerHora(var3, "Abertura"));
         var4x.setHoraFim(Campos.lerHora(var4, "Fechamento"));
         var4x.setAtivo(var5.isSelected());
         new HorarioDAO().atualizar(var4x);
      })) {
         this.recarregar();
      }
   }
}
