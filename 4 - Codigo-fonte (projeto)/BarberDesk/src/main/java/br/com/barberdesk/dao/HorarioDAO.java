package br.com.barberdesk.dao;

import br.com.barberdesk.model.HorarioFuncionamento;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class HorarioDAO {
   public List<HorarioFuncionamento> listar() throws SQLException {
      return Jdbc.lista("SELECT * FROM horario_funcionamento ORDER BY dia_semana", this::mapear);
   }

   public HorarioFuncionamento doDia(int var1) throws SQLException {
      return Jdbc.um("SELECT * FROM horario_funcionamento WHERE dia_semana = ?", this::mapear, var1);
   }

   public void atualizar(HorarioFuncionamento var1) throws SQLException {
      var1.validar();
      Jdbc.executar(
         "UPDATE horario_funcionamento SET hora_inicio = ?, hora_fim = ?, ativo = ? WHERE id_horario = ?",
         var1.getHoraInicio(),
         var1.getHoraFim(),
         var1.isAtivo(),
         var1.getId()
      );
   }

   private HorarioFuncionamento mapear(ResultSet var1) throws SQLException {
      HorarioFuncionamento var2 = new HorarioFuncionamento();
      var2.setId(var1.getInt("id_horario"));
      var2.setDiaSemana(var1.getInt("dia_semana"));
      var2.setDia(var1.getString("dia"));
      var2.setHoraInicio(Jdbc.hora(var1, "hora_inicio"));
      var2.setHoraFim(Jdbc.hora(var1, "hora_fim"));
      var2.setAtivo(var1.getBoolean("ativo"));
      return var2;
   }
}
