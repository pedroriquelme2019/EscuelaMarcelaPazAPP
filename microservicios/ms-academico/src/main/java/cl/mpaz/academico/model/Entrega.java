package cl.mpaz.academico.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Tarea entregada por un estudiante. Regla: una tarea se entrega una sola vez,
 * por eso (estudiante, asignatura, unidad, tarea) es único también en la base de datos.
 */
@Entity
@Table(name = "entregas", uniqueConstraints = @UniqueConstraint(
        name = "uk_entrega_unica",
        columnNames = {"estudiante_email", "asignatura", "unidad_titulo", "tarea_titulo"}))
public class Entrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "estudiante_email", nullable = false, length = 100)
    private String estudianteEmail;

    @Column(name = "estudiante_nombre", nullable = false, length = 60)
    private String estudianteNombre;

    @Column(name = "asignatura", nullable = false, length = 60)
    private String asignatura;

    @Column(name = "unidad_titulo", nullable = false, length = 100)
    private String unidadTitulo;

    @Column(name = "tarea_titulo", nullable = false, length = 100)
    private String tareaTitulo;

    @Column(name = "respuesta_texto", length = 2000)
    private String respuestaTexto;

    @Column(name = "nombre_archivo")
    private String nombreArchivo;

    /** Fecha en milisegundos (igual que en la app). */
    @Column(name = "fecha_entrega", nullable = false)
    private Long fechaEntrega;

    /** Nota chilena de 1.0 a 7.0; null mientras no se revisa. */
    private Double calificacion;

    @Column(length = 300)
    private String observacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEntrega estado = EstadoEntrega.ENTREGADA;

    public Long getId() { return id; }
    public String getEstudianteEmail() { return estudianteEmail; }
    public void setEstudianteEmail(String estudianteEmail) { this.estudianteEmail = estudianteEmail; }
    public String getEstudianteNombre() { return estudianteNombre; }
    public void setEstudianteNombre(String estudianteNombre) { this.estudianteNombre = estudianteNombre; }
    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }
    public String getUnidadTitulo() { return unidadTitulo; }
    public void setUnidadTitulo(String unidadTitulo) { this.unidadTitulo = unidadTitulo; }
    public String getTareaTitulo() { return tareaTitulo; }
    public void setTareaTitulo(String tareaTitulo) { this.tareaTitulo = tareaTitulo; }
    public String getRespuestaTexto() { return respuestaTexto; }
    public void setRespuestaTexto(String respuestaTexto) { this.respuestaTexto = respuestaTexto; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public Long getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(Long fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public Double getCalificacion() { return calificacion; }
    public void setCalificacion(Double calificacion) { this.calificacion = calificacion; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public EstadoEntrega getEstado() { return estado; }
    public void setEstado(EstadoEntrega estado) { this.estado = estado; }
}
