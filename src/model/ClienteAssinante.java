package model;

public class ClienteAssinante extends Cliente {
    private double taxaDesconto;

    public ClienteAssinante(String nome, int idade,String cpf, String email, String senha) {
        super(nome, idade, cpf, email, senha, "Assinante");
        this.taxaDesconto = 0.20;
    }

    public double getTaxaDesconto(){return taxaDesconto;}

}
