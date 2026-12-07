package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituInvalidoException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity @NoArgsConstructor
@DiscriminatorValue("Angel")
public class Angel extends Espiritu {

    public Angel(String nombre, String descripcion, Ubicacion ubicacion) {
        super(nombre, descripcion, ubicacion);
    }

    @Override
    protected void validarEspiritu(Ubicacion ubicacion) {
        if(ubicacion.getClass() == Cementerio.class){throw new EspirituInvalidoException("Un Angel no puede ser creado en un Cementerio");}
    }

    @Override
    public String getTipo() {
        return "Angelical";
    }

    @Override
    public void recuperarseEn(Ubicacion ubicacion) {
        this.setNivelDeConexion(this.getNivelDeConexion() + ubicacion.getConexionParaRecuperar(this));
    }

    @Override
    public boolean exorcizaA(Espiritu espiritu) {
        int danioRealizado = this.getNivelDeConexion() / 2;
        espiritu.setNivelDeConexion(Math.max(0,espiritu.getNivelDeConexion() - danioRealizado));
        return espiritu.getNivelDeConexion() == 0;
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
