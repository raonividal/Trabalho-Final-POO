package model;

import java.io.Serializable;

import exception.NotaInvalidaException;

public class Review implements Serializable{
    private final Cliente cliente;
    private final String nomeFilme;
    private final double nota;
    private final String comentario;


    public Review(Cliente cliente, String nomeFilme, int nota, String comentario)
        throws NotaInvalidaException {
    if (nota < 1 || nota > 5) {
        throw new NotaInvalidaException("A nota da avaliação deve ser entre 1 e 5.");
    }
    this.cliente = cliente;
    this.nomeFilme = nomeFilme;
    this.nota = nota;
    this.comentario = comentario;
    }

    public String getNomeFilme() { return nomeFilme; }

    public Cliente getCliente(){return this.cliente;}
    public double getNota(){return this.nota;}
    public String getComentario(){return this.comentario;}
    // public Filme getFilme(){return this.filme;}

   public String toString() {
    return "O cliente " + cliente.getNome() + " avaliou o filme " + nomeFilme
            + " com nota " + nota + " e comentou: " + comentario;
    }
}