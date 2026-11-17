package model;

public class ClienteAssinante extends Cliente {
    private String tipoCliente;

    public ClienteAssinante(String nome, int idade,String cpf, String login, String senha, String tipoCliente) {
        super(nome, idade, cpf, login, senha);
        this.tipoCliente = tipoCliente;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }
}
