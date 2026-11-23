package view;

import javax.swing.*;
import java.awt.*;
import model.Filme;
import model.Sala;
import model.Sessao;

public class TelaAdmin extends JPanel {

    private JanelaPrincipal janela;

    //Inicializa as informacoes individuais de cada filme
    private JTextField campoTitulo;
    private JTextField campoGenero;
    private JTextField campoDuracao;
    private JComboBox<String> comboClassificacao;

    //Inicializa as informacoes onde e quando os filmes serao passados
    private JComboBox<Filme> comboFilmes;
    private JTextField campoNumeroSala;
    private JTextField campoHorario;
    private JTextField campoPreco;

    //Area de exbicao das sessoes salvas
    private JTextArea areaSessoes;

    public TelaAdmin(JanelaPrincipal janela) {
        this.janela = janela;

        //Separa a organizacao do layout em norte sul leste oeste (deixa um pequeno espacamento de 15 pixels)
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        //Inicializa o painel principal, o titulo e a fonte do titulo
        JPanel painelTopo = new JPanel(new BorderLayout());
        JLabel lblTitulo = new JLabel("Painel do Administrador");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));

        //Botao de retornar
        JButton btnSair = new JButton("Sair (Logout)");
        btnSair.addActionListener(e -> janela.mostrarTela("LOGIN"));

        //Posiciona os elementos na tela usando o configurador acima (BorderLayout)
        painelTopo.add(lblTitulo, BorderLayout.WEST);
        painelTopo.add(btnSair, BorderLayout.EAST);
        add(painelTopo, BorderLayout.NORTH);
        
        //Constroi o corpo da tela e divide em colunas 
        JPanel painelCentro = new JPanel(new GridLayout(1, 2, 20, 0));
        painelCentro.add(criarFormularioFilme()); //esquerda
        painelCentro.add(criarFormularioSessao()); //direita
        add(painelCentro, BorderLayout.CENTER);

        //Lista as sessoes ja cadastradas ate entao
        JPanel painelRodape = new JPanel(new BorderLayout(5, 5));
        painelRodape.add(new JLabel("Sessões Cadastradas:"), BorderLayout.NORTH);

        areaSessoes = new JTextArea(6, 40);
        areaSessoes.setEditable(false);
        painelRodape.add(new JScrollPane(areaSessoes), BorderLayout.CENTER);
        add(painelRodape, BorderLayout.SOUTH);

        //Carrega os filmes e as sessoes ja salvas
        atualizarTela();
    }
 
    //Constroi e vai retornar o painel com o formulario para cadastrar os filmes manualmente 
    //fica organizado em titulo, genero, duracao e a classificacao
    
    private JPanel criarFormularioFilme() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("1. Cadastrar Novo Filme"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        painel.add(new JLabel("Título:"), gbc);
        campoTitulo = new JTextField(15);
        gbc.gridx = 1;
        painel.add(campoTitulo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painel.add(new JLabel("Gênero:"), gbc);
        campoGenero = new JTextField(15);
        gbc.gridx = 1;
        painel.add(campoGenero, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painel.add(new JLabel("Duração (min):"), gbc);
        campoDuracao = new JTextField(15);
        gbc.gridx = 1;
        painel.add(campoDuracao, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        painel.add(new JLabel("Classificação:"), gbc);
        String[] idades = {"Livre", "10 anos", "12 anos", "14 anos", "16 anos", "18 anos"};
        comboClassificacao = new JComboBox<>(idades);
        gbc.gridx = 1;
        painel.add(comboClassificacao, gbc);

        JButton btnSalvarFilme = new JButton("Salvar Filme");
        btnSalvarFilme.addActionListener(e -> acaoSalvarFilme());
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        painel.add(btnSalvarFilme, gbc);

        return painel;
    }

    //Constroi e vai retornar o painel para a criacao das sessoes 
    //Organiza em grade com distincao de salas, horario e preco
    private JPanel criarFormularioSessao() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("2. Criar Sessão"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        painel.add(new JLabel("Filme:"), gbc);
        comboFilmes = new JComboBox<>();
        gbc.gridx = 1;
        painel.add(comboFilmes, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painel.add(new JLabel("Nº da Sala:"), gbc);
        campoNumeroSala = new JTextField(15);
        gbc.gridx = 1;
        painel.add(campoNumeroSala, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painel.add(new JLabel("Horário (ex: 19:30):"), gbc);
        campoHorario = new JTextField(15);
        gbc.gridx = 1;
        painel.add(campoHorario, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        painel.add(new JLabel("Preço (R$):"), gbc);
        campoPreco = new JTextField("32.00", 15);
        gbc.gridx = 1;
        painel.add(campoPreco, gbc);

        JButton btnCriarSessao = new JButton("Criar Sessão");
        btnCriarSessao.addActionListener(e -> acaoCriarSessao());
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        painel.add(btnCriarSessao, gbc);

        return painel;
    }

    /*Faz a verificacao se os dados do filme, se estiver correto, converte os itens necessarios
    e salva o objeto na lista e limpa a tela 
    */ 

    private void acaoSalvarFilme() {
        String titulo = campoTitulo.getText().trim();
        String genero = campoGenero.getText().trim();
        String duracaoTxt = campoDuracao.getText().trim();

        if (titulo.isEmpty() || genero.isEmpty() || duracaoTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos do filme!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int duracao = Integer.parseInt(duracaoTxt);
            if (duracao <= 0) {
                JOptionPane.showMessageDialog(this, "A duração deve ser maior que zero.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Converte a opcao escolhida na caixa para o numero inteiro da classificacao
            int[] valoresIdade = {0, 10, 12, 14, 16, 18};
            int classificacao = valoresIdade[comboClassificacao.getSelectedIndex()];

            // Instancia o objeto oficial do contrato e salva no arquivo .dat via JanelaPrincipal
            Filme novoFilme = new Filme(titulo, genero, duracao, classificacao);
            janela.getListaFilmes().add(novoFilme);
            janela.salvarFilmes();

            JOptionPane.showMessageDialog(this, "Filme cadastrado com sucesso!");
            campoTitulo.setText("");
            campoGenero.setText("");
            campoDuracao.setText("");
            atualizarTela();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite apenas números na duração.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Valida os dados do Formulario de sessao e instancia os objetos
     * verifica se ha um filme selecionado valida os campos obrigatorios e cria e salva a nova sessao
    */
    private void acaoCriarSessao() {
        Filme filmeEscolhido = (Filme) comboFilmes.getSelectedItem();
        if (filmeEscolhido == null) {
            JOptionPane.showMessageDialog(this, "Cadastre um filme primeiro!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String salaTxt = campoNumeroSala.getText().trim();
        String horario = campoHorario.getText().trim();
        String precoTxt = campoPreco.getText().trim().replace(",", ".");

        if (salaTxt.isEmpty() || horario.isEmpty() || precoTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos da sessão!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int numeroSala = Integer.parseInt(salaTxt);
            double preco = Double.parseDouble(precoTxt);

            // Instancia Sala e Sessao conforme o contrato e salva no arquivo .dat
            Sala sala = new Sala(numeroSala);
            Sessao novaSessao = new Sessao(filmeEscolhido, sala, horario, preco);
            janela.getListaSessoes().add(novaSessao);
            janela.salvarSessoes();

            JOptionPane.showMessageDialog(this, "Sessão criada com sucesso!");
            campoNumeroSala.setText("");
            campoHorario.setText("");
            atualizarTela();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Número da sala e preço devem ser numéricos.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }


    /**
     * Recarrega os componentes visuais com os dados atuais do sistema
     * recarrega o menu
     */
    public void atualizarTela() {
        comboFilmes.removeAllItems();
        for (Filme f : janela.getListaFilmes()) {
            comboFilmes.addItem(f);
        }

        StringBuilder sb = new StringBuilder();
        for (Sessao s : janela.getListaSessoes()) {
            sb.append("• ").append(s.toString()).append("\n");
        }
        areaSessoes.setText(sb.length() == 0 ? "Nenhuma sessão cadastrada ainda." : sb.toString());
    }

}