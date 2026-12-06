package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

import model.Cliente;
import view.ComponentesCinema.BotaoArredondado;
import view.ComponentesCinema.CardArrendondadoPanel;

import static view.ComponentesCinema.*;

public class TelaLogin extends JPanel {

    //Guarda a referencia da janela principal
    private JanelaPrincipal janela;


    /**
     * Constroi e exibe a tela de login centralizada, montando os campos de autenticacao,
     * botoes de confirmacao e a logica e verificacao da validacao de acesso
     */
    public TelaLogin(JanelaPrincipal janela) {
        this.janela = janela;

        //Define um novo gerenciador de layout que transforma o painel em uma tabela flexivel 
        setLayout(new GridBagLayout());

        //Instancia e configura o cartao central com os campos da tela de login
        CardArrendondadoPanel cardLogin = new CardArrendondadoPanel(22, COR_CARD, COR_BORDA, false);
        cardLogin.setLayout(new BoxLayout(cardLogin, BoxLayout.Y_AXIS));
        cardLogin.setBorder(new EmptyBorder(36, 48, 36, 48));

        JLabel lblLogo = new JLabel("🎬 CINE UFC");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 34));
        lblLogo.setForeground(COR_DESTAQUE);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Experiência Cinema • IMAX • VIP • 3D");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(COR_TEXTO_SEC);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField txtEmail = criarCampoTexto("admin@cinema.com");
        JPasswordField txtSenha = new JPasswordField("123");
        estilizarCampo(txtSenha);

        BotaoArredondado btnEntrar = new BotaoArredondado(
            "ENTRAR NO SISTEMA", COR_DESTAQUE, COR_DESTAQUE_HOV, Color.WHITE, 12
        );
        btnEntrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnEntrar.setMaximumSize(new Dimension(320, 44));

        BotaoArredondado btnCadastrar = new BotaoArredondado(
            "Criar Nova Conta", new Color(48, 48, 62), new Color(62, 62, 78), COR_TEXTO, 12
        );
        btnCadastrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCadastrar.setMaximumSize(new Dimension(320, 40));

        JLabel lblDica = new JLabel("<html><center><font color='#8E92A4' size='2'>" +
            "VIP: admin@cinema.com / 123 &nbsp;|&nbsp; Comum: menor@cinema.com / 123<br>" +
            "Painel Admin: Admin@admin.com / 123</font></center></html>");
        lblDica.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnEntrar.addActionListener(e -> {
            String email = txtEmail.getText().trim();
            String senha = new String(txtSenha.getPassword());

            //Acesso exclusivo ao Painel Administrativo
            if (email.equalsIgnoreCase("Admin@admin.com") && senha.equals("123")) {
                janela.iniciarSessaoAdmin();
                return;
            }

            //Autenticação via GerenciadorClientes da equipe
            Cliente encontrado = janela.getGerenciadorClientes().fazerLogin(email, senha);
            if (encontrado != null) {
                janela.iniciarSessaoCliente(encontrado);
            } else {
                janela.exibirErro(
                    "E-mail ou senha inválidos!\n" +
                    "• VIP: admin@cinema.com / 123\n" +
                    "• Comum: menor@cinema.com / 123\n" +
                    "• Admin: Admin@admin.com / 123"
                );
            }
        });

        btnCadastrar.addActionListener(e -> janela.mostrarTelaPrincipal("CADASTRO"));

        cardLogin.add(lblLogo);
        cardLogin.add(Box.createVerticalStrut(6));
        cardLogin.add(lblSub);
        cardLogin.add(Box.createVerticalStrut(26));
        cardLogin.add(criarLabel("E-mail:"));
        cardLogin.add(Box.createVerticalStrut(4));
        cardLogin.add(txtEmail);
        cardLogin.add(Box.createVerticalStrut(14));
        cardLogin.add(criarLabel("Senha:"));
        cardLogin.add(Box.createVerticalStrut(4));
        cardLogin.add(txtSenha);
        cardLogin.add(Box.createVerticalStrut(24));
        cardLogin.add(btnEntrar);
        cardLogin.add(Box.createVerticalStrut(10));
        cardLogin.add(btnCadastrar);
        cardLogin.add(Box.createVerticalStrut(18));
        cardLogin.add(lblDica);

        add(cardLogin);
    }


    //Cria o fundo degrade da tela
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, new Color(28, 16, 24), getWidth(), getHeight(), COR_FUNDO);
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }

    //Cria os titulos dos campos de formulario
    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COR_TEXTO_SEC);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }
}