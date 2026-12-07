package ar.edu.unq.epersgeist.controller.excepciones;

public class UbicacionInvalidaException extends RuntimeException {
    public UbicacionInvalidaException(String message) {
        super(message);
    }
}
