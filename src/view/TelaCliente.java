package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import model.Cliente;
import model.Sala;
import model.Sessao;

public class TelaCliente extends JPanel {

    private JanelaPrincipal janela;

    //Declara os textos das sessoes disponiveis pro usuario
    private JLabel lblBoasVindas;
    private JComboBox<Sessao> comboSessoes;
    private JLabel lblInfoSala;
    private JComboBox<String> comboTipoIngresso;
    private JLabel lblResumoValor;

    //Bloco do painel de assentos
    private JPanel painelMapaAssentos;

    //Demarca os assentos escolhidos durante a compra
    private ArrayList<JButton> botoesSelecionados = new ArrayList<>();

    //Demarca os assentos escolhidos ja comprados
    private ArrayList<int[]> coordenadasSelecionadas = new ArrayList<>();

    public TelaCliente(JanelaPrincipal janela) {
        this.janela = janela;

        //Define uma organizacao em norte sul leste oeste e centro e cria uma borta e um espacamento ao redor das extremidades da tela
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        
        /**
         * Primeiro bloco: inicia as boas vindas ao cliente e 
         * o botao de sair 
         */
        JPanel painelTopo = new JPanel(new BorderLayout());

        lblBoasVindas = new JLabel("Bem-vindo ao Cinema!");
        lblBoasVindas.setFont(new Font("Arial", Font.BOLD, 22));

        JButton btnSair = new JButton("Sair (Logout)");
        btnSair.addActionListener(e -> janela.mostrarTela("LOGIN"));

        painelTopo.add(lblBoasVindas, BorderLayout.WEST);
        painelTopo.add(btnSair, BorderLayout.EAST);
        add(painelTopo, BorderLayout.NORTH);

        //Escolha da sessao, o tipo de ingresso e o total
        add(criarPainelCompra(), BorderLayout.WEST);

        //Indica a disposicao das poltronas entre as ja escolhidas e as livres
        JPanel containerSala = new JPanel(new BorderLayout(10, 10));
        containerSala.setBorder(BorderFactory.createTitledBorder("Mapa da Sala - Selecione suas poltronas"));

        /**
         * Linhas que define a posicao e o formato da tela do cinema
        */
        JLabel lblTelaCinema = new JLabel("TELA DO CINEMA", SwingConstants.CENTER);
        lblTelaCinema.setOpaque(true);
        lblTelaCinema.setBackground(Color.DARK_GRAY);
        lblTelaCinema.setForeground(Color.WHITE);
        lblTelaCinema.setPreferredSize(new Dimension(0, 30));
        containerSala.add(lblTelaCinema, BorderLayout.NORTH);

        //Local onde os botoes das cadeiras serao dispostos
        painelMapaAssentos = new JPanel();
        containerSala.add(painelMapaAssentos, BorderLayout.CENTER);

        //Indica ao cliente os significados das cores
        JLabel lblLegenda = new JLabel("Verde: Livre   |   Amarelo: Selecionado   |   Vermelho: Ocupado", SwingConstants.CENTER);
        containerSala.add(lblLegenda, BorderLayout.SOUTH);

        add(containerSala, BorderLayout.CENTER);
    }

    //Metodo que monta o fomulario lateral da aba de compras
    private JPanel criarPainelCompra() {

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("1. Escolha sua Sessão"));
        painel.setPreferredSize(new Dimension(300, 0)); //Largura fixa de 300px


        //Inicia a formatacao do layout de organizacao em formato de grate
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        //Rotulo da sessao
        gbc.gridy = 0;
        painel.add(new JLabel("Sessão Disponível:"), gbc);

        //Caixa com as sessoes cadastradas anteriormente pelo ADMIN
        gbc.gridy = 1;
        comboSessoes = new JComboBox<>();

        //Sempre que trocar de sessao restaurar o mapa de assentos disponiveis
        comboSessoes.addActionListener(e -> desenharMapaAssentos());
        painel.add(comboSessoes, gbc);

        //Mostra a quandidade de assentos disponiveis
        gbc.gridy = 2;
        lblInfoSala = new JLabel("Assentos livres: -");
        painel.add(lblInfoSala, gbc);

        //Diz o tipo de ingresso 
        gbc.gridy = 3;
        painel.add(new JLabel("Tipo de Ingresso:"), gbc);

        //Formatar o tamanho e a posicao
        gbc.gridy = 4;
        String[] tipos = {"Inteira (100%)", "Meia-Entrada (50%)"};
        comboTipoIngresso = new JComboBox<>(tipos);
        comboTipoIngresso.addActionListener(e -> atualizarResumoValor());
        painel.add(comboTipoIngresso, gbc);

        //Informa o valor total calculado
        gbc.gridy = 5;
        lblResumoValor = new JLabel("Total: R$ 0,00 (0 ingressos)");
        lblResumoValor.setFont(new Font("Arial", Font.BOLD, 14));
        painel.add(lblResumoValor, gbc);

        //Botao final da compra 
        gbc.gridy = 6;
        JButton btnComprar = new JButton("Confirmar Compra");
        btnComprar.addActionListener(e -> acaoFinalizarCompra());
        painel.add(btnComprar, gbc);

