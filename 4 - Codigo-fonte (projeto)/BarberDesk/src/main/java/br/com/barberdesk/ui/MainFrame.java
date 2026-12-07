package br.com.barberdesk.ui;

import br.com.barberdesk.dao.ConfiguracaoDAO;
import br.com.barberdesk.dao.UsuarioDAO;
import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Usuario;
import br.com.barberdesk.ui.componentes.Formulario;
import br.com.barberdesk.ui.componentes.Icone;
import br.com.barberdesk.ui.componentes.Pagina;
import br.com.barberdesk.ui.telas.AgendaPage;
import br.com.barberdesk.ui.telas.AgendamentoDialog;
import br.com.barberdesk.ui.telas.AgendamentosPage;
import br.com.barberdesk.ui.telas.BarbeirosPage;
import br.com.barberdesk.ui.telas.ClientesPage;
import br.com.barberdesk.ui.telas.ConfiguracoesPage;
import br.com.barberdesk.ui.telas.DashboardPage;
import br.com.barberdesk.ui.telas.HorariosPage;
import br.com.barberdesk.ui.telas.PagamentosPage;
import br.com.barberdesk.ui.telas.RelatoriosPage;
import br.com.barberdesk.ui.telas.ServicosPage;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {
   private final Usuario usuario;
   private final CardLayout cartoes = new CardLayout();
   private final JPanel conteudo = new JPanel(this.cartoes);
   private final Map<String, Pagina> paginas = new LinkedHashMap<>();
   private final Map<String, MainFrame.ItemMenu> menu = new LinkedHashMap<>();
   private final JPanel listaMenu = new JPanel();
   private final JLabel nomeBarbearia = new JLabel();
   private String atual;

   public MainFrame(Usuario var1) {
      this.usuario = var1;
      this.setTitle("BarberDesk");
      this.setIconImages(Logo.iconesJanela());
      this.setDefaultCloseOperation(3);
      this.setMinimumSize(new Dimension(1180, 720));
      this.setSize(1360, 820);
      this.setLocationRelativeTo(null);
      this.conteudo.setBackground(Theme.FUNDO);
      this.conteudo.setBorder(new EmptyBorder(24, 28, 24, 28));
      JPanel var2 = new JPanel(new BorderLayout());
      var2.setBackground(Theme.FUNDO);
      var2.add(this.criarCabecalho(), "North");
      var2.add(this.conteudo, "Center");
      JPanel var3 = new JPanel(new BorderLayout());
      var3.add(this.criarSidebar(), "West");
      var3.add(var2, "Center");
      this.setContentPane(var3);
      this.registrar("inicio", "Início", Icone.Tipo.INICIO, new DashboardPage(this));
      this.registrar("agenda", "Agenda do dia", Icone.Tipo.GRADE, new AgendaPage(this));
      this.registrar("agendamentos", "Agendamentos", Icone.Tipo.AGENDA, new AgendamentosPage(this));
      this.registrar("clientes", "Clientes", Icone.Tipo.CLIENTES, new ClientesPage(this));
      if (var1.isAdmin()) {
         this.secaoMenu("GESTÃO");
         this.registrar("servicos", "Serviços", Icone.Tipo.TESOURA, new ServicosPage());
         this.registrar("barbeiros", "Barbeiros", Icone.Tipo.BARBEIRO, new BarbeirosPage());
         this.registrar("horarios", "Horários", Icone.Tipo.RELOGIO, new HorariosPage());
         this.registrar("pagamentos", "Pagamentos", Icone.Tipo.DINHEIRO, new PagamentosPage());
         this.registrar("relatorios", "Financeiro", Icone.Tipo.GRAFICO, new RelatoriosPage());
         this.registrar("configuracoes", "Configurações", Icone.Tipo.CONFIG, new ConfiguracoesPage(this));
      }

      this.atualizarNomeBarbearia();
      this.navegar("inicio");
   }

   public Usuario getUsuario() {
      return this.usuario;
   }

   public void navegar(String var1) {
      this.atual = var1;
      this.cartoes.show(this.conteudo, var1);
      this.menu.forEach((var1x, var2) -> var2.setAtivo(var1x.equals(var1)));
      this.paginas.get(var1).aoExibir();
   }

   public void atualizarTela() {
      if (this.atual != null) {
         this.paginas.get(this.atual).aoExibir();
      }
   }

   public void atualizarNomeBarbearia() {
      UI.executar(this, () -> this.nomeBarbearia.setText(new ConfiguracaoDAO().carregar().getNomeBarbearia()));
   }

   public void abrirAgendamento(Agendamento var1, LocalDate var2, LocalTime var3, Integer var4) {
      if (new AgendamentoDialog(this, var1, var2, var3, var4).exibir()) {
         this.atualizarTela();
      }
   }

   private void registrar(String var1, String var2, Icone.Tipo var3, Pagina var4) {
      this.paginas.put(var1, var4);
      this.conteudo.add((JComponent)var4, var1);
      MainFrame.ItemMenu var5 = new MainFrame.ItemMenu(var2, var3);
      var5.addActionListener(var2x -> this.navegar(var1));
      this.menu.put(var1, var5);
      this.listaMenu.add(var5);
      this.listaMenu.add(Box.createVerticalStrut(4));
   }

   private void secaoMenu(String var1) {
      this.listaMenu.add(Box.createVerticalStrut(18));
      JLabel var2 = new JLabel(var1);
      var2.setFont(Theme.fonte(1, 10.5F));
      var2.setForeground(new Color(5989490));
      var2.setBorder(new EmptyBorder(0, 14, 8, 0));
      var2.setAlignmentX(0.0F);
      this.listaMenu.add(var2);
   }

   private JPanel criarSidebar() {
      JPanel var1 = new JPanel();
      var1.setLayout(new BoxLayout(var1, 1));
      var1.setBackground(Theme.SIDEBAR);
      var1.setPreferredSize(new Dimension(248, 0));
      var1.setBorder(new EmptyBorder(22, 14, 18, 14));
      JPanel var2 = new JPanel();
      var2.setLayout(new BoxLayout(var2, 0));
      var2.setOpaque(false);
      var2.setAlignmentX(0.0F);
      var2.add(new JLabel(Logo.icone(44)));
      var2.add(Box.createHorizontalStrut(8));
      JPanel var3 = new JPanel();
      var3.setLayout(new BoxLayout(var3, 1));
      var3.setOpaque(false);
      JLabel var4 = new JLabel("BarberDesk");
      var4.setFont(Theme.fonte(1, 19.0F));
      var4.setForeground(Color.WHITE);
      this.nomeBarbearia.setFont(Theme.fonte(0, 11.5F));
      this.nomeBarbearia.setForeground(Theme.DOURADO);
      var3.add(var4);
      var3.add(this.nomeBarbearia);
      var2.add(var3);
      var2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
      this.listaMenu.setLayout(new BoxLayout(this.listaMenu, 1));
      this.listaMenu.setOpaque(false);
      this.listaMenu.setAlignmentX(0.0F);
      JLabel var5 = new JLabel("PRINCIPAL");
      var5.setFont(Theme.fonte(1, 10.5F));
      var5.setForeground(new Color(5989490));
      var5.setBorder(new EmptyBorder(0, 14, 8, 0));
      var5.setAlignmentX(0.0F);
      this.listaMenu.add(var5);
      MainFrame.ItemMenu var6 = new MainFrame.ItemMenu("Sair", Icone.Tipo.SAIR);
      var6.addActionListener(var1x -> this.sair());
      var1.add(var2);
      var1.add(Box.createVerticalStrut(30));
      var1.add(this.listaMenu);
      var1.add(Box.createVerticalGlue());
      var1.add(var6);
      return var1;
   }

   private JPanel criarCabecalho() {
      JPanel var1 = new JPanel(new BorderLayout());
      var1.setBackground(Color.WHITE);
      var1.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDA), new EmptyBorder(12, 28, 12, 22)));
      String var2 = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", UI.BR));
      JPanel var3 = new JPanel();
      var3.setLayout(new BoxLayout(var3, 1));
      var3.setOpaque(false);
      JLabel var4 = Theme.titulo(saudacao() + ", " + this.usuario.getNome().split(" ")[0] + "!", 16.0F);
      var3.add(var4);
      var3.add(Theme.suave(Character.toUpperCase(var2.charAt(0)) + var2.substring(1)));
      JPanel var5 = new JPanel();
      var5.setLayout(new BoxLayout(var5, 0));
      var5.setOpaque(false);
      JButton var6 = Theme.botao("Novo agendamento", Icone.Tipo.MAIS, Theme.Estilo.PRIMARIO);
      var6.addActionListener(var1x -> this.abrirAgendamento(null, null, null, null));
      var5.add(var6);
      var5.add(Box.createHorizontalStrut(18));
      var5.add(this.criarChipUsuario());
      var1.add(var3, "West");
      var1.add(var5, "East");
      return var1;
   }

   private static String saudacao() {
      int var0 = LocalTime.now().getHour();
      return var0 < 12 ? "Bom dia" : (var0 < 18 ? "Boa tarde" : "Boa noite");
   }

   private JComponent criarChipUsuario() {
      final JPanel var1 = new JPanel(new BorderLayout(10, 0));
      var1.setOpaque(false);
      var1.setCursor(Cursor.getPredefinedCursor(12));
      JLabel var2 = new JLabel(UI.iniciais(this.usuario.getNome()), 0) {
         @Override
         protected void paintComponent(Graphics var1) {
            Graphics2D var2x = (Graphics2D)var1.create();
            var2x.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var2x.setColor(Theme.SIDEBAR);
            var2x.fillOval(0, 0, this.getWidth() - 1, this.getHeight() - 1);
            var2x.dispose();
            super.paintComponent(var1);
         }
      };
      var2.setForeground(Theme.DOURADO);
      var2.setFont(Theme.fonte(1, 13.0F));
      var2.setPreferredSize(new Dimension(38, 38));
      JPanel var3 = new JPanel();
      var3.setLayout(new BoxLayout(var3, 1));
      var3.setOpaque(false);
      JLabel var4 = new JLabel(this.usuario.getNome() + "  ▾");
      var4.setFont(Theme.fonte(1, 13.0F));
      var3.add(var4);
      var3.add(Theme.suave(this.usuario.getPerfil().toString()));
      var1.add(var2, "West");
      var1.add(var3, "Center");
      final JPopupMenu var5 = new JPopupMenu();
      JMenuItem var6 = new JMenuItem("Alterar minha senha", new Icone(Icone.Tipo.CHAVE, 16, Theme.TEXTO));
      var6.addActionListener(var1x -> this.alterarSenha());
      JMenuItem var7 = new JMenuItem("Sair", new Icone(Icone.Tipo.SAIR, 16, Theme.TEXTO));
      var7.addActionListener(var1x -> this.sair());
      var5.add(var6);
      var5.addSeparator();
      var5.add(var7);
      var1.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseClicked(MouseEvent var1x) {
            var5.show(var1, 0, var1.getHeight() + 4);
         }
      });
      return var1;
   }

   private void alterarSenha() {
      Formulario var1 = new Formulario(this, "Alterar minha senha", "Mínimo de 6 caracteres.");
      JPasswordField var2 = var1.senha("Senha atual");
      JPasswordField var3 = var1.senha("Nova senha");
      JPasswordField var4 = var1.senha("Confirme a nova senha");
      if (var1.exibir(() -> {
         UsuarioDAO var4x = new UsuarioDAO();
         if (!var4x.senhaConfere(this.usuario.getId(), new String(var2.getPassword()))) {
            throw new IllegalArgumentException("A senha atual está incorreta.");
         } else if (!new String(var3.getPassword()).equals(new String(var4.getPassword()))) {
            throw new IllegalArgumentException("A confirmação não confere com a nova senha.");
         } else {
            var4x.alterarSenha(this.usuario.getId(), new String(var3.getPassword()));
         }
      })) {
         UI.info(this, "Senha alterada com sucesso.");
      }
   }

   private void sair() {
      if (UI.confirmar(this, "Deseja sair do sistema?")) {
         this.dispose();
         new LoginFrame().setVisible(true);
      }
   }

   private static class ItemMenu extends JButton {
      private final Icone iconeNormal;
      private final Icone iconeAtivo;
      private boolean ativo;
      private boolean hover;

      ItemMenu(String var1, Icone.Tipo var2) {
         super(var1);
         this.iconeNormal = new Icone(var2, 18, Theme.SIDEBAR_TEXTO);
         this.iconeAtivo = new Icone(var2, 18, Theme.DOURADO);
         this.setIcon(this.iconeNormal);
         this.setIconTextGap(12);
         this.setHorizontalAlignment(2);
         this.setForeground(Theme.SIDEBAR_TEXTO);
         this.setFont(Theme.fonte(0, 13.5F));
         this.setBorder(new EmptyBorder(10, 14, 10, 14));
         this.setContentAreaFilled(false);
         this.setFocusPainted(false);
         this.setBorderPainted(false);
         this.setCursor(Cursor.getPredefinedCursor(12));
         this.setAlignmentX(0.0F);
         this.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
         this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent var1) {
               ItemMenu.this.hover = true;
               ItemMenu.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent var1) {
               ItemMenu.this.hover = false;
               ItemMenu.this.repaint();
            }
         });
      }

      void setAtivo(boolean var1) {
         this.ativo = var1;
         this.setIcon(var1 ? this.iconeAtivo : this.iconeNormal);
         this.setForeground(var1 ? Color.WHITE : Theme.SIDEBAR_TEXTO);
         this.setFont(Theme.fonte(var1 ? 1 : 0, 13.5F));
         this.repaint();
      }

      @Override
      protected void paintComponent(Graphics var1) {
         if (this.ativo || this.hover) {
            Graphics2D var2 = (Graphics2D)var1.create();
            var2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var2.setColor(this.ativo ? Theme.SIDEBAR_ATIVO : Theme.SIDEBAR_HOVER);
            var2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 12, 12);
            if (this.ativo) {
               var2.setColor(Theme.DOURADO);
               var2.fillRoundRect(0, 9, 4, this.getHeight() - 18, 4, 4);
            }

            var2.dispose();
         }

         super.paintComponent(var1);
      }
   }
}
