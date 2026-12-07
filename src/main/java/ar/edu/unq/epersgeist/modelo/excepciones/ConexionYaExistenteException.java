package ar.edu.unq.epersgeist.modelo.excepciones;

public class ConexionYaExistenteException extends RuntimeException {
    public ConexionYaExistenteException(String message) {
        super(message);
    }
}
