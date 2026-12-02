package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import model.Sessao;

public class TelaBomboniere extends JPanel {

    private JanelaPrincipal janela;

    //Guarda os os dados da TelaCLiente
    private Sessao sessaoAtual;
    private ArrayList<int[]> coordenadasPoltronas;
    private String textoPoltronas;
    private double valorIngressos;

    //Componentes visuais 
    private JTextArea areaCarrinho;
    private JLabel lblTotalGeral;

    //Lista de produtos disponiveis
    private ArrayList<ItemLanche> catalogo = new ArrayList<>();
    private ArrayList<JLabel> labelsQuantidade = new ArrayList<>();

    public TelaBomboniere (JanelaPrincipal janela) {
        this.janela = janela;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        inicializarCatalogo();

        //Area topo
        JPanel painelTopo = new JPanel(new BorderLayout());
        JLabel lblTitulo = new JLabel("Bomboniere - Adicione seu Combo");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));

        JButton btnVoltar = new JButton("<- Voltar para Assentos");
        btnVoltar.addActionListener(e -> janela.mostrarTela("CLIENTE"));

        painelTopo.add(lblTitulo, BorderLayout.WEST);
        painelTopo.add(btnVoltar, BorderLayout.EAST);
        add(painelTopo, BorderLayout.NORTH);

        //Area central (Cardapio com botoes - e +)
        JPanel painelProdutos = new JPanel(new GridLayout(catalogo.size(), 1, 10, 10));
        painelProdutos.setBorder(BorderFactory.createTitledBorder("Cardápio Disponível"));

        for (ItemLanche item : catalogo) {
            painelProdutos.add(criarLinhaProduto(item));
        }
        add(painelProdutos, BorderLayout.CENTER);

        //Area da direita (resumo do pedido e botao de concluir)
        JPanel painelResumo = new JPanel(new BorderLayout(10, 10));
        painelResumo.setBorder(BorderFactory.createTitledBorder("Resumo do Pedido"));
        painelResumo.setPreferredSize(new Dimension(320, 0));

        areaCarrinho = new JTextArea();
        areaCarrinho.setEditable(false);
        areaCarrinho.setFont(new Font("Monospaced", Font.PLAIN, 12));
        painelResumo.add(new JScrollPane(areaCarrinho), BorderLayout.CENTER);

        JPanel painelRodapeResumo = new JPanel(new GridLayout(2, 1, 8, 8));
        lblTotalGeral = new JLabel("Total Geral: R$ 0,00");
        lblTotalGeral.setFont(new Font("Arial", Font.BOLD, 16));

        JButton btnFinalizar = new JButton("Finalizar Compra Completa");
        btnFinalizar.addActionListener(e -> acaoConcluirPedido());

        painelRodapeResumo.add(lblTotalGeral);
        painelRodapeResumo.add(btnFinalizar);
        painelResumo.add(painelRodapeResumo, BorderLayout.SOUTH);

        add(painelResumo, BorderLayout.EAST);
    }

    private void inicializarCatalogo() {
        catalogo.add(new ItemLanche("Combo Casal (Pipoca G + 2 Refris)", 42.00));
        catalogo.add(new ItemLanche("Combo Individual (Pipoca M + 1 Refri)", 28.00));
        catalogo.add(new ItemLanche("Pipoca Grande Manteiga", 22.00));
        catalogo.add(new ItemLanche("Refrigerante 500ml", 10.00));
        catalogo.add(new ItemLanche("Chocolate / M&M's", 9.50));
        catalogo.add(new ItemLanche("Água Mineral 500ml", 6.00));
    }

    private JPanel criarLinhaProduto(ItemLanche item) {
        JPanel linha = new JPanel(new BorderLayout(10, 0));
        linha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel lblNome = new JLabel(String.format("%s  —  R$ %.2f", item.nome, item.preco));
        lblNome.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnMenos = new JButton("-");
        JLabel lblQtd = new JLabel("0");
        lblQtd.setFont(new Font("Arial", Font.BOLD, 14));
        labelsQuantidade.add(lblQtd); // Guarda referencia para zerar depois
        JButton btnMais = new JButton("+");

        btnMenos.addActionListener(e -> {
            if (item.quantidade > 0) {
                item.quantidade--;
                lblQtd.setText(String.valueOf(item.quantidade));
                atualizarResumo();
            }
        });

        btnMais.addActionListener(e -> {
            item.quantidade++;
            lblQtd.setText(String.valueOf(item.quantidade));
            atualizarResumo();
        });

        controles.add(btnMenos);
        controles.add(lblQtd);
        controles.add(btnMais);

        linha.add(lblNome, BorderLayout.CENTER);
        linha.add(controles, BorderLayout.EAST);
        return linha;
    }

    public void prepararPedido(Sessao sessao, ArrayList<int[]> coordenadas, String poltronas, double totalIngressos) {
        this.sessaoAtual = sessao;
        this.coordenadasPoltronas = coordenadas;
        this.textoPoltronas = poltronas;
        this.valorIngressos = totalIngressos;

        for (int i = 0; i < catalogo.size(); i++) {
            catalogo.get(i).quantidade = 0;
            labelsQuantidade.get(i).setText("0");
        }
        atualizarResumo();
    }

    private void atualizarResumo() {
        StringBuilder sb = new StringBuilder();
        double totalLanches = 0.0;

        if (sessaoAtual != null) {
            sb.append("INGRESSOS:\n");
            sb.append("Filme: ").append(sessaoAtual.getFilme().getTitulo()).append("\n");
            sb.append("Poltronas: ").append(textoPoltronas).append("\n");
            sb.append(String.format("Subtotal Ingressos: R$ %.2f\n", valorIngressos));
            sb.append("------------------------------\n");
        }

        sb.append("BOMBONIERE:\n");
        boolean temLanche = false;
        for (ItemLanche item : catalogo) {
            if (item.quantidade > 0) {
                temLanche = true;
                double sub = item.preco * item.quantidade;
                totalLanches += sub;
                sb.append(String.format("%dx %s (R$ %.2f)\n", item.quantidade, item.nome, sub));
            }
        }
        if (!temLanche) {
            sb.append("(Nenhum item selecionado)\n");
        }

        double totalFinal = valorIngressos + totalLanches;
        areaCarrinho.setText(sb.toString());
        lblTotalGeral.setText(String.format("Total Geral: R$ %.2f", totalFinal));
    }

    private void acaoConcluirPedido() {
        if (sessaoAtual == null) return;

        boolean[][] matriz = sessaoAtual.getSala().getAssentosOcupados();
        for (int[] pos : coordenadasPoltronas) {
            matriz[pos[0]][pos[1]] = true;
        }

        janela.salvarSessoes();

        JOptionPane.showMessageDialog(this,
                "Compra Finalizada com Sucesso!\n\n" +
                areaCarrinho.getText() + "\n" +
                lblTotalGeral.getText(),
                "Comprovante Fiscal", JOptionPane.INFORMATION_MESSAGE);

        janela.mostrarTela("CLIENTE");
    }

    private static class ItemLanche {
        String nome;
        double preco;
        int quantidade;

        ItemLanche(String nome, double preco) {
            this.nome = nome;
            this.preco = preco;
            this.quantidade = 0;
        }
    }
}
