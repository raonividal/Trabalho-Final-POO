package model;

import java.io.Serializable;

public class Ingresso extends ItemVenda implements Serializable {
    private static final long serialVersionUID = 1L;

    private Sessao sessao;
    private int linha;
    private int coluna;
    private boolean meiaEntrada;

    public Ingresso(Sessao sessao, int linha, int coluna, boolean meiaEntrada) {
        super(montarDescricao(sessao, linha, coluna, meiaEntrada), Sessao.PRECO_BASE);
        this.sessao = sessao;
        this.linha = linha;
        this.coluna = coluna;
        this.meiaEntrada = meiaEntrada;
    }

    public Ingresso(Sessao sessao, String codigoAssento, boolean meiaEntrada) {
        this(
            sessao,
            Sala.parseAssento(codigoAssento)[0],
            Sala.parseAssento(codigoAssento)[1],
            meiaEntrada
        );
    }

    private static String montarDescricao(Sessao sessao, int linha, int coluna, boolean meiaEntrada) {
        String titulo = (sessao != null && sessao.getFilme() != null)
                ? sessao.getFilme().getTitulo()
                : "Sessão";
        String assento = Sala.formatarAssento(linha, coluna);
        String tipo = meiaEntrada ? "Meia" : "Inteira";
        return titulo + " (" + assento + " - " + tipo + ")";
    }

    public Sessao getSessao() {
        return sessao;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    public String getCodigoAssento() {
        return Sala.formatarAssento(linha, coluna);
    }

    public boolean isMeiaEntrada() {
        return meiaEntrada;
    }

    @Override
    public double valorFinal() {
        double valor = (sessao != null) ? sessao.getPrecoBase() : this.getPreco();

        if (sessao != null && sessao.getSala() != null) {
            String tipoSala = sessao.getSala().getTipoSala();
            if (tipoSala != null && (tipoSala.equalsIgnoreCase("IMAX") || tipoSala.equalsIgnoreCase("VIP"))) {
                valor *= 1.5;
            }
        }

        if (sessao != null && sessao.is3D()) {
            valor *= 1.2;
        }

        if (meiaEntrada) {
            valor *= 0.5;
        }

        return valor;
    }
}