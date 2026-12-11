package co.edu.sena.agi.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Entidad JPA de la tabla {@code progreso}: el avance de una persona en una guía.
 * <p>
 * La tabla existe desde el modelo de datos de la GA6, pero ninguna versión anterior la usaba.
 * Desde la versión 6.0 la alimenta el servicio web de progreso: cuando la persona abre una
 * guía queda "en curso" y cuando llega al último paso queda "completada".
 * </p>
 * <ul>
 *   <li>Relación N:1 con {@link Usuario} (columna id_usuario).</li>
 *   <li>Relación N:1 con {@link Guia} (columna id_guia).</li>
 *   <li>Cada persona tiene como máximo un registro por guía (restricción uq_progreso_usuario_guia).</li>
 * </ul>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@Entity
@Table(name = "progreso")
public class Progreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_progreso")
    private Integer idProgreso;

    /** Persona a la que pertenece el avance. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    /** Guía que la persona está recorriendo. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_guia", nullable = false)
    private Guia guia;

    /** Uno de los valores de {@link EstadoProgreso}. */
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = EstadoProgreso.PENDIENTE;

    /** Fecha del último cambio de estado. */
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    /** Constructor vacío que exige JPA. */
    public Progreso() {
    }

    public Integer getIdProgreso() {
        return idProgreso;
    }

    public void setIdProgreso(Integer idProgreso) {
        this.idProgreso = idProgreso;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Guia getGuia() {
        return guia;
    }

    public void setGuia(Guia guia) {
        this.guia = guia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}
