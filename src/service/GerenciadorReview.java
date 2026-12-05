package service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import exception.NotaInvalidaException;
import exception.ReviewDuplicadaException;
import model.Cliente;
import model.Filme;
import model.Review;

public class GerenciadorReview implements Serializable {

    private List<Review> listaReviews;

    public GerenciadorReview() {
        this.listaReviews = new ArrayList<>();
    }

    public List<Review> getListaReviews() {
        return this.listaReviews;
    }

    public void setListaReviews(List<Review> listaReviews) {
        if (listaReviews != null) {
            this.listaReviews = listaReviews;
        } else {
            this.listaReviews = new ArrayList<>();
        }
    }

    public void avaliarFilme(Cliente cliente, Filme filme, int nota, String comentario)
        throws NotaInvalidaException, ReviewDuplicadaException {

        for (Review r : listaReviews) {
        if (r.getCliente().getEmail().equalsIgnoreCase(cliente.getEmail())
                && r.getNomeFilme().equalsIgnoreCase(filme.getTitulo())) {
            throw new ReviewDuplicadaException("Você já avaliou este filme.");
        }
    }

        listaReviews.add(new Review(cliente, filme.getTitulo(), nota, comentario));
    }

    public boolean removerReview(String emailCLiente, String nomeFilme){
        for(Review r : listaReviews){
            if(r.getCliente().getEmail().equalsIgnoreCase(emailCLiente) 
            && r.getNomeFilme().equalsIgnoreCase(nomeFilme)){
                listaReviews.remove(r);
                return true;
            }
        }
        return false;
    }

    public List<Review> buscarReviewsPorFilme(String nomeFilme) {
        List<Review> resultado = new ArrayList<>();

        for (Review r : listaReviews) {
            if (r.getNomeFilme().equalsIgnoreCase(nomeFilme)) {
                resultado.add(r);
            }
        }

        return resultado;
    }

    public List<Review> buscarReviewPorCliente(String emailCliente) {
        List<Review> resultado = new ArrayList<>();

        for (Review r : listaReviews) {
            if (r.getCliente().getEmail().equalsIgnoreCase(emailCliente)) {
                resultado.add(r);
            }
        }

        return resultado;
    }

    public double calcularMediaFilme(String nomeFilme) {
        List<Review> reviewsFilme = buscarReviewsPorFilme(nomeFilme);

        if (reviewsFilme.isEmpty()) {
            return 0.0;
        }

        double soma = 0.0;

        for (Review r : reviewsFilme) {
            soma += r.getNota();
        }

        return soma / reviewsFilme.size();
    }
}
