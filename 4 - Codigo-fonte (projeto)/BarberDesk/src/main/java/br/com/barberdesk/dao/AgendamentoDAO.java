package br.com.barberdesk.dao;

import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Servico;
import br.com.barberdesk.model.StatusAgendamento;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoDAO {
   private static final String SELECT = "SELECT a.id_agendamento, a.data, a.hora_inicio, a.hora_fim, a.valor_total, a.observacoes, a.status, a.id_cliente, a.id_barbeiro, a.id_horario, c.nome AS cliente, b.nome AS barbeiro, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos, (SELECT COUNT(*) FROM pagamento p WHERE p.id_agendamento = a.id_agendamento    AND p.status IN ('APROVADO', 'PENDENTE')) AS pagamentos FROM agendamento a JOIN cliente c ON c.id_cliente = a.id_cliente JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro ";

   public List<Agendamento> listar(String var1, LocalDate var2, LocalDate var3, StatusAgendamento var4, Integer var5, Integer var6) throws SQLException {
      StringBuilder var7 = new StringBuilder(
            "SELECT a.id_agendamento, a.data, a.hora_inicio, a.hora_fim, a.valor_total, a.observacoes, a.status, a.id_cliente, a.id_barbeiro, a.id_horario, c.nome AS cliente, b.nome AS barbeiro, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos, (SELECT COUNT(*) FROM pagamento p WHERE p.id_agendamento = a.id_agendamento    AND p.status IN ('APROVADO', 'PENDENTE')) AS pagamentos FROM agendamento a JOIN cliente c ON c.id_cliente = a.id_cliente JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro "
         )
         .append("WHERE 1 = 1 ");
      ArrayList var8 = new ArrayList();
      if (var1 != null && !var1.isBlank()) {
         var7.append("AND (c.nome LIKE ? OR c.telefone LIKE ?) ");
         var8.add("%" + var1.trim() + "%");
         var8.add("%" + var1.trim() + "%");
      }

      if (var2 != null) {
         var7.append("AND a.data >= ? ");
         var8.add(var2);
      }

      if (var3 != null) {
         var7.append("AND a.data <= ? ");
         var8.add(var3);
      }

      if (var4 != null) {
         var7.append("AND a.status = ? ");
         var8.add(var4);
      }

      if (var5 != null) {
         var7.append("AND a.id_barbeiro = ? ");
         var8.add(var5);
      }

      if (var6 != null) {
         var7.append("AND a.id_cliente = ? ");
         var8.add(var6);
      }

      var7.append("ORDER BY a.data DESC, a.hora_inicio");
      return Jdbc.lista(var7.toString(), this::mapear, var8.toArray());
   }

   public List<Agendamento> doDia(LocalDate var1) throws SQLException {
      return Jdbc.lista(
         "SELECT a.id_agendamento, a.data, a.hora_inicio, a.hora_fim, a.valor_total, a.observacoes, a.status, a.id_cliente, a.id_barbeiro, a.id_horario, c.nome AS cliente, b.nome AS barbeiro, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos, (SELECT COUNT(*) FROM pagamento p WHERE p.id_agendamento = a.id_agendamento    AND p.status IN ('APROVADO', 'PENDENTE')) AS pagamentos FROM agendamento a JOIN cliente c ON c.id_cliente = a.id_cliente JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro WHERE a.data = ? ORDER BY a.hora_inicio",
         this::mapear,
         var1
      );
   }

   public Agendamento buscar(int var1) throws SQLException {
      return Jdbc.um(
         "SELECT a.id_agendamento, a.data, a.hora_inicio, a.hora_fim, a.valor_total, a.observacoes, a.status, a.id_cliente, a.id_barbeiro, a.id_horario, c.nome AS cliente, b.nome AS barbeiro, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos, (SELECT COUNT(*) FROM pagamento p WHERE p.id_agendamento = a.id_agendamento    AND p.status IN ('APROVADO', 'PENDENTE')) AS pagamentos FROM agendamento a JOIN cliente c ON c.id_cliente = a.id_cliente JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro WHERE a.id_agendamento = ?",
         this::mapear,
         var1
      );
   }

   public List<Agendamento> proximos(int var1) throws SQLException {
      return Jdbc.lista(
         "SELECT a.id_agendamento, a.data, a.hora_inicio, a.hora_fim, a.valor_total, a.observacoes, a.status, a.id_cliente, a.id_barbeiro, a.id_horario, c.nome AS cliente, b.nome AS barbeiro, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos, (SELECT COUNT(*) FROM pagamento p WHERE p.id_agendamento = a.id_agendamento    AND p.status IN ('APROVADO', 'PENDENTE')) AS pagamentos FROM agendamento a JOIN cliente c ON c.id_cliente = a.id_cliente JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro WHERE a.status IN ('PENDENTE', 'CONFIRMADO') AND (a.data > CURDATE() OR (a.data = CURDATE() AND a.hora_fim >= CURTIME())) ORDER BY a.data, a.hora_inicio LIMIT ?",
         this::mapear,
         var1
      );
   }

   public List<Agendamento> semPagamento() throws SQLException {
      return Jdbc.lista(
         "SELECT a.id_agendamento, a.data, a.hora_inicio, a.hora_fim, a.valor_total, a.observacoes, a.status, a.id_cliente, a.id_barbeiro, a.id_horario, c.nome AS cliente, b.nome AS barbeiro, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos, (SELECT COUNT(*) FROM pagamento p WHERE p.id_agendamento = a.id_agendamento    AND p.status IN ('APROVADO', 'PENDENTE')) AS pagamentos FROM agendamento a JOIN cliente c ON c.id_cliente = a.id_cliente JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro WHERE a.status <> 'CANCELADO' AND NOT EXISTS (SELECT 1 FROM pagamento p WHERE p.id_agendamento = a.id_agendamento AND p.status IN ('APROVADO', 'PENDENTE')) ORDER BY a.data DESC, a.hora_inicio",
         this::mapear
      );
   }

   public Agendamento conflitoBarbeiro(int var1, LocalDate var2, LocalTime var3, LocalTime var4, int var5) throws SQLException {
      return this.conflito("a.id_barbeiro", var1, var2, var3, var4, var5);
   }

   public Agendamento conflitoCliente(int var1, LocalDate var2, LocalTime var3, LocalTime var4, int var5) throws SQLException {
      return this.conflito("a.id_cliente", var1, var2, var3, var4, var5);
   }

   private Agendamento conflito(String var1, int var2, LocalDate var3, LocalTime var4, LocalTime var5, int var6) throws SQLException {
      return Jdbc.um(
         "SELECT a.id_agendamento, a.data, a.hora_inicio, a.hora_fim, a.valor_total, a.observacoes, a.status, a.id_cliente, a.id_barbeiro, a.id_horario, c.nome AS cliente, b.nome AS barbeiro, (SELECT GROUP_CONCAT(s.nome ORDER BY s.nome SEPARATOR ' + ') FROM agendamento_servico x    JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = a.id_agendamento) AS servicos, (SELECT COUNT(*) FROM pagamento p WHERE p.id_agendamento = a.id_agendamento    AND p.status IN ('APROVADO', 'PENDENTE')) AS pagamentos FROM agendamento a JOIN cliente c ON c.id_cliente = a.id_cliente JOIN barbeiro b ON b.id_barbeiro = a.id_barbeiro WHERE "
            + var1
            + " = ? AND a.data = ? AND a.status <> 'CANCELADO' AND a.id_agendamento <> ? AND ? < a.hora_fim AND ? > a.hora_inicio LIMIT 1",
         this::mapear,
         var2,
         var3,
         var6,
         var4,
         var5
      );
   }

   public void salvar(Agendamento var1, List<Servico> var2) throws SQLException {
      Jdbc.transacao(
         var2x -> {
            if (var1.getId() == 0) {
               var1.setId(
                  Jdbc.inserir(
                     var2x,
                     "INSERT INTO agendamento (data, hora_inicio, hora_fim, valor_total, observacoes, status, id_cliente, id_barbeiro, id_horario) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                     var1.getData(),
                     var1.getHoraInicio(),
                     var1.getHoraFim(),
                     var1.getValorTotal(),
                     var1.getObservacoes(),
                     var1.getStatus(),
                     var1.getClienteId(),
                     var1.getBarbeiroId(),
                     var1.getHorarioId()
                  )
               );
            } else {
               Jdbc.executar(
                  var2x,
                  "UPDATE agendamento SET data = ?, hora_inicio = ?, hora_fim = ?, valor_total = ?, observacoes = ?, id_cliente = ?, id_barbeiro = ?, id_horario = ? WHERE id_agendamento = ?",
                  var1.getData(),
                  var1.getHoraInicio(),
                  var1.getHoraFim(),
                  var1.getValorTotal(),
                  var1.getObservacoes(),
                  var1.getClienteId(),
                  var1.getBarbeiroId(),
                  var1.getHorarioId(),
                  var1.getId()
               );
               Jdbc.executar(var2x, "DELETE FROM agendamento_servico WHERE id_agendamento = ?", var1.getId());
            }

            for (Servico var4 : var2) {
               Jdbc.executar(
                  var2x, "INSERT INTO agendamento_servico (id_agendamento, id_servico, preco) VALUES (?, ?, ?)", var1.getId(), var4.getId(), var4.getPreco()
               );
            }
         }
      );
   }

   public void atualizarStatus(int var1, StatusAgendamento var2) throws SQLException {
      Jdbc.executar("UPDATE agendamento SET status = ? WHERE id_agendamento = ?", var2, var1);
   }

   void atualizarStatus(Connection var1, int var2, StatusAgendamento var3) throws SQLException {
      Jdbc.executar(var1, "UPDATE agendamento SET status = ? WHERE id_agendamento = ?", var3, var2);
   }

   public void excluir(int var1) throws SQLException {
      Jdbc.executar("DELETE FROM agendamento WHERE id_agendamento = ?", var1);
   }

   public int contarHoje() throws SQLException {
      return Jdbc.inteiro("SELECT COUNT(*) FROM agendamento WHERE data = CURDATE() AND status <> 'CANCELADO'");
   }

   private Agendamento mapear(ResultSet var1) throws SQLException {
      Agendamento var2 = new Agendamento();
      var2.setId(var1.getInt("id_agendamento"));
      var2.setData(Jdbc.data(var1, "data"));
      var2.setHoraInicio(Jdbc.hora(var1, "hora_inicio"));
      var2.setHoraFim(Jdbc.hora(var1, "hora_fim"));
      var2.setValorTotal(var1.getBigDecimal("valor_total"));
      var2.setObservacoes(var1.getString("observacoes"));
      var2.setStatus(StatusAgendamento.valueOf(var1.getString("status")));
      var2.setClienteId(var1.getInt("id_cliente"));
      var2.setBarbeiroId(var1.getInt("id_barbeiro"));
      var2.setHorarioId(var1.getInt("id_horario"));
      var2.setClienteNome(var1.getString("cliente"));
      var2.setBarbeiroNome(var1.getString("barbeiro"));
      var2.setServicos(var1.getString("servicos"));
      var2.setPagamentosAtivos(var1.getInt("pagamentos"));
      return var2;
   }
}
