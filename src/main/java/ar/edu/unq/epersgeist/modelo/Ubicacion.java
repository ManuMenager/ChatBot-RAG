package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.controller.excepciones.UbicacionInvalidaException;
import ar.edu.unq.epersgeist.modelo.excepciones.CostoInvalidoException;
import ar.edu.unq.epersgeist.modelo.excepciones.MismaUbicacionException;
import ar.edu.unq.epersgeist.modelo.excepciones.ConexionYaExistenteException;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static jakarta.persistence.GenerationType.AUTO;

@Entity @NoArgsConstructor
@SQLDelete(sql = "UPDATE ubicacion SET deleted_at = true, updated_at = CURRENT_TIMESTAMP WHERE id=?")
@SQLRestriction("deleted_at = false")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Ubicacion extends Auditable{
    @Id
    @GeneratedValue(strategy = AUTO)
    private Long id;
    @Column(unique = true)
    private String nombre;
    @Column(columnDefinition = "integer CHECK(energia >=0 AND energia <= 100)")
    protected Integer energia;
    @Transient
    private String descripcion;
    @Transient
    private Set<Ubicacion> ubicacionesConectadas = new HashSet<>();

    public Ubicacion(String nombre, Integer energia, String descripcion) {
        this.nombre = nombre;
        this.energia = energia;
        this.descripcion = descripcion;
    }

    @Override
    public boolean equals(Object unObjeto) {
        if (this == unObjeto) return true;
        if (unObjeto == null || this.getClass() != unObjeto.getClass()) return false;
        Ubicacion otraUbicacion = (Ubicacion) unObjeto;
        return this.getNombre().equals(otraUbicacion.getNombre());
    }

    public String getNombre() {
        return this.nombre;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    @Override
    public int hashCode() {
        return Objects.hash(this.nombre);
    }

    public void setNombre(String nuevoNombre) {
        this.nombre = nuevoNombre;
    }

    public abstract boolean puedeSerInvocado(Demonio demonio);

    public abstract boolean puedeSerInvocado(Angel angel);

    public abstract Integer getEnergiaParaRecuperar();

    public abstract Integer getConexionParaRecuperar(Angel angel);

    public abstract Integer getConexionParaRecuperar(Demonio demonio);

    public Integer getEnergia() { return energia; }

    public String getDescripcion() { return descripcion; }

    public abstract TipoUbicacion getTipo();

    public void setEnergia(Integer energia) {
        if(energia < 0 || energia > 100) {
            throw new UbicacionInvalidaException("El nivel de energia de la ubicacion no es válido");
        }
        this.energia = energia;
    }

    public abstract Integer getConexionParaDescontarPorLlegada(Demonio demonio);

    public abstract Integer getConexionParaDescontarPorLlegada(Angel angel);

    public Set<Ubicacion> getUbicacionesConectadas() {
        return this.ubicacionesConectadas;
    }

    public void setUbicacionesConectadas(Set<Ubicacion> ubicacionesConectadas) {
        this.ubicacionesConectadas = ubicacionesConectadas;
    }

    public void conectarCon(Ubicacion destino, Long costo) {
        if (this.equals(destino)) throw new MismaUbicacionException("Las ubicaciones deben ser distintas");
        if (costo < 0 || costo > 100) throw new CostoInvalidoException("El costo debe estar entre 0 y 100");
        if (this.estaConectadaCon(destino)) throw new ConexionYaExistenteException("Ya existe una conexión hacía la ubicación: " + destino.getNombre());
        ubicacionesConectadas.add(destino);
    }

    public boolean estaConectadaCon(Ubicacion ubicacion) {
        return ubicacionesConectadas.contains(ubicacion);
    }
}


