package cl.mpaz.academico.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Cada unidad pertenece a una asignatura (relación muchos a uno). */
@Entity
@Table(name = "unidades")
public class Unidad {

    @Id
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignatura_id", nullable = false)
    private Asignatura asignatura;

    @Column(nullable = false, length = 100)
    private String titulo;

    private boolean habilitada = true;

    public Unidad() {
    }

    public Unidad(Integer id, Asignatura asignatura, String titulo) {
        this.id = id;
        this.asignatura = asignatura;
        this.titulo = titulo;
    }

    public Integer getId() { return id; }
    public Asignatura getAsignatura() { return asignatura; }
    public String getTitulo() { return titulo; }
    public boolean isHabilitada() { return habilitada; }
    public void setHabilitada(boolean habilitada) { this.habilitada = habilitada; }
}
