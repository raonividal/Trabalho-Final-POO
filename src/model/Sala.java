package model;

import exception.AssentoOcupadoException;
import java.io.Serializable;

public class Sala implements Serializable {
    private static final long serialVersionUID = 1L;

    private int numero;
    private String tipoSala;
    private boolean[][] assentosOcupados;

    public Sala(int numero, String tipoSala) {
        this.numero = numero;
        this.tipoSala = tipoSala;
        this.assentosOcupados = criarMatrizPadrao();
    }

    private boolean[][] criarMatrizPadrao() {
        boolean[][] matriz = new boolean[9][];
        for (int i = 0; i < 4; i++) {
            matriz[i] = new boolean[11];
        }
        for (int i = 4; i < 9; i++) {
            matriz[i] = new boolean[13];
        }
        return matriz;
    }

    public int getNumero() {
        return numero;
    }

    public String getTipoSala() {
        return tipoSala;
    }

    public boolean[][] getAssentosOcupados() {
        return assentosOcupados;
    }

    public boolean isAssentoOcupado(int linha, int coluna) {
        validarLimites(linha, coluna);
        return assentosOcupados[linha][coluna];
    }

    public void reservarAssento(int linha, int coluna) throws AssentoOcupadoException {
        validarLimites(linha, coluna);
        if (assentosOcupados[linha][coluna]) {
            throw new AssentoOcupadoException(
                "Assento " + formatarAssento(linha, coluna) + " já ocupado na Sala " + numero + "."
            );
        }
        assentosOcupados[linha][coluna] = true;
    }

    public void liberarAssento(int linha, int coluna) {
        validarLimites(linha, coluna);
        assentosOcupados[linha][coluna] = false;
    }

    public int contarLivres() {
        int livres = 0;
        for (boolean[] fileira : assentosOcupados) {
            for (boolean ocupado : fileira) {
                if (!ocupado) {
                    livres++;
                }
            }
        }
        return livres;
    }

    public int contarTotal() {
        int total = 0;
        for (boolean[] fileira : assentosOcupados) {
            total += fileira.length;
        }
        return total;
    }

    public static String formatarAssento(int linha, int coluna) {
        char letra = (char) ('A' + linha);
        return letra + String.valueOf(coluna + 1);
    }

    public static int[] parseAssento(String codigo) {
        if (codigo == null || codigo.trim().length() < 2) {
            throw new IllegalArgumentException("Código de assento inválido: " + codigo);
        }
        String limpo = codigo.trim().toUpperCase();
        char letra = limpo.charAt(0);
        int linha = letra - 'A';
        int coluna = Integer.parseInt(limpo.substring(1)) - 1;
        return new int[]{linha, coluna};
    }

    private void validarLimites(int linha, int coluna) {
        if (linha < 0 || linha >= assentosOcupados.length ||
            coluna < 0 || coluna >= assentosOcupados[linha].length) {
            throw new IndexOutOfBoundsException(
                "Posição de assento inválida (" + linha + ", " + coluna + ") para a Sala " + numero + "."
            );
        }
    }

    @Override
    public String toString() {
        boolean ehEspecial = tipoSala != null
                && !tipoSala.equalsIgnoreCase("Normal")
                && !tipoSala.equalsIgnoreCase("Padrão");

        if (ehEspecial) {
            return "Sala " + numero + " (" + tipoSala + ")";
        }
        return "Sala " + numero;
    }
}