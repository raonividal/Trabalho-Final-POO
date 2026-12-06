package view;

//importa as bibliotecas necessarias para fazer o layout e a depedencia de outros arquivos
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

import exception.NotaInvalidaException;
import model.*;
import persistence.GerenciadorArquivos;
import service.*;
import view.ComponentesCinema.BotaoArredondado;

import static view.ComponentesCinema.*;

public class JanelaPrincipal extends JFrame {

    //Decide qual tela está visivel no topo da pilha
    private CardLayout gerenciadorTelas;

    //Moldura para organizar e agrupar os elementos visuais na tela 
    private JPanel containerPaineis;

    //Guarda a lista com todos os clientes
    private ArrayList<Cliente> listaClientes;
    private ArrayList<Filme> listaFilmes;
    private ArrayList<Sessao> listaSessoes;

    //Define o endereco onde os clientes ja catalogados estao armazenados
    public static final String ARQUIVO_SALAS      = "bancoDeDados/salas.dat";
    public static final String ARQUIVO_FILMES     = "bancoDeDados/filmes.dat";
    public static final String ARQUIVO_SESSOES    = "bancoDeDados/sessoes.dat";
    public static final String ARQUIVO_CLIENTES   = "bancoDeDados/clientes.dat";
    public static final String ARQUIVO_BOMBONIERE = "bancoDeDados/bomboniere.dat";
    public static final String ARQUIVO_REVIEWS    = "bancoDeDados/reviews.dat";
    public static final String ARQUIVO_PEDIDOS    = "bancoDeDados/pedidos.dat";

    //Inicia os servicos do sistema
    private List<Sala> salas;
    private List<Filme> filmes;
    private List<Sessao> sessoes;
    private List<Bomboniere> catalogoBomboniere;
    private List<Pedido> historicoPedidos;
    private GerenciadorClientes gerenciadorClientes;
    private GerenciadorReview gerenciadorReview;
    private CarrinhoService carrinhoService;
    
    private Cliente clienteLogado;
    private boolean isAdmin = false;

    //Gerenciadores de navegação
    private CardLayout cardLayout = new CardLayout();
    private JPanel containerPrincipal = new JPanel(cardLayout);

    private CardLayout subCardLayout = new CardLayout();
    private JPanel subContainer = new JPanel(subCardLayout);
    private String abaAtiva = "CATALOGO";

    //Componentes da Navbar Superior
    private JLabel lblUsuarioTopo;
    private JButton navFilmes, navBomboniere, navReviews, navCarrinho, navHistorico, navAdmin;

    //Referencias as telas modulares
    private TelaCliente telaCliente;
    private TelaBomboniere telaBomboniere;
    private TelaAdmin telaAdmin;

    //Frase que indica ao compilador que o conteudo do arquivo eh conhecido
    @SuppressWarnings("unchecked")

    public JanelaPrincipal() {
        carregarDadosPersistidos();

        //Nomeia a janela
        setTitle("CINE UFC - Sistema de Vendas e Autoatendimento");
        //Define o tamanho da janela
        setSize(1220, 820);
        setMinimumSize(new Dimension(1060, 720));
        //Define que a janela sera fechada no botao x
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COR_FUNDO);

        containerPrincipal.setBackground(COR_FUNDO);
        containerPrincipal.add(new TelaLogin(this), "LOGIN");
        containerPrincipal.add(new TelaCadastro(this), "CADASTRO");
        containerPrincipal.add(criarTelaPrincipalComNavbar(), "APP");

