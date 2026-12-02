package view;

//importa as bibliotecas necessarias para fazer o layout e a depedencia de outros arquivos
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import model.Cliente;
import model.Filme;
import model.Sessao;
import persistence.GerenciadorArquivos;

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
    private final String CAMINHO_CLIENTES = "bancoDeDados/clientes.dat";
    private final String CAMINHO_FILMES = "bancoDeDados/filmes.dat";
    private final String CAMINHO_SESSOES = "bancoDeDados/sessoes.dat";

    private Cliente clienteLogado;
    private TelaCliente telaCliente;
    private TelaAdmin telaAdmin;
    private TelaBomboniere telaBomboniere;

    //Frase que indica ao compilador que o conteudo do arquivo eh conhecido
    @SuppressWarnings("unchecked")

    public JanelaPrincipal() {

        //Nomeia a janela
        setTitle("Sistema Cinema");
        //Diz o tamanho da janela
        setSize(950, 650);
        //Define que a janela sera fechada no botao x
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //Centraliza a tela no centro
        setLocationRelativeTo(null);

        listaClientes = (ArrayList<Cliente>) GerenciadorArquivos.carregar(CAMINHO_CLIENTES);

        if(listaClientes == null) {
            listaClientes = new ArrayList<>();
        }

        listaFilmes = (ArrayList<Filme>) GerenciadorArquivos.carregar(CAMINHO_FILMES);
        if (listaFilmes == null) {
            listaFilmes = new ArrayList<>();
        }

        listaSessoes = (ArrayList<Sessao>) GerenciadorArquivos.carregar(CAMINHO_SESSOES);
        if (listaSessoes == null) {
            listaSessoes = new ArrayList<>();
        }

        gerenciadorTelas = new CardLayout();
        containerPaineis = new JPanel(gerenciadorTelas);

        //Inicializa cada tela
        TelaLogin telaLogin = new TelaLogin(this);
        TelaCadastro telaCadastro = new TelaCadastro(this);
        telaCliente = new TelaCliente(this);
        telaAdmin = new TelaAdmin(this);
        telaBomboniere = new TelaBomboniere(this);

        //Adiciona as telas ao sistema ja com os respectivos nomes
        containerPaineis.add(telaLogin, "LOGIN");
        containerPaineis.add (telaCadastro, "CADASTRO");
        containerPaineis.add(telaAdmin, "ADMIN");
        containerPaineis.add(telaCliente, "CLIENTE");
        containerPaineis.add(telaBomboniere, "BOMBONIERE");

        //Adiciona o container na janela principal
        add(containerPaineis);
        //Exibe a tela inicial(login)
        mostrarTela("LOGIN");

    }

    //Como definido acima o gerenciadorTelas com o CardLayout 
    public void mostrarTela(String nomeTela) {
        gerenciadorTelas.show(containerPaineis, nomeTela);

        if (nomeTela.equals("CLIENTE")) {
            telaCliente.atualizarDados();
        }

        if (nomeTela.equals("ADMIN")) { 
            telaAdmin.atualizarTela(); 
        }
    }

    public void irParaBomboniere(Sessao sessao, ArrayList<int[]> coordenadas, String poltronas, double totalIngressos) {
    telaBomboniere.prepararPedido(sessao, coordenadas, poltronas, totalIngressos);
    mostrarTela("BOMBONIERE");

    }

    public ArrayList<Cliente> getListaClientes() {
        return listaClientes;
    }

    public void salvarClientes() {
        GerenciadorArquivos.salvar(listaClientes, CAMINHO_CLIENTES);
    }

    public ArrayList<Filme> getListaFilmes() {
        return listaFilmes;
    }

    public void salvarFilmes() {
        GerenciadorArquivos.salvar(listaFilmes, CAMINHO_FILMES);
    }

    public ArrayList<Sessao> getListaSessoes() {
        return listaSessoes;
    }

    public void salvarSessoes() {
        GerenciadorArquivos.salvar(listaSessoes, CAMINHO_SESSOES);
    }

    public void setClienteLogado (Cliente cliente) {
        this.clienteLogado = cliente;
    }

    public Cliente getClienteLogado() {
        return clienteLogado;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new JanelaPrincipal().setVisible(true);
        });
    }
}