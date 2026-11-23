package model;

import java.io.Serializable;

import exception.NotaInvalidaException;

public class Review implements Serializable{
    private Cliente cliente;
    // private Filme filme;
    private int nota;
    private String comentario;


    public Review(Cliente cliente, int nota, String comentario) throws NotaInvalidaException{
        if(1 > nota && 1 < nota){
            throw new NotaInvalidaException("A nota da avaliacao deve ser entre 1 e 5.");
        }
        this.cliente = cliente;
        this.nota = nota;
        this.comentario = comentario;
        // this.filme = filme;
    }

    public Cliente getCliente(){return this.cliente;}
    public int getNota(){return this.nota;}
    public String getComentario(){return this.comentario;}
    // public Filme getFilme(){return this.filme;}

    public String exibirReview(){
        return "O cliente: " + this.cliente.getNome() +  " avaliou o filme: + this.filme.getNome() + com nota: " 
        + this.nota + "e comentou: " + this.comentario;
    }

    

    
 
}