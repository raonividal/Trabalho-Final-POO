package model;

public class Ingresso extends ItemVenda{

    private boolean meiaEntrada;

    private Sessao sessao;

    private String assento;

    //Construtor

    public Ingresso(String nome, double preco, Sessao sessao, String assento, boolean meiaEntrada){

        super(nome, preco);

        this.setSessao(sessao);

        this.setAssento(assento);

        this.setMeiaEntrada(meiaEntrada);

    }

    //getters e setters

    public Sessao getSessao() {
        return sessao;
    }

    public void setSessao(Sessao sessao) {
        this.sessao = sessao;
    }

    public String getAssento() {
        return assento;
    }

    public void setAssento(String assento) {
        this.assento = assento;
    }

    public boolean isMeiaEntrada() {
        return meiaEntrada;
    }

    public void setMeiaEntrada(boolean meiaEntrada) {
        this.meiaEntrada = meiaEntrada;
    }

    //metodos

    @Override
    public double valorFinal(){

        if(meiaEntrada){

            return (this.getPreco() * 0.5);
        }

        else

            return this.getPreco();

    }

}
