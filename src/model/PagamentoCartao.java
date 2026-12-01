package model;

public class PagamentoCartao implements MetodoPagamento {
    private String numeroCartao;
    private String nomeTitular;
    private int parcelas;

    public PagamentoCartao(String numeroCartao, String nomeTitular, int parcelas) {
        this.numeroCartao = numeroCartao;
        this.nomeTitular = nomeTitular;
        this.parcelas = parcelas;
    }

    @Override
    public boolean processarPagamento(double valor) {
        //Adicionar validacao verdadeira depois
        if (numeroCartao == null || numeroCartao.length() < 16 || parcelas < 1) {
            System.out.println("Erro: Dados do cartão inválidos.");
            return false;
        }
        double valorParcela = valor / parcelas;
        System.out.println("Processando Cartão de Crédito de " + nomeTitular + "...");
        System.out.println("Aprovado em " + parcelas + "x de R$ " + String.format("%.2f", valorParcela));
        return true;
    }

    @Override
    public String getDetalhesPagamento() {
        
        String finalCartao = numeroCartao.substring(numeroCartao.length() - 4);
        return "Cartão de Crédito (Final " + finalCartao + " - " + parcelas + "x)";
    }
}