package br.com.barberdesk.dao;

import br.com.barberdesk.model.ItemRelatorio;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RelatorioDAO {
   public BigDecimal faturamento(LocalDate var1, LocalDate var2) throws SQLException {
      return new PagamentoDAO().totalAprovado(var1, var2);
   }

   public int contarAgendamentos(LocalDate var1, LocalDate var2, String var3) throws SQLException {
      return var3 == null
         ? Jdbc.inteiro("SELECT COUNT(*) FROM agendamento WHERE data BETWEEN ? AND ?", var1, var2)
         : Jdbc.inteiro("SELECT COUNT(*) FROM agendamento WHERE data BETWEEN ? AND ? AND status = ?", var1, var2, var3);
   }

   public List<ItemRelatorio> faturamentoPorBarbeiro(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.lista(
         "SELECT b.nome, COUNT(*) AS qtd, SUM(p.valor) AS total FROM pagamento p JOIN agendamento a ON a.id_agendamento = p.id_agendamento JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro WHERE p.status = 'APROVADO' AND p.data_pagamento BETWEEN ? AND ? GROUP BY b.id_barbeiro, b.nome ORDER BY total DESC",
         var0 -> new ItemRelatorio(var0.getString(1), var0.getLong(2), var0.getBigDecimal(3)),
         var1,
         var2
      );
   }

   public List<ItemRelatorio> servicosMaisRealizados(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.lista(
         "SELECT s.nome, COUNT(*) AS qtd, SUM(x.preco) AS total FROM agendamento_servico x JOIN servico s ON s.id_servico = x.id_servico JOIN agendamento a ON a.id_agendamento = x.id_agendamento WHERE a.status = 'CONCLUIDO' AND a.data BETWEEN ? AND ? GROUP BY s.id_servico, s.nome ORDER BY qtd DESC, total DESC",
         var0 -> new ItemRelatorio(var0.getString(1), var0.getLong(2), var0.getBigDecimal(3)),
         var1,
         var2
      );
   }

   public List<ItemRelatorio> faturamentoPorForma(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.lista(
         "SELECT forma_pagamento, COUNT(*) AS qtd, SUM(valor) AS total FROM pagamento WHERE status = 'APROVADO' AND data_pagamento BETWEEN ? AND ? GROUP BY forma_pagamento ORDER BY total DESC",
         var0 -> new ItemRelatorio(var0.getString(1), var0.getLong(2), var0.getBigDecimal(3)),
         var1,
         var2
      );
   }
   public List<ItemRelatorio> pagamentosPorStatus(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.lista(
         "SELECT status, COUNT(*) AS qtd, COALESCE(SUM(valor), 0) AS total FROM pagamento WHERE data_pagamento BETWEEN ? AND ? GROUP BY status ORDER BY total DESC",
         var0 -> new ItemRelatorio(br.com.barberdesk.model.StatusPagamento.valueOf(var0.getString(1)).toString(), var0.getLong(2), var0.getBigDecimal(3)),
         var1,
         var2
      );
   }

   public List<ItemRelatorio> agendamentosPorStatus(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.lista(
         "SELECT status, COUNT(*) AS qtd, COALESCE(SUM(valor_total), 0) AS total FROM agendamento WHERE data BETWEEN ? AND ? GROUP BY status ORDER BY qtd DESC",
         var0 -> new ItemRelatorio(br.com.barberdesk.model.StatusAgendamento.valueOf(var0.getString(1)).toString(), var0.getLong(2), var0.getBigDecimal(3)),
         var1,
         var2
      );
   }

   public List<ItemRelatorio> faturamentoPorDia(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.lista(
         "SELECT data_pagamento, COUNT(*) AS qtd, SUM(valor) AS total FROM pagamento WHERE status = 'APROVADO' AND data_pagamento BETWEEN ? AND ? GROUP BY data_pagamento ORDER BY data_pagamento",
         var0 -> new ItemRelatorio(var0.getDate(1).toLocalDate().toString(), var0.getLong(2), var0.getBigDecimal(3)),
         var1,
         var2
      );
   }

   public List<ItemRelatorio> melhoresClientes(LocalDate var1, LocalDate var2) throws SQLException {
      return Jdbc.lista(
         "SELECT c.nome, COUNT(*) AS qtd, SUM(p.valor) AS total FROM pagamento p JOIN agendamento a ON a.id_agendamento = p.id_agendamento JOIN cliente c ON c.id_cliente = a.id_cliente WHERE p.status = 'APROVADO' AND p.data_pagamento BETWEEN ? AND ? GROUP BY c.id_cliente, c.nome ORDER BY total DESC LIMIT 5",
         var0 -> new ItemRelatorio(var0.getString(1), var0.getLong(2), var0.getBigDecimal(3)),
         var1,
         var2
      );
   }
}
