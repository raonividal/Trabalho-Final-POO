package model;

public class ClienteComum extends Cliente {
    

    public ClienteComum(String nome, int idade,String cpf, String email, String senha){
        super(nome, idade, cpf, email, senha, "Comum");
    }

    @Override 
    public double taxaDesconto(){
        return 0.0;
    }

    

}
