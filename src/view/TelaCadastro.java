package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;


import exception.CpfJaCadastradoException;
import exception.EmailJaCadastradoException;
import model.Cliente;
import model.ClienteAssinante;
import model.ClienteComum;
import view.ComponentesCinema.BotaoArredondado;
import view.ComponentesCinema.CardArredondadoPanel;

import static view.ComponentesCinema.*;

public class TelaCadastro extends JPanel {

    private JanelaPrincipal janela;
    
    public TelaCadastro(JanelaPrincipal janela) {

        this.janela = janela;
        setLayout(new GridBagLayout());

        //Criacao e formatacao visual do formulario de cadastro
        CardArredondadoPanel card = new CardArredondadoPanel(22, COR_CARD, COR_BORDA, false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 44, 30, 44));

        JLabel lblTitulo = new JLabel("📝 Criar Nova Conta");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setForeground(COR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Cadastre-se para comprar ingressos e combos");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(COR_TEXTO_SEC);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField txtNome = criarCampoTexto("");
        JTextField txtIdade = criarCampoTexto("");
        JTextField txtCpf = criarCampoTexto("");
        JTextField txtEmail = criarCampoTexto("");
        JPasswordField txtSenha = new JPasswordField();
        estilizarCampo(txtSenha);

        JCheckBox chkVip = new JCheckBox("Assinar Clube VIP (20% de desconto + escrever Reviews ⭐)");
        chkVip.setOpaque(false);
        chkVip.setForeground(COR_VIP_OURO);
        chkVip.setFont(new Font("SansSerif", Font.BOLD, 12));
        chkVip.setAlignmentX(Component.CENTER_ALIGNMENT);

        BotaoArredondado btnSalvar = new BotaoArredondado(
            "FINALIZAR CADASTRO", COR_SUCESSO, new Color(39, 174, 96), Color.WHITE, 12
        );
        btnSalvar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSalvar.setMaximumSize(new Dimension(320, 42));

        BotaoArredondado btnVoltar = new BotaoArredondado(
            "← Voltar ao Login", new Color(48, 48, 62), new Color(62, 62, 78), COR_TEXTO, 12
        );
        btnVoltar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVoltar.setMaximumSize(new Dimension(320, 38));

        //Faz as verificacoes necessarias 
        btnSalvar.addActionListener(e -> {
            try {
                String nome = txtNome.getText().trim();
                String idadeStr = txtIdade.getText().trim();
                String cpf = txtCpf.getText().trim();
                String email = txtEmail.getText().trim();
                String senha = new String(txtSenha.getPassword());

                if (nome.isEmpty() || idadeStr.isEmpty() || cpf.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                    throw new IllegalArgumentException("Preencha todos os campos obrigatórios.");
                }
                if (email.equalsIgnoreCase("Admin@admin.com")) {
                    throw new IllegalArgumentException("Este e-mail é reservado ao administrador.");
                }

                int idade = Integer.parseInt(idadeStr);
                if (idade <= 0 || idade > 120) {
                    throw new IllegalArgumentException("Informe uma idade válida.");
                }

                Cliente novoCliente = chkVip.isSelected()
                    ? new ClienteAssinante(nome, idade, cpf, email, senha)
                    : new ClienteComum(nome, idade, cpf, email, senha);

                janela.getGerenciadorClientes().cadastrarCliente(novoCliente);
                janela.salvarTudo();

                JOptionPane.showMessageDialog(this, "Cadastro realizado com sucesso! Faça login.");
                txtNome.setText("");
                txtIdade.setText("");
                txtCpf.setText("");
                txtEmail.setText("");
                txtSenha.setText("");
                chkVip.setSelected(false);
                janela.mostrarTelaPrincipal("LOGIN");

            } catch (NumberFormatException ex) {
                janela.exibirErro("Digite apenas números válidos no campo Idade.");
            } catch (EmailJaCadastradoException | CpfJaCadastradoException | IllegalArgumentException ex) {
                janela.exibirErro(ex.getMessage());
            }
        });

        //Salva e volta para a tela anterior
        btnVoltar.addActionListener(e -> janela.mostrarTelaPrincipal("LOGIN"));

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(18));
        card.add(criarLabel("Nome Completo:")); card.add(txtNome); card.add(Box.createVerticalStrut(10));
        card.add(criarLabel("Idade:")); card.add(txtIdade); card.add(Box.createVerticalStrut(10));
        card.add(criarLabel("CPF:")); card.add(txtCpf); card.add(Box.createVerticalStrut(10));
        card.add(criarLabel("E-mail:")); card.add(txtEmail); card.add(Box.createVerticalStrut(10));
        card.add(criarLabel("Senha:")); card.add(txtSenha); card.add(Box.createVerticalStrut(14));
        card.add(chkVip);
        card.add(Box.createVerticalStrut(18));
        card.add(btnSalvar);
        card.add(Box.createVerticalStrut(8));
        card.add(btnVoltar);

        add(card);
    }

    //Efeito degrade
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

    //Fabrica os campos de texto do formulario
    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COR_TEXTO_SEC);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }
}