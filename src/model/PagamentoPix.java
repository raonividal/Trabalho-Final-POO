package model;

public class PagamentoPix implements MetodoPagamento{

    private String chavePix;

    public PagamentoPix (String chavePix) {

        this.chavePix = chavePix;

    }

    @Override
    public boolean processarPagamento(double valor){

        if(valor <= 0){

            return false;
        }

        else {

            System.out.println("Gerando QR code Pix no valor de R$ " + valor );
            System.out.println("Chave destinataria: " + this.chavePix);
            System.out.println("Pagamento via Pix confirmado instateneamente!");

            return true;
        }

    }

    @Override 
    public String getDetalhesPagamento() {

        return "Pix (Chave: " +this.chavePix+ ")";
    }
    
}
