package model;

public class ClienteVip extends Cliente {
    private String tipoCliente;

    public ClienteVip(String nome, int idade, String tipoCliente) {
        super(nome, idade);
        this.tipoCliente = tipoCliente;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }
}
