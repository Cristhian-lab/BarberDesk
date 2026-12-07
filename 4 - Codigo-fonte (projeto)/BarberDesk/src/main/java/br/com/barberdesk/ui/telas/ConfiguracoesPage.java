package br.com.barberdesk.ui.telas;

import br.com.barberdesk.config.BancoEmbutido;
import br.com.barberdesk.config.Database;
import br.com.barberdesk.dao.BarbeiroDAO;
import br.com.barberdesk.dao.ConfiguracaoDAO;
import br.com.barberdesk.dao.UsuarioDAO;
import br.com.barberdesk.model.Barbeiro;
import br.com.barberdesk.model.Configuracao;
import br.com.barberdesk.model.Usuario;
import br.com.barberdesk.service.BackupService;
import br.com.barberdesk.ui.LoginFrame;
import br.com.barberdesk.ui.MainFrame;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Card;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.Pagina;
import br.com.barberdesk.ui.componentes.PaginaTabela;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ConfiguracoesPage extends JPanel implements Pagina {
   private final MainFrame janela;
   private final JTextField nome = new JTextField(30);
   private final JTextField telefone = new JTextField(30);
   private final JTextField endereco = new JTextField(30);
   private final ConfiguracoesPage.UsuariosPanel usuarios;

   public ConfiguracoesPage(MainFrame var1) {
      super(new BorderLayout(0, 18));
      this.janela = var1;
      this.setOpaque(false);
      this.usuarios = new ConfiguracoesPage.UsuariosPanel(var1.getUsuario());
      JPanel var2 = new JPanel();
      var2.setLayout(new BoxLayout(var2, 1));
      var2.setOpaque(false);
      var2.add(Theme.titulo("Configurações", 22.0F));
      var2.add(Box.createVerticalStrut(4));
      var2.add(Theme.suave("Dados da barbearia, usuários do sistema e cópias de segurança."));
      JTabbedPane var3 = new JTabbedPane();
      var3.putClientProperty("JTabbedPane.tabType", "underlined");
      var3.addTab("Dados da barbearia", this.abaDados());
      var3.addTab("Usuários", this.usuarios);
      var3.addTab("Banco de dados e backup", this.abaBackup());
      var3.addChangeListener(var2x -> {
         if (var3.getSelectedComponent() == this.usuarios) {
            this.usuarios.recarregar();
         }
      });
      this.add(var2, "North");
      this.add(var3, "Center");
   }

   @Override
   public void aoExibir() {
      UI.executar(this, () -> {
         Configuracao var1 = new ConfiguracaoDAO().carregar();
         this.nome.setText(var1.getNomeBarbearia());
         this.telefone.setText(var1.getTelefone());
         this.endereco.setText(var1.getEndereco());
      });
      this.usuarios.recarregar();
   }

   private JComponent abaDados() {
      Card var1 = new Card(null, 24);
      var1.setLayout(new BoxLayout(var1, 1));
      campo(var1, "Nome da barbearia", this.nome);
      campo(var1, "Telefone", this.telefone);
      campo(var1, "Endereço", this.endereco);
      JButton var2 = Theme.botao("Salvar alterações", Icone.Tipo.CHECK, Theme.Estilo.PRIMARIO);
      var2.setAlignmentX(0.0F);
      var2.addActionListener(var1x -> {
         Configuracao var2x = new Configuracao();
         var2x.setNomeBarbearia(this.nome.getText());
         var2x.setTelefone(this.telefone.getText());
         var2x.setEndereco(this.endereco.getText());
         if (UI.executar(this, () -> new ConfiguracaoDAO().salvar(var2x))) {
            this.janela.atualizarNomeBarbearia();
            UI.info(this, "Dados da barbearia salvos.");
         }
      });
      var1.add(var2);
      return envolver(var1);
   }

   private JComponent abaBackup() {
      Card var1 = new Card(null, 24);
      var1.setLayout(new BoxLayout(var1, 1));
      JLabel var2 = Theme.titulo("Conexão atual", 15.0F);
      var2.setAlignmentX(0.0F);
      var1.add(var2);
      var1.add(Box.createVerticalStrut(6));
      boolean var3 = BancoEmbutido.disponivel();
      JLabel var4 = Theme.suave(
         var3
            ? "<html>Banco embutido (MariaDB/MySQL), ligado automaticamente pelo BarberDesk.<br>Dados em: " + BancoEmbutido.pastaDados() + "</html>"
            : "MySQL: " + Database.descricaoConexao()
      );
      var4.setAlignmentX(0.0F);
      var1.add(var4);
      var1.add(Box.createVerticalStrut(10));
      JButton var5 = Theme.botao("Alterar conexão", Icone.Tipo.CONFIG, Theme.Estilo.SECUNDARIO);
      var5.setAlignmentX(0.0F);
      var5.setVisible(!var3);
      var5.addActionListener(var1x -> {
         if (LoginFrame.ConexaoDialog.pedir(this, null)) {
            UI.info(this, "Conexão alterada. Faça login novamente.");
            this.janela.dispose();
            new LoginFrame().setVisible(true);
         }
      });
      var1.add(var5);
      var1.add(Box.createVerticalStrut(28));
      JLabel var6 = Theme.titulo("Backup", 15.0F);
      var6.setAlignmentX(0.0F);
      var1.add(var6);
      var1.add(Box.createVerticalStrut(6));
      JLabel var7 = Theme.suave(
         "<html>Gera um arquivo .sql com todos os dados (clientes, agendamentos, pagamentos...).<br>Guarde-o em um pendrive ou na nuvem — evita a perda de dados citada na análise SWOT.</html>"
      );
      var7.setAlignmentX(0.0F);
      var1.add(var7);
      var1.add(Box.createVerticalStrut(12));
      JPanel var8 = new JPanel();
      var8.setLayout(new BoxLayout(var8, 0));
      var8.setOpaque(false);
      var8.setAlignmentX(0.0F);
      JButton var9 = Theme.botao("Gerar backup", Icone.Tipo.DOWNLOAD, Theme.Estilo.PRIMARIO);
      JButton var10 = Theme.botao("Restaurar backup", Icone.Tipo.UPLOAD, Theme.Estilo.PERIGO);
      var9.addActionListener(var1x -> this.gerarBackup());
      var10.addActionListener(var1x -> this.restaurarBackup());
      var8.add(var9);
      var8.add(Box.createHorizontalStrut(10));
      var8.add(var10);
      var1.add(var8);
      return envolver(var1);
   }

   private void gerarBackup() {
      JFileChooser var1 = new JFileChooser();
      var1.setFileFilter(new FileNameExtensionFilter("Script SQL (*.sql)", "sql"));
      var1.setSelectedFile(new File("backup_barberdesk_" + LocalDate.now() + ".sql"));
      if (var1.showSaveDialog(this) == 0) {
         File var2 = var1.getSelectedFile().getName().endsWith(".sql") ? var1.getSelectedFile() : new File(var1.getSelectedFile() + ".sql");
         UI.executar(this, () -> {
            int var2x = new BackupService().gerar(var2.toPath());
            UI.info(this, "Backup gerado com " + var2x + " registros:\n" + var2.getAbsolutePath());
         });
      }
   }

   private void restaurarBackup() {
      JFileChooser var1 = new JFileChooser();
      var1.setFileFilter(new FileNameExtensionFilter("Backup BarberDesk (*.sql)", "sql"));
      if (var1.showOpenDialog(this) == 0) {
         if (UI.confirmar(this, "ATENÇÃO: todos os dados atuais serão substituídos pelos do backup.\nDeseja continuar?")) {
            if (UI.executar(this, () -> new BackupService().restaurar(var1.getSelectedFile().toPath()))) {
               UI.info(this, "Backup restaurado. Faça login novamente.");
               this.janela.dispose();
               new LoginFrame().setVisible(true);
            }
         }
      }
   }

   private static void campo(JPanel var0, String var1, JTextField var2) {
      JLabel var3 = new JLabel(var1);
      var3.setFont(Theme.fonte(1, 12.0F));
      var3.setAlignmentX(0.0F);
      var2.setAlignmentX(0.0F);
      var2.setMaximumSize(new Dimension(520, 38));
      var0.add(var3);
      var0.add(Box.createVerticalStrut(6));
      var0.add(var2);
      var0.add(Box.createVerticalStrut(16));
   }

   private static JComponent envolver(JComponent var0) {
      JPanel var1 = new JPanel(new BorderLayout());
      var1.setOpaque(false);
      var1.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
      var1.add(var0, "North");
      return var1;
   }

   private static class UsuariosPanel extends PaginaTabela<Usuario> {
      private final Usuario logado;

      UsuariosPanel(Usuario var1) {
         super(
            "Usuários",
            "Quem pode entrar no sistema. Administradores acessam todas as telas.",
            "Nome",
            "E-mail",
            "Telefone",
            "Perfil",
            "Barbeiro vinculado",
            "Status"
         );
         this.logado = var1;
         this.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
         this.botaoTopo("Novo usuário", Icone.Tipo.MAIS, Theme.Estilo.PRIMARIO, () -> this.formulario(null));
         this.acaoSelecionado("Editar", Icone.Tipo.EDITAR, Theme.Estilo.SECUNDARIO, this::formulario);
         this.acaoSelecionado("Redefinir senha", Icone.Tipo.CHAVE, Theme.Estilo.SECUNDARIO, this::redefinirSenha);
         this.acaoSelecionado("Ativar / Desativar", Icone.Tipo.CHECK, Theme.Estilo.SECUNDARIO, var2 -> {
            if (var2.getId() == var1.getId()) {
               UI.info(this, "Você não pode desativar o seu próprio usuário.");
            } else {
               if (UI.executar(this, () -> new UsuarioDAO().definirAtivo(var2.getId(), !var2.isAtivo()))) {
                  this.recarregar();
               }
            }
         });
      }

      @Override
      protected List<Usuario> carregar() throws Exception {
         return new UsuarioDAO().listar();
      }

      protected Object[] linha(Usuario var1) {
         return new Object[]{var1.getNome(), var1.getEmail(), var1.getTelefone(), var1.getPerfil(), var1.getBarbeiroNome(), var1.isAtivo()};
      }

      protected void aoDuploClique(Usuario var1) {
         this.formulario(var1);
      }

      private void formulario(Usuario var1) {
         Usuario var2 = var1 == null ? new Usuario() : var1;
         ArrayList var3 = new ArrayList();
         var3.add("Nenhum");
         if (UI.executar(this, () -> var3.addAll(new BarbeiroDAO().listar(false)))) {
            Formulario var4 = new Formulario(this, var1 == null ? "Novo usuário" : "Editar usuário", "O login é feito pelo e-mail ou telefone.");
            JTextField var5 = var4.texto("Nome *", var2.getNome());
            JTextField var6 = var4.texto("E-mail *", var2.getEmail());
            JFormattedTextField var7 = var4.telefone("Telefone *", var2.getTelefone());
            JComboBox var8 = var4.combo("Perfil *", List.of(Usuario.Perfil.values()), var2.getPerfil());
            JComboBox var9 = var4.combo("Barbeiro vinculado", var3, null);

            for (Object var11 : var3) {
               if (var11 instanceof Barbeiro var12 && var2.getBarbeiroId() != null && var12.getId() == var2.getBarbeiroId()) {
                  var9.setSelectedItem(var11);
               }
            }

            JPasswordField var13 = var1 == null ? var4.senha("Senha * (mínimo 6 caracteres)") : null;
            JCheckBox var14 = var4.check("Usuário ativo", var2.isAtivo());
            if (var4.exibir(() -> {
               Usuario var9x = new Usuario();
               var9x.setId(var2.getId());
               var9x.setNome(var5.getText());
               var9x.setEmail(var6.getText());
               var9x.setTelefone(Campos.lerTelefone(var7));
               var9x.setPerfil((Usuario.Perfil)var8.getSelectedItem());
               var9x.setBarbeiroId(var9.getSelectedItem() instanceof Barbeiro var10 ? var10.getId() : null);
               var9x.setAtivo(var14.isSelected() || var2.getId() == this.logado.getId());
               if (var2.getId() == this.logado.getId() && var9x.getPerfil() != Usuario.Perfil.ADMIN) {
                  throw new IllegalArgumentException("Você não pode remover o seu próprio perfil de administrador.");
               } else {
                  new UsuarioDAO().salvar(var9x, var13 == null ? null : new String(var13.getPassword()));
               }
            })) {
               this.recarregar();
            }
         }
      }

      private void redefinirSenha(Usuario var1) {
         Formulario var2 = new Formulario(this, "Redefinir senha", "Usuário: " + var1.getNome());
         JPasswordField var3 = var2.senha("Nova senha (mínimo 6 caracteres)");
         JPasswordField var4 = var2.senha("Confirme a nova senha");
         if (var2.exibir(() -> {
            if (!new String(var3.getPassword()).equals(new String(var4.getPassword()))) {
               throw new IllegalArgumentException("As senhas não conferem.");
            } else {
               new UsuarioDAO().alterarSenha(var1.getId(), new String(var3.getPassword()));
            }
         })) {
            UI.info(this, "Senha de " + var1.getNome() + " redefinida.");
         }
      }
   }
}
