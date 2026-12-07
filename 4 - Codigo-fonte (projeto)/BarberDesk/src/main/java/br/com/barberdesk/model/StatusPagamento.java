package br.com.barberdesk.model;

public enum StatusPagamento {
   PENDENTE("Pendente"),
   APROVADO("Aprovado"),
   CANCELADO("Cancelado"),
   ESTORNADO("Estornado");

   private final String rotulo;

   private StatusPagamento(String var3) {
      this.rotulo = var3;
   }

   @Override
   public String toString() {
      return this.rotulo;
   }
}
