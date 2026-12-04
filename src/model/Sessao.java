package model;

import java.io.Serializable;

public class Sessao implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final double PRECO_BASE = 30.0;

    private Filme filme;
    private Sala sala;
    private String horario;
    private boolean is3D;
    private String audio;

    public Sessao(Filme filme, Sala sala, String horario, boolean is3D, String audio) {
        this.filme = filme;
        this.sala = sala;
        this.horario = horario;
        this.is3D = is3D;
        this.audio = audio;
    }

    public Filme getFilme() {
        return filme;
    }

    public void setFilme(Filme filme) {
        this.filme = filme;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public boolean is3D() {
        return is3D;
    }

    public void set3D(boolean is3D) {
        this.is3D = is3D;
    }

    public String getAudio() {
        return audio;
    }

    public void setAudio(String audio) {
        this.audio = audio;
    }

    public double getPrecoBase() {
        return PRECO_BASE;
    }

    @Override
    public String toString() {
        String formato = is3D ? "3D" : "2D";
        String nomeFilme = (filme != null) ? filme.getTitulo() : "Filme não definido";

        String infoSala = "Sala não definida";
        if (sala != null) {
            String tipo = sala.getTipoSala();
            boolean ehEspecial = tipo != null
                    && !tipo.equalsIgnoreCase("Normal")
                    && !tipo.equalsIgnoreCase("Padrão");

            if (ehEspecial) {
                infoSala = "Sala " + sala.getNumero() + " (" + tipo + ")";
            } else {
                infoSala = "Sala " + sala.getNumero();
            }
        }

        return nomeFilme + " | " + infoSala + " | " + horario + " | " + formato + " | " + audio;
    }   
}