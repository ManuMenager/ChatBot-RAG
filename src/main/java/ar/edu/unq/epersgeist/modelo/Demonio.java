package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituInvalidoException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoExorcistaException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity @NoArgsConstructor
@DiscriminatorValue("Demonio")
public class Demonio extends Espiritu {

    public Demonio(String nombre, String descripcion, Ubicacion ubicacion) {
        super(nombre, descripcion, ubicacion);
    }

    @Override
    protected void validarEspiritu(Ubicacion ubicacion) {
        if(ubicacion.getClass() == Santuario.class){throw new EspirituInvalidoException("Un Demonio no puede ser creado en un Santuario");}
    }

    @Override
    public String getTipo() {
        return "Demonio";
    }

    @Override
    public void recuperarseEn(Ubicacion ubicacion) {
        this.setNivelDeConexion(this.getNivelDeConexion() + ubicacion.getConexionParaRecuperar(this));
    }

    @Override
    public boolean exorcizaA(Espiritu espiritu) {
        throw new EspirituNoExorcistaException("Un demonio no puede exorcizar...");
    }

    @Override
    public boolean puedeSerInvocadoEn(Ubicacion ubi) {
        return ubi.puedeSerInvocado(this);
    }

    @Override
    protected Integer descuentoDeConexionAlMoverseA(Ubicacion ubicacion) {
        return ubicacion.getConexionParaDescontarPorLlegada(this);
    }
}
