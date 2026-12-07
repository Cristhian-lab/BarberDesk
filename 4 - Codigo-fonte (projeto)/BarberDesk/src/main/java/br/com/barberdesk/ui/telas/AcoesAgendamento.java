package br.com.barberdesk.ui.telas;

import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Pagamento;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.service.AgendamentoService;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Formulario;
import java.awt.Component;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;

final class AcoesAgendamento {
   private static final AgendamentoService service = new AgendamentoService();

   private AcoesAgendamento() {
   }

   static boolean confirmar(Component var0, Agendamento var1) {
      return UI.executar(var0, () -> service.confirmar(var1));
   }

   static boolean cancelar(Component var0, Agendamento var1) {
      return !UI.confirmar(
            var0,
            "Cancelar o agendamento de "
               + var1.getClienteNome()
               + " em "
               + UI.formatar(var1.getData())
               + " às "
               + UI.formatar(var1.getHoraInicio())
               + "?\nO horário ficará livre novamente."
         )
         ? false
         : UI.executar(var0, () -> service.cancelar(var1));
   }

   static boolean excluir(Component var0, Agendamento var1) {
      return !UI.confirmar(var0, "Excluir definitivamente o agendamento #" + var1.getId() + "?\nEsta ação não pode ser desfeita.")
         ? false
         : UI.executar(var0, () -> service.excluir(var1));
   }

   static boolean concluir(Component var0, Agendamento var1) {
      if (var1.getStatus() != StatusAgendamento.CONFIRMADO) {
         UI.info(var0, "Só é possível registrar o atendimento de um agendamento confirmado (RN11).\nStatus atual: " + var1.getStatus() + ".");
         return false;
      } else {
         Formulario var2 = new Formulario(
            var0, "Registrar atendimento", var1.getClienteNome() + " · " + var1.getServicos() + " · com " + var1.getBarbeiroNome()
         );
         JLabel var3 = new JLabel(UI.dinheiro(var1.getValorTotal()));
         var3.setFont(Theme.fonte(1, 26.0F));
         var3.setForeground(Theme.DOURADO_ESCURO);
         var2.campo("Valor do atendimento", var3);
         JComboBox var4;
         JCheckBox var5;
         if (var1.getPagamentosAtivos() == 0) {
            var4 = var2.combo("Forma de pagamento", List.of(Pagamento.FORMAS), "Pix");
            var5 = var2.check("Pagamento já recebido (desmarque para deixar pendente)", true);
         } else {
            var2.campo("Pagamento", Theme.suave("Este agendamento já possui pagamento registrado."));
            var4 = null;
            var5 = null;
         }

         var2.textoBotaoSalvar("Concluir atendimento");
         return var2.exibir(() -> service.concluir(var1, var4 == null ? null : (String)var4.getSelectedItem(), var5 != null && var5.isSelected()));
      }
   }
}
