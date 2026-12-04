package model;

import java.io.Serializable;
import exception.ClassificacaoIndicativaException;

public abstract class Cliente implements Serializable{
    
    protected String nome;
    protected int idade;
    protected String cpf;
    protected String email;
    protected String senha;
    protected String tipoCliente;
   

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

    
    public String getTipoCliente(){return this.tipoCliente;}

    public abstract double taxaDesconto();

    public boolean conferirSenha(String senhaInformada){
        return senhaInformada != null && this.senha.equals(senhaInformada);
    }


     // Confirma que o email e a senha informados pelo usuário estão corretos.
    public boolean autenticarCliente(String emailInformado, String senhaInformada){
    return this.email.equalsIgnoreCase(emailInformado) && this.senha.equals(senhaInformada);
    }

    // Verifica se o cliente tem idade suficiente para assistir o filme.
    public void validarIdade(int classificacaoFilme) throws ClassificacaoIndicativaException{
        if(this.idade < classificacaoFilme){
            throw new ClassificacaoIndicativaException("Cliente possui" + this.idade + " anos e o filme exige no minimo " 
            + classificacaoFilme + " anos.");
        }
    } 

   /*
   public void avaliarFilme(){}

   
   */ 

    
}
