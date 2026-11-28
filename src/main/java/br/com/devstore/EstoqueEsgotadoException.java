package br.com.devstore;

public class EstoqueEsgotadoException extends Exception {
    private static final long serialVersionUID = 1L;

    public EstoqueEsgotadoException(String message) {
        super(message);
    }
}
