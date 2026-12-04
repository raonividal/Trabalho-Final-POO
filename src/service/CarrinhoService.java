package service;

import java.util.ArrayList;
import model.*;

public class CarrinhoService {
    private ArrayList<ItemCarrinho> carrinhoAtual;
    private ArrayList<Pedido> historicoPedidos;

    public CarrinhoService() {
        this.carrinhoAtual = new ArrayList<>();
        this.historicoPedidos = new ArrayList<>();
    }

    public void adicionarItem(ItemCarrinho item) {
        carrinhoAtual.add(item);
    }

    public double calcularSubtotal() {
        double subtotal = 0;
        for (ItemCarrinho item : carrinhoAtual) {
            subtotal += item.calcularPrecoFinal();
        }
        return subtotal;
    }

    public double calcularTotalComDesconto(Cliente cliente) {
        double subtotal = calcularSubtotal();
        if (cliente instanceof ClienteAssinante) {
            ClienteAssinante assinante = (ClienteAssinante) cliente;
            return subtotal * (1 - assinante.taxaDesconto());
        }
        return subtotal;
    }

    public Pedido finalizarCompra(Cliente cliente, MetodoPagamento pagamento) {
        if (carrinhoAtual.isEmpty()) {
            return null;
        }

        double valorFinal = calcularTotalComDesconto(cliente);

        if (pagamento.processarPagamento(valorFinal)) {
            Pedido pedido = new Pedido(cliente, carrinhoAtual, valorFinal, pagamento.getDetalhesPagamento());
            historicoPedidos.add(pedido);
            carrinhoAtual.clear();
            return pedido;
        }

        return null;
    }

    public ArrayList<ItemCarrinho> getCarrinhoAtual() { return carrinhoAtual; }
    public ArrayList<Pedido> getHistoricoPedidos() { return historicoPedidos; }
}
