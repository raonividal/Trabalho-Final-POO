package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;

import model.Bomboniere;
import model.Sessao;
import model.ItemCarrinho;
import view.ComponentesCinema.BotaoArredondado;
import view.ComponentesCinema.CardArredondadoPanel;
import view.ComponentesCinema.ProdutoBomboniereBanner;

import static view.ComponentesCinema.*;

public class TelaBomboniere extends JPanel {

    private JanelaPrincipal janela;
    private JPanel gridBomboniereContainer;
    private String filtroAtual = "TODOS";

    //Organiza a bomboniere em uma tela que contem filtros dos produtos e uma grade rolavel
    public TelaBomboniere (JanelaPrincipal janela) {
        this.janela = janela;
        setLayout(new BorderLayout(0, 15));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(22, 34, 22, 34));

        JPanel topo = new JPanel(new BorderLayout(10, 10));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("🍿 Bomboniere & Combos Gourmet");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO);

        JPanel barraCategorias = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barraCategorias.setOpaque(false);
        String[] categorias = {"TODOS", "COMBOS", "PIPOCAS", "SALGADOS", "BEBIDAS", "DOCES"};
        ButtonGroup bgCat = new ButtonGroup();
        for (String cat : categorias) {
            JToggleButton btnCat = criarPillFiltro(cat, cat.equals("TODOS"));
            btnCat.addActionListener(e -> {
                filtroAtual = cat;
                atualizarGridBomboniere();
            });
            bgCat.add(btnCat);
            barraCategorias.add(btnCat);
        }

        topo.add(titulo, BorderLayout.WEST);
        topo.add(barraCategorias, BorderLayout.EAST);

        gridBomboniereContainer = new JPanel(new GridLayout(0, 3, 20, 20));
        gridBomboniereContainer.setBackground(COR_FUNDO);
        atualizarGridBomboniere();

        JScrollPane scroll = new JScrollPane(gridBomboniereContainer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(COR_FUNDO);

        add(topo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    //Atualiza o grid da bomboniere sempre que o usuario aplicar um filtro
    public void atualizarGridBomboniere() {
        if (gridBomboniereContainer == null) return;
        gridBomboniereContainer.removeAll();

        for (Bomboniere prod : janela.getCatalogoBomboniere()) {
            String catProd = prod.getCategoria() != null ? prod.getCategoria() : "COMBOS";
            if (!"TODOS".equals(filtroAtual) && !catProd.equalsIgnoreCase(filtroAtual)) {
                continue;
            }
            gridBomboniereContainer.add(criarCardBomboniere(prod));
        }

        gridBomboniereContainer.revalidate();
        gridBomboniereContainer.repaint();
    }

    /**
     * Constroi e retorna o card visual de um item da bomboniere,
     * exbindo o banner ilustrativo, o titulo, descricao, etc
     */
    private JPanel criarCardBomboniere(Bomboniere prod) {
        CardArredondadoPanel card = new CardArredondadoPanel(18, COR_CARD, COR_BORDA, true);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        ProdutoBomboniereBanner banner = new ProdutoBomboniereBanner(prod);
        banner.setPreferredSize(new Dimension(220, 96));

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);

        JLabel lblNome = new JLabel("<html>" + prod.getNome() + "</html>");
        lblNome.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblNome.setForeground(COR_TEXTO);
        lblNome.setAlignmentX(Component.LEFT_ALIGNMENT);

        String sub = prod.getSubtitulo() != null ? prod.getSubtitulo() : "Preparado na hora no Cine UFC";
        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(COR_TEXTO_SEC);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel linhaPreco = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linhaPreco.setOpaque(false);
        linhaPreco.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPreco = new JLabel(String.format("R$ %.2f", prod.valorFinal()));
        lblPreco.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblPreco.setForeground(COR_SUCESSO);

        JLabel lblVipHint = new JLabel(String.format("VIP: R$ %.2f", prod.valorFinal() * 0.80));
        lblVipHint.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblVipHint.setForeground(COR_VIP_OURO);

        linhaPreco.add(lblPreco);
        linhaPreco.add(lblVipHint);

        centro.add(lblNome);
        centro.add(Box.createVerticalStrut(4));
        centro.add(lblSub);
        centro.add(Box.createVerticalStrut(10));
        centro.add(linhaPreco);

        BotaoArredondado btnAdd = new BotaoArredondado(
            "+ Adicionar ao Carrinho", COR_DESTAQUE, COR_DESTAQUE_HOV, Color.WHITE, 12
        );
        btnAdd.addActionListener(e -> {
            if (janela.isAdmin()) {
                janela.exibirErro("Você está no modo Administrador.");
                return;
            }
            Bomboniere copiaItem = new Bomboniere(
                prod.getNome(), prod.getSubtitulo(), prod.getCategoria(), prod.getIcone(), prod.getPreco()
            );
            janela.getCarrinhoService().adicionarItem(new ItemCarrinho(copiaItem, 1));
            JOptionPane.showMessageDialog(this, "🍿 " + prod.getNome() + " adicionado ao carrinho!");
        });

        card.add(banner, BorderLayout.NORTH);
        card.add(centro, BorderLayout.CENTER);
        card.add(btnAdd, BorderLayout.SOUTH);
        return card;
    }
}