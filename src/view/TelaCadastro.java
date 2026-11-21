package view;

import javax.swing.*;
import java.awt.*;
import model.Cliente;
import model.ClienteAssinante;
import model.ClienteComum;

public class TelaCadastro extends JPanel {

    //Declaracao das variaveis que serao utilizadas com os seus respectivos tipos
    private JanelaPrincipal janela;
    private JTextField campoNome;
    private JTextField campoEmail;
    private JTextField campoCpf;
    private JTextField campoIdade;
    private JPasswordField campoSenha;
    private JCheckBox checkVip;

    public TelaCadastro(JanelaPrincipal janela) {

        this.janela = janela;
        
        //Codigo similar a TelaLogin, inicializa uma nova formatacao em
        //colunas e linhas, inicializa a borda externa dos objetos e faz
        //o preenchimento automatico na horizontal
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        //Inicializa o titulo
        JLabel lblTitulo = new JLabel("Cadastro de Cliente", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(lblTitulo, gbc);

        //Prepara o campo de adicionar o nome
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(new JLabel("Nome Completo:"), gbc);

        //Campo onde se adiciona o nome 
        campoNome = new JTextField(20);
        gbc.gridx = 1;
        add(campoNome, gbc);

        //Prepara o campo onde se adiciona o email
        gbc.gridy = 2;
        gbc.gridx = 0;
        add(new JLabel("E-mail:"), gbc);

        //Adiciona o campo para inserir o email
        campoEmail = new JTextField(20);
        gbc.gridx = 1;
        add(campoEmail, gbc);

        //Prepara o campo para inserir o cpf
        gbc.gridy = 3;
        gbc.gridx = 0;
        add(new JLabel("CPF:"), gbc);

        //Adiciona o campo para insrir o cpf
        campoCpf = new JTextField(20);
        gbc.gridx = 1;
        add(campoCpf, gbc);

        //Prepara o campo para se adicionar a idade
        gbc.gridy = 4;
        gbc.gridx = 0;
        add(new JLabel("Idade:"), gbc);

        //Adiciona o campo para inserir a idade (usada na classificacao dos filmes)
        campoIdade = new JTextField(20);
        gbc.gridx = 1;
        add(campoIdade, gbc);

        //Prepara o campo para a senha 
        gbc.gridy = 5;
        gbc.gridx = 0;
        add(new JLabel("Senha:"), gbc);

        //adiciona o campo para inserir a senha
        campoSenha = new JPasswordField(20);
        gbc.gridx = 1;
        add(campoSenha, gbc);

        //Adiciona o campo para ser um cliente Vip
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        checkVip = new JCheckBox("Quero ser cliente VIP");
        add(checkVip, gbc);

        //Inicializacao e configuracao dos botoes para a operacao
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        JButton btnSalvar = new JButton("Cadastrar");
        JButton btnVoltar = new JButton("Voltar");

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnVoltar);

        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(painelBotoes, gbc);

        //Acao e funcionamento dos boteos
        btnSalvar.addActionListener(e -> cadastrarCliente());

        btnVoltar.addActionListener(e -> {
            limparCampos();
            janela.mostrarTela("LOGIN");
        });
    }

    private void cadastrarCliente() {

        String nome = campoNome.getText().trim();
        String email = campoEmail.getText().trim();
        String cpf = campoCpf.getText().trim();
        String idadeTexto = campoIdade.getText().trim();
        String senha = new String(campoSenha.getPassword());
        String tipoCliente = checkVip.isSelected() ? "VIP" : "Comum";

        //Validacao de espacos vazios
        if (nome.isEmpty() || email.isEmpty() || cpf.isEmpty() || idadeTexto.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        //Convercao da idade em inteiro para String 
        int idade;
        try {
            idade = Integer.parseInt(idadeTexto);
            if (idade <= 0) {
                JOptionPane.showMessageDialog(this, "Digite uma idade válida.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "O campo Idade deve conter apenas números.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        //Verificacao para impedir o cadastro de dois clientes com o mesmo email
        for (Cliente c : janela.getListaClientes()) {
            if (c.getEmail().equalsIgnoreCase(email)) {
                JOptionPane.showMessageDialog(this, "Este e-mail já está cadastrado!", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        //Com as informacoes obtidas faz o cadastro do cliente
        Cliente novoCliente;

        if (checkVip.isSelected()) {
            novoCliente = new ClienteAssinante(nome, idade, cpf, email, senha);
        } else {
            novoCliente = new ClienteComum(nome, idade, cpf, email, senha);
        }

        janela.getListaClientes().add(novoCliente);
        janela.salvarClientes();

        //Avisa o usuario, limpa o formulario e retorna para o login
        String status = checkVip.isSelected() ? "VIP / Assinante" : "Comum";
        JOptionPane.showMessageDialog(this, "Cadastro realizado com sucesso (" + status + ")!");
        limparCampos();
        janela.mostrarTela("LOGIN");

    }

    //Funcao que limpa os espacos preenchidos anteriormente para receber novos cadastros
    private void limparCampos() {
        campoNome.setText("");
        campoEmail.setText("");
        campoCpf.setText("");
        campoIdade.setText("");
        campoSenha.setText("");
        checkVip.setSelected(false);
    }

}