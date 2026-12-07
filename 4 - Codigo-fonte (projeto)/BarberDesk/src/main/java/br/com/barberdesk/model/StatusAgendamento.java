package br.com.barberdesk.model;

public enum StatusAgendamento {
   PENDENTE("Pendente"),
   CONFIRMADO("Confirmado"),
   CONCLUIDO("Concluído"),
   CANCELADO("Cancelado");

   private final String rotulo;

   private StatusAgendamento(String var3) {
      this.rotulo = var3;
   }

   public boolean emAberto() {
      return this == PENDENTE || this == CONFIRMADO;
   }

   @Override
   public String toString() {
      return this.rotulo;
   }
}
