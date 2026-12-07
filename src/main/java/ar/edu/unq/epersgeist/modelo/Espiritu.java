package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.*;
import ar.edu.unq.epersgeist.servicios.excepciones.EspirituMuyLejanoException;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.io.Serializable;
import java.util.Objects;

import static jakarta.persistence.GenerationType.AUTO;

@Entity @NoArgsConstructor
@SQLDelete(sql = "UPDATE espiritu SET deleted_at = true, updated_at = CURRENT_TIMESTAMP WHERE id=?")
@SQLRestriction("deleted_at = false")
@DiscriminatorColumn(name = "tipo")
@Table(uniqueConstraints =
        @UniqueConstraint(columnNames = {"nombre", "tipo"})
)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Espiritu extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = AUTO)
    private Long id;
    @Column(name = "nivel_de_conexion", columnDefinition = "integer CHECK(nivel_de_conexion >=0 AND nivel_de_conexion <= 100)")
    protected Integer nivelDeConexion;
    @Column(nullable = false)
    private String nombre;
    @Transient
    private String descripcion;
    @ManyToOne(cascade = CascadeType.MERGE)
    private Ubicacion ubi;
    @ManyToOne(cascade = CascadeType.MERGE)
    private Espiritu espirituDominante;

    public Espiritu(String nombre, String descripcion, Ubicacion ubi) {
        this.validarEspiritu(ubi);
        this.nombre = nombre;
        this.nivelDeConexion = 0;
        this.descripcion = descripcion;
        this.ubi = ubi;
    }

    protected abstract void validarEspiritu(Ubicacion ubicacion);

    private Medium aumentarConexion(Medium medium) {
        this.setNivelDeConexion(this.nivelDeConexion + (medium.getMana() * 20 / 100));
        medium.conectarseAEspiritu(this);
        return medium;
    }

    public void setNivelDeConexion(Integer nivelDeConexion) {
        if(nivelDeConexion < 0) throw new NivelDeConexionNegativoException("No se admíte un nivel de conexión negativo...");
        this.nivelDeConexion = Math.max(0, Math.min(100, nivelDeConexion));
    }

    public Ubicacion getUbicacion() { return ubi; }

    public Long getId() {
        return id;
    }

    public abstract String getTipo();

    public Integer getNivelDeConexion() {
        return nivelDeConexion;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public boolean equals(Object unObjeto) {
        if(this == unObjeto) return true;
        if(unObjeto == null || this.getClass() != unObjeto.getClass()) return false;
        Espiritu parseEspiritu = (Espiritu) unObjeto;
        return this.getNombre().equals(parseEspiritu.getNombre());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.nombre, this.getTipo());
    }

    public boolean estaLibre() {
        return this.nivelDeConexion == 0;
    }

    public void setUbicacion(Ubicacion ubi) {
        this.ubi = ubi;
    }

    public abstract void recuperarseEn (Ubicacion ubicacion);

    public void conectar(Medium medium) {
        if(!this.estaLibre()) throw new EspirituConectadoException("El espíritu no está libre...");
        if(!this.ubi.equals(medium.getUbicacion())) throw new EspirituConectadoException("No se encuentran en la misma ubicación");
        if (this.estaDominado()) throw new EspirituDominadoException("No se puede conectar un espíritu dominado a un médium");
        this.aumentarConexion(medium);
    }

    public abstract boolean exorcizaA(Espiritu espiritu);

    private int getNivelDeDefensa() {
        return EstrategiaDePelea.getNivelDeDefensa();
    }

    private int getNivelDeAtaque() {
        return EstrategiaDePelea.getNivelDeAtaque(this.nivelDeConexion);
    }

    public boolean leGanaA(Espiritu espiritu) {
        return this.getNivelDeAtaque() > espiritu.getNivelDeDefensa();
    }

    public abstract boolean puedeSerInvocadoEn(Ubicacion ubi);

    public void moverseCon(Medium medium){
        Ubicacion ubicacion = medium.getUbicacion();
        if (this.estaLibre()){ throw new EspirituLibreException("Un espíritu libre no puede moverse por si solo"); }
        this.setUbicacion(ubicacion);
        this.setNivelDeConexion(Math.max(0, this.nivelDeConexion - this.descuentoDeConexionAlMoverseA(ubicacion)));
        if (this.estaLibre()){ medium.desconectarseDeEspiritu(this); }
    }

    protected abstract Integer descuentoDeConexionAlMoverseA(Ubicacion ubicacion);

    public void dominar(Espiritu espirituADominar, double distancia) {
        if (!espirituADominar.estaLibre()) {
            throw new EspirituConectadoException("El espíritu no está libre...");
        }
        if (this.estaDominadoPor(espirituADominar)) {
            throw new EspirituDominadoException("No se puede generar una dominacion circular");
        }
        if (espirituADominar.estaDominado()) {
            throw new EspirituDominadoException("Un espiritu no puede dominar a otro espiritu ya dominado");
        }
        if (distancia < 2000 || distancia > 5000) {
            throw new DominacionInvalidaException("Los espíritus deben estar entre 2 y 5 kilómetros de distancia");
        }
        espirituADominar.setEspirituDominante(this);
    }

    public boolean estaDominadoPor(Espiritu espiritu){
        return this.espirituDominante != null && this.espirituDominante.equals(espiritu);
    }

    public void setEspirituDominante(Espiritu espirituDominante) {this.espirituDominante = espirituDominante; }

    public boolean estaDominado() { return this.espirituDominante != null; }

    public String getDescripcion() { return descripcion; }
}