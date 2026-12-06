package model;

public class Bomboniere extends ItemVenda{
    private static final long serialVersionUID = 1L;

    private String subtitulo;
    private String categoria;
    private String icone;
    
    //Construtor

    public Bomboniere (String nome, double preco){
        //Chama o outro construtor da bomboniere
        this(nome, "Preparado na hora no Cine UFC", "COMBOS", "🍿", preco);
    }

    public Bomboniere(String nome, String subtitiulo, String categoria, String icone, double preco) {
        super(nome, preco);
        this.subtitulo = subtitiulo;
        this.categoria = categoria;
        this.icone = icone;
    }

    //Getters e setters
    public String getSubtitulo() {
        return subtitulo; 
    }
    public void setSubtitulo(String subtitulo) {
        this.subtitulo = subtitulo; 
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getIcone() {
        return icone;
    }
    public void setIcone(String icone) {
        this.icone = icone;
    }

    @Override 
    public double valorFinal() {

        return this.getPreco();
    }
    
    //Define como o objeto se comportara quando for convertido para texto
    @Override
    public String toString() {
        return String.format("%s (R$ %.2f)", getNome(), getPreco());
    }
    
}
