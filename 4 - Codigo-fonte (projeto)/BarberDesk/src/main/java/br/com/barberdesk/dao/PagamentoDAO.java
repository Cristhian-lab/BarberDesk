package br.com.barberdesk.dao;

import br.com.barberdesk.config.Database;
import br.com.barberdesk.model.Pagamento;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.model.StatusPagamento;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PagamentoDAO {
   private static final String SELECT = "SELECT p.*, c.nome AS cliente, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos FROM pagamento p JOIN agendamento a ON a.id_agendamento = p.id_agendamento JOIN cliente c ON c.id_cliente = a.id_cliente ";

   public List<Pagamento> listar(StatusPagamento var1, LocalDate var2, LocalDate var3) throws SQLException {
      StringBuilder var4 = new StringBuilder(
            "SELECT p.*, c.nome AS cliente, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos FROM pagamento p JOIN agendamento a ON a.id_agendamento = p.id_agendamento JOIN cliente c ON c.id_cliente = a.id_cliente "
         )
         .append("WHERE 1 = 1 ");
      ArrayList var5 = new ArrayList();
      if (var1 != null) {
         var4.append("AND p.status = ? ");
         var5.add(var1);
      }

      if (var2 != null) {
         var4.append("AND p.data_pagamento >= ? ");
         var5.add(var2);
      }

      if (var3 != null) {
         var4.append("AND p.data_pagamento <= ? ");
         var5.add(var3);
      }

      var4.append("ORDER BY p.data_pagamento DESC, p.id_pagamento DESC");
      return Jdbc.lista(var4.toString(), this::mapear, var5.toArray());
   }

   public void registrar(Pagamento var1) throws SQLException {
      var1.validar();

      try (Connection var2 = Database.getConnection()) {
         this.registrar(var2, var1);
      }
   }

   void registrar(Connection var1, Pagamento var2) throws SQLException {
      var2.validar();
      var2.setId(
         Jdbc.inserir(
            var1,
            "INSERT INTO pagamento (valor, status, forma_pagamento, data_pagamento, id_agendamento) VALUES (?, ?, ?, ?, ?)",
            var2.getValor(),
            var2.getStatus(),
            var2.getFormaPagamento(),
            var2.getDataPagamento(),
            var2.getAgendamentoId()
         )
      );
   }

   public void atualizarStatus(int var1, StatusPagamento var2) throws SQLException {
      Jdbc.executar("UPDATE pagamento SET status = ? WHERE id_pagamento = ?", var2, var1);
   }

   public void concluirAtendimento(int var1, Pagamento var2) throws SQLException {
      Jdbc.transacao(var3 -> {
         new AgendamentoDAO().atualizarStatus(var3, var1, StatusAgendamento.CONCLUIDO);
         if (var2 != null) {
            this.registrar(var3, var2);
         }
      });
   }

   public BigDecimal totalAprovado(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.decimal("SELECT COALESCE(SUM(valor), 0) FROM pagamento WHERE status = 'APROVADO' AND data_pagamento BETWEEN ? AND ?", var1, var2);
   }

   private Pagamento mapear(ResultSet var1) throws SQLException {
      Pagamento var2 = new Pagamento();
      var2.setId(var1.getInt("id_pagamento"));
      var2.setValor(var1.getBigDecimal("valor"));
      var2.setStatus(StatusPagamento.valueOf(var1.getString("status")));
      var2.setFormaPagamento(var1.getString("forma_pagamento"));
      var2.setDataPagamento(Jdbc.data(var1, "data_pagamento"));
      var2.setAgendamentoId(var1.getInt("id_agendamento"));
      var2.setClienteNome(var1.getString("cliente"));
      var2.setServicos(var1.getString("servicos"));
      return var2;
   }
}
