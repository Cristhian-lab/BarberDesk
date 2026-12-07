package br.com.barberdesk.model;

import java.math.BigDecimal;

public class Servico {
   private int id;
   private String nome;
   private int duracao;
   private String descricao;
   private BigDecimal preco = BigDecimal.ZERO;
   private boolean ativo = true;

   public void validar() {
      if (this.nome == null || this.nome.isBlank()) {
         throw new IllegalArgumentException("Informe o nome do serviço.");
      } else if (this.duracao <= 0) {
         throw new IllegalArgumentException("A duração deve ser maior que zero.");
      } else if (this.preco == null || this.preco.signum() < 0) {
         throw new IllegalArgumentException("O preço não pode ser negativo (RN09).");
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

   public int getDuracao() {
      return this.duracao;
   }

   public void setDuracao(int var1) {
      this.duracao = var1;
   }

   public String getDescricao() {
      return this.descricao;
   }

   public void setDescricao(String var1) {
      this.descricao = var1;
   }

   public BigDecimal getPreco() {
      return this.preco;
   }

   public void setPreco(BigDecimal var1) {
      this.preco = var1;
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
