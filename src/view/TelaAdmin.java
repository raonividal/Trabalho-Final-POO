package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

import model.*;
import view.ComponentesCinema.BotaoArredondado;
import view.ComponentesCinema.CardArredondadoPanel;

import static view.ComponentesCinema.*;

public class TelaAdmin extends JPanel {

    private JanelaPrincipal janela;
    private JPanel listaSessoesAdmin;
    private JPanel listaBomboniereAdmin;
    private JComboBox<String> cmbSalasAdmin;

    public TelaAdmin(JanelaPrincipal janela) {
        this.janela = janela;
        setLayout(new BorderLayout(0, 15));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(22, 34, 22, 34));

        JLabel titulo = new JLabel("⚙️ Painel Administrativo — Gestão CINE UFC");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(COR_VIP_OURO);

        JTabbedPane abas = new JTabbedPane();
        abas.setBackground(COR_CARD);
        abas.setForeground(COR_TEXTO);
        abas.setFont(new Font("SansSerif", Font.BOLD, 13));

        abas.addTab("🎬 Filmes & Sessões", criarAbaFilmesSessoes());
        abas.addTab("🍿 Catálogo Bomboniere", criarAbaBomboniere());

        add(titulo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
    }

    //Cria e remove filmes e sessoes
    private JPanel criarAbaFilmesSessoes() {
        JPanel aba = new JPanel(new BorderLayout(20, 0));
        aba.setBackground(COR_FUNDO);
        aba.setBorder(new EmptyBorder(16, 12, 12, 12));

        //Formulário à esquerda
        CardArredondadoPanel form = new CardArredondadoPanel(18, COR_CARD, COR_BORDA, false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(18, 20, 18, 20));
        form.setPreferredSize(new Dimension(370, 0));

        JLabel lblForm = new JLabel("➕ Nova Sessão / Filme");
        lblForm.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblForm.setForeground(COR_TEXTO);
        lblForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtTitulo = criarCampoTexto("");
        txtTitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtGenero = criarCampoTexto("Ação / Aventura");
        txtGenero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtGenero.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtDuracao = criarCampoTexto("120");
        txtDuracao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtDuracao.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<Integer> cmbClassif = new JComboBox<>(new Integer[]{0, 10, 12, 14, 16, 18});
        cmbClassif.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbClassif.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbSalasAdmin = new JComboBox<>();
        cmbSalasAdmin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbSalasAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtHorario = criarCampoTexto("20:30");
        txtHorario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtHorario.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtPrecoBase = criarCampoTexto("30.00");
        txtPrecoBase.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtPrecoBase.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cmbAudio = new JComboBox<>(new String[]{"Dublado", "Legendado"});
        cmbAudio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbAudio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chk3D = new JCheckBox("Projeção em 3D (+R$ 8,00)");
        chk3D.setOpaque(false);
        chk3D.setForeground(COR_IMAX_ROXO);
        chk3D.setFont(new Font("SansSerif", Font.BOLD, 12));
        chk3D.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoArredondado btnAdicionar = new BotaoArredondado(
            "Cadastrar Sessão", COR_SUCESSO, new Color(39, 174, 96), Color.WHITE, 12
        );
        btnAdicionar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAdicionar.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnAdicionar.addActionListener(e -> {
            try {
                String tituloFilme = txtTitulo.getText().trim();
                String genero = txtGenero.getText().trim();
                int duracao = Integer.parseInt(txtDuracao.getText().trim());
                int classif = (Integer) cmbClassif.getSelectedItem();
                String horario = txtHorario.getText().trim();
                double precoBase = Double.parseDouble(txtPrecoBase.getText().trim().replace(",", "."));
                String audio = (String) cmbAudio.getSelectedItem();
                int idxSala = cmbSalasAdmin.getSelectedIndex();

                if (tituloFilme.isEmpty() || horario.isEmpty() || idxSala < 0) {
                    throw new IllegalArgumentException("Preencha todos os campos da sessão.");
                }

                Sala salaEscolhida = janela.getSalas().get(idxSala);
                Filme novoFilme = new Filme(tituloFilme, duracao, genero, classif, "");
                janela.getFilmes().add(novoFilme);

                Sessao novaSessao = new Sessao(novoFilme, salaEscolhida, horario, precoBase, chk3D.isSelected(), audio);
                janela.getSessoes().add(novaSessao);

                janela.salvarTudo();
                atualizarPaineisAdmin();
                txtTitulo.setText("");
                JOptionPane.showMessageDialog(janela, "Filme e sessão cadastrados com sucesso!");
            } catch (Exception ex) {
                janela.exibirErro("Dados inválidos: " + ex.getMessage());
            }
        });

        form.add(lblForm);
        form.add(Box.createVerticalStrut(10));
        form.add(criarLabel("Título do Filme:")); form.add(txtTitulo);
        form.add(Box.createVerticalStrut(6));
        form.add(criarLabel("Gênero:")); form.add(txtGenero);
        form.add(Box.createVerticalStrut(6));
        form.add(criarLabel("Duração (min) e Classificação:"));
        form.add(txtDuracao); form.add(Box.createVerticalStrut(4)); form.add(cmbClassif);
        form.add(Box.createVerticalStrut(6));
        form.add(criarLabel("Sala:")); form.add(cmbSalasAdmin);
        form.add(Box.createVerticalStrut(6));
        form.add(criarLabel("Horário e Preço Base (R$):"));
        form.add(txtHorario); form.add(Box.createVerticalStrut(4)); form.add(txtPrecoBase);
        form.add(Box.createVerticalStrut(6));
        form.add(criarLabel("Áudio:")); form.add(cmbAudio);
        form.add(Box.createVerticalStrut(8));
        form.add(chk3D);
        form.add(Box.createVerticalStrut(12));
        form.add(btnAdicionar);

        // Lista à direita
        listaSessoesAdmin = new JPanel();
        listaSessoesAdmin.setLayout(new BoxLayout(listaSessoesAdmin, BoxLayout.Y_AXIS));
        listaSessoesAdmin.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(listaSessoesAdmin);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COR_FUNDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        aba.add(form, BorderLayout.WEST);
        aba.add(scroll, BorderLayout.CENTER);
        return aba;
    }

    //Editar nome, preco e itens da bomboniere
    private JPanel criarAbaBomboniere() {
        JPanel aba = new JPanel(new BorderLayout(20, 0));
        aba.setBackground(COR_FUNDO);
        aba.setBorder(new EmptyBorder(16, 12, 12, 12));

        // Formulário novo produto
        CardArredondadoPanel form = new CardArredondadoPanel(18, COR_CARD, COR_BORDA, false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(18, 20, 18, 20));
        form.setPreferredSize(new Dimension(370, 0));

        JLabel lblForm = new JLabel("➕ Novo Produto Bomboniere");
        lblForm.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblForm.setForeground(COR_TEXTO);
        lblForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtNome = criarCampoTexto("");
        txtNome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtNome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtSub = criarCampoTexto("Descrição do combo ou lanche");
        txtSub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cmbCat = new JComboBox<>(new String[]{"COMBOS", "PIPOCAS", "SALGADOS", "BEBIDAS", "DOCES"});
        cmbCat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbCat.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtIcone = criarCampoTexto("🍿");
        txtIcone.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtIcone.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtPreco = criarCampoTexto("25.00");
        txtPreco.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPreco.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoArredondado btnSalvarProd = new BotaoArredondado(
            "Adicionar ao Cardápio", COR_SUCESSO, new Color(39, 174, 96), Color.WHITE, 12
        );
        btnSalvarProd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSalvarProd.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnSalvarProd.addActionListener(e -> {
            try {
                String nome = txtNome.getText().trim();
                String sub = txtSub.getText().trim();
                String cat = (String) cmbCat.getSelectedItem();
                String icone = txtIcone.getText().trim();
                double preco = Double.parseDouble(txtPreco.getText().trim().replace(",", "."));

                if (nome.isEmpty() || preco <= 0) {
                    throw new IllegalArgumentException("Preencha um nome e preço válidos.");
                }

                janela.getCatalogoBomboniere().add(new Bomboniere(nome, sub, cat, icone, preco));
                janela.salvarTudo();
                atualizarPaineisAdmin();
                txtNome.setText("");
                JOptionPane.showMessageDialog(janela, "Produto adicionado à Bomboniere!");
            } catch (Exception ex) {
                janela.exibirErro("Dados inválidos: " + ex.getMessage());
            }
        });

        form.add(lblForm);
        form.add(Box.createVerticalStrut(14));
        form.add(criarLabel("Nome do Produto:")); form.add(txtNome);
        form.add(Box.createVerticalStrut(10));
        form.add(criarLabel("Subtítulo / Descrição:")); form.add(txtSub);
        form.add(Box.createVerticalStrut(10));
        form.add(criarLabel("Categoria:")); form.add(cmbCat);
        form.add(Box.createVerticalStrut(10));
        form.add(criarLabel("Ícone (Emoji):")); form.add(txtIcone);
        form.add(Box.createVerticalStrut(10));
        form.add(criarLabel("Preço (R$):")); form.add(txtPreco);
        form.add(Box.createVerticalStrut(18));
        form.add(btnSalvarProd);

        // Lista de produtos existentes
        listaBomboniereAdmin = new JPanel();
        listaBomboniereAdmin.setLayout(new BoxLayout(listaBomboniereAdmin, BoxLayout.Y_AXIS));
        listaBomboniereAdmin.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(listaBomboniereAdmin);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COR_FUNDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        aba.add(form, BorderLayout.WEST);
        aba.add(scroll, BorderLayout.CENTER);
        return aba;
    }


