package service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import exception.ReviewDuplicadaException;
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

    public boolean adicionarReview(Review review) throws ReviewDuplicadaException {
        if (review == null) return false;

        for (Review r : listaReviews) {
            // Verifica se o mesmo cliente já avaliou o mesmo filme
            boolean mesmoCliente = r.getCliente().getEmail().equalsIgnoreCase(review.getCliente().getEmail());
            boolean mesmoFilme = r.getNomeFilme().equalsIgnoreCase(review.getNomeFilme());

            if (mesmoCliente && mesmoFilme) {
                throw new ReviewDuplicadaException("Você já avaliou este filme.");
            }
        }

        this.listaReviews.add(review);
        System.out.println("Review adicionado com sucesso!");
        return true;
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
