package model;

import java.io.Serializable;

public abstract class ItemVenda implements Serializable {
    private static final long serialVersionUID = 1L;

    //atributos
    private String nome;

    private double preco;

    //Construtor

    public ItemVenda (String nome, double preco){

        this.setNome(nome);

        this.setPreco(preco);
    }

    

    //getters e setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    //metodo para calcular o preco final

    public abstract double valorFinal();
    
}