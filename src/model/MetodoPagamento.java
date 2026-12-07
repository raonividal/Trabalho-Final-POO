package model;

public interface MetodoPagamento {

    //valida o pagamento
    public boolean processarPagamento(double valor);

    //sumario dos detalhes do pagamento
    public String getDetalhesPagamento();
    
}
