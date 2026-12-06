package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

import exception.ClassificacaoIndicativaException;
import exception.NotaInvalidaException;
import exception.ReviewDuplicadaException;
import exception.AssentoOcupadoException;
import model.*;
import view.ComponentesCinema.BadgePill;
import view.ComponentesCinema.BotaoArredondado;
import view.ComponentesCinema.BotaoPoltrona;
import view.ComponentesCinema.CardArredondadoPanel;
import view.ComponentesCinema.PosterFilmePanel;
import view.ComponentesCinema.TelaCinemaPanel;

import static view.ComponentesCinema.*;

public class TelaCliente extends JPanel {

    private JanelaPrincipal janela;

    //Os 5 paineis gerenciados pelo subCardLayout da JanelaPrincipal
    private JPanel painelCatalogo;
    private JPanel painelAssentos;
    private JPanel painelReviews;
    private JPanel painelCarrinho;
    private JPanel painelHistorico;

    //Componentes dinamicos do catalogo de filmes
    private JPanel gridFilmesContainer;
    private String filtroSessaoAtual = "TODOS";

    //Componentes dinamicos do mapa de assentos
    private Sessao sessaoSelecionada;
    private JLabel lblTituloAssentos;
    private JLabel lblSubAssentos;
    private JPanel painelGradePoltronas;
    private JLabel lblResumoAssentos;
    private List<int[]> poltronasSelecionadas = new ArrayList<>();

    //Componentes dinâmicos de Reviews, Carrinho e Histórico
    private JPanel listaReviewsContainer;
    private JPanel listaCarrinhoContainer;
    private JLabel lblResumoFinanceiro;
    private JPanel listaHistoricoContainer;

    //
    public TelaCliente(JanelaPrincipal janela) {
        this.janela = janela;
        this.painelCatalogo  = criarPainelCatalogo();
        this.painelAssentos  = criarPainelAssentos();
        this.painelReviews   = criarPainelReviews();
        this.painelCarrinho  = criarPainelCarrinho();
        this.painelHistorico = criarPainelHistorico();
    }

    //Cria e formata o painel de filmes e sessoes
    private JPanel criarPainelCatalogo() {
        JPanel painel = new JPanel(new BorderLayout(0, 15));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(22, 34, 22, 34));

        JPanel topo = new JPanel(new BorderLayout(10, 10));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("🎟️ Filmes & Sessões em Cartaz");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO);

        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barraFiltros.setOpaque(false);
        String[] filtros = {"TODOS", "3D", "IMAX", "VIP", "DUBLADO", "LEGENDADO"};
        ButtonGroup bg = new ButtonGroup();
        for (String f : filtros) {
            JToggleButton btnF = criarPillFiltro(f, f.equals("TODOS"));
            btnF.addActionListener(e -> {
                filtroSessaoAtual = f;
                atualizarGridCatalogo();
            });
            bg.add(btnF);
            barraFiltros.add(btnF);
        }

        topo.add(titulo, BorderLayout.WEST);
        topo.add(barraFiltros, BorderLayout.EAST);

        gridFilmesContainer = new JPanel(new GridLayout(0, 3, 20, 20));
        gridFilmesContainer.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(gridFilmesContainer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(COR_FUNDO);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    //Atualiza o grid sempre que algum filme eh adicionado ou removido
    public void atualizarGridCatalogo() {
        if (gridFilmesContainer == null) return;
        gridFilmesContainer.removeAll();

        for (Sessao s : janela.getSessoes()) {
            String tipoSala = s.getSala().getTipoSala();
            String idioma = s.getAudio();

            boolean passaFiltro = true;
            if ("3D".equals(filtroSessaoAtual) && !s.is3D()) passaFiltro = false;
            else if ("IMAX".equals(filtroSessaoAtual) && !"IMAX".equalsIgnoreCase(tipoSala)) passaFiltro = false;
            else if ("VIP".equals(filtroSessaoAtual) && !"VIP".equalsIgnoreCase(tipoSala)) passaFiltro = false;
            else if ("DUBLADO".equals(filtroSessaoAtual) && (idioma == null || !idioma.toLowerCase().contains("dublado"))) passaFiltro = false;
            else if ("LEGENDADO".equals(filtroSessaoAtual) && (idioma == null || !idioma.toLowerCase().contains("legendado"))) passaFiltro = false;

            if (passaFiltro) {
                gridFilmesContainer.add(criarCardSessao(s));
            }
        }

        gridFilmesContainer.revalidate();
        gridFilmesContainer.repaint();
    }

    /**
     * Cria o card das sessoes com o poster do filme, titulo,
     * nota, etiquetas, etc
     */
    private JPanel criarCardSessao(Sessao s) {
        CardArredondadoPanel card = new CardArredondadoPanel(18, COR_CARD, COR_BORDA, true);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        Filme f = s.getFilme();
        Sala sala = s.getSala();
        double media = janela.getGerenciadorReview().calcularMediaFilme(f.getTitulo());

        PosterFilmePanel poster = new PosterFilmePanel(s);
        poster.setPreferredSize(new Dimension(220, 126));

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);

        JPanel linhaTitulo = new JPanel(new BorderLayout(6, 0));
        linhaTitulo.setOpaque(false);
        linhaTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitulo = new JLabel("<html>" + f.getTitulo() + "</html>");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitulo.setForeground(COR_TEXTO);

        String txtNota = (media > 0) ? String.format("★ %.1f", media) : "★ Novo";
        JLabel lblNota = new JLabel(txtNota);
        lblNota.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblNota.setForeground(COR_VIP_OURO);

        linhaTitulo.add(lblTitulo, BorderLayout.CENTER);
        linhaTitulo.add(lblNota, BorderLayout.EAST);

        JLabel lblSub = new JLabel(f.getGenero() + "  •  " + f.getDuracao() + " min");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(COR_TEXTO_SEC);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        //Etiqueta da sessão
        JPanel linhaBadges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        linhaBadges.setOpaque(false);
        linhaBadges.setAlignmentX(Component.LEFT_ALIGNMENT);

        int idadeMin = f.getClassificacaoIndicativa();
        String textoIdade = (idadeMin == 0) ? "LIVRE" : idadeMin + "+";
        linhaBadges.add(new BadgePill(textoIdade, corClassificacao(idadeMin)));
        linhaBadges.add(new BadgePill("Sala " + sala.getNumero() + " • " + sala.getTipoSala(), corBadgeSala(sala.getTipoSala())));
        linhaBadges.add(new BadgePill(s.is3D() ? "3D" : "2D", s.is3D() ? COR_IMAX_ROXO : new Color(75, 80, 98)));
        linhaBadges.add(new BadgePill(s.getAudio(), new Color(55, 65, 85)));

        //Previsão do valor do ingresso inteiro nessa sala/formato
        Ingresso simulacao = new Ingresso(s, 0, 0, false);
        JLabel lblHorarioPreco = new JLabel(String.format("🕒 %s   |   Inteira: R$ %.2f", s.getHorario(), simulacao.valorFinal()));
        lblHorarioPreco.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblHorarioPreco.setForeground(COR_SUCESSO);
        lblHorarioPreco.setAlignmentX(Component.LEFT_ALIGNMENT);

        //Barra de lotação da sala
        int livres = sala.contarLivres();
        int total = sala.contarTotal();
        JProgressBar barraAssentos = new JProgressBar(0, total);
        barraAssentos.setValue(livres);
        barraAssentos.setStringPainted(true);
        barraAssentos.setString(livres + " de " + total + " assentos livres");
        barraAssentos.setFont(new Font("SansSerif", Font.BOLD, 11));
        barraAssentos.setForeground(livres > 15 ? COR_SUCESSO : COR_SELECIONADO);
        barraAssentos.setBackground(new Color(45, 45, 58));
        barraAssentos.setBorderPainted(false);
        barraAssentos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        barraAssentos.setAlignmentX(Component.LEFT_ALIGNMENT);

        centro.add(linhaTitulo);
        centro.add(Box.createVerticalStrut(4));
        centro.add(lblSub);
        centro.add(Box.createVerticalStrut(8));
        centro.add(linhaBadges);
        centro.add(Box.createVerticalStrut(10));
        centro.add(lblHorarioPreco);
        centro.add(Box.createVerticalStrut(8));
        centro.add(barraAssentos);

        BotaoArredondado btnEscolher = new BotaoArredondado(
            "Selecionar Poltronas →", COR_DESTAQUE, COR_DESTAQUE_HOV, Color.WHITE, 12
        );
        btnEscolher.addActionListener(e -> {
            if (janela.isAdmin()) {
                janela.exibirErro("Você está logado como Administrador. Entre como cliente para comprar ingressos.");
                return;
            }
            Cliente cliente = janela.getClienteLogado();
            if (cliente == null) return;

            try {
                // Validação da classificação indicativa usando o método do modelo Cliente
                cliente.validarIdade(f.getClassificacaoIndicativa());
                abrirMapaAssentos(s);
            } catch (ClassificacaoIndicativaException ex) {
                janela.exibirErro("⛔ Acesso Bloqueado: " + ex.getMessage());
            }
        });

        card.add(poster, BorderLayout.NORTH);
        card.add(centro, BorderLayout.CENTER);
        card.add(btnEscolher, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Constroi e organiza a estrutura visual da tela de selecoes de lugares
     * com botoes de retorno e o seletor de audio, grade rolavel das poltronas e
     * rodape com um resumo das informacoes
     */
    private JPanel criarPainelAssentos() {
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(20, 34, 20, 34));

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        BotaoArredondado btnVoltar = new BotaoArredondado(
            "← Voltar aos Filmes", COR_CARD, COR_CARD_HOVER, COR_TEXTO, 10
        );
        btnVoltar.addActionListener(e -> {
            atualizarGridCatalogo();
            janela.navegarSubTela("CATALOGO");
        });

        JPanel infoCentro = new JPanel();
        infoCentro.setLayout(new BoxLayout(infoCentro, BoxLayout.Y_AXIS));
        infoCentro.setOpaque(false);

        lblTituloAssentos = new JLabel("Selecione suas Poltronas");
        lblTituloAssentos.setFont(new Font("SansSerif", Font.BOLD, 21));
        lblTituloAssentos.setForeground(COR_TEXTO);
        lblTituloAssentos.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblSubAssentos = new JLabel("Sala • Horário");
        lblSubAssentos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubAssentos.setForeground(COR_TEXTO_SEC);
        lblSubAssentos.setAlignmentX(Component.CENTER_ALIGNMENT);

        infoCentro.add(lblTituloAssentos);
        infoCentro.add(Box.createVerticalStrut(3));
        infoCentro.add(lblSubAssentos);

        JPanel painelIdioma = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        painelIdioma.setOpaque(false);
        JLabel lblAudio = new JLabel("🔊 Áudio definido pela sessão");
        lblAudio.setForeground(COR_TEXTO_SEC);
        lblAudio.setFont(new Font("SansSerif", Font.BOLD, 12));
        painelIdioma.add(lblAudio);

        topo.add(btnVoltar, BorderLayout.WEST);
        topo.add(infoCentro, BorderLayout.CENTER);
        topo.add(painelIdioma, BorderLayout.EAST);

        //Centro com a tela curva, legenda e a grade de poltronas 
        JPanel areaCentral = new JPanel(new BorderLayout(0, 10));
        areaCentral.setOpaque(false);

        TelaCinemaPanel telaCurva = new TelaCinemaPanel();
        telaCurva.setPreferredSize(new Dimension(640, 56));

        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 4));
        legenda.setOpaque(false);
        legenda.add(criarItemLegenda("Livre", COR_SUCESSO));
        legenda.add(criarItemLegenda("Selecionado", COR_SELECIONADO));
        legenda.add(criarItemLegenda("Ocupado", COR_OCUPADO));

        painelGradePoltronas = new JPanel();
        painelGradePoltronas.setLayout(new BoxLayout(painelGradePoltronas, BoxLayout.Y_AXIS));
        painelGradePoltronas.setBackground(COR_FUNDO);

        JScrollPane scrollPoltronas = new JScrollPane(painelGradePoltronas);
        scrollPoltronas.setBorder(null);
        scrollPoltronas.getViewport().setBackground(COR_FUNDO);
        scrollPoltronas.getVerticalScrollBar().setUnitIncrement(16);

        JPanel topoArena = new JPanel(new BorderLayout());
        topoArena.setOpaque(false);
        topoArena.add(telaCurva, BorderLayout.NORTH);
        topoArena.add(legenda, BorderLayout.SOUTH);

        areaCentral.add(topoArena, BorderLayout.NORTH);
        areaCentral.add(scrollPoltronas, BorderLayout.CENTER);

        //Rodape com resumo e botão adicionar ao carrinho
        CardArredondadoPanel rodape = new CardArredondadoPanel(16, COR_SURFACE, COR_BORDA, false);
        rodape.setLayout(new BorderLayout(12, 0));
        rodape.setBorder(new EmptyBorder(14, 20, 14, 20));

        lblResumoAssentos = new JLabel("Nenhum assento selecionado");
        lblResumoAssentos.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblResumoAssentos.setForeground(COR_TEXTO);

        BotaoArredondado btnConfirmarAssentos = new BotaoArredondado(
            "Adicionar Ingressos ao Carrinho →", COR_SUCESSO, new Color(39, 174, 96), Color.WHITE, 12
        );
        btnConfirmarAssentos.addActionListener(e -> confirmarIngressosNoCarrinho());

        rodape.add(lblResumoAssentos, BorderLayout.CENTER);
        rodape.add(btnConfirmarAssentos, BorderLayout.EAST);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(areaCentral, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    //Legenda com o significado das cores das poltronas
    private JPanel criarItemLegenda(String texto, Color cor) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JPanel amostra = new JPanel();
        amostra.setPreferredSize(new Dimension(14, 14));
        amostra.setBackground(cor);
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COR_TEXTO_SEC);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        p.add(amostra);
        p.add(lbl);
        return p;
    }


    /**
     * Prepara e abre o mapa interativo dos assentos disponiveis na sessao
     * com o idioma padrao, reconstruindo as fileiras das poltronas a partir
     * da matriz da sala 
     */
    
    private void abrirMapaAssentos(Sessao sessao) {
        this.sessaoSelecionada = sessao;
        this.poltronasSelecionadas.clear();

        Sala sala = sessao.getSala();
        lblTituloAssentos.setText("🎬 " + sessao.getFilme().getTitulo());
        lblSubAssentos.setText("Sala " + sala.getNumero() + " (" + sala.getTipoSala() + ")  •  " +
            (sessao.is3D() ? "3D" : "2D") + "  •  Horário: " + sessao.getHorario());

        painelGradePoltronas.removeAll();
        boolean[][] ocupados = sala.getAssentosOcupados();

        for (int f = 0; f < ocupados.length; f++) {
            char letraFileira = (char) ('A' + f);
            JPanel linhaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 3));
            linhaPanel.setOpaque(false);

            JLabel lblEsq = new JLabel(String.valueOf(letraFileira));
            lblEsq.setForeground(COR_TEXTO_SEC);
            lblEsq.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblEsq.setPreferredSize(new Dimension(20, 28));
            linhaPanel.add(lblEsq);

            int qtdColunas = ocupados[f].length;
            int metade = qtdColunas / 2;

            for (int c = 0; c < qtdColunas; c++) {
                // Corredor central
                if (c == metade) {
                    linhaPanel.add(Box.createHorizontalStrut(24));
                }

                String codigo = Sala.formatarAssento(f, c);
                boolean jaOcupado = ocupados[f][c];
                BotaoPoltrona btnPoltrona = new BotaoPoltrona(codigo, jaOcupado);

                final int filaIdx = f;
                final int colIdx = c;

                if (!jaOcupado) {
                    btnPoltrona.addActionListener(e -> {
                        int[] existente = null;
                        for (int[] par : poltronasSelecionadas) {
                            if (par[0] == filaIdx && par[1] == colIdx) {
                                existente = par;
                                break;
                            }
                        }
                        if (existente != null) {
                            poltronasSelecionadas.remove(existente);
                            btnPoltrona.setSelecionado(false);
                        } else {
                            poltronasSelecionadas.add(new int[]{filaIdx, colIdx});
                            btnPoltrona.setSelecionado(true);
                        }
                        atualizarResumoAssentos();
                    });
                }

                linhaPanel.add(btnPoltrona);
            }

            JLabel lblDir = new JLabel(String.valueOf(letraFileira));
            lblDir.setForeground(COR_TEXTO_SEC);
            lblDir.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblDir.setPreferredSize(new Dimension(20, 28));
            lblDir.setHorizontalAlignment(SwingConstants.RIGHT);
            linhaPanel.add(lblDir);

            painelGradePoltronas.add(linhaPanel);
        }

        atualizarResumoAssentos();
        painelGradePoltronas.revalidate();
        painelGradePoltronas.repaint();
        janela.navegarSubTela("ASSENTOS");
    }

    //Atualiza a disposicao dos assentos
    private void atualizarResumoAssentos() {
        if (sessaoSelecionada == null || poltronasSelecionadas.isEmpty()) {
            lblResumoAssentos.setText("Nenhum assento selecionado");
            return;
        }
        Ingresso exemplo = new Ingresso(sessaoSelecionada, 0, 0, false);
        double total = exemplo.valorFinal() * poltronasSelecionadas.size();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < poltronasSelecionadas.size(); i++) {
            int[] p = poltronasSelecionadas.get(i);
            sb.append(Sala.formatarAssento(p[0], p[1]));
            if (i < poltronasSelecionadas.size() - 1) sb.append(", ");
        }
        lblResumoAssentos.setText(String.format("%d assento(s) [%s]  •  Subtotal: R$ %.2f (meia-entrada ajustável no carrinho)",
            poltronasSelecionadas.size(), sb.toString(), total));
    }

    /**
     * Valida a selecao de poltronas e transforma em objeto e redireciona para o carrinho
     */
    private void confirmarIngressosNoCarrinho() {
        if (sessaoSelecionada == null || poltronasSelecionadas.isEmpty()) {
            janela.exibirErro("Selecione pelo menos uma poltrona livre.");
            return;
        }

        for (int[] pos : poltronasSelecionadas) {
            Ingresso ingresso = new Ingresso(sessaoSelecionada, pos[0], pos[1], false);
            janela.getCarrinhoService().adicionarItem(new ItemCarrinho(ingresso, 1));
        }

        int op = JOptionPane.showConfirmDialog(
            janela,
            poltronasSelecionadas.size() + " ingresso(s) adicionado(s) ao carrinho!\nDeseja ir para o Carrinho agora? (Não = visitar Bomboniere)",
            "Ingressos Adicionados",
            JOptionPane.YES_NO_OPTION
        );

        poltronasSelecionadas.clear();
        if (op == JOptionPane.YES_OPTION) {
            atualizarTelaCarrinho();
            janela.navegarSubTela("CARRINHO");
        } else {
            janela.getTelaBomboniere().atualizarGridBomboniere();
            janela.navegarSubTela("BOMBONIERE");
        }
    }

    /**
     * Cria e formata o a aba do carrinho com as formas de pagamento
     * o resumo do pedido ate entao e o resumo do valor total
     */
    private JPanel criarPainelCarrinho() {
        JPanel painel = new JPanel(new BorderLayout(20, 15));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(22, 34, 22, 34));

        JLabel titulo = new JLabel("🛒 Meu Carrinho & Finalização");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO);

        listaCarrinhoContainer = new JPanel();
        listaCarrinhoContainer.setLayout(new BoxLayout(listaCarrinhoContainer, BoxLayout.Y_AXIS));
        listaCarrinhoContainer.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(listaCarrinhoContainer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COR_FUNDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Lateral direita: Resumo financeiro e pagamento
        CardArredondadoPanel resumoCard = new CardArredondadoPanel(18, COR_CARD, COR_BORDA, false);
        resumoCard.setLayout(new BoxLayout(resumoCard, BoxLayout.Y_AXIS));
        resumoCard.setBorder(new EmptyBorder(22, 22, 22, 22));
        resumoCard.setPreferredSize(new Dimension(350, 0));

        JLabel lblResumoTitulo = new JLabel("Resumo do Pedido");
        lblResumoTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblResumoTitulo.setForeground(COR_TEXTO);
        lblResumoTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblResumoFinanceiro = new JLabel("Carrinho vazio");
        lblResumoFinanceiro.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblResumoFinanceiro.setForeground(COR_TEXTO);
        lblResumoFinanceiro.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoArredondado btnPagarPix = new BotaoArredondado(
            "💠 Finalizar com PIX", COR_SUCESSO, new Color(39, 174, 96), Color.WHITE, 12
        );
        btnPagarPix.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnPagarPix.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoArredondado btnPagarCartao = new BotaoArredondado(
            "💳 Finalizar com Cartão", COR_INFO_AZUL, new Color(41, 128, 185), Color.WHITE, 12
        );
        btnPagarCartao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnPagarCartao.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoArredondado btnLimpar = new BotaoArredondado(
            "Esvaziar Carrinho", new Color(75, 32, 38), new Color(105, 42, 50), COR_TEXTO, 12
        );
        btnLimpar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLimpar.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnPagarPix.addActionListener(e -> processarCheckout("PIX"));
        btnPagarCartao.addActionListener(e -> processarCheckout("CARTAO"));
        btnLimpar.addActionListener(e -> {
            janela.getCarrinhoService().getCarrinhoAtual().clear();
            atualizarTelaCarrinho();
        });

        resumoCard.add(lblResumoTitulo);
        resumoCard.add(Box.createVerticalStrut(16));
        resumoCard.add(lblResumoFinanceiro);
        resumoCard.add(Box.createVerticalGlue());
        resumoCard.add(btnPagarPix);
        resumoCard.add(Box.createVerticalStrut(10));
        resumoCard.add(btnPagarCartao);
        resumoCard.add(Box.createVerticalStrut(10));
        resumoCard.add(btnLimpar);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        painel.add(resumoCard, BorderLayout.EAST);
        return painel;
    }

    //Atualiza o carrinho e calcula o valor final apos cada adicao ou remocao de itens
    public void atualizarTelaCarrinho() {
        if (listaCarrinhoContainer == null) return;
        listaCarrinhoContainer.removeAll();

        List<ItemCarrinho> itens = janela.getCarrinhoService().getCarrinhoAtual();
        if (itens.isEmpty()) {
            JLabel vazio = new JLabel("Seu carrinho está vazio. Escolha filmes ou combos da bomboniere!");
            vazio.setForeground(COR_TEXTO_SEC);
            vazio.setFont(new Font("SansSerif", Font.PLAIN, 15));
            listaCarrinhoContainer.add(vazio);
        } else {
            for (int i = 0; i < itens.size(); i++) {
                ItemCarrinho ic = itens.get(i);
                listaCarrinhoContainer.add(criarLinhaItemCarrinho(ic, i));
                listaCarrinhoContainer.add(Box.createVerticalStrut(10));
            }
        }

        double subtotal = janela.getCarrinhoService().calcularSubtotal();
        Cliente cli = janela.getClienteLogado();
        double totalFinal = janela.getCarrinhoService().calcularTotalComDesconto(cli);
        double desconto = subtotal - totalFinal;

        StringBuilder html = new StringBuilder("<html><body style='width:270px;'>");
        html.append(String.format("Subtotal: <b>R$ %.2f</b><br><br>", subtotal));
        if (desconto > 0.009) {
            html.append(String.format("<font color='#F1C40F'>Desconto VIP (20%%): <b>- R$ %.2f</b></font><br><br>", desconto));
        } else {
            html.append("<font color='#A5A8B9'>Desconto VIP: R$ 0,00 (Cliente Comum)</font><br><br>");
        }
        html.append(String.format("<font size='5' color='#2ECC71'>Total a Pagar: <b>R$ %.2f</b></font>", totalFinal));
        html.append("</body></html>");
        lblResumoFinanceiro.setText(html.toString());

        listaCarrinhoContainer.revalidate();
        listaCarrinhoContainer.repaint();
    }

    //Mostra o que esta sendo comprado e quanto custa
    private JPanel criarLinhaItemCarrinho(ItemCarrinho ic, int index) {
        CardArredondadoPanel linha = new CardArredondadoPanel(14, COR_CARD, COR_BORDA, false);
        linha.setLayout(new BorderLayout(12, 0));
        linha.setBorder(new EmptyBorder(12, 16, 12, 16));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        ItemVenda item = ic.getItem();
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel lblNome = new JLabel(item.getNome());
        lblNome.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblNome.setForeground(COR_TEXTO);

        JLabel lblValor = new JLabel(String.format("Valor: R$ %.2f", ic.calcularPrecoFinal()));
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblValor.setForeground(COR_SUCESSO);

        info.add(lblNome);
        info.add(Box.createVerticalStrut(4));
        info.add(lblValor);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        acoes.setOpaque(false);

        // Se for ingresso, permite alternar Meia-Entrada (50%) individualmente
        if (item instanceof Ingresso) {
            Ingresso ing = (Ingresso) item;
            JCheckBox chkMeia = new JCheckBox("Meia-Entrada (50%)", ing.isMeiaEntrada());
            chkMeia.setOpaque(false);
            chkMeia.setForeground(COR_VIP_OURO);
            chkMeia.setFont(new Font("SansSerif", Font.BOLD, 12));
            chkMeia.addActionListener(e -> {
            Ingresso atualizado = new Ingresso(ing.getSessao(), ing.getLinha(), ing.getColuna(), chkMeia.isSelected());
            janela.getCarrinhoService().getCarrinhoAtual().set(index, new ItemCarrinho(atualizado, ic.getQuantidade()));
            atualizarTelaCarrinho();
            });
            acoes.add(chkMeia);
        }

        BotaoArredondado btnRemover = new BotaoArredondado(
            "Remover", new Color(90, 35, 42), new Color(130, 45, 55), Color.WHITE, 8
        );
        btnRemover.addActionListener(e -> {
            janela.getCarrinhoService().getCarrinhoAtual().remove(ic);
            atualizarTelaCarrinho();
        });
        acoes.add(btnRemover);

        linha.add(info, BorderLayout.CENTER);
        linha.add(acoes, BorderLayout.EAST);
        return linha;
    }

    /**
     * Faz a validacao se a compra pode acontecer,
     * confere se ha itens no carrinho, e a disponibilidade das poltronas selecionadas,
     * reserva os assentos na sala, gera e salva o pedido e exibe o comprovante
     */
    private void processarCheckout(String tipoPagamento) {
        List<ItemCarrinho> itens = janela.getCarrinhoService().getCarrinhoAtual();
        if (itens.isEmpty()) {
            janela.exibirErro("Seu carrinho está vazio!");
            return;
        }

        Cliente cliente = janela.getClienteLogado();
        if (cliente == null) return;

        // Verifica se alguma poltrona escolhida foi ocupada antes de concluir
        for (ItemCarrinho ic : itens) {
            if (ic.getItem() instanceof Ingresso) {
                Ingresso ing = (Ingresso) ic.getItem();
                if (ing.getSessao().getSala().isAssentoOcupado(ing.getLinha(), ing.getColuna())) {
                    janela.exibirErro("O assento " + ing.getCodigoAssento() + " já foi ocupado! Remova-o do carrinho.");
                    return;
                }
            }
        }

        MetodoPagamento pagamento;
        if ("PIX".equals(tipoPagamento)) {
            String chaveCinema = "pix@cineufc.com.br";
            double totalPagar = janela.getCarrinhoService().calcularTotalComDesconto(cliente);

            JPanel painelPix = new JPanel(new BorderLayout(0, 10));
            JLabel lblInstrucao = new JLabel(String.format(
                "<html><center><b>Escaneie o QR Code ou copie a chave PIX do CINE UFC</b><br><br>" +
                "Valor: <font color='#2ECC71'><b>R$ %.2f</b></font><br>" +
                "Chave PIX (E-mail): <b>%s</b></center></html>", totalPagar, chaveCinema
            ), SwingConstants.CENTER);

            JPanel qrPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    int size = 120;
                    int x0 = (getWidth() - size) / 2;
                    g.setColor(Color.WHITE);
                    g.fillRect(x0, 5, size, size);
                    g.setColor(Color.BLACK);
                    java.util.Random rnd = new java.util.Random(42);
                    for (int r = 0; r < 12; r++) {
                        for (int c = 0; c < 12; c++) {
                            boolean canto = (r < 3 && c < 3) || (r < 3 && c > 8) || (r > 8 && c < 3);
                            if (canto || rnd.nextBoolean()) {
                                g.fillRect(x0 + 6 + c * 9, 11 + r * 9, 8, 8);
                            }
                        }
                    }
                }
            };
            qrPanel.setPreferredSize(new Dimension(260, 132));

            painelPix.add(lblInstrucao, BorderLayout.NORTH);
            painelPix.add(qrPanel, BorderLayout.CENTER);

            int confirmou = JOptionPane.showConfirmDialog(
                janela,
                painelPix,
                "Pagamento Instantâneo PIX - CINE UFC",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            if (confirmou != JOptionPane.OK_OPTION) return;

            pagamento = new PagamentoPix(chaveCinema);
        } else {
            String numero = JOptionPane.showInputDialog(janela, "Número do Cartão (16 dígitos):", "4532891022349981");
            if (numero == null || numero.trim().isEmpty()) return;
            String titular = JOptionPane.showInputDialog(janela, "Nome do Titular:", cliente.getNome().toUpperCase());
            if (titular == null || titular.trim().isEmpty()) return;
            String parcelasStr = JOptionPane.showInputDialog(janela, "Número de Parcelas (1 a 12):", "1");
            if (parcelasStr == null || parcelasStr.trim().isEmpty()) return;
            int parcelas;
            try {
                parcelas = Integer.parseInt(parcelasStr.trim());
            } catch (NumberFormatException ex) {
                janela.exibirErro("Número de parcelas inválido.");
                return;
            }
            pagamento = new PagamentoCartao(numero.trim().replace(" ", ""), titular.trim(), parcelas);
        }

        // Reserva definitivamente cada poltrona na Sala
        try {
            for (ItemCarrinho ic : itens) {
                if (ic.getItem() instanceof Ingresso) {
                    Ingresso ing = (Ingresso) ic.getItem();
                    ing.getSessao().getSala().reservarAssento(ing.getLinha(), ing.getColuna());
                }
            }
        } catch (AssentoOcupadoException ex) {
            janela.exibirErro(ex.getMessage());
            return;
        }

        Pedido pedidoConcluido = janela.getCarrinhoService().finalizarCompra(cliente, pagamento);
        if (pedidoConcluido != null) {
            janela.getHistoricoPedidos().add(pedidoConcluido);
            janela.salvarTudo();

            JOptionPane.showMessageDialog(
                janela,
                String.format("✅ Compra concluída com sucesso!\nCliente: %s\nTotal Pago: R$ %.2f\nPagamento: %s",
                    cliente.getNome(), pedidoConcluido.getValorTotal(), pedidoConcluido.getDetalhesPagamento()),
                "Comprovante CINE UFC",
                JOptionPane.INFORMATION_MESSAGE
            );

            atualizarTelaCarrinho();
            atualizarTelaHistorico();
            janela.navegarSubTela("HISTORICO");
        } 
        else {
            // Libera os assentos caso o pagamento tenha sido recusado
            for (ItemCarrinho ic : itens) {
                if (ic.getItem() instanceof Ingresso) {
                    Ingresso ing = (Ingresso) ic.getItem();
                    ing.getSessao().getSala().liberarAssento(ing.getLinha(), ing.getColuna());
                }
            }
            janela.exibirErro("Pagamento recusado! Verifique os dados do cartão (mínimo 16 dígitos).");
        }
    }

    /**
     * Cria e formata o painel de avaliacoes do publico 
     */
    private JPanel criarPainelReviews() {
        JPanel painel = new JPanel(new BorderLayout(20, 15));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(22, 34, 22, 34));

        JLabel titulo = new JLabel("⭐ Avaliações & Reviews do Público");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO);

        listaReviewsContainer = new JPanel();
        listaReviewsContainer.setLayout(new BoxLayout(listaReviewsContainer, BoxLayout.Y_AXIS));
        listaReviewsContainer.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(listaReviewsContainer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COR_FUNDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Formulário lateral para escrever review (apenas VIP)
        CardArredondadoPanel formCard = new CardArredondadoPanel(18, COR_CARD, COR_BORDA, false);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        formCard.setPreferredSize(new Dimension(350, 0));

        JLabel lblFormTitulo = new JLabel("✍️ Escrever Avaliação");
        lblFormTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblFormTitulo.setForeground(COR_VIP_OURO);
        lblFormTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRegra = new JLabel("<html><font color='#A5A8B9'>Exclusivo para clientes do Clube VIP (Assinantes).</font></html>");
        lblRegra.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<Filme> cmbFilmes = new JComboBox<>();
        cmbFilmes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbFilmes.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<Integer> cmbNota = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        cmbNota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbNota.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea txtComentario = new JTextArea(4, 20);
        txtComentario.setLineWrap(true);
        txtComentario.setWrapStyleWord(true);
        txtComentario.setBackground(new Color(46, 46, 60));
        txtComentario.setForeground(COR_TEXTO);
        txtComentario.setCaretColor(Color.WHITE);
        txtComentario.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane scrollComent = new JScrollPane(txtComentario);
        scrollComent.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        scrollComent.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoArredondado btnPublicar = new BotaoArredondado(
            "Publicar Review ⭐", COR_DESTAQUE, COR_DESTAQUE_HOV, Color.WHITE, 12
        );
        btnPublicar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnPublicar.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnPublicar.addActionListener(e -> {
            Cliente cli = janela.getClienteLogado();
            if (!(cli instanceof ClienteAssinante)) {
                janela.exibirErro("Apenas Clientes Assinantes (VIP) podem publicar reviews de filmes!");
                return;
            }
            Filme filmeSelecionado = (Filme) cmbFilmes.getSelectedItem();
            Integer nota = (Integer) cmbNota.getSelectedItem();
            String comentario = txtComentario.getText().trim();

            if (filmeSelecionado == null || comentario.isEmpty()) {
                janela.exibirErro("Selecione um filme e escreva seu comentário.");
                return;
            }

            try {
                janela.getGerenciadorReview().avaliarFilme(cli, filmeSelecionado, nota, comentario);
                janela.salvarTudo();
                txtComentario.setText("");
                atualizarTelaReviews();
                JOptionPane.showMessageDialog(janela, "Review publicada com sucesso!");
            } catch (NotaInvalidaException | ReviewDuplicadaException ex) {
                janela.exibirErro(ex.getMessage());
            }
        });

        formCard.putClientProperty("cmbFilmes", cmbFilmes);
        formCard.add(lblFormTitulo);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(lblRegra);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(criarLabelEsq("Filme:"));
        formCard.add(cmbFilmes);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(criarLabelEsq("Nota (1 a 5 estrelas):"));
        formCard.add(cmbNota);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(criarLabelEsq("Seu Comentário:"));
        formCard.add(scrollComent);
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(btnPublicar);

        painel.putClientProperty("formCard", formCard);
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        painel.add(formCard, BorderLayout.EAST);
        return painel;
    }

    /**
     * Atualiza a tela das reviews sempre que ha alguma alteracao,
     * seja por adicao de uma review ou o usuario abre e fecha essa tela
     */
    @SuppressWarnings("unchecked")
    public void atualizarTelaReviews() {
        if (listaReviewsContainer == null) return;

        // Atualiza combo de filmes no formulário lateral
        CardArredondadoPanel formCard = (CardArredondadoPanel) painelReviews.getClientProperty("formCard");
        if (formCard != null) {
            JComboBox<Filme> cmbFilmes = (JComboBox<Filme>) formCard.getClientProperty("cmbFilmes");
            cmbFilmes.removeAllItems();
            for (Filme f : janela.getFilmes()) {
                cmbFilmes.addItem(f);
            }
        }

        listaReviewsContainer.removeAll();
        List<Review> reviews = janela.getGerenciadorReview().getListaReviews();

        if (reviews.isEmpty()) {
            JLabel vazio = new JLabel("Nenhuma avaliação publicada ainda.");
            vazio.setForeground(COR_TEXTO_SEC);
            listaReviewsContainer.add(vazio);
        } else {
            for (Review r : reviews) {
                CardArredondadoPanel cardR = new CardArredondadoPanel(14, COR_CARD, COR_BORDA, false);
                cardR.setLayout(new BorderLayout(0, 6));
                cardR.setBorder(new EmptyBorder(14, 18, 14, 18));
                cardR.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

                JPanel topR = new JPanel(new BorderLayout());
                topR.setOpaque(false);
                JLabel lblFilme = new JLabel("🎬 " + r.getNomeFilme());
                lblFilme.setFont(new Font("SansSerif", Font.BOLD, 15));
                lblFilme.setForeground(COR_TEXTO);

                int notaInt = (int) r.getNota();
                String estrelas = "★".repeat(Math.max(1, notaInt)) + "☆".repeat(Math.max(0, 5 - notaInt));
                JLabel lblEstrelas = new JLabel(estrelas + " (" + notaInt + "/5)");
                lblEstrelas.setFont(new Font("SansSerif", Font.BOLD, 14));
                lblEstrelas.setForeground(COR_VIP_OURO);

                topR.add(lblFilme, BorderLayout.WEST);
                topR.add(lblEstrelas, BorderLayout.EAST);

                JLabel lblAutor = new JLabel("Por: " + r.getCliente().getNome() + " ⭐ VIP");
                lblAutor.setFont(new Font("SansSerif", Font.BOLD, 12));
                lblAutor.setForeground(COR_TEXTO_SEC);

                JLabel lblComent = new JLabel("<html>\"" + r.getComentario() + "\"</html>");
                lblComent.setFont(new Font("SansSerif", Font.PLAIN, 13));
                lblComent.setForeground(COR_TEXTO);

                cardR.add(topR, BorderLayout.NORTH);
                cardR.add(lblAutor, BorderLayout.CENTER);
                cardR.add(lblComent, BorderLayout.SOUTH);

                listaReviewsContainer.add(cardR);
                listaReviewsContainer.add(Box.createVerticalStrut(10));
            }
        }

        listaReviewsContainer.revalidate();
        listaReviewsContainer.repaint();
    }

    //Cria o painel com o historico dos pedidos de determinado cliente
    private JPanel criarPainelHistorico() {
        JPanel painel = new JPanel(new BorderLayout(0, 15));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(22, 34, 22, 34));

        JLabel titulo = new JLabel("🧾 Meus Pedidos & Comprovantes");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO);

        listaHistoricoContainer = new JPanel();
        listaHistoricoContainer.setLayout(new BoxLayout(listaHistoricoContainer, BoxLayout.Y_AXIS));
        listaHistoricoContainer.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(listaHistoricoContainer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COR_FUNDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    //Atualiza a tela de pedidos sempre que um pedido eh adicionado ou o cliente abre a aba novamente
    public void atualizarTelaHistorico() {
        if (listaHistoricoContainer == null) return;
        listaHistoricoContainer.removeAll();

        Cliente logado = janela.getClienteLogado();
        List<Pedido> meusPedidos = new ArrayList<>();
        if (logado != null) {
            for (Pedido p : janela.getHistoricoPedidos()) {
                if (p.getCliente() != null && p.getCliente().getEmail().equalsIgnoreCase(logado.getEmail())) {
                    meusPedidos.add(p);
                }
            }
        }

        if (meusPedidos.isEmpty()) {
            JLabel vazio = new JLabel("Você ainda não realizou nenhuma compra.");
            vazio.setForeground(COR_TEXTO_SEC);
            vazio.setFont(new Font("SansSerif", Font.PLAIN, 15));
            listaHistoricoContainer.add(vazio);
        } else {
            for (int i = meusPedidos.size() - 1; i >= 0; i--) {
                Pedido p = meusPedidos.get(i);
                CardArredondadoPanel cardP = new CardArredondadoPanel(16, COR_CARD, COR_BORDA, false);
                cardP.setLayout(new BorderLayout(0, 8));
                cardP.setBorder(new EmptyBorder(16, 20, 16, 20));
                cardP.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));

                JPanel topP = new JPanel(new BorderLayout());
                topP.setOpaque(false);
                String data = p.getDataHora() != null ? p.getDataHora() : "Recente";
                JLabel lblCab = new JLabel("🎟️ Pedido #" + (i + 1) + "  •  " + data + "  •  " + p.getDetalhesPagamento());
                lblCab.setFont(new Font("SansSerif", Font.BOLD, 14));
                lblCab.setForeground(COR_TEXTO);

                JLabel lblTot = new JLabel(String.format("Total Pago: R$ %.2f", p.getValorTotal()));
                lblTot.setFont(new Font("SansSerif", Font.BOLD, 15));
                lblTot.setForeground(COR_SUCESSO);

                topP.add(lblCab, BorderLayout.WEST);
                topP.add(lblTot, BorderLayout.EAST);

                StringBuilder sbItens = new StringBuilder("<html>");
                for (ItemCarrinho ic : p.getItens()) {
                    sbItens.append("• ").append(ic.getItem().getNome()).append("<br>");
                }
                sbItens.append("</html>");

                JLabel lblItens = new JLabel(sbItens.toString());
                lblItens.setForeground(COR_TEXTO_SEC);
                lblItens.setFont(new Font("SansSerif", Font.PLAIN, 13));

                cardP.add(topP, BorderLayout.NORTH);
                cardP.add(lblItens, BorderLayout.CENTER);

                listaHistoricoContainer.add(cardP);
                listaHistoricoContainer.add(Box.createVerticalStrut(12));
            }
        }

        listaHistoricoContainer.revalidate();
        listaHistoricoContainer.repaint();
    }

    //Cria o campo de texto
    private JLabel criarLabelEsq(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COR_TEXTO_SEC);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // Getters dos painéis usados pela JanelaPrincipal
    public JPanel getPainelCatalogo()  { return painelCatalogo; }
    public JPanel getPainelAssentos()  { return painelAssentos; }
    public JPanel getPainelReviews()   { return painelReviews; }
    public JPanel getPainelCarrinho()  { return painelCarrinho; }
    public JPanel getPainelHistorico() { return painelHistorico; }
}