package model;

public class Bomboniere extends ItemVenda{
    
    //Construtor

    public Bomboniere (String nome, double preco){

        super(nome, preco);

    }

    @Override 
    public double valorFinal() {

        return this.getPreco();
    }
    
}