        add(containerPrincipal);
        cardLayout.show(containerPrincipal, "LOGIN");
    }

    //Persistencia dos dados (gerenciador de arquivos + dados iniciais)
    @SuppressWarnings("unchecked")
    private void carregarDadosPersistidos() {
        // 1. Salas
        salas = (List<Sala>) GerenciadorArquivos.carregar(ARQUIVO_SALAS);
        if (salas == null || salas.isEmpty()) {
            salas = DadosIniciais.criarSalasPadrao();
            GerenciadorArquivos.salvar(salas, ARQUIVO_SALAS);
        }

        // 2. Filmes
        filmes = (List<Filme>) GerenciadorArquivos.carregar(ARQUIVO_FILMES);
        if (filmes == null || filmes.isEmpty()) {
            filmes = DadosIniciais.criarFilmesPadrao();
            GerenciadorArquivos.salvar(filmes, ARQUIVO_FILMES);
        }

        // 3. Sessões
        sessoes = (List<Sessao>) GerenciadorArquivos.carregar(ARQUIVO_SESSOES);
        if (sessoes == null || sessoes.isEmpty()) {
            sessoes = DadosIniciais.criarSessoesPadrao(filmes, salas);
            GerenciadorArquivos.salvar(sessoes, ARQUIVO_SESSOES);
        }

        // 4. Clientes (via GerenciadorClientes)
        gerenciadorClientes = new GerenciadorClientes();
        List<Cliente> clientesSalvos = (List<Cliente>) GerenciadorArquivos.carregar(ARQUIVO_CLIENTES);
        if (clientesSalvos == null || clientesSalvos.isEmpty()) {
            clientesSalvos = criarClientesIniciais();
            GerenciadorArquivos.salvar(clientesSalvos, ARQUIVO_CLIENTES);
        }
        for (Cliente c : clientesSalvos) {
            try {
                gerenciadorClientes.cadastrarCliente(c);
            } catch (Exception ignored) {}
        }

        // 5. Bomboniere (16 itens categorizados)
        catalogoBomboniere = (List<Bomboniere>) GerenciadorArquivos.carregar(ARQUIVO_BOMBONIERE);
        if (catalogoBomboniere == null || catalogoBomboniere.isEmpty()) {
            catalogoBomboniere = criarBomboniereInicial();
            GerenciadorArquivos.salvar(catalogoBomboniere, ARQUIVO_BOMBONIERE);
        }

        // 6. Reviews (via GerenciadorReview)
        gerenciadorReview = new GerenciadorReview();
        List<Review> reviewsSalvas = (List<Review>) GerenciadorArquivos.carregar(ARQUIVO_REVIEWS);
        if (reviewsSalvas == null) {
            reviewsSalvas = criarReviewsIniciais(clientesSalvos);
            GerenciadorArquivos.salvar(reviewsSalvas, ARQUIVO_REVIEWS);
        }
        gerenciadorReview.setListaReviews(reviewsSalvas);

        // 7. Histórico de Pedidos e CarrinhoService
        historicoPedidos = (List<Pedido>) GerenciadorArquivos.carregar(ARQUIVO_PEDIDOS);
        if (historicoPedidos == null) {
            historicoPedidos = new ArrayList<>();
            GerenciadorArquivos.salvar(historicoPedidos, ARQUIVO_PEDIDOS);
        }
        carrinhoService = new CarrinhoService();
    }

    public void salvarTudo() {
        GerenciadorArquivos.salvar(salas, ARQUIVO_SALAS);
        GerenciadorArquivos.salvar(filmes, ARQUIVO_FILMES);
        GerenciadorArquivos.salvar(sessoes, ARQUIVO_SESSOES);
        GerenciadorArquivos.salvar(new ArrayList<>(gerenciadorClientes.listarClientes()), ARQUIVO_CLIENTES);
        GerenciadorArquivos.salvar(catalogoBomboniere, ARQUIVO_BOMBONIERE);
        GerenciadorArquivos.salvar(new ArrayList<>(gerenciadorReview.getListaReviews()), ARQUIVO_REVIEWS);
        GerenciadorArquivos.salvar(historicoPedidos, ARQUIVO_PEDIDOS);
    }

    private List<Cliente> criarClientesIniciais() {
        List<Cliente> lista = new ArrayList<>();
        lista.add(new ClienteAssinante("Admin VIP", 20, "11122233344", "admin@cinema.com", "123"));
        lista.add(new ClienteComum("Usuário Menor", 12, "55566677788", "menor@cinema.com", "123"));
        lista.add(new ClienteComum("Joao", 19, "124362718", "joao@gmail.com", "joao123"));
        lista.add(new ClienteAssinante("Maria", 18, "08037092348", "maria@gmail.com", "maria123"));
        return lista;
    }

    private List<Bomboniere> criarBomboniereInicial() {
        List<Bomboniere> lista = new ArrayList<>();
        lista.add(new Bomboniere("Combo Casal Mega", "Balde Pipoca G + 2 Refris 700ml + M&M's", "COMBOS", "🍿", 58.00));
        lista.add(new Bomboniere("Combo Família Suprema", "2 Baldes Pipoca G + 4 Refris + Nachos", "COMBOS", "🎉", 94.00));
        lista.add(new Bomboniere("Combo Individual Clássico", "Pipoca Média + Refrigerante 500ml", "COMBOS", "🥤", 34.00));
        lista.add(new Bomboniere("Combo Kids Divertido", "Mini Pipoca + Suco 300ml + Colecionável", "COMBOS", "🧸", 29.00));
        lista.add(new Bomboniere("Pipoca Salgada Balde Gigante", "Estourada na hora com manteiga opcional", "PIPOCAS", "🍿", 28.00));
        lista.add(new Bomboniere("Pipoca Doce Caramelizada", "Crocante com cobertura de caramelo", "PIPOCAS", "🍯", 26.00));
        lista.add(new Bomboniere("Pipoca Gourmet Meio a Meio", "Metade salgada amanteigada, metade doce", "PIPOCAS", "✨", 30.00));
        lista.add(new Bomboniere("Nachos Supremos com Cheddar", "Tortilhas crocantes, cheddar cremoso e jalapeño", "SALGADOS", "🧀", 32.00));
        lista.add(new Bomboniere("Cachorro-Quente Gourmet", "Salsicha artesanal, molho especial e batata palha", "SALGADOS", "🌭", 24.00));
        lista.add(new Bomboniere("Batata Frita Crocante com Bacon", "Porção individual servida quentinha", "SALGADOS", "🍟", 22.00));
        lista.add(new Bomboniere("Refrigerante Gelado 700ml", "Coca-Cola, Guaraná Antarctica, Sprite ou Fanta", "BEBIDAS", "🥤", 15.00));
        lista.add(new Bomboniere("Suco Natural / Chá Gelado 500ml", "Sabores Laranja, Uva Integral ou Pêssego", "BEBIDAS", "🍹", 14.00));
        lista.add(new Bomboniere("Milkshake Cremoso 500ml", "Chocolate Belga, Morango ou Ovomaltine", "BEBIDAS", "🍨", 25.00));
        lista.add(new Bomboniere("Água Mineral 500ml", "Com ou sem gás bem gelada", "BEBIDAS", "💧", 8.00));
        lista.add(new Bomboniere("Chocolate M&M's / KitKat Cinema", "Pacote tamanho especial para sessão", "DOCES", "🍫", 14.00));
        lista.add(new Bomboniere("Churros Recheados (4 unid.)", "Crocantes com doce de leite argentino", "DOCES", "🥨", 20.00));
        return lista;
    }

    private List<Review> criarReviewsIniciais(List<Cliente> clientes) {
        List<Review> lista = new ArrayList<>();
        if (!clientes.isEmpty() && !filmes.isEmpty()) {
            Cliente vip = clientes.get(0);
            try {
                lista.add(new Review(vip, filmes.get(0).getTitulo(), 5,
                    "Som e imagem absurdos na sala IMAX 3D! Experiência cinematográfica impecável."));
                if (filmes.size() > 1) {
                    lista.add(new Review(vip, filmes.get(1).getTitulo(), 4,
                        "Muito divertido na sala VIP, poltronas super confortáveis e ótimas piadas."));
                }
            } catch (NotaInvalidaException ignored) {}
        }
        return lista;
    }

    //Cria a tela inicial com a barra de navegacao superior fixa e o gerenciador de sub janelas
    private JPanel criarTelaPrincipalComNavbar() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COR_FUNDO);

        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(COR_SURFACE);
        navbar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, COR_BORDA),
            new EmptyBorder(12, 24, 12, 24)
        ));

        JLabel marca = new JLabel("🎬 CINE UFC");
        marca.setFont(new Font("SansSerif", Font.BOLD, 21));
        marca.setForeground(COR_DESTAQUE);

        JPanel menuBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        menuBotoes.setOpaque(false);

        navFilmes     = criarBotaoNav("Filmes");
        navBomboniere = criarBotaoNav("Bomboniere");
        navReviews    = criarBotaoNav("Reviews ⭐");
        navCarrinho   = criarBotaoNav("Carrinho");
        navHistorico  = criarBotaoNav("Meus Pedidos");
        navAdmin      = criarBotaoNav("⚙ Painel Admin");
        navAdmin.setVisible(false);

        navFilmes.addActionListener(e -> {
            telaCliente.atualizarGridCatalogo();
            navegarSubTela("CATALOGO");
        });
        navBomboniere.addActionListener(e -> {
            telaBomboniere.atualizarGridBomboniere();
            navegarSubTela("BOMBONIERE");
        });
        navReviews.addActionListener(e -> {
            telaCliente.atualizarTelaReviews();
            navegarSubTela("REVIEWS");
        });
        navCarrinho.addActionListener(e -> {
            telaCliente.atualizarTelaCarrinho();
            navegarSubTela("CARRINHO");
        });
        navHistorico.addActionListener(e -> {
            telaCliente.atualizarTelaHistorico();
            navegarSubTela("HISTORICO");
        });
        navAdmin.addActionListener(e -> {
            if (isAdmin) {
                telaAdmin.atualizarPaineisAdmin();
                navegarSubTela("ADMIN");
            }
        });

        menuBotoes.add(navFilmes);
        menuBotoes.add(navBomboniere);
        menuBotoes.add(navReviews);
        menuBotoes.add(navCarrinho);
        menuBotoes.add(navHistorico);
        menuBotoes.add(navAdmin);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        direita.setOpaque(false);
        lblUsuarioTopo = new JLabel();
        lblUsuarioTopo.setForeground(COR_TEXTO);
        lblUsuarioTopo.setFont(new Font("SansSerif", Font.BOLD, 13));

        BotaoArredondado btnSair = new BotaoArredondado("Sair", new Color(75, 32, 38), new Color(105, 42, 50), COR_TEXTO, 10);
        btnSair.addActionListener(e -> {
            clienteLogado = null;
            isAdmin = false;
            carrinhoService.limparCarrinho();
            mostrarTelaPrincipal("LOGIN");
        });

        direita.add(lblUsuarioTopo);
        direita.add(btnSair);

        navbar.add(marca, BorderLayout.WEST);
        navbar.add(menuBotoes, BorderLayout.CENTER);
        navbar.add(direita, BorderLayout.EAST);

        //Instancia telas modulares da pasta view/
        telaCliente = new TelaCliente(this);
        telaBomboniere = new TelaBomboniere(this);
        telaAdmin = new TelaAdmin(this);

        subContainer.setBackground(COR_FUNDO);
        subContainer.add(telaCliente.getPainelCatalogo(), "CATALOGO");
        subContainer.add(telaCliente.getPainelAssentos(), "ASSENTOS");
        subContainer.add(telaBomboniere, "BOMBONIERE");
        subContainer.add(telaCliente.getPainelReviews(), "REVIEWS");
        subContainer.add(telaCliente.getPainelCarrinho(), "CARRINHO");
        subContainer.add(telaCliente.getPainelHistorico(), "HISTORICO");
        subContainer.add(telaAdmin, "ADMIN");

        wrapper.add(navbar, BorderLayout.NORTH);
        wrapper.add(subContainer, BorderLayout.CENTER);
        return wrapper;
    }

    //Cria os botoes da barra de navegacao
    private JButton criarBotaoNav(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(COR_CARD);
        btn.setForeground(COR_TEXTO);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void mostrarTelaPrincipal(String nomeTela) {
        cardLayout.show(containerPrincipal, nomeTela);
    }

    public void navegarSubTela(String destino) {
        this.abaAtiva = destino;
        subCardLayout.show(subContainer, destino);
        atualizarEstiloNavbar();
    }

    private void atualizarEstiloNavbar() {
        JButton[] botoes = {navFilmes, navBomboniere, navReviews, navCarrinho, navHistorico, navAdmin};
        String[] chaves  = {"CATALOGO", "BOMBONIERE", "REVIEWS", "CARRINHO", "HISTORICO", "ADMIN"};
        for (int i = 0; i < botoes.length; i++) {
            boolean ativo = abaAtiva.equals(chaves[i]) || (abaAtiva.equals("ASSENTOS") && chaves[i].equals("CATALOGO"));
            botoes[i].setBackground(ativo ? COR_DESTAQUE : COR_CARD);
            botoes[i].setForeground(ativo ? Color.WHITE : COR_TEXTO);
        }
    }

    public void iniciarSessaoCliente(Cliente cliente) {
        this.isAdmin = false;
        this.clienteLogado = cliente;
        this.carrinhoService.limparCarrinho();
        atualizarCabecalhoUsuario();
        telaCliente.atualizarGridCatalogo();
        navegarSubTela("CATALOGO");
        mostrarTelaPrincipal("APP");
    }

    public void iniciarSessaoAdmin() {
        this.isAdmin = true;
        this.clienteLogado = null;
        this.carrinhoService.limparCarrinho();
        atualizarCabecalhoUsuario();
        telaAdmin.atualizarPaineisAdmin();
        navegarSubTela("ADMIN");
        mostrarTelaPrincipal("APP");
    }

    private void atualizarCabecalhoUsuario() {
        navAdmin.setVisible(isAdmin);
        navCarrinho.setVisible(!isAdmin);
        navHistorico.setVisible(!isAdmin);

        if (isAdmin) {
            lblUsuarioTopo.setText("🛡️ Administrador");
            lblUsuarioTopo.setForeground(COR_VIP_OURO);
        } else if (clienteLogado != null) {
            boolean vip = (clienteLogado instanceof ClienteAssinante);
            lblUsuarioTopo.setText("Olá, " + clienteLogado.getNome() + " (" + clienteLogado.getIdade() + " anos)" + (vip ? "  ⭐ VIP" : ""));
            lblUsuarioTopo.setForeground(vip ? COR_VIP_OURO : COR_TEXTO);
        }
    }

    public void exibirErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.ERROR_MESSAGE);
    }

    //Getters para as sub-telas acessarem os dados e serviços
    public List<Sala> getSalas() { return salas; }
    public List<Filme> getFilmes() { return filmes; }
    public List<Sessao> getSessoes() { return sessoes; }
    public List<Bomboniere> getCatalogoBomboniere() { return catalogoBomboniere; }
    public List<Pedido> getHistoricoPedidos() { return historicoPedidos; }
    public GerenciadorClientes getGerenciadorClientes() { return gerenciadorClientes; }
    public GerenciadorReview getGerenciadorReview() { return gerenciadorReview; }
    public CarrinhoService getCarrinhoService() { return carrinhoService; }
    public Cliente getClienteLogado() { return clienteLogado; }
    public boolean isAdmin() { return isAdmin; }
    public TelaCliente getTelaCliente() { return telaCliente; }
    public TelaBomboniere getTelaBomboniere() { return telaBomboniere; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}