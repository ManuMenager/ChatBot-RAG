package ar.edu.unq.epersgeist.modelo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@DiscriminatorValue("CEMENTERIO")
public class Cementerio extends Ubicacion{

    public Cementerio(String nombre, Integer energia, String descripcion){
        super(nombre, energia, descripcion);
    }

    @Override
    public boolean puedeSerInvocado(Demonio demonio){
        return true;
    }

    @Override
    public boolean puedeSerInvocado(Angel angel){
        return false;
    }

    @Override
    public Integer getEnergiaParaRecuperar() {
        return this.energia * 50 / 100;
    }

    @Override
    public Integer getConexionParaRecuperar(Angel angel) {
        return 0;
    }

    @Override
    public Integer getConexionParaRecuperar(Demonio demonio) {
        return this.energia;
    }

    @Override
    public TipoUbicacion getTipo() { return TipoUbicacion.CEMENTERIO; }

    @Override
    public Integer getConexionParaDescontarPorLlegada(Demonio demonio) { return 0; }

    @Override
    public Integer getConexionParaDescontarPorLlegada(Angel angel) { return 5; }
}
