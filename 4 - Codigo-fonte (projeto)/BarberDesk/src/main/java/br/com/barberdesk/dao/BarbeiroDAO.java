package br.com.barberdesk.dao;

import br.com.barberdesk.model.Barbeiro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BarbeiroDAO {
   public List<Barbeiro> listar(boolean var1) throws SQLException {
      return Jdbc.lista("SELECT * FROM barbeiro " + (var1 ? "WHERE ativo = TRUE " : "") + "ORDER BY nome", this::mapear);
   }

   public void salvar(Barbeiro var1) throws SQLException {
      var1.validar();
      if (var1.getId() == 0) {
         var1.setId(
            Jdbc.inserir(
               "INSERT INTO barbeiro (nome, telefone, especialidade, ativo) VALUES (?, ?, ?, ?)",
               var1.getNome().trim(),
               var1.getTelefone(),
               var1.getEspecialidade().trim(),
               var1.isAtivo()
            )
         );
      } else {
         Jdbc.executar(
            "UPDATE barbeiro SET nome = ?, telefone = ?, especialidade = ?, ativo = ? WHERE id_barbeiro = ?",
            var1.getNome().trim(),
            var1.getTelefone(),
            var1.getEspecialidade().trim(),
            var1.isAtivo(),
            var1.getId()
         );
      }
   }

   public void definirAtivo(int var1, boolean var2) throws SQLException {
      Jdbc.executar("UPDATE barbeiro SET ativo = ? WHERE id_barbeiro = ?", var2, var1);
   }

   public void excluir(int var1) throws SQLException {
      Jdbc.executar("DELETE FROM barbeiro WHERE id_barbeiro = ?", var1);
   }

   private Barbeiro mapear(ResultSet var1) throws SQLException {
      Barbeiro var2 = new Barbeiro();
      var2.setId(var1.getInt("id_barbeiro"));
      var2.setNome(var1.getString("nome"));
      var2.setTelefone(var1.getString("telefone"));
      var2.setEspecialidade(var1.getString("especialidade"));
      var2.setAtivo(var1.getBoolean("ativo"));
      return var2;
   }
}
