package ar.edu.unq.epersgeist.controller.DTOs.request;

import ar.edu.unq.epersgeist.controller.excepciones.MediumInvalidoException;
import ar.edu.unq.epersgeist.modelo.Coordenada;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;

public record MediumRequest(String nombre, String descripcion, Integer manaMax, Integer mana, Long ubicacionId, Coordenada coordenada) {

    public Medium aModelo(Ubicacion ubicacion){
        if (mana > manaMax) throw new MediumInvalidoException("El medium no puede tener más maná que su maná máximo");
        if (mana < 0) throw new MediumInvalidoException("El medium no puede tener MANAs negativos...");
        return new Medium(nombre,descripcion, manaMax, mana, ubicacion);
    }

}
