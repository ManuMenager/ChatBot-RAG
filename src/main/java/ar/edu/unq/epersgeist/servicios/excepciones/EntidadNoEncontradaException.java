package ar.edu.unq.epersgeist.servicios.excepciones;

public class EntidadNoEncontradaException extends RuntimeException {
    public EntidadNoEncontradaException(Class<?> clase, Long id) {
        super("No existe " + clase.getSimpleName() + " con id: " + id);
    }

    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
