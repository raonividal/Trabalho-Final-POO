package model;

public class Cliente {
    private String nome;
    private int idade;
    private String cpf;
    private String email;
    private String senha;
    


    public Cliente(String nome, int idade,String cpf, String email, String senha){
        this.nome = nome;
        this.idade = idade;
        this.cpf = cpf;
        this.email = email;
        this.senha = senha;
    }

    public String getNome(){return this.nome;}
    public int getIdade(){return this.idade;}
    public String getCpf(){return this.cpf;}
    public String getEmail(){return this.email;}
    public String getSenha(){return this.senha;}
    
    
}
