package model;

import java.util.ArrayList;

public class Pedido {
    private Cliente cliente;
    private ArrayList<ItemCarrinho> itens;
    private double valorTotal;
    private String detalhesPagamento;

    public Pedido(Cliente cliente, ArrayList<ItemCarrinho> itens, double valorTotal, String detalhesPagamento) {
        this.cliente = cliente;
        this.itens = new ArrayList<>(itens); // Copia os itens do carrinho
        this.valorTotal = valorTotal;
        this.detalhesPagamento = detalhesPagamento;
    }

    public Cliente getCliente() { return cliente; }
    public ArrayList<ItemCarrinho> getItens() { return itens; }
    public double getValorTotal() { return valorTotal; }
    public String getDetalhesPagamento() { return detalhesPagamento; }

    @Override
    public String toString() {

        return "Pedido de " + cliente.getNome() + " | Total: R$ " + valorTotal + " | Pago via: " + detalhesPagamento;
        
    }
}