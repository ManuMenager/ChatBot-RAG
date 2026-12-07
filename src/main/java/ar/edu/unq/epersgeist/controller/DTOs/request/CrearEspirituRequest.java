package ar.edu.unq.epersgeist.controller.DTOs.request;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.servicios.excepciones.TipoEspirituInvalidoException;

public record CrearEspirituRequest(String nombre, String tipo, String descripcion,Long ubicacionId, Coordenada coordenada) {

    public Espiritu aModelo(Ubicacion ubicacion) {
        return switch (tipo.toLowerCase()) {
            case "angel", "angelical" -> new Angel(nombre, descripcion, ubicacion);
            case "demonio", "demoniaco" -> new Demonio(nombre, descripcion, ubicacion);
            default -> throw new TipoEspirituInvalidoException("El tipo [" + tipo + "] no es un espíritu válido.");
        };
    }
}