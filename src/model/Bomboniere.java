package model;

public class Bomboniere extends ItemVenda{

    private boolean combo;

    private int quantidade;

    //Contrutor

    public Bomboniere (String nome, double preco, boolean combo, int quantidade){

        super(nome, preco);

        this.setCombo(combo);

        this.setQuantidade(quantidade);
    }

    //getters e setters

    public boolean isCombo() {
        return combo;
    }

    public void setCombo(boolean combo) {
        this.combo = combo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
    
    //metodos

    @Override
    public double valorFinal(){

        //inserir desconto do combo depois

        if(combo){

            return (this.getPreco() * 0.85);
        }

        else

            return this.getPreco();
    }
}
