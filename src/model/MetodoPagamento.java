package model;

public interface MetodoPagamento {

    public boolean processarPagamento(double valor);

    public String getDetalhesPagamento();
    
}
