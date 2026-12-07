package br.com.barberdesk.ui.componentes;

import br.com.barberdesk.ui.Theme;
import br.com.barberdesk.ui.UI;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public abstract class PaginaTabela<T> extends JPanel implements Pagina {
   protected final Tabela tabela;
   protected final JPanel filtros = new JPanel();
   protected final JPanel acoesTopo = new JPanel();
   protected final JPanel acoesRodape = new JPanel();
   protected final JLabel resumo = Theme.suave(" ");
   private final JPopupMenu menuContexto = new JPopupMenu();
   protected List<T> itens = new ArrayList<>();

   protected PaginaTabela(String var1, String var2, String... var3) {
      super(new BorderLayout(0, 18));
      this.setOpaque(false);
      this.tabela = new Tabela(var3);
      JPanel var4 = new JPanel();
      var4.setLayout(new BoxLayout(var4, 1));
      var4.setOpaque(false);
      var4.add(Theme.titulo(var1, 22.0F));
      var4.add(Box.createVerticalStrut(4));
      var4.add(Theme.suave(var2));
      this.acoesTopo.setLayout(new BoxLayout(this.acoesTopo, 0));
      this.acoesTopo.setOpaque(false);
      JPanel var5 = new JPanel(new BorderLayout());
      var5.setOpaque(false);
      var5.add(var4, "West");
      var5.add(this.acoesTopo, "East");
      this.filtros.setLayout(new BoxLayout(this.filtros, 0));
      this.filtros.setOpaque(false);
      this.acoesRodape.setLayout(new BoxLayout(this.acoesRodape, 0));
      this.acoesRodape.setOpaque(false);
      JPanel var6 = new JPanel(new BorderLayout());
      var6.setOpaque(false);
      var6.add(this.resumo, "Center");
      var6.add(this.acoesRodape, "East");
      Card var7 = new Card(new BorderLayout(0, 14));
      var7.add(this.filtros, "North");
      var7.add(this.tabela.comRolagem(), "Center");
      var7.add(var6, "South");
      this.add(var5, "North");
      this.add(var7, "Center");
      this.tabela.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseClicked(MouseEvent var1) {
            if (var1.getClickCount() == 2 && PaginaTabela.this.tabela.linhaSelecionada() >= 0) {
               PaginaTabela.this.aoDuploClique(PaginaTabela.this.itens.get(PaginaTabela.this.tabela.linhaSelecionada()));
            }
         }

         @Override
         public void mousePressed(MouseEvent var1) {
            this.popup(var1);
         }

         @Override
         public void mouseReleased(MouseEvent var1) {
            this.popup(var1);
         }

         private void popup(MouseEvent var1) {
            if (var1.isPopupTrigger() && PaginaTabela.this.menuContexto.getComponentCount() != 0) {
               int var2x = PaginaTabela.this.tabela.rowAtPoint(var1.getPoint());
               if (var2x >= 0) {
                  PaginaTabela.this.tabela.setRowSelectionInterval(var2x, var2x);
               }

               PaginaTabela.this.menuContexto.show(PaginaTabela.this.tabela, var1.getX(), var1.getY());
            }
         }
      });
   }

   protected abstract List<T> carregar() throws Exception;

   protected abstract Object[] linha(T var1);

   protected void aoDuploClique(T var1) {
   }

   @Override
   public void aoExibir() {
      this.recarregar();
   }

   public void recarregar() {
      UI.executar(this, () -> {
         this.itens = this.carregar();
         this.tabela.modelo().setRowCount(0);

         for (Object var2 : this.itens) {
            this.tabela.modelo().addRow(this.linha((T)var2));
         }

         this.atualizarResumo();
      });
   }

   protected void atualizarResumo() {
      this.resumo.setText(this.itens.size() + (this.itens.size() == 1 ? " registro" : " registros"));
   }

   protected T selecionado() {
      int var1 = this.tabela.linhaSelecionada();
      if (var1 < 0) {
         UI.info(this, "Selecione um registro na tabela.");
         return null;
      } else {
         return this.itens.get(var1);
      }
   }

   protected JButton botaoTopo(String var1, Icone.Tipo var2, Theme.Estilo var3, Runnable var4) {
      JButton var5 = Theme.botao(var1, var2, var3);
      var5.addActionListener(var1x -> var4.run());
      if (this.acoesTopo.getComponentCount() > 0) {
         this.acoesTopo.add(Box.createHorizontalStrut(10));
      }

      this.acoesTopo.add(var5);
      return var5;
   }

   protected JButton acaoSelecionado(String var1, Icone.Tipo var2, Theme.Estilo var3, Consumer<T> var4) {
      JButton var5 = Theme.botao(var1, var2, var3);
      Runnable var6 = () -> {
         T var2x = this.selecionado();
         if (var2x != null) {
            var4.accept(var2x);
         }
      };
      var5.addActionListener(var1x -> var6.run());
      if (this.acoesRodape.getComponentCount() > 0) {
         this.acoesRodape.add(Box.createHorizontalStrut(8));
      }

      this.acoesRodape.add(var5);
      JMenuItem var7 = new JMenuItem(var1, var2 == null ? null : new Icone(var2, 16, Theme.TEXTO));
      var7.addActionListener(var1x -> var6.run());
      this.menuContexto.add(var7);
      return var5;
   }

   protected JTextField campoBusca(String var1) {
      JTextField var2 = new JTextField(22);
      var2.putClientProperty("JTextField.placeholderText", var1);
      var2.putClientProperty("JTextField.leadingIcon", new Icone(Icone.Tipo.BUSCA, 16, Theme.SUAVE));
      var2.putClientProperty("JTextField.showClearButton", true);
      var2.setMaximumSize(new Dimension(340, 36));
      final Timer var3 = new Timer(280, var1x -> this.recarregar());
      var3.setRepeats(false);
      var2.getDocument().addDocumentListener(new DocumentListener() {
         @Override
         public void insertUpdate(DocumentEvent var1) {
            var3.restart();
         }

         @Override
         public void removeUpdate(DocumentEvent var1) {
            var3.restart();
         }

         @Override
         public void changedUpdate(DocumentEvent var1) {
            var3.restart();
         }
      });
      this.filtros.add(var2);
      return var2;
   }

   protected void filtro(String var1, JComponent var2) {
      this.filtros.add(Box.createHorizontalStrut(16));
      if (var1 != null) {
         this.filtros.add(Theme.suave(var1));
         this.filtros.add(Box.createHorizontalStrut(8));
      }

      var2.setMaximumSize(new Dimension(var2.getPreferredSize().width + 20, 36));
      this.filtros.add(var2);
   }

   protected void exportarCsv(String var1) {
      Csv.exportar(this, this.tabela, var1);
   }
}
