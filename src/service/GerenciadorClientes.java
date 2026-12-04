package service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import exception.CpfJaCadastradoException;
import exception.EmailJaCadastradoException;
import model.Cliente;

public class GerenciadorClientes implements Serializable {

    private List<Cliente> listaClientes;
    private Cliente clienteLogado;

    public GerenciadorClientes(){
        this.listaClientes = new ArrayList<>();
        this.clienteLogado = null;
    }

    public List<Cliente> getClientes(){ return this.listaClientes; }

    public Cliente getClienteLogado(){ return this.clienteLogado; }
    public void logout(){
        this.clienteLogado = null;
    }

    public void setClientes(List<Cliente> clientes){
        if(clientes != null){ 
            this.listaClientes = clientes;
        } else {
            this.listaClientes = new ArrayList<>();
        }
    }


    public void cadastrarCliente(Cliente cliente) throws EmailJaCadastradoException, CpfJaCadastradoException{
        if (cliente.getEmail().equalsIgnoreCase("admin@cinema.com")) {
            throw new EmailJaCadastradoException("Este e-mail é reservado.");
        }
        for(Cliente clienteExistente : listaClientes){
            if(clienteExistente.getEmail().equalsIgnoreCase(cliente.getEmail())){
                throw new EmailJaCadastradoException("O e-mail" + cliente.getEmail() + 
                " ja esta cadastrado, faça login para continuar.");
            }
            if(clienteExistente.getCpf().equals(cliente.getCpf())){
                throw new CpfJaCadastradoException("Este CPF já está cadastrado.");
            }
        }
        this.listaClientes.add(cliente);
    }

    public Cliente fazerLogin(String email, String senha){
        for(Cliente cliente : listaClientes){
            if(cliente.autenticarCliente(email, senha)){
                this.clienteLogado = cliente;
                System.out.println("Login realizado com sucesso! Bem-vindo(a), " + cliente.getNome());
                return cliente;
            }
    }
    System.out.println("Erro: e-mail ou senha incorretos.");
        return null; 
    }
}
