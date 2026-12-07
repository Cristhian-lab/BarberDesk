package br.com.barberdesk.model;

import java.time.LocalTime;

public class HorarioFuncionamento {
   private int id;
   private int diaSemana;
   private String dia;
   private LocalTime horaInicio;
   private LocalTime horaFim;
   private boolean ativo;

   public void validar() {
      if (this.horaInicio == null || this.horaFim == null) {
         throw new IllegalArgumentException("Informe os horários de abertura e fechamento.");
      } else if (!this.horaFim.isAfter(this.horaInicio)) {
         throw new IllegalArgumentException("O fechamento deve ser depois da abertura.");
      }
   }

   public boolean comporta(LocalTime var1, LocalTime var2) {
      return this.ativo && !var1.isBefore(this.horaInicio) && !var2.isAfter(this.horaFim);
   }

   public int getId() {
      return this.id;
   }

   public void setId(int var1) {
      this.id = var1;
   }

   public int getDiaSemana() {
      return this.diaSemana;
   }

   public void setDiaSemana(int var1) {
      this.diaSemana = var1;
   }

   public String getDia() {
      return this.dia;
   }

   public void setDia(String var1) {
      this.dia = var1;
   }

   public LocalTime getHoraInicio() {
      return this.horaInicio;
   }

   public void setHoraInicio(LocalTime var1) {
      this.horaInicio = var1;
   }

   public LocalTime getHoraFim() {
      return this.horaFim;
   }

   public void setHoraFim(LocalTime var1) {
      this.horaFim = var1;
   }

   public boolean isAtivo() {
      return this.ativo;
   }

   public void setAtivo(boolean var1) {
      this.ativo = var1;
   }
}
