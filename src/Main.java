import exception.CpfJaCadastradoException;
import exception.EmailJaCadastradoException;
import java.util.List;
import model.ClienteAssinante;
import model.ClienteComum;
import model.Filme;
import model.Sala;
import model.Sessao;
import persistence.GerenciadorArquivos;
import service.DadosIniciais;
import service.GerenciadorClientes;

public class Main {

    private static final String ARQUIVO_SALAS = "bancoDeDados/salas.dat";
    private static final String ARQUIVO_FILMES = "bancoDeDados/filmes.dat";
    private static final String ARQUIVO_SESSOES = "bancoDeDados/sessoes.dat";

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        // 1. Carrega ou inicializa os dados do cinema
        List<Sala> salas = (List<Sala>) GerenciadorArquivos.carregar(ARQUIVO_SALAS);
        if (salas == null || salas.isEmpty()) {
            salas = DadosIniciais.criarSalasPadrao();
            GerenciadorArquivos.salvar(salas, ARQUIVO_SALAS);
        }

        List<Filme> filmes = (List<Filme>) GerenciadorArquivos.carregar(ARQUIVO_FILMES);
        if (filmes == null || filmes.isEmpty()) {
            filmes = DadosIniciais.criarFilmesPadrao();
            GerenciadorArquivos.salvar(filmes, ARQUIVO_FILMES);
        }

        List<Sessao> sessoes = (List<Sessao>) GerenciadorArquivos.carregar(ARQUIVO_SESSOES);
        if (sessoes == null || sessoes.isEmpty()) {
            sessoes = DadosIniciais.criarSessoesPadrao(filmes, salas);
            GerenciadorArquivos.salvar(sessoes, ARQUIVO_SESSOES);
        }

        System.out.println("Salas carregadas: " + salas.size());
        System.out.println("Filmes carregados: " + filmes.size());
        System.out.println("Sessões carregadas: " + sessoes.size());

        // 2. Testes de clientes 
        testarClientes();
    }

    private static void testarClientes() {
        GerenciadorClientes gerenciadorTeste = new GerenciadorClientes();

        ClienteComum raoni = new ClienteComum("Raoni", 19, "124362718", "raoni@gmail.com", "raoni123");
        ClienteAssinante icaro = new ClienteAssinante("Icaro", 18, "08037092348", "icaro@gmail.com", "icaro123");

        try {
            System.out.println("Cadastrando Clientes");
            gerenciadorTeste.cadastrarCliente(icaro);
            gerenciadorTeste.cadastrarCliente(raoni);

            System.out.println("Testando Login");
            gerenciadorTeste.fazerLogin("raoni@gmail.com", "raoni123");

            System.out.println("Testando desconto");
            System.out.println("Desconto Icaro: " + icaro.taxaDesconto() * 100 + "%");
            System.out.println("Desconto Raoni: " + raoni.taxaDesconto() * 100 + "%");

            System.out.println("Testando e-mail duplicado");
            ClienteComum jose = new ClienteComum("Neto", 18, "123145600", "raoni@gmail.com", "jose123");
            gerenciadorTeste.cadastrarCliente(jose);
        } catch (EmailJaCadastradoException e) {
            System.out.println("Exceção encontrada: " + e.getMessage());
        }catch (CpfJaCadastradoException cje){
            System.out.println("Cpf já cadastrado. " + cje.getMessage());
        }
    }
}