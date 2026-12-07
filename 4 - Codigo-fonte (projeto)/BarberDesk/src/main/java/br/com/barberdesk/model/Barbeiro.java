package br.com.barberdesk.model;

public class Barbeiro {
   private int id;
   private String nome;
   private String telefone;
   private String especialidade;
   private boolean ativo = true;

   public void validar() {
      if (this.nome == null || this.nome.isBlank()) {
         throw new IllegalArgumentException("Informe o nome do barbeiro.");
      } else if (this.telefone == null || this.telefone.isBlank() || this.telefone.contains("_")) {
         throw new IllegalArgumentException("Informe o telefone completo do barbeiro.");
      } else if (this.especialidade == null || this.especialidade.isBlank()) {
         throw new IllegalArgumentException("Informe a especialidade.");
      }
   }

   public int getId() {
      return this.id;
   }

   public void setId(int var1) {
      this.id = var1;
   }

   public String getNome() {
      return this.nome;
   }

   public void setNome(String var1) {
      this.nome = var1;
   }

   public String getTelefone() {
      return this.telefone;
   }

   public void setTelefone(String var1) {
      this.telefone = var1;
   }

   public String getEspecialidade() {
      return this.especialidade;
   }

   public void setEspecialidade(String var1) {
      this.especialidade = var1;
   }

   public boolean isAtivo() {
      return this.ativo;
   }

   public void setAtivo(boolean var1) {
      this.ativo = var1;
   }

   @Override
   public String toString() {
      return this.nome;
   }
}
