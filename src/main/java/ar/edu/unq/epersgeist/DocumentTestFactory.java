package ar.edu.unq.epersgeist;

import org.bson.Document;

import java.util.Date;

public class DocumentTestFactory {
    public Document crearDocTemp(String ubicacion, double grados) {
        return new Document()
                .append("ubicacion", ubicacion)
                .append("sensor_id", 5)
                .append("temperatura", new Document()
                        .append("grados", grados)
                        .append("unidad", "°C"))
                .append("fecha", new Date());
    }

    public Document crearDocPresion(String ubicacion, int presion) {
        return new Document()
                .append("ubicacion", ubicacion)
                .append("sensor_id", 5)
                .append("presionAtmosferica", presion)
                .append("fecha", new Date());
    }

    public Document crearDocDesconocido(String ubicacion) {
        return new Document()
                .append("ubicacion", ubicacion)
                .append("sensor_id", null)
                .append("l3kTUr4", "xK3mP9qL2rV8nW1oY4zA7bC6dE0fGhIjJ5")
                .append("fecha", new Date());
    }

    public Document crearDocSonido(String ubicacion, double decibeles) {
        return new Document()
                .append("ubicacion", ubicacion)
                .append("sensor_id", 12)
                .append("decibeles", decibeles)
                .append("duracion", 3200)
                .append("fecha", new Date());
    }
}
