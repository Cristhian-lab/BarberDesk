package br.com.barberdesk.dao;

import br.com.barberdesk.model.Cliente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ClienteDAO {
   private static final String SELECT = "SELECT id_cliente, nome, telefone, email, data_nascimento, observacoes, data_cadastro FROM cliente ";

   public List<Cliente> listar(String var1) throws SQLException {
      String var2 = "%" + (var1 == null ? "" : var1.trim()) + "%";
      return Jdbc.lista(
         "SELECT id_cliente, nome, telefone, email, data_nascimento, observacoes, data_cadastro FROM cliente WHERE nome LIKE ? OR telefone LIKE ? OR COALESCE(email, '') LIKE ? ORDER BY nome",
         this::mapear,
         var2,
         var2,
         var2
      );
   }

   public void salvar(Cliente var1) throws SQLException {
      var1.validar();
      if (var1.getId() == 0) {
         var1.setId(
            Jdbc.inserir(
               "INSERT INTO cliente (nome, telefone, email, data_nascimento, observacoes) VALUES (?, ?, ?, ?, ?)",
               var1.getNome().trim(),
               var1.getTelefone(),
               var1.getEmail(),
               var1.getDataNascimento(),
               var1.getObservacoes()
            )
         );
      } else {
         Jdbc.executar(
            "UPDATE cliente SET nome = ?, telefone = ?, email = ?, data_nascimento = ?, observacoes = ? WHERE id_cliente = ?",
            var1.getNome().trim(),
            var1.getTelefone(),
            var1.getEmail(),
            var1.getDataNascimento(),
            var1.getObservacoes(),
            var1.getId()
         );
      }
   }

   public void excluir(int var1) throws SQLException {
      Jdbc.executar("DELETE FROM cliente WHERE id_cliente = ?", var1);
   }

   public int contar() throws SQLException {
      return Jdbc.inteiro("SELECT COUNT(*) FROM cliente");
   }

   private Cliente mapear(ResultSet var1) throws SQLException {
      Cliente var2 = new Cliente();
      var2.setId(var1.getInt("id_cliente"));
      var2.setNome(var1.getString("nome"));
      var2.setTelefone(var1.getString("telefone"));
      var2.setEmail(var1.getString("email"));
      var2.setDataNascimento(Jdbc.data(var1, "data_nascimento"));
      var2.setObservacoes(var1.getString("observacoes"));
      var2.setDataCadastro(Jdbc.dataHora(var1, "data_cadastro"));
      return var2;
   }
}
