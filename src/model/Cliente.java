package model;

public class Cliente {
    private String nome;
    private int idade;
    private String cpf;
    private String login;
    private String senha;
    


    public Cliente(String nome, int idade,String cpf, String login, String senha){
        this.nome = nome;
        this.idade = idade;
        this.cpf = cpf;
        this.login = login;
        this.senha = senha;
    }

    public String getNome(){
        return this.nome;
    }

    public int getIdade(){
        return this.idade;
    }

    public void setName(String nome){
        this.nome = nome;
    }
    
}
