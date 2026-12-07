package br.com.barberdesk.model;

public class Usuario {
   private int id;
   private Integer barbeiroId;
   private String barbeiroNome;
   private String nome;
   private String email;
   private String telefone;
   private Usuario.Perfil perfil = Usuario.Perfil.BARBEIRO;
   private boolean ativo = true;

   public void validar() {
      if (this.nome == null || this.nome.isBlank()) {
         throw new IllegalArgumentException("Informe o nome do usuário.");
      } else if (this.email == null || !this.email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
         throw new IllegalArgumentException("Informe um e-mail válido.");
      } else if (this.telefone == null || this.telefone.isBlank() || this.telefone.contains("_")) {
         throw new IllegalArgumentException("Informe o telefone completo.");
      }
   }

   public boolean isAdmin() {
      return this.perfil == Usuario.Perfil.ADMIN;
   }

   public int getId() {
      return this.id;
   }

   public void setId(int var1) {
      this.id = var1;
   }

   public Integer getBarbeiroId() {
      return this.barbeiroId;
   }

   public void setBarbeiroId(Integer var1) {
      this.barbeiroId = var1;
   }

   public String getBarbeiroNome() {
      return this.barbeiroNome;
   }

   public void setBarbeiroNome(String var1) {
      this.barbeiroNome = var1;
   }

   public String getNome() {
      return this.nome;
   }

   public void setNome(String var1) {
      this.nome = var1;
   }

   public String getEmail() {
      return this.email;
   }

   public void setEmail(String var1) {
      this.email = var1;
   }

   public String getTelefone() {
      return this.telefone;
   }

   public void setTelefone(String var1) {
      this.telefone = var1;
   }

   public Usuario.Perfil getPerfil() {
      return this.perfil;
   }

   public void setPerfil(Usuario.Perfil var1) {
      this.perfil = var1;
   }

   public boolean isAtivo() {
      return this.ativo;
   }

   public void setAtivo(boolean var1) {
      this.ativo = var1;
   }

   public static enum Perfil {
      ADMIN("Administrador"),
      BARBEIRO("Barbeiro");

      private final String rotulo;

      private Perfil(String var3) {
         this.rotulo = var3;
      }

      @Override
      public String toString() {
         return this.rotulo;
      }
   }
}
