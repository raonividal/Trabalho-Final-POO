package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import exception.ClassificacaoIndicativaException;

public abstract class Cliente implements Serializable{
    private String nome;
    private int idade;
    private String cpf;
    private String email;
    private String senha;
    private String tipoCliente;
    private List<Review> meusReviews = new ArrayList<>();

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

    public abstract double taxaDesconto();


     // Confirma que o email e a senha informados pelo usuário estão corretos.
    public boolean autenticarCliente(String emailInformado, String senhaInformada){
        return this.email.equals(emailInformado) && this.senha.equals(senhaInformada);
        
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
