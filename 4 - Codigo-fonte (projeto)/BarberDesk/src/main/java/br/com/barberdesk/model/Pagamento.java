package br.com.barberdesk.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Pagamento {
   public static final String[] FORMAS = new String[]{"Pix", "Dinheiro", "Cartão de débito", "Cartão de crédito"};
   private int id;
   private BigDecimal valor = BigDecimal.ZERO;
   private StatusPagamento status = StatusPagamento.APROVADO;
   private String formaPagamento;
   private LocalDate dataPagamento = LocalDate.now();
   private int agendamentoId;
   private String clienteNome;
   private String servicos;

   public void validar() {
      if (this.agendamentoId == 0) {
         throw new IllegalArgumentException("Selecione o agendamento.");
      } else if (this.valor == null || this.valor.signum() < 0) {
         throw new IllegalArgumentException("Valor inválido.");
      } else if (this.formaPagamento == null || this.formaPagamento.isBlank()) {
         throw new IllegalArgumentException("Selecione a forma de pagamento.");
      } else if (this.dataPagamento == null) {
         throw new IllegalArgumentException("Informe a data do pagamento.");
      }
   }

   public int getId() {
      return this.id;
   }

   public void setId(int var1) {
      this.id = var1;
   }

   public BigDecimal getValor() {
      return this.valor;
   }

   public void setValor(BigDecimal var1) {
      this.valor = var1;
   }

   public StatusPagamento getStatus() {
      return this.status;
   }

   public void setStatus(StatusPagamento var1) {
      this.status = var1;
   }

   public String getFormaPagamento() {
      return this.formaPagamento;
   }

   public void setFormaPagamento(String var1) {
      this.formaPagamento = var1;
   }

   public LocalDate getDataPagamento() {
      return this.dataPagamento;
   }

   public void setDataPagamento(LocalDate var1) {
      this.dataPagamento = var1;
   }

   public int getAgendamentoId() {
      return this.agendamentoId;
   }

   public void setAgendamentoId(int var1) {
      this.agendamentoId = var1;
   }

   public String getClienteNome() {
      return this.clienteNome;
   }

   public void setClienteNome(String var1) {
      this.clienteNome = var1;
   }

   public String getServicos() {
      return this.servicos;
   }

   public void setServicos(String var1) {
      this.servicos = var1;
   }
}
