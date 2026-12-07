package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.CostoInvalidoException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituConectadoException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoInvocableException;
import ar.edu.unq.epersgeist.modelo.excepciones.ManaInsuficienteException;
import ar.edu.unq.epersgeist.servicios.excepciones.DistintaUbicacionException;
import ar.edu.unq.epersgeist.servicios.excepciones.EspirituMuyLejanoException;
import ar.edu.unq.epersgeist.servicios.excepciones.ExorcistaSinAngelesException;
import ar.edu.unq.epersgeist.modelo.excepciones.UbicacionLejanaException;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Where;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static jakarta.persistence.GenerationType.AUTO;

@Entity @NoArgsConstructor
@SQLDelete(sql = "UPDATE medium SET deleted_at = true, updated_at = CURRENT_TIMESTAMP WHERE id=?")
@SQLRestriction("deleted_at = false")
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "nombre"))
@Check(constraints = "mana <= mana_max")
public class Medium extends Auditable implements Serializable {

    @Id
    @GeneratedValue(strategy = AUTO)
    private Long id;
    @Column(nullable = false)
    private String nombre;
    @Column(nullable = false)
    private String descripcion;
    @Column(name = "mana_max", columnDefinition = "integer NOT NULL CHECK (mana_max >= 0)")
    private Integer manaMax;
    @Column(columnDefinition = "integer NOT NULL CHECK (mana >= 0)")
    private Integer mana;
    @OneToMany(cascade = CascadeType.MERGE)
    private Set<Espiritu> espiritus = new HashSet<>();
    @ManyToOne(cascade = CascadeType.MERGE)
    private Ubicacion ubi;
    
    public Medium(String nombre, String descripcion, Integer manaMax, Integer mana, Ubicacion ubi) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.manaMax = manaMax;
        this.mana = mana;
        this.ubi = ubi;
    }

    public void conectarseAEspiritu(Espiritu espiritu) {
        this.espiritus.add(espiritu);
    }

    public void desconectarseDeEspiritu(Espiritu espiritu) {
        this.espiritus.remove(espiritu);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Integer getManaMax() {
        return manaMax;
    }

    public Integer getMana() {
        return mana;
    }

    public Set<Espiritu> getEspiritus() {
        return espiritus;
    }

    public Ubicacion getUbicacion() {
        return this.ubi;
    }

    public String getDescripcion() { return descripcion; }

    public void invocarA(Espiritu espirituRecuperado, double distancia) {
        if (!espirituRecuperado.estaLibre()) throw new EspirituConectadoException("No está libre el espiritu");
        if (!espirituRecuperado.puedeSerInvocadoEn(this.ubi)) throw new EspirituNoInvocableException("Este espíritu no puede ser invocado en esta ubicacion");
        if (distancia > 50000.0) throw new EspirituMuyLejanoException("El espiritu está a más de 50km de distancia");
        if (this.mana > 10) {
            this.mana -= 10;
            espirituRecuperado.setUbicacion(this.ubi);
        }
    }

    @Override
    public boolean equals(Object unObjeto) {
        if (this == unObjeto) return true;
        if (unObjeto == null || this.getClass() != unObjeto.getClass()) return false;
        Medium parseMedium = (Medium) unObjeto;
        return this.getNombre().equals(parseMedium.getNombre());
    }

    public void recuperarse() {
        this.setMana(this.getMana() + ubi.getEnergiaParaRecuperar());
        this.espiritus.stream().forEach(e -> e.recuperarseEn(ubi));
    }

    private void setMana(Integer newMana) {
        this.mana = Math.max(0, Math.min(newMana, this.manaMax));
    }

    public void exorcizarA(Medium mediumAExorcizar, List<Espiritu> espiritusAngelicalesExorcistas, List<Espiritu> espiritusDemoniacosAExorcizar) {
        if (!mediumAExorcizar.estaEnLaMismaUbicacionQue(this)) throw new DistintaUbicacionException("El medium a exorcizar no está en la misma ubicación que el medium exorcista");
        if (espiritusAngelicalesExorcistas.isEmpty()) throw new ExorcistaSinAngelesException("El medium exorcista no posee espíritus angelicales.");
        for (Espiritu angel : espiritusAngelicalesExorcistas) {
            if (espiritusDemoniacosAExorcizar.isEmpty()) {
                break;
            }
            Espiritu demonio = espiritusDemoniacosAExorcizar.getFirst();
            if (angel.leGanaA(demonio)) {
                if (angel.exorcizaA(demonio)) {
                    mediumAExorcizar.desconectarseDeEspiritu(demonio);
                    espiritusDemoniacosAExorcizar.remove(demonio);
                }
            } else {
                angel.setNivelDeConexion(Math.max(0, angel.getNivelDeConexion() - 5));
                if (angel.estaLibre()) {
                    this.desconectarseDeEspiritu(angel);
                }
            }
        }
    }

    private boolean estaEnLaMismaUbicacionQue(Medium medium) {
        return this.ubi.equals(medium.getUbicacion());
    }

    public void setUbicacion(Ubicacion ubicacion) {
        this.ubi = ubicacion;
    }

    public boolean tieneEspiritusConectados() {
        return !this.espiritus.isEmpty();
    }

    public void moverseA(Ubicacion ubicacion, Long costo, double distancia) {
        this.validarMovimiento(ubicacion, costo, distancia);

        this.setUbicacion(ubicacion);
        this.setMana((int) (this.getMana() - costo));
        Set<Espiritu> copia = new HashSet<>(this.espiritus);
        copia.forEach(e -> e.moverseCon(this));
        if (!tieneManaDisponible()) this.desconectarseDeEspiritus();
    }

    private void validarMovimiento(Ubicacion ubicacion, Long costo, double distancia) {
        if(!this.getUbicacion().equals(ubicacion)) {
            if (!this.getUbicacion().estaConectadaCon(ubicacion)) throw new UbicacionLejanaException("La ubicacion no está directamente conectada");
            if (costo < 0 || costo > 100) throw new CostoInvalidoException("El costo debe estar entre 0 y 100");
            if ((this.getMana() - costo) < 0) throw new ManaInsuficienteException("No hay maná suficiente para este movimiento");
        }
        if(distancia > 30000.0) throw new UbicacionLejanaException("El punto al que se quiere mover se encuentra a más de 30km");
    }

    public boolean tieneManaDisponible() {
        return this.getMana() > 0;
    }

    public void desconectarseDeEspiritus() {
        Set<Espiritu> copia = new HashSet<>(this.espiritus);
        copia.forEach(e -> {
            e.setNivelDeConexion(0);
            espiritus.remove(e);
        });
    }
}
