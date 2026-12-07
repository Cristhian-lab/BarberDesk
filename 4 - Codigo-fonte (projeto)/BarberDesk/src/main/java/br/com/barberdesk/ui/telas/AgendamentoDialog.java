package br.com.barberdesk.ui.telas;

import br.com.barberdesk.dao.AgendamentoDAO;
import br.com.barberdesk.dao.BarbeiroDAO;
import br.com.barberdesk.dao.ClienteDAO;
import br.com.barberdesk.dao.HorarioDAO;
import br.com.barberdesk.dao.ServicoDAO;
import br.com.barberdesk.model.Agendamento;
import br.com.barberdesk.model.Barbeiro;
import br.com.barberdesk.model.Cliente;
import br.com.barberdesk.model.HorarioFuncionamento;
import br.com.barberdesk.model.Servico;
import br.com.barberdesk.model.StatusAgendamento;
import br.com.barberdesk.service.AgendamentoService;
import br.com.barberdesk.ui.MainFrame;
import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import br.com.barberdesk.ui.componentes.AgendaTimeline;
import br.com.barberdesk.ui.componentes.Campos;
import br.com.barberdesk.ui.componentes.Icone;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Dialog.ModalityType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AgendamentoDialog extends JDialog {
   private final AgendamentoService service = new AgendamentoService();
   private final Agendamento original;
   private final JComboBox<Cliente> cbCliente = new JComboBox<>();
   private final JComboBox<Barbeiro> cbBarbeiro = new JComboBox<>();
   private final JFormattedTextField txtData;
   private final JComboBox<LocalTime> cbHora = new JComboBox<>();
   private final JTextArea txtObs = new JTextArea(3, 20);
   private final Map<JCheckBox, Servico> servicos = new LinkedHashMap<>();
   private final JLabel lblDuracao = new JLabel("0 min");
   private final JLabel lblTermino = new JLabel("--:--");
   private final JLabel lblTotal = new JLabel("R$ 0,00");
   private final JLabel lblAviso = new JLabel(" ");
   private final AgendaTimeline timeline = new AgendaTimeline(64);
   private final JButton btnSalvar = Theme.botao("Salvar agendamento", Icone.Tipo.CHECK, Theme.Estilo.PRIMARIO);
   private LocalDate dataCarregada;
   private HorarioFuncionamento horarioDia;
   private List<Agendamento> agendaDia = List.of();
   private List<Barbeiro> barbeiros = List.of();
   private boolean alterou;
   private boolean carregando = true;
   private JPanel listaServicos;

   public AgendamentoDialog(MainFrame var1, Agendamento var2, LocalDate var3, LocalTime var4, Integer var5) {
      super(var1, var2 == null ? "Novo agendamento" : "Editar agendamento", ModalityType.APPLICATION_MODAL);
      this.original = var2;
      LocalDate var6 = var2 != null ? var2.getData() : (var3 != null ? var3 : LocalDate.now());
      this.txtData = Campos.data(var6);
      JPanel var7 = new JPanel(new BorderLayout());
      var7.setBackground(Color.WHITE);
      var7.add(this.cabecalho(), "North");
      JPanel var8 = new JPanel(new BorderLayout());
      var8.setOpaque(false);
      JPanel var9 = new JPanel(new BorderLayout());
      var9.setOpaque(false);
      var9.add(this.colunaDados(var1), "West");
      var9.add(this.colunaServicos(), "Center");
      var8.add(var9, "West");
      var8.add(this.colunaAgenda(), "Center");
      var7.add(var8, "Center");
      var7.add(this.rodape(), "South");
      this.setContentPane(var7);
      this.getRootPane().registerKeyboardAction(var1x -> this.dispose(), KeyStroke.getKeyStroke(27, 0), 2);
      UI.executar(var1, () -> this.carregarListas(var2, var5));
      this.recarregarDia(var4 != null ? var4 : (var2 != null ? var2.getHoraInicio() : null));
      this.carregando = false;
      this.atualizar();
      this.setSize(1240, 720);
      this.setMinimumSize(new Dimension(1080, 620));
      this.setLocationRelativeTo(var1);
   }

   public boolean exibir() {
      if (this.original != null && !this.original.getStatus().emAberto()) {
         UI.info(
            this.getOwner(),
            "Agendamento #"
               + this.original.getId()
               + " ("
               + this.original.getStatus()
               + ")\n\n"
               + this.original.getClienteNome()
               + " · "
               + this.original.getServicos()
               + "\n"
               + UI.formatar(this.original.getData())
               + " das "
               + UI.formatar(this.original.getHoraInicio())
               + " às "
               + UI.formatar(this.original.getHoraFim())
               + " com "
               + this.original.getBarbeiroNome()
               + "\nValor: "
               + UI.dinheiro(this.original.getValorTotal())
               + "\n\nAgendamentos concluídos ou cancelados não podem ser alterados."
         );
         return false;
      } else {
         this.setVisible(true);
         return this.alterou;
      }
   }

   private JPanel cabecalho() {
      JPanel var1 = new JPanel();
      var1.setLayout(new BoxLayout(var1, 1));
      var1.setOpaque(false);
      var1.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDA), new EmptyBorder(18, 26, 16, 26)));
      var1.add(Theme.titulo(this.original == null ? "Novo agendamento" : "Editar agendamento #" + this.original.getId(), 20.0F));
      var1.add(Box.createVerticalStrut(4));
      var1.add(
         Theme.suave(
            this.original == null
               ? "Escolha cliente, barbeiro, serviços e horário. A agenda ao lado mostra os horários livres."
               : "Status atual: " + this.original.getStatus() + ". O valor e o término são recalculados pelos serviços."
         )
      );
      return var1;
   }

   private JPanel coluna(int var1) {
      JPanel var2 = new JPanel();
      var2.setLayout(new BoxLayout(var2, 1));
      var2.setOpaque(false);
      var2.setPreferredSize(new Dimension(var1, 0));
      var2.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDA), new EmptyBorder(18, 24, 18, 24)));
      return var2;
   }

   private void rotulo(JPanel var1, String var2) {
      JLabel var3 = new JLabel(var2);
      var3.setFont(Theme.fonte(1, 12.0F));
      var3.setAlignmentX(0.0F);
      var1.add(var3);
      var1.add(Box.createVerticalStrut(6));
   }

   private void campo(JPanel var1, JComponent var2) {
      var2.setAlignmentX(0.0F);
      var2.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(36, var2.getPreferredSize().height)));
      var1.add(var2);
      var1.add(Box.createVerticalStrut(16));
   }

   private JPanel colunaDados(MainFrame var1) {
      JPanel var2 = this.coluna(330);
      var2.add(this.secao("Dados do atendimento"));
      this.rotulo(var2, "Cliente *");
      JPanel var3 = new JPanel(new BorderLayout(8, 0));
      var3.setOpaque(false);
      JButton var4 = Theme.botao(null, Icone.Tipo.MAIS, Theme.Estilo.SECUNDARIO);
      var4.setToolTipText("Cadastrar novo cliente");
      var4.addActionListener(var1x -> {
         Cliente var2x = ClientesPage.formulario(this, null);
         if (var2x != null) {
            this.cbCliente.addItem(var2x);
            this.cbCliente.setSelectedItem(var2x);
         }
      });
      var3.add(this.cbCliente, "Center");
      var3.add(var4, "East");
      this.campo(var2, var3);
      this.rotulo(var2, "Barbeiro *");
      this.campo(var2, this.cbBarbeiro);
      this.rotulo(var2, "Data *");
      JPanel var5 = new JPanel(new BorderLayout(6, 0));
      var5.setOpaque(false);
      JButton var6 = Theme.botao(null, Icone.Tipo.ESQUERDA, Theme.Estilo.SECUNDARIO);
      JButton var7 = Theme.botao(null, Icone.Tipo.DIREITA, Theme.Estilo.SECUNDARIO);
      var6.addActionListener(var1x -> this.moverData(-1));
      var7.addActionListener(var1x -> this.moverData(1));
      JPanel var8 = new JPanel(new BorderLayout(6, 0));
      var8.setOpaque(false);
      var8.add(var6, "West");
      var8.add(var7, "East");
      var5.add(this.txtData, "Center");
      var5.add(var8, "East");
      this.campo(var2, var5);
      this.rotulo(var2, "Horário de início *");
      this.cbHora.setMaximumRowCount(14);
      this.cbHora.setRenderer(new DefaultListCellRenderer() {
         @Override
         public Component getListCellRendererComponent(JList<?> var1, Object var2x, int var3x, boolean var4x, boolean var5x) {
            return super.getListCellRendererComponent(var1, var2x == null ? "Sem horários neste dia" : UI.formatar(var2x), var3x, var4x, var5x);
         }
      });
      this.campo(var2, this.cbHora);
      this.rotulo(var2, "Observações");
      this.txtObs.setLineWrap(true);
      this.txtObs.setWrapStyleWord(true);
      JScrollPane var9 = new JScrollPane(this.txtObs);
      var9.setBorder(BorderFactory.createLineBorder(Theme.BORDA));
      var9.setAlignmentX(0.0F);
      var9.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
      var9.setPreferredSize(new Dimension(200, 80));
      var2.add(var9);
      var2.add(Box.createVerticalGlue());
      this.cbCliente.addActionListener(var1x -> this.atualizar());
      this.cbBarbeiro.addActionListener(var1x -> this.atualizar());
      this.cbHora.addActionListener(var1x -> this.atualizar());
      this.txtData.getDocument().addDocumentListener(new DocumentListener() {
         @Override
         public void insertUpdate(DocumentEvent var1) {
            AgendamentoDialog.this.dataMudou();
         }

         @Override
         public void removeUpdate(DocumentEvent var1) {
            AgendamentoDialog.this.dataMudou();
         }

         @Override
         public void changedUpdate(DocumentEvent var1) {
            AgendamentoDialog.this.dataMudou();
         }
      });
      return var2;
   }

   private JPanel colunaServicos() {
      JPanel var1 = this.coluna(320);
      var1.add(this.secao("Serviços *"));
      this.listaServicos = new JPanel();
      this.listaServicos.setLayout(new BoxLayout(this.listaServicos, 1));
      this.listaServicos.setOpaque(false);
      JScrollPane var2 = new JScrollPane(this.listaServicos);
      var2.setBorder(null);
      var2.setOpaque(false);
      var2.getViewport().setOpaque(false);
      var2.setAlignmentX(0.0F);
      var1.add(var2);
      var1.add(Box.createVerticalStrut(14));
      JPanel var3 = new JPanel();
      var3.setLayout(new BoxLayout(var3, 1));
      var3.setBackground(Theme.DOURADO_CLARO);
      var3.setBorder(new EmptyBorder(14, 16, 14, 16));
      var3.setAlignmentX(0.0F);
      var3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
      var3.add(this.linhaResumo("Duração total", this.lblDuracao));
      var3.add(Box.createVerticalStrut(6));
      var3.add(this.linhaResumo("Término previsto", this.lblTermino));
      var3.add(Box.createVerticalStrut(10));
      this.lblTotal.setFont(Theme.fonte(1, 24.0F));
      this.lblTotal.setForeground(Theme.DOURADO_ESCURO);
      var3.add(this.linhaResumo("Valor total", this.lblTotal));
      var1.add(var3);
      return var1;
   }

   private JPanel linhaResumo(String var1, JLabel var2) {
      JPanel var3 = new JPanel(new BorderLayout());
      var3.setOpaque(false);
      var3.add(Theme.suave(var1), "West");
      if (var2.getFont().getSize() < 20) {
         var2.setFont(Theme.fonte(1, 13.5F));
      }

      var3.add(var2, "East");
      var3.setAlignmentX(0.0F);
      return var3;
   }

   private JPanel colunaAgenda() {
      JPanel var1 = new JPanel(new BorderLayout(0, 10));
      var1.setOpaque(false);
      var1.setBorder(new EmptyBorder(18, 20, 18, 20));
      var1.add(this.secao("Agenda do dia"), "North");
      JScrollPane var2 = new JScrollPane(this.timeline);
      var2.setBorder(BorderFactory.createLineBorder(Theme.BORDA));
      var2.setColumnHeaderView(this.timeline.cabecalho());
      var2.getVerticalScrollBar().setUnitIncrement(20);
      var1.add(var2, "Center");
      this.timeline.aoClicarVazio((var1x, var2x) -> {
         this.cbBarbeiro.setSelectedItem(var1x);
         this.selecionarHora(var2x);
      });
      return var1;
   }

   private JPanel rodape() {
      JPanel var1 = new JPanel(new BorderLayout());
      var1.setOpaque(false);
      var1.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDA), new EmptyBorder(12, 22, 12, 22)));
      this.lblAviso.setFont(Theme.fonte(1, 12.5F));
      JPanel var2 = new JPanel();
      var2.setLayout(new BoxLayout(var2, 0));
      var2.setOpaque(false);
      if (this.original != null) {
         JButton var3 = Theme.botao("Cancelar agendamento", Icone.Tipo.X, Theme.Estilo.PERIGO);
         var3.addActionListener(var1x -> {
            if (AcoesAgendamento.cancelar(this, this.original)) {
               this.fecharAlterado();
            }
         });
         var2.add(var3);
         var2.add(Box.createHorizontalStrut(8));
         if (this.original.getStatus() == StatusAgendamento.PENDENTE) {
            JButton var4 = Theme.botao("Confirmar", Icone.Tipo.CHECK, Theme.Estilo.SECUNDARIO);
            var4.addActionListener(var1x -> {
               if (AcoesAgendamento.confirmar(this, this.original)) {
                  this.fecharAlterado();
               }
            });
            var2.add(var4);
            var2.add(Box.createHorizontalStrut(8));
         }

         JButton var6 = Theme.botao("Registrar atendimento", Icone.Tipo.DINHEIRO, Theme.Estilo.SECUNDARIO);
         var6.addActionListener(var1x -> {
            if (AcoesAgendamento.concluir(this, this.original)) {
               this.fecharAlterado();
            }
         });
         var2.add(var6);
         var2.add(Box.createHorizontalStrut(24));
      }

      JButton var5 = Theme.botao("Fechar", null, Theme.Estilo.SECUNDARIO);
      var5.addActionListener(var1x -> this.dispose());
      this.btnSalvar.addActionListener(var1x -> this.salvar());
      var2.add(var5);
      var2.add(Box.createHorizontalStrut(8));
      var2.add(this.btnSalvar);
      var1.add(this.lblAviso, "Center");
      var1.add(var2, "East");
      return var1;
   }

   private JLabel secao(String var1) {
      JLabel var2 = new JLabel(var1.toUpperCase());
      var2.setFont(Theme.fonte(1, 11.0F));
      var2.setForeground(Theme.DOURADO_ESCURO);
      var2.setBorder(new EmptyBorder(0, 0, 12, 0));
      var2.setAlignmentX(0.0F);
      return var2;
   }

   private void carregarListas(Agendamento var1, Integer var2) throws Exception {
      for (Cliente var4 : new ClienteDAO().listar("")) {
         this.cbCliente.addItem(var4);
      }

      this.barbeiros = new BarbeiroDAO().listar(true);

      for (Barbeiro var12 : this.barbeiros) {
         this.cbBarbeiro.addItem(var12);
      }

      ArrayList<Servico> var11 = new ArrayList<>(new ServicoDAO().listar(true));
      ArrayList<Integer> var13 = new ArrayList<>();
      if (var1 != null) {
         for (Servico var6 : new ServicoDAO().doAgendamento(var1.getId())) {
            var13.add(var6.getId());
            if (var11.stream().noneMatch(var1x -> var1x.getId() == var6.getId())) {
               var11.add(var6);
            }
         }

         this.txtObs.setText(var1.getObservacoes());
      }

      for (Servico var16 : var11) {
         JCheckBox var7 = new JCheckBox(var16.getNome(), var13.contains(var16.getId()));
         var7.setOpaque(false);
         var7.setFont(Theme.fonte(1, 13.0F));
         var7.addActionListener(var1x -> this.atualizar());
         this.servicos.put(var7, var16);
         JPanel var8 = new JPanel(new BorderLayout());
         var8.setOpaque(false);
         var8.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(15856372)), new EmptyBorder(6, 0, 6, 0)));
         var8.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
         var8.setAlignmentX(0.0F);
         var8.add(var7, "West");
         JLabel var9 = Theme.suave(var16.getDuracao() + " min  ·  " + UI.dinheiro(var16.getPreco()));
         var8.add(var9, "East");
         this.listaServicos.add(var8);
      }

      selecionarPorId(this.cbCliente, var1 == null ? 0 : var1.getClienteId(), Cliente::getId);
      int var15 = var1 != null ? var1.getBarbeiroId() : (var2 != null ? var2 : 0);
      selecionarPorId(this.cbBarbeiro, var15, Barbeiro::getId);
      if (var1 == null) {
         this.cbCliente.setSelectedIndex(-1);
      }
   }

   private static <T> void selecionarPorId(JComboBox<T> var0, int var1, ToIntFunction<T> var2) {
      for (int var3 = 0; var3 < var0.getItemCount(); var3++) {
         if (var2.applyAsInt(var0.getItemAt(var3)) == var1) {
            var0.setSelectedIndex(var3);
            return;
         }
      }
   }

   private void moverData(int var1) {
      LocalDate var2 = this.lerDataSilencioso();
      Campos.definirData(this.txtData, (var2 == null ? LocalDate.now() : var2).plusDays(var1));
   }

   private LocalDate lerDataSilencioso() {
      try {
         return Campos.lerData(this.txtData, "Data");
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }

   private void dataMudou() {
      if (!this.carregando) {
         LocalDate var1 = this.lerDataSilencioso();
         if (var1 != null && !var1.equals(this.dataCarregada)) {
            LocalTime var2 = (LocalTime)this.cbHora.getSelectedItem();
            SwingUtilities.invokeLater(() -> {
               this.recarregarDia(var2);
               this.atualizar();
            });
         } else if (var1 == null) {
            this.atualizar();
         }
      }
   }

   private void recarregarDia(LocalTime var1) {
      LocalDate var2 = this.lerDataSilencioso();
      if (var2 != null) {
         this.dataCarregada = var2;
         boolean var3 = this.carregando;
         this.carregando = true;
         UI.executar(this, () -> {
            this.horarioDia = new HorarioDAO().doDia(var2.getDayOfWeek().getValue());
            this.agendaDia = new AgendamentoDAO().doDia(var2);
            this.cbHora.removeAllItems();
            if (this.horarioDia != null && this.horarioDia.isAtivo()) {
               for (LocalTime var3x = this.horarioDia.getHoraInicio(); var3x.isBefore(this.horarioDia.getHoraFim()); var3x = var3x.plusMinutes(15L)) {
                  this.cbHora.addItem(var3x);
                  if (var3x.equals(LocalTime.of(23, 45))) {
                     break;
                  }
               }
            }

            if (this.cbHora.getItemCount() == 0) {
               this.cbHora.setSelectedIndex(-1);
            } else if (var1 != null) {
               this.selecionarHora(var1);
            } else {
               this.cbHora.setSelectedIndex(this.primeiroHorarioUtil());
            }

            this.timeline.setDados(var2, this.horarioDia, this.barbeiros, this.agendaDia);
         });
         this.carregando = var3;
      }
   }

   private int primeiroHorarioUtil() {
      if (this.cbHora.getItemCount() == 0) {
         return -1;
      } else if (!LocalDate.now().equals(this.dataCarregada)) {
         return 0;
      } else {
         for (int var1 = 0; var1 < this.cbHora.getItemCount(); var1++) {
            if (this.cbHora.getItemAt(var1).isAfter(LocalTime.now())) {
               return var1;
            }
         }

         return this.cbHora.getItemCount() - 1;
      }
   }

   private void selecionarHora(LocalTime var1) {
      for (int var2 = 0; var2 < this.cbHora.getItemCount(); var2++) {
         if (this.cbHora.getItemAt(var2).equals(var1)) {
            this.cbHora.setSelectedIndex(var2);
            return;
         }
      }

      this.cbHora.addItem(var1);
      this.cbHora.setSelectedItem(var1);
   }

   private List<Servico> servicosMarcados() {
      ArrayList var1 = new ArrayList();
      this.servicos.forEach((var1x, var2) -> {
         if (var1x.isSelected()) {
            var1.add(var2);
         }
      });
      return var1;
   }

   private void atualizar() {
      if (!this.carregando) {
         List var1 = this.servicosMarcados();
         int var2 = AgendamentoService.duracaoTotal(var1);
         this.lblDuracao.setText(var2 + " min");
         this.lblTotal.setText(UI.dinheiro(AgendamentoService.valorTotal(var1)));
         LocalTime var3 = (LocalTime)this.cbHora.getSelectedItem();
         Barbeiro var4 = (Barbeiro)this.cbBarbeiro.getSelectedItem();
         Cliente var5 = (Cliente)this.cbCliente.getSelectedItem();
         LocalDate var6 = this.lerDataSilencioso();
         LocalTime var7 = var3 != null && var2 != 0 ? var3.plusMinutes(var2) : null;
         this.lblTermino.setText(var7 == null ? "--:--" : UI.formatar(var7));
         String var8 = null;
         boolean var9 = false;
         int var10 = this.original == null ? 0 : this.original.getId();
         if (var6 == null) {
            var8 = "Informe uma data válida.";
         } else if (this.horarioDia == null || !this.horarioDia.isAtivo()) {
            var8 = "A barbearia não abre neste dia (RN02).";
            var9 = true;
         } else if (var5 == null) {
            var8 = "Selecione o cliente.";
         } else if (var4 == null) {
            var8 = "Selecione o barbeiro.";
         } else if (var1.isEmpty()) {
            var8 = "Selecione ao menos um serviço.";
         } else if (var3 != null && var7 != null) {
            if (this.original == null && LocalDateTime.of(var6, var3).isBefore(LocalDateTime.now())) {
               var8 = "Este horário já passou.";
               var9 = true;
            } else if (var7.isAfter(var3) && this.horarioDia.comporta(var3, var7)) {
               for (Agendamento var12 : this.agendaDia) {
                  if (var12.getId() != var10 && var12.getStatus() != StatusAgendamento.CANCELADO && var12.sobrepoe(var3, var7)) {
                     if (var12.getBarbeiroId() == var4.getId()) {
                        var8 = var4.getNome()
                           + " já atende "
                           + var12.getClienteNome()
                           + " das "
                           + UI.formatar(var12.getHoraInicio())
                           + " às "
                           + UI.formatar(var12.getHoraFim())
                           + " (RN03).";
                        var9 = true;
                        break;
                     }

                     if (var12.getClienteId() == var5.getId()) {
                        var8 = "Este cliente já tem horário das " + UI.formatar(var12.getHoraInicio()) + " às " + UI.formatar(var12.getHoraFim()) + " (RN01).";
                        var9 = true;
                        break;
                     }
                  }
               }
            } else {
               var8 = "Termina às " + UI.formatar(var7) + ", depois do fechamento (" + UI.formatar(this.horarioDia.getHoraFim()) + ") (RN02).";
               var9 = true;
            }
         }

         if (var8 == null) {
            this.lblAviso.setForeground(Theme.VERDE);
            this.lblAviso.setText("✔  Horário disponível: " + UI.formatar(var3) + " às " + UI.formatar(var7) + " com " + var4.getNome());
         } else {
            this.lblAviso.setForeground(var9 ? Theme.VERMELHO : Theme.SUAVE);
            this.lblAviso.setText((var9 ? "✖  " : "•  ") + var8);
         }

         this.btnSalvar.setEnabled(!var9);
         this.timeline.setProposta(var4 == null ? 0 : var4.getId(), var3, var7, var9);
      }
   }

   private void salvar() {
      Agendamento var1 = new Agendamento();
      if (this.original != null) {
         var1.setId(this.original.getId());
      }

      Cliente var2 = (Cliente)this.cbCliente.getSelectedItem();
      Barbeiro var3 = (Barbeiro)this.cbBarbeiro.getSelectedItem();
      var1.setClienteId(var2 == null ? 0 : var2.getId());
      var1.setBarbeiroId(var3 == null ? 0 : var3.getId());
      var1.setObservacoes(this.txtObs.getText());
      if (UI.executar(this, () -> {
         var1.setData(Campos.lerData(this.txtData, "Data"));
         var1.setHoraInicio((LocalTime)this.cbHora.getSelectedItem());
         this.service.salvar(var1, this.servicosMarcados());
      })) {
         UI.info(this, this.original == null ? "Agendamento criado com sucesso!" : "Agendamento atualizado com sucesso!");
         this.fecharAlterado();
      }
   }

   private void fecharAlterado() {
      this.alterou = true;
      this.dispose();
   }
}
