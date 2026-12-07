package br.com.barberdesk.dao;

import br.com.barberdesk.model.Servico;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ServicoDAO {
   public List<Servico> listar(boolean var1) throws SQLException {
      return Jdbc.lista("SELECT * FROM servico " + (var1 ? "WHERE ativo = TRUE " : "") + "ORDER BY nome", this::mapear);
   }

   public List<Servico> doAgendamento(int var1) throws SQLException {
      return Jdbc.lista(
         "SELECT s.id_servico, s.nome, s.duracao, s.descricao, x.preco, s.ativo FROM agendamento_servico x JOIN servico s ON s.id_servico = x.id_servico WHERE x.id_agendamento = ? ORDER BY s.nome",
         this::mapear,
         var1
      );
   }

   public void salvar(Servico var1) throws SQLException {
      var1.validar();
      if (var1.getId() == 0) {
         var1.setId(
            Jdbc.inserir(
               "INSERT INTO servico (nome, duracao, descricao, preco, ativo) VALUES (?, ?, ?, ?, ?)",
               var1.getNome().trim(),
               var1.getDuracao(),
               var1.getDescricao(),
               var1.getPreco(),
               var1.isAtivo()
            )
         );
      } else {
         Jdbc.executar(
            "UPDATE servico SET nome = ?, duracao = ?, descricao = ?, preco = ?, ativo = ? WHERE id_servico = ?",
            var1.getNome().trim(),
            var1.getDuracao(),
            var1.getDescricao(),
            var1.getPreco(),
            var1.isAtivo(),
            var1.getId()
         );
      }
   }

   public void definirAtivo(int var1, boolean var2) throws SQLException {
      Jdbc.executar("UPDATE servico SET ativo = ? WHERE id_servico = ?", var2, var1);
   }

   public void excluir(int var1) throws SQLException {
      Jdbc.executar("DELETE FROM servico WHERE id_servico = ?", var1);
   }

   public int contarAtivos() throws SQLException {
      return Jdbc.inteiro("SELECT COUNT(*) FROM servico WHERE ativo = TRUE");
   }

   private Servico mapear(ResultSet var1) throws SQLException {
      Servico var2 = new Servico();
      var2.setId(var1.getInt("id_servico"));
      var2.setNome(var1.getString("nome"));
      var2.setDuracao(var1.getInt("duracao"));
      var2.setDescricao(var1.getString("descricao"));
      var2.setPreco(var1.getBigDecimal("preco"));
      var2.setAtivo(var1.getBoolean("ativo"));
      return var2;
   }
}
