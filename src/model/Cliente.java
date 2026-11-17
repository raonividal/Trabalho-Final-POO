package model;

import java.io.Serializable;

public class Cliente implements Serializable{
    private String nome;
    private int idade;
    private String cpf;
    private String email;
    private String senha;
    private String tipoCliente;

    public Cliente(String nome, int idade,String cpf, String email, String senha, String tipoCliente){
        this.nome = nome;
        this.idade = idade;
        this.cpf = cpf;
        this.email = email;
        this.senha = senha;
        this.tipoCliente = tipoCliente;
    }

    public String getNome(){return this.nome;}
    public int getIdade(){return this.idade;}
    public String getCpf(){return this.cpf;}
    public String getEmail(){return this.email;}
    public String getSenha(){return this.senha;}
    public String getTipoCliente(){return this.tipoCliente;}


    public boolean autenticarClinente(String emailInformado, String senhaInformada){
        return true;
    }

    public boolean validarIdade(int classificacaoFilme){
        return true;
    }

    



    
}
