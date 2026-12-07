package br.com.barberdesk.dao;

import br.com.barberdesk.model.Configuracao;
import java.sql.SQLException;

public class ConfiguracaoDAO {
   public Configuracao carregar() throws SQLException {
      Configuracao var1 = Jdbc.um("SELECT * FROM configuracao WHERE id_config = 1", var0 -> {
         Configuracao var1x = new Configuracao();
         var1x.setNomeBarbearia(var0.getString("nome_barbearia"));
         var1x.setTelefone(var0.getString("telefone"));
         var1x.setEndereco(var0.getString("endereco"));
         return var1x;
      });
      return var1 == null ? new Configuracao() : var1;
   }

   public void salvar(Configuracao var1) throws SQLException {
      var1.validar();
      Jdbc.executar(
         "INSERT INTO configuracao (id_config, nome_barbearia, telefone, endereco) VALUES (1, ?, ?, ?) ON DUPLICATE KEY UPDATE nome_barbearia = VALUES(nome_barbearia), telefone = VALUES(telefone), endereco = VALUES(endereco)",
         var1.getNomeBarbearia().trim(),
         var1.getTelefone().trim(),
         var1.getEndereco().trim()
      );
   }
}