    //Eh atualizado sempre que algum item eh adicionado ou o admin abre a aba
    public void atualizarPaineisAdmin() {
        if (cmbSalasAdmin != null) {
            cmbSalasAdmin.removeAllItems();
            for (Sala s : janela.getSalas()) {
                cmbSalasAdmin.addItem("Sala " + s.getNumero() + " (" + s.getTipoSala() + ")");
            }
        }

        if (listaSessoesAdmin != null) {
            listaSessoesAdmin.removeAll();
            for (Sessao s : janela.getSessoes()) {
                CardArredondadoPanel row = new CardArredondadoPanel(12, COR_CARD, COR_BORDA, false);
                row.setLayout(new BorderLayout(10, 0));
                row.setBorder(new EmptyBorder(10, 16, 10, 16));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

                JLabel lbl = new JLabel(String.format("🎬 %s  |  Sala %d (%s)  |  %s  |  %s  |  Base: R$ %.2f",
                    s.getFilme().getTitulo(), s.getSala().getNumero(), s.getSala().getTipoSala(),
                    s.is3D() ? "3D" : "2D", s.getHorario(), s.getPrecoBase()));
                lbl.setForeground(COR_TEXTO);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 13));

                BotaoArredondado btnRem = new BotaoArredondado(
                    "Remover", new Color(95, 35, 42), new Color(135, 45, 55), Color.WHITE, 8
                );
                btnRem.addActionListener(e -> {
                    janela.getSessoes().remove(s);
                    janela.salvarTudo();
                    atualizarPaineisAdmin();
                });

                row.add(lbl, BorderLayout.CENTER);
                row.add(btnRem, BorderLayout.EAST);
                listaSessoesAdmin.add(row);
                listaSessoesAdmin.add(Box.createVerticalStrut(8));
            }
            listaSessoesAdmin.revalidate();
            listaSessoesAdmin.repaint();
        }

        if (listaBomboniereAdmin != null) {
            listaBomboniereAdmin.removeAll();
            for (Bomboniere b : janela.getCatalogoBomboniere()) {
                CardArredondadoPanel row = new CardArredondadoPanel(12, COR_CARD, COR_BORDA, false);
                row.setLayout(new BorderLayout(10, 0));
                row.setBorder(new EmptyBorder(10, 16, 10, 16));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

                JLabel lbl = new JLabel(String.format("%s %s [%s]  —  R$ %.2f",
                    b.getIcone() != null ? b.getIcone() : "🍿", b.getNome(), b.getCategoria(), b.getPreco()));
                lbl.setForeground(COR_TEXTO);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 13));

                JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                botoes.setOpaque(false);

                BotaoArredondado btnEditar = new BotaoArredondado(
                    "Editar Preço", COR_INFO_AZUL, new Color(41, 128, 185), Color.WHITE, 8
                );
                btnEditar.addActionListener(e -> {
                    String novoPreco = JOptionPane.showInputDialog(janela, "Novo preço para " + b.getNome() + ":", b.getPreco());
                    if (novoPreco != null && !novoPreco.trim().isEmpty()) {
                        try {
                            b.setPreco(Double.parseDouble(novoPreco.trim().replace(",", ".")));
                            janela.salvarTudo();
                            atualizarPaineisAdmin();
                        } catch (NumberFormatException ex) {
                            janela.exibirErro("Valor inválido.");
                        }
                    }
                });

                BotaoArredondado btnRem = new BotaoArredondado(
                    "Excluir", new Color(95, 35, 42), new Color(135, 45, 55), Color.WHITE, 8
                );
                btnRem.addActionListener(e -> {
                    janela.getCatalogoBomboniere().remove(b);
                    janela.salvarTudo();
                    atualizarPaineisAdmin();
                });

                botoes.add(btnEditar);
                botoes.add(btnRem);

                row.add(lbl, BorderLayout.CENTER);
                row.add(botoes, BorderLayout.EAST);
                listaBomboniereAdmin.add(row);
                listaBomboniereAdmin.add(Box.createVerticalStrut(8));
            }
            listaBomboniereAdmin.revalidate();
            listaBomboniereAdmin.repaint();
        }
    }
    
    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COR_TEXTO_SEC);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }
}
