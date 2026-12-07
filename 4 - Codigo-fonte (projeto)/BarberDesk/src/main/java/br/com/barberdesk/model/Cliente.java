package br.com.barberdesk.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Cliente {
   private int id;
   private String nome;
   private String telefone;
   private String email;
   private LocalDate dataNascimento;
   private String observacoes;
   private LocalDateTime dataCadastro;

   public void validar() {
      if (this.nome == null || this.nome.isBlank()) {
         throw new IllegalArgumentException("Informe o nome do cliente.");
      } else if (this.telefone == null || this.telefone.isBlank() || this.telefone.contains("_")) {
         throw new IllegalArgumentException("Informe o telefone completo do cliente (RN10).");
      } else if (this.email != null && !this.email.isBlank() && !this.email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
         throw new IllegalArgumentException("E-mail inválido.");
      } else if (this.dataNascimento != null && this.dataNascimento.isAfter(LocalDate.now())) {
         throw new IllegalArgumentException("A data de nascimento não pode estar no futuro.");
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

   public String getEmail() {
      return this.email;
   }

   public void setEmail(String var1) {
      this.email = var1;
   }

   public LocalDate getDataNascimento() {
      return this.dataNascimento;
   }

   public void setDataNascimento(LocalDate var1) {
      this.dataNascimento = var1;
   }

   public String getObservacoes() {
      return this.observacoes;
   }

   public void setObservacoes(String var1) {
      this.observacoes = var1;
   }

   public LocalDateTime getDataCadastro() {
      return this.dataCadastro;
   }

   public void setDataCadastro(LocalDateTime var1) {
      this.dataCadastro = var1;
   }

   @Override
   public String toString() {
      return this.nome + "  ·  " + this.telefone;
   }
}
