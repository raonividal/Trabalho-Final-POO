package view;

import javax.swing.*;
import java.awt.*;
import model.Cliente;

public class TelaLogin extends JPanel {

    //Guarda a referencia da janela principal
    private JanelaPrincipal janela;
    //Caixa de texto que sera digitado o email
    private JTextField campoEmail;
    //Caixa de texto especial para senhas (digito com *)
    private JPasswordField campoSenha;

    public TelaLogin(JanelaPrincipal janela) {
        this.janela = janela;

        //Define um novo gerenciador de layout que transforma o painel em uma tabela flexivel 
        setLayout(new GridBagLayout());
        //Cria um objeto para posicionar a tela, ajustando em linhas e colunas 
        GridBagConstraints gbc = new GridBagConstraints();
        //Regras que definem a margem externa ao redor de cada componente
        gbc.insets = new Insets(8, 8, 8, 8);
        //Estica os componentes horizontalmente para preencher a tela
        gbc.fill = GridBagConstraints.HORIZONTAL;

        //------------------------------------------------------------------------------------------------

        //Cria o rotulo de texto para servir como titulo
        JLabel lblTitulo = new JLabel("Login - Sistema de Cinema", SwingConstants.CENTER);
        //Muda a fonte e o tamanho da letra
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        //Define onde o titulo vai ficar no GridBagLayout
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        //Insere o titulo dentro do painel
        add(lblTitulo, gbc);

        //Mesmas funcoes para o campo do email
        gbc.gridwidth = 1; 
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(new JLabel("E-mail:"), gbc);

        campoEmail = new JTextField(20);
        gbc.gridx = 1;
        add(campoEmail, gbc);

        //Mesamas funcoes para o campo da senha
        gbc.gridy = 2;
        gbc.gridx = 0;
        add(new JLabel("Senha:"), gbc);
        
        campoSenha = new JPasswordField(20);
        gbc.gridx = 1;
        add(campoSenha, gbc);

        //Formatacao do painel para adicionar os botoes e comportar dois botoes lado a lado
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        JButton btnEntrar = new JButton("Entrar");
        JButton btnCadastrar = new JButton("Criar Conta");

        painelBotoes.add(btnEntrar);
        painelBotoes.add(btnCadastrar);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(painelBotoes, gbc);

        //Acao e funcionamento dos botoes
        btnEntrar.addActionListener(e -> realizarLogin());

        btnCadastrar.addActionListener(e -> {
            limparCampos();
            janela.mostrarTela("CADASTRO");
        });
    }

    private void realizarLogin() {
        String email = campoEmail.getText().trim();

        String senha = new String(campoSenha.getPassword());

        //Verificacao se os campos foram preenchidos
        if (email.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha e-mail e senha!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Verificacao se quem esta acessando eh o admin 
        if (email.equals("admin@cinema.com") && senha.equals("admin123")) {
            JOptionPane.showMessageDialog(this, "Bem-vindo, Administrador!");
            limparCampos();
            janela.mostrarTela("ADMIN"); // <-- ADICIONADO: abre o painel do admin
            return;
        }

        // Verificacao para confirmar que o cliente esta nos arquivos salvos
        for (Cliente c : janela.getListaClientes()) {
            if (c.getEmail().equalsIgnoreCase(email) && c.getSenha().equals(senha)) {
                JOptionPane.showMessageDialog(this, "Login realizado com sucesso! Bem-vindo(a), " + c.getNome() + "!");
                limparCampos();
                janela.setClienteLogado(c);      // <-- ADICIONADO: registra quem logou
                janela.mostrarTela("CLIENTE");   // <-- ADICIONADO: abre o mapa de assentos
                return;
            }
        }

        //Caixa que abrira apos passar por todas as verificacoes e, mesmo assim, indicar erro
        JOptionPane.showMessageDialog(this, "E-mail ou senha incorretos.", "Erro de Acesso", JOptionPane.ERROR_MESSAGE);
    }

    private void limparCampos() {
        campoEmail.setText("");
        campoSenha.setText("");
    }
}