package br.com.barberdesk.service;

import br.com.barberdesk.dao.AgendamentoDAO;
import br.com.barberdesk.dao.HorarioDAO;
import br.com.barberdesk.dao.PagamentoDAO;
import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.HorarioFuncionamento;
import br.com.barberdesk.model.Pagamento;
import br.com.barberdesk.model.Servico;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.model.StatusPagamento;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AgendamentoService {
   private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
   private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
   private final HorarioDAO horarioDAO = new HorarioDAO();
   private final PagamentoDAO pagamentoDAO = new PagamentoDAO();

   public static int duracaoTotal(List<Servico> var0) {
      return var0.stream().mapToInt(Servico::getDuracao).sum();
   }

   public static BigDecimal valorTotal(List<Servico> var0) {
      return var0.stream().map(Servico::getPreco).reduce(BigDecimal.ZERO, BigDecimal::add);
   }

   public void salvar(Agendamento var1, List<Servico> var2) throws SQLException {
      if (var1.getClienteId() == 0) {
         throw new IllegalArgumentException("Selecione o cliente (RN04).");
      } else if (var1.getBarbeiroId() == 0) {
         throw new IllegalArgumentException("Selecione o barbeiro (RN04).");
      } else if (var2 == null || var2.isEmpty()) {
         throw new IllegalArgumentException("Selecione ao menos um serviço (RN04).");
      } else if (var1.getData() != null && var1.getHoraInicio() != null) {
         if (var1.getId() != 0) {
            Agendamento var3 = this.agendamentoDAO.buscar(var1.getId());
            if (var3 == null) {
               throw new IllegalStateException("Agendamento não encontrado.");
            }

            if (!var3.getStatus().emAberto()) {
               throw new IllegalStateException("Agendamentos " + var3.getStatus().toString().toLowerCase() + "s não podem ser alterados.");
            }

            var1.setStatus(var3.getStatus());
         } else if (LocalDateTime.of(var1.getData(), var1.getHoraInicio()).isBefore(LocalDateTime.now().minusMinutes(1L))) {
            throw new IllegalArgumentException("Não é possível agendar em uma data/horário que já passou.");
         }

         int var7 = duracaoTotal(var2);
         LocalTime var4 = var1.getHoraInicio().plusMinutes(var7);
         if (!var4.isAfter(var1.getHoraInicio())) {
            throw new IllegalArgumentException("O atendimento ultrapassa a meia-noite.");
         } else {
            var1.setHoraFim(var4);
            var1.setValorTotal(valorTotal(var2));
            HorarioFuncionamento var5 = this.horarioDAO.doDia(var1.getData().getDayOfWeek().getValue());
            if (var5 != null && var5.isAtivo()) {
               if (!var5.comporta(var1.getHoraInicio(), var4)) {
                  throw new IllegalStateException(
                     String.format(
                        "Fora do horário de funcionamento (RN02): %s abre das %s às %s, e o atendimento iria das %s às %s.",
                        var5.getDia(),
                        var5.getHoraInicio(),
                        var5.getHoraFim(),
                        var1.getHoraInicio(),
                        var4
                     )
                  );
               } else {
                  var1.setHorarioId(var5.getId());
                  Agendamento var6 = this.agendamentoDAO.conflitoBarbeiro(var1.getBarbeiroId(), var1.getData(), var1.getHoraInicio(), var4, var1.getId());
                  if (var6 != null) {
                     throw new IllegalStateException(
                        String.format(
                           "O barbeiro %s já atende %s das %s às %s (RN03).",
                           var6.getBarbeiroNome(),
                           var6.getClienteNome(),
                           var6.getHoraInicio(),
                           var6.getHoraFim()
                        )
                     );
                  } else {
                     var6 = this.agendamentoDAO.conflitoCliente(var1.getClienteId(), var1.getData(), var1.getHoraInicio(), var4, var1.getId());
                     if (var6 != null) {
                        throw new IllegalStateException(
                           String.format(
                              "O cliente já tem um agendamento das %s às %s com %s (RN01).", var6.getHoraInicio(), var6.getHoraFim(), var6.getBarbeiroNome()
                           )
                        );
                     } else {
                        this.agendamentoDAO.salvar(var1, var2);
                     }
                  }
               }
            } else {
               throw new IllegalStateException("A barbearia não abre neste dia (" + var1.getData().format(DATA) + ") (RN02).");
            }
         }
      } else {
         throw new IllegalArgumentException("Informe a data e o horário.");
      }
   }

   public void confirmar(Agendamento var1) throws SQLException {
      if (var1.getStatus() != StatusAgendamento.PENDENTE) {
         throw new IllegalStateException("Só agendamentos pendentes podem ser confirmados.");
      } else {
         this.agendamentoDAO.atualizarStatus(var1.getId(), StatusAgendamento.CONFIRMADO);
      }
   }

   public void cancelar(Agendamento var1) throws SQLException {
      if (!var1.getStatus().emAberto()) {
         throw new IllegalStateException("Este agendamento já está " + var1.getStatus().toString().toLowerCase() + ".");
      } else {
         this.agendamentoDAO.atualizarStatus(var1.getId(), StatusAgendamento.CANCELADO);
      }
   }

   public void concluir(Agendamento var1, String var2, boolean var3) throws SQLException {
      if (var1.getStatus() != StatusAgendamento.CONFIRMADO) {
         throw new IllegalStateException("Só é possível registrar o atendimento de um agendamento confirmado (RN11). Status atual: " + var1.getStatus() + ".");
      } else if (var1.getData().isAfter(LocalDate.now())) {
         throw new IllegalStateException("Não é possível concluir um atendimento de data futura.");
      } else {
         Pagamento var4 = null;
         if (var1.getPagamentosAtivos() == 0) {
            var4 = new Pagamento();
            var4.setAgendamentoId(var1.getId());
            var4.setValor(var1.getValorTotal());
            var4.setFormaPagamento(var2);
            var4.setStatus(var3 ? StatusPagamento.APROVADO : StatusPagamento.PENDENTE);
            var4.setDataPagamento(LocalDate.now());
         }

         this.pagamentoDAO.concluirAtendimento(var1.getId(), var4);
      }
   }

   public void excluir(Agendamento var1) throws SQLException {
      if (var1.getPagamentosAtivos() > 0) {
         throw new IllegalStateException("Este agendamento possui pagamento registrado. Cancele-o em vez de excluir.");
      } else {
         this.agendamentoDAO.excluir(var1.getId());
      }
   }
}