        return painel;
    }

    //Metodo publico chamado sempre que o cliente entra nessa tela
    public void atualizarDados() {
        Cliente cliente = janela.getClienteLogado();
        if (cliente != null) {
            lblBoasVindas.setText("Olá, " + cliente.getNome() + "!");
        }

        comboSessoes.removeAllItems();
        for (Sessao s : janela.getListaSessoes()) {
            comboSessoes.addItem(s);
        }

        desenharMapaAssentos();
    }

    private void desenharMapaAssentos() {

        //Reseta os boteoes que estavam desenhados na tela anteriormente
        painelMapaAssentos.removeAll();
        botoesSelecionados.clear();
        coordenadasSelecionadas.clear();

        //Verifica caso o sistema ainda nao tenha nenhuma sessao
        Sessao sessao = (Sessao) comboSessoes.getSelectedItem();
        if (sessao == null) {
            lblInfoSala.setText("Nenhuma sessão disponível.");
            atualizarResumoValor();
            painelMapaAssentos.revalidate();
            painelMapaAssentos.repaint();
            return;
        }

        //Extrai os dados e indica quantos assentos livres da sala 
        Sala sala = sessao.getSala();
        boolean[][] matriz = sala.getAssentosOcupados();
        lblInfoSala.setText("Sala " + sala.getNumero() + " | Livres: " + sala.contarLivres());

        //Organiza as cadeiras em fileiras uma abaixo da outra
        painelMapaAssentos.setLayout(new GridLayout(matriz.length, 1, 5, 5));

        for (int fileira = 0; fileira < matriz.length; fileira++) {
            //Cada fileira tem seu proprio painel centralizado (suporta fileiras de 9 ou 11 lugares)
            JPanel linhaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
            char letraFileira = (char) ('A' + fileira); // 0 -> A, 1 -> B, etc.

            for (int col = 0; col < matriz[fileira].length; col++) {
                String codigoAssento = letraFileira + String.valueOf(col + 1);
                JButton btnCadeira = new JButton(codigoAssento);
                btnCadeira.setMargin(new Insets(2, 4, 2, 4));
                btnCadeira.setFont(new Font("Arial", Font.PLAIN, 11));

                if (matriz[fileira][col]) {
                    //Cadeira ja ocupada (vermelha e bloqueada)
                    btnCadeira.setBackground(new Color(220, 80, 80));
                    btnCadeira.setEnabled(false);
                } else {
                    //Cadeira livre (verde e clicavel)
                    btnCadeira.setBackground(new Color(120, 210, 120));
                    int fAtual = fileira;
                    int cAtual = col;
                    btnCadeira.addActionListener(e -> alternarSelecaoCadeira(btnCadeira, fAtual, cAtual));
                }

                linhaPanel.add(btnCadeira);
            }
            painelMapaAssentos.add(linhaPanel);
        }

        atualizarResumoValor();
        painelMapaAssentos.revalidate();
        painelMapaAssentos.repaint();
    }

    private void alternarSelecaoCadeira(JButton botao, int fileira, int coluna) {
        if (botoesSelecionados.contains(botao)) {
            //Desmarca: volta para verde e remove da lista
            botao.setBackground(new Color(120, 210, 120));
            int index = botoesSelecionados.indexOf(botao);
            botoesSelecionados.remove(index);
            coordenadasSelecionadas.remove(index);
        } else {
            //Marca: fica amarela e entra na lista de compra
            botao.setBackground(new Color(255, 220, 80));
            botoesSelecionados.add(botao);
            coordenadasSelecionadas.add(new int[]{fileira, coluna});
        }
        atualizarResumoValor();
    }

    //Metodo que atualiza o valor da compra ate agora 
    private void atualizarResumoValor() {

        Sessao sessao = (Sessao) comboSessoes.getSelectedItem();
        int qtd = botoesSelecionados.size();

        if (sessao == null || qtd == 0) {
            lblResumoValor.setText("Total: R$ 0,00 (0 ingressos)");
            return;
        }

        double precoUnitario = sessao.getPrecoIngresso();
        if (comboTipoIngresso.getSelectedIndex() == 1) { // Meia-Entrada
            precoUnitario = precoUnitario / 2.0;
        }

        double total = precoUnitario * qtd;
        lblResumoValor.setText(String.format("Total: R$ %.2f (%d ingresso(s))", total, qtd));
    }

    private void acaoFinalizarCompra() {

        //Inicialmente faz as verificacoes de seguranca antes de finalizar a compra
        Sessao sessao = (Sessao) comboSessoes.getSelectedItem();
        if (sessao == null || coordenadasSelecionadas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione pelo menos uma poltrona livre!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        //Efetiva a reserva dos assentos na memoria e monta o texto com o codigo das cadeiras escolhidas para o comprovante final
        boolean[][] matriz = sessao.getSala().getAssentosOcupados();
        StringBuilder assentosComprados = new StringBuilder();

        for (int i = 0; i < coordenadasSelecionadas.size(); i++) {
            int[] pos = coordenadasSelecionadas.get(i);
            matriz[pos[0]][pos[1]] = true; // Marca como ocupado na Sala
            assentosComprados.append(botoesSelecionados.get(i).getText()).append(" ");
        }

        //Salva a alteracao no arquivo sessoes.dat
        janela.salvarSessoes();

        JOptionPane.showMessageDialog(this,
                "Compra confirmada!\n" +
                "Filme: " + sessao.getFilme().getTitulo() + "\n" +
                "Sala: " + sessao.getSala().getNumero() + " | Horário: " + sessao.getHorario() + "\n" +
                "Poltronas: " + assentosComprados.toString() + "\n" +
                lblResumoValor.getText(),
                "Ingresso Emitido", JOptionPane.INFORMATION_MESSAGE);

        // Redesenha o mapa (as cadeiras compradas agora ficam vermelhas)
        desenharMapaAssentos();
    }
}