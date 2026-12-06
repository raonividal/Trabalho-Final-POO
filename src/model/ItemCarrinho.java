package model;

import java.io.Serializable;

public class ItemCarrinho implements Serializable{
 
    private ItemVenda item;
    private int quantidade;
 
    public ItemCarrinho(ItemVenda item, int quantidade) {
        if (item == null) {
            throw new IllegalArgumentException("Item não pode ser nulo.");
        }
        setQuantidade(quantidade);
        this.item = item;
    }
 
    public ItemVenda getItem() {
        return item;
    }
 
    public int getQuantidade() {
        return quantidade;
    }
 
    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        this.quantidade = quantidade;
    }
 
    // Preço final = preço base do item (já com meia-entrada/combo, via polimorfismo) x quantidade
    public double calcularPrecoFinal() {
        return item.valorFinal() * quantidade;
    }
}
