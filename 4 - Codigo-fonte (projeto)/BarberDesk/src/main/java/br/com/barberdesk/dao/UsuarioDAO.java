package br.com.barberdesk.dao;

import br.com.barberdesk.model.Usuario;
import br.com.barberdesk.util.PasswordUtil;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UsuarioDAO {
   private static final String SELECT = "SELECT u.*, b.nome AS barbeiro FROM usuario u LEFT JOIN barbeiro b ON b.id_barbeiro = u.id_barbeiro ";

   public Usuario autenticar(String var1, String var2) throws SQLException {
      String var3 = var1 == null ? "" : var1.trim();

      record Registro(Usuario usuario, String hash) {
      }

      Registro var4 = Jdbc.um(
         "SELECT u.*, b.nome AS barbeiro FROM usuario u LEFT JOIN barbeiro b ON b.id_barbeiro = u.id_barbeiro WHERE (LOWER(u.email) = LOWER(?) OR u.telefone = ?) AND u.ativo = TRUE",
         var1x -> new Registro(this.mapear(var1x), var1x.getString("senha_hash")),
         var3,
         var3
      );
      if (var4 != null && PasswordUtil.verificar(var2, var4.hash())) {
         if (PasswordUtil.precisaAtualizar(var4.hash())) {
            this.alterarSenha(var4.usuario().getId(), var2);
         }

         return var4.usuario();
      } else {
         return null;
      }
   }

   public List<Usuario> listar() throws SQLException {
      return Jdbc.lista("SELECT u.*, b.nome AS barbeiro FROM usuario u LEFT JOIN barbeiro b ON b.id_barbeiro = u.id_barbeiro ORDER BY u.nome", this::mapear);
   }

   public void salvar(Usuario var1, String var2) throws SQLException {
      var1.validar();
      if (var1.getId() == 0) {
         validarSenha(var2);
         var1.setId(
            Jdbc.inserir(
               "INSERT INTO usuario (id_barbeiro, nome, email, telefone, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?, ?, ?)",
               var1.getBarbeiroId(),
               var1.getNome().trim(),
               var1.getEmail().trim(),
               var1.getTelefone(),
               PasswordUtil.hash(var2),
               var1.getPerfil(),
               var1.isAtivo()
            )
         );
      } else {
         Jdbc.executar(
            "UPDATE usuario SET id_barbeiro = ?, nome = ?, email = ?, telefone = ?, perfil = ?, ativo = ? WHERE id_usuario = ?",
            var1.getBarbeiroId(),
            var1.getNome().trim(),
            var1.getEmail().trim(),
            var1.getTelefone(),
            var1.getPerfil(),
            var1.isAtivo(),
            var1.getId()
         );
      }
   }

   public void alterarSenha(int var1, String var2) throws SQLException {
      validarSenha(var2);
      Jdbc.executar("UPDATE usuario SET senha_hash = ? WHERE id_usuario = ?", PasswordUtil.hash(var2), var1);
   }

   public boolean senhaConfere(int var1, String var2) throws SQLException {
      String var3 = Jdbc.um("SELECT senha_hash FROM usuario WHERE id_usuario = ?", var0 -> var0.getString(1), var1);
      return PasswordUtil.verificar(var2, var3);
   }

   public void definirAtivo(int var1, boolean var2) throws SQLException {
      Jdbc.executar("UPDATE usuario SET ativo = ? WHERE id_usuario = ?", var2, var1);
   }

   private static void validarSenha(String var0) {
      if (var0 == null || var0.length() < 6) {
         throw new IllegalArgumentException("A senha deve ter pelo menos 6 caracteres.");
      }
   }

   private Usuario mapear(ResultSet var1) throws SQLException {
      Usuario var2 = new Usuario();
      var2.setId(var1.getInt("id_usuario"));
      int var3 = var1.getInt("id_barbeiro");
      var2.setBarbeiroId(var1.wasNull() ? null : var3);
      var2.setBarbeiroNome(var1.getString("barbeiro"));
      var2.setNome(var1.getString("nome"));
      var2.setEmail(var1.getString("email"));
      var2.setTelefone(var1.getString("telefone"));
      var2.setPerfil(Usuario.Perfil.valueOf(var1.getString("perfil")));
      var2.setAtivo(var1.getBoolean("ativo"));
      return var2;
   }
}
