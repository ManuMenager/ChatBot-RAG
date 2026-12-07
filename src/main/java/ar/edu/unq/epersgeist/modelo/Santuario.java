package ar.edu.unq.epersgeist.modelo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@DiscriminatorValue("SANTUARIO")
public class Santuario extends Ubicacion{

    public Santuario(String nombre, Integer energia, String descripcion){
        super(nombre, energia, descripcion);
    }

    @Override
    public boolean puedeSerInvocado(Demonio demonio){
        return false;
    }

    @Override
    public boolean puedeSerInvocado(Angel angel){
        return true;
    }

    @Override
    public Integer getEnergiaParaRecuperar() {
        return this.energia * 150 / 100;
    }

    @Override
    public Integer getConexionParaRecuperar(Angel angel) {
        return this.energia;
    }

    @Override
    public Integer getConexionParaRecuperar(Demonio demonio) {
        return 0;
    }

    @Override
    public TipoUbicacion getTipo() { return TipoUbicacion.SANTUARIO; }

    @Override
    public Integer getConexionParaDescontarPorLlegada(Demonio demonio) { return 10; }

    @Override
    public Integer getConexionParaDescontarPorLlegada(Angel angel) { return 0; }
}
