package model;

public class ClienteAssinante extends Cliente {

    public ClienteAssinante(String nome, int idade,String cpf, String email, String senha) {
        super(nome, idade, cpf, email, senha, "Assinante");

    }

    @Override
    public double taxaDesconto(){return 0.20;}

}
