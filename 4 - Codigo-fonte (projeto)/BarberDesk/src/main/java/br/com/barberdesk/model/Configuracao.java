package br.com.barberdesk.model;

public class Configuracao {
   private String nomeBarbearia = "Barbearia";
   private String telefone = "";
   private String endereco = "";

   public void validar() {
      if (this.nomeBarbearia == null || this.nomeBarbearia.isBlank()) {
         throw new IllegalArgumentException("Informe o nome da barbearia.");
      } else if (this.telefone == null || this.telefone.isBlank()) {
         throw new IllegalArgumentException("Informe o telefone.");
      } else if (this.endereco == null || this.endereco.isBlank()) {
         throw new IllegalArgumentException("Informe o endereço.");
      }
   }

   public String getNomeBarbearia() {
      return this.nomeBarbearia;
   }

   public void setNomeBarbearia(String var1) {
      this.nomeBarbearia = var1;
   }

   public String getTelefone() {
      return this.telefone;
   }

   public void setTelefone(String var1) {
      this.telefone = var1;
   }

   public String getEndereco() {
      return this.endereco;
   }

   public void setEndereco(String var1) {
      this.endereco = var1;
   }
}
