package model;

public class ClienteAssinante extends Cliente {
    private String tipoCliente;
    private double taxaDesconto;

    public ClienteAssinante(String nome, int idade,String cpf, String email, String senha, String tipoCliente) {
        super(nome, idade, cpf, email, senha);
        this.tipoCliente = tipoCliente;
    }

    public String getTipoCliente() {return tipoCliente;}
    public double getTaxaDesconto(){return taxaDesconto;}
    
}
