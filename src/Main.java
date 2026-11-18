import model.Cliente;
import model.ClienteComum;
import model.ClienteAssinante;
import service.GerenciadorClientes;
import exception.EmailJaCadastradoException;


public class Main {
    public static void main(String[] args) {
       GerenciadorClientes gerenciadorTeste = new GerenciadorClientes();

       ClienteComum raoni = new ClienteComum("Raoni", 19, "124362718", "raoni@gmail.com", "raoni123");
       ClienteAssinante icaro = new ClienteAssinante("Icaro", 18, "08037092348", "icaro@gmail.com", "icaro123");

       try{
        System.out.println("Cadastrando Clientes");
        gerenciadorTeste.cadastrarCliente(icaro);
        gerenciadorTeste.cadastrarCliente(raoni);

        System.out.println("Testando Login");
        gerenciadorTeste.fazerLogin("raoni@gmail.com", "raoni123");

        System.out.println("Testando desconto");
        System.out.println("Desconto Icaro: " + icaro.taxaDesconto()*100 + "%");
        System.out.println("Desconto Raoni: " + raoni.taxaDesconto()*100 + "%");

        System.out.println("Testando e-mail duplicado");
        ClienteComum jose =  new ClienteComum("Neto", 18, "123145600", "raoni@gmail.com", "jose123");
        gerenciadorTeste.cadastrarCliente(jose);


       } catch(EmailJaCadastradoException e) {
        System.out.print("Exceção encontrada: " + e.getMessage());
       }
    }
}