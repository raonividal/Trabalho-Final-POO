package model;

public class ClienteComum extends Cliente {
    public String tipoCliente;

    public ClienteComum(String nome, int idade,String cpf, String email, String senha){
        super(nome, idade, cpf, email, senha, "Comum");
    }

    

}
