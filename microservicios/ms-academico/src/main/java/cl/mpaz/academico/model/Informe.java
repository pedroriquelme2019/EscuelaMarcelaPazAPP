package cl.mpaz.academico.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/** Informe pedagógico: UTP lo solicita y el docente lo responde. */
@Entity
@Table(name = "informes")
public class Informe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String asignatura;

    @Column(length = 300)
    private String indicaciones;

    @Column(name = "solicitado_por", nullable = false, length = 60)
    private String solicitadoPor;

    @Column(name = "fecha_solicitud", nullable = false)
    private Long fechaSolicitud;

    /** Texto largo del informe (CLOB en H2, LONGTEXT en MySQL). */
    @Lob
    private String contenido;

    @Column(name = "respondido_por", length = 60)
    private String respondidoPor;

    @Column(name = "fecha_respuesta")
    private Long fechaRespuesta;

    private boolean enviado = false;

    public Long getId() { return id; }
    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }
    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String indicaciones) { this.indicaciones = indicaciones; }
    public String getSolicitadoPor() { return solicitadoPor; }
    public void setSolicitadoPor(String solicitadoPor) { this.solicitadoPor = solicitadoPor; }
    public Long getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(Long fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    public String getRespondidoPor() { return respondidoPor; }
    public void setRespondidoPor(String respondidoPor) { this.respondidoPor = respondidoPor; }
    public Long getFechaRespuesta() { return fechaRespuesta; }
    public void setFechaRespuesta(Long fechaRespuesta) { this.fechaRespuesta = fechaRespuesta; }
    public boolean isEnviado() { return enviado; }
    public void setEnviado(boolean enviado) { this.enviado = enviado; }
}
