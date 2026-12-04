package service;

import java.util.ArrayList;
import java.util.List;
import model.Filme;
import model.Sala;
import model.Sessao;

public class DadosIniciais {

    public static List<Sala> criarSalasPadrao() {
        List<Sala> salas = new ArrayList<>();
        salas.add(new Sala(1, "Normal"));
        salas.add(new Sala(2, "Normal"));
        salas.add(new Sala(3, "IMAX"));
        salas.add(new Sala(4, "VIP"));
        return salas;
    }

    public static List<Filme> criarFilmesPadrao() {
        List<Filme> filmes = new ArrayList<>();
        filmes.add(new Filme("Duna: Parte 2", "Ficção Científica", 166, 14));
        filmes.add(new Filme("Interestelar", "Ficção Científica", 169, 12));
        filmes.add(new Filme("Divertida Mente 2", "Animação", 96, 0));
        return filmes;
    }

    public static List<Sessao> criarSessoesPadrao(List<Filme> filmes, List<Sala> salas) {
        List<Sessao> sessoes = new ArrayList<>();

        if (filmes == null || filmes.isEmpty() || salas == null || salas.isEmpty()) {
            return sessoes;
        }

        Filme duna = filmes.get(0);
        Filme interestelar = filmes.size() > 1 ? filmes.get(1) : duna;
        Filme divertidamente = filmes.size() > 2 ? filmes.get(2) : duna;

        Sala sala1Normal = salas.get(0);
        Sala sala2Normal = salas.size() > 1 ? salas.get(1) : sala1Normal;
        Sala sala3Imax = salas.size() > 2 ? salas.get(2) : sala1Normal;
        Sala sala4Vip = salas.size() > 3 ? salas.get(3) : sala1Normal;

        // Normal + 2D (30.0 inteira / 15.0 meia)
        sessoes.add(new Sessao(divertidamente, sala1Normal, "15:00", false, "Dublado"));

        // Normal + 3D (30.0 * 1.2 = 36.0 inteira / 18.0 meia)
        sessoes.add(new Sessao(divertidamente, sala2Normal, "17:30", true, "Dublado"));

        // IMAX + 3D (30.0 * 1.5 * 1.2 = 54.0 inteira / 27.0 meia)
        sessoes.add(new Sessao(duna, sala3Imax, "20:00", true, "Legendado"));

        // VIP + 2D (30.0 * 1.5 = 45.0 inteira / 22.5 meia)
        sessoes.add(new Sessao(interestelar, sala4Vip, "21:30", false, "Legendado"));

        return sessoes;
    }
}