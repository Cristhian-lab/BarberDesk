package br.com.barberdesk.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Agendamento {
   private int id;
   private LocalDate data;
   private LocalTime horaInicio;
   private LocalTime horaFim;
   private BigDecimal valorTotal = BigDecimal.ZERO;
   private String observacoes;
   private StatusAgendamento status = StatusAgendamento.PENDENTE;
   private int clienteId;
   private int barbeiroId;
   private int horarioId;
   private String clienteNome;
   private String barbeiroNome;
   private String servicos;
   private int pagamentosAtivos;

   public boolean sobrepoe(LocalTime var1, LocalTime var2) {
      return var1.isBefore(this.horaFim) && var2.isAfter(this.horaInicio);
   }

   public int getId() {
      return this.id;
   }

   public void setId(int var1) {
      this.id = var1;
   }

   public LocalDate getData() {
      return this.data;
   }

   public void setData(LocalDate var1) {
      this.data = var1;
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

   public BigDecimal getValorTotal() {
      return this.valorTotal;
   }

   public void setValorTotal(BigDecimal var1) {
      this.valorTotal = var1;
   }

   public String getObservacoes() {
      return this.observacoes;
   }

   public void setObservacoes(String var1) {
      this.observacoes = var1;
   }

   public StatusAgendamento getStatus() {
      return this.status;
   }

   public void setStatus(StatusAgendamento var1) {
      this.status = var1;
   }

   public int getClienteId() {
      return this.clienteId;
   }

   public void setClienteId(int var1) {
      this.clienteId = var1;
   }

   public int getBarbeiroId() {
      return this.barbeiroId;
   }

   public void setBarbeiroId(int var1) {
      this.barbeiroId = var1;
   }

   public int getHorarioId() {
      return this.horarioId;
   }

   public void setHorarioId(int var1) {
      this.horarioId = var1;
   }

   public String getClienteNome() {
      return this.clienteNome;
   }

   public void setClienteNome(String var1) {
      this.clienteNome = var1;
   }

   public String getBarbeiroNome() {
      return this.barbeiroNome;
   }

   public void setBarbeiroNome(String var1) {
      this.barbeiroNome = var1;
   }

   public String getServicos() {
      return this.servicos == null ? "" : this.servicos;
   }

   public void setServicos(String var1) {
      this.servicos = var1;
   }

   public int getPagamentosAtivos() {
      return this.pagamentosAtivos;
   }

   public void setPagamentosAtivos(int var1) {
      this.pagamentosAtivos = var1;
   }

   @Override
   public String toString() {
      return String.format(
         new Locale("pt", "BR"),
         "#%03d · %s %s · %s · R$ %,.2f",
         this.id,
         this.data.format(DateTimeFormatter.ofPattern("dd/MM")),
         this.horaInicio,
         this.clienteNome,
         this.valorTotal
      );
   }
}
