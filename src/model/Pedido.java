package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Pedido implements Serializable{
    private static final long serialVersionUID = 1L;

    private Cliente cliente;
    private ArrayList<ItemCarrinho> itens;
    private double valorTotal;
    private String detalhesPagamento;
    private String dataHora;

    public Pedido(Cliente cliente, ArrayList<ItemCarrinho> itens, double valorTotal, String detalhesPagamento) {
        this.cliente = cliente;
        this.itens = new ArrayList<>(itens); // Copia os itens do carrinho
        this.valorTotal = valorTotal;
        this.detalhesPagamento = detalhesPagamento;
        this.dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public Cliente getCliente() { 

        return cliente; 

    }

    public ArrayList<ItemCarrinho> getItens() { 

        return itens;

     }

    public double getValorTotal() { 

        return valorTotal; 

    }

    public String getDetalhesPagamento() { 

        return detalhesPagamento; 

    }

    public String getDataHora() {

        return dataHora;
         
    }

    @Override
    public String toString() {

        return "Pedido de " + cliente.getNome() + " | Total: R$ " + valorTotal + " | Pago via: " + detalhesPagamento;
        
    }
}