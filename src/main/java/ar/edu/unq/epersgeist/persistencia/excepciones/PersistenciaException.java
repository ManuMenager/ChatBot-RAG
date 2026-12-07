package ar.edu.unq.epersgeist.persistencia.excepciones;

public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}