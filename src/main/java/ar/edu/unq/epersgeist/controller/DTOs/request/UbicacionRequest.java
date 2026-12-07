package ar.edu.unq.epersgeist.controller.DTOs.request;

import ar.edu.unq.epersgeist.controller.excepciones.UbicacionInvalidaException;
import ar.edu.unq.epersgeist.modelo.Cementerio;
import ar.edu.unq.epersgeist.modelo.Coordenada;
import ar.edu.unq.epersgeist.modelo.Santuario;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import lombok.NonNull;

import java.util.List;

public record UbicacionRequest(String nombre, String tipo, int energia, List<Coordenada> coordenadas, String descripcion) {
    public Ubicacion aModelo() {
        if(energia < 0 || energia > 100) throw new UbicacionInvalidaException("El nivel de energia de la ubicacion no es válido");
        return switch (tipo.toLowerCase()) {
            case "cementerio" -> new Cementerio(nombre, energia, descripcion);
            case "santuario" -> new Santuario(nombre, energia, descripcion);
            default -> throw new UbicacionInvalidaException("El tipo de ubicacion dado no existe");
        };
    }
}
