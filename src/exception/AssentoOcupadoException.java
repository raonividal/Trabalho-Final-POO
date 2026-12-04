package exception;

public class AssentoOcupadoException extends Exception {
    private static final long serialVersionUID = 1L;

    public AssentoOcupadoException() {
        super("Assento já ocupado.");
    }

    public AssentoOcupadoException(String mensagem) {
        super(mensagem);
    }
}