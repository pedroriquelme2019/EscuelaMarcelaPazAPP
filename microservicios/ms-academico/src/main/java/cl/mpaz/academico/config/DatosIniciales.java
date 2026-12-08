package cl.mpaz.academico.config;

import cl.mpaz.academico.model.Asignatura;
import cl.mpaz.academico.model.Entrega;
import cl.mpaz.academico.model.EstadoEntrega;
import cl.mpaz.academico.model.Informe;
import cl.mpaz.academico.model.Unidad;
import cl.mpaz.academico.repository.AsignaturaRepository;
import cl.mpaz.academico.repository.EntregaRepository;
import cl.mpaz.academico.repository.InformeRepository;
import cl.mpaz.academico.repository.UnidadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga el contenido del 2° básico la primera vez (mismos ids y títulos que Room en la app)
 * y, si app.datos-demo=true, unas entregas e informes de ejemplo para la presentación.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);
    private static final long DIA = 24L * 60 * 60 * 1000;

    private final AsignaturaRepository asignaturaRepository;
    private final UnidadRepository unidadRepository;
    private final EntregaRepository entregaRepository;
    private final InformeRepository informeRepository;
    private final boolean datosDemo;

    public DatosIniciales(AsignaturaRepository asignaturaRepository,
                          UnidadRepository unidadRepository,
                          EntregaRepository entregaRepository,
                          InformeRepository informeRepository,
                          @Value("${app.datos-demo:true}") boolean datosDemo) {
        this.asignaturaRepository = asignaturaRepository;
        this.unidadRepository = unidadRepository;
        this.entregaRepository = entregaRepository;
        this.informeRepository = informeRepository;
        this.datosDemo = datosDemo;
    }

    @Override
    public void run(String... args) {
        if (asignaturaRepository.count() == 0) {
            cargarContenido();
            if (datosDemo) {
                cargarEjemplos();
            }
        }
    }

    private void cargarContenido() {
        Asignatura lenguaje = new Asignatura(1, "Lenguaje y Comunicación", "Comprensión lectora y producción de textos");
        Asignatura matematica = new Asignatura(2, "Matemática", "Números, operaciones y geometría");
        Asignatura ciencias = new Asignatura(3, "Ciencias Naturales", "El cuerpo humano, seres vivos y el entorno");
        Asignatura historia = new Asignatura(4, "Historia y Geografía", "Chile y el mundo en el tiempo");
        asignaturaRepository.saveAll(List.of(lenguaje, matematica, ciencias, historia));

        unidadRepository.saveAll(List.of(
                new Unidad(1, lenguaje, "Unidad 1 · Comprensión Lectora"),
                new Unidad(2, lenguaje, "Unidad 2 · Producción de Textos"),
                new Unidad(3, matematica, "Unidad 1 · Números y Operaciones"),
                new Unidad(4, matematica, "Unidad 2 · Geometría"),
                new Unidad(5, ciencias, "Unidad 1 · El Cuerpo Humano"),
                new Unidad(6, ciencias, "Unidad 2 · Seres Vivos"),
                new Unidad(7, historia, "Unidad 1 · Chile en el Tiempo"),
                new Unidad(8, historia, "Unidad 2 · Geografía de Chile")
        ));
        log.info("Se cargaron 4 asignaturas y 8 unidades del 2° básico");
    }

    private void cargarEjemplos() {
        long ahora = System.currentTimeMillis();
        entregaRepository.saveAll(List.of(
                entrega("ana.garcia@emp.cl", "Ana García", "Matemática", "Unidad 1 · Números y Operaciones", "Tarea 1",
                        "Resolví las 10 operaciones. La 7 me costó porque había que restar con reserva.",
                        ahora - 5 * DIA, 6.5, "¡Muy bien Ana! Repasa la resta con reserva."),
                entrega("maria.torres@emp.cl", "María Torres", "Ciencias Naturales", "Unidad 1 · El Cuerpo Humano", "Tarea 1",
                        "El corazón está en el pecho y bombea la sangre. El cerebro está en la cabeza.",
                        ahora - 4 * DIA, 3.8, "Faltó ubicar los pulmones y el estómago, lo repasamos en clases."),
                entrega("carlos.lopez@emp.cl", "Carlos López", "Lenguaje y Comunicación", "Unidad 1 · Comprensión Lectora", "Tarea 1",
                        "El cuento trata de un zorro que engaña a un cuervo para quitarle el queso.",
                        ahora - 2 * DIA, null, null)
        ));

        Informe solicitud = new Informe();
        solicitud.setAsignatura("Matemática");
        solicitud.setIndicaciones("Necesito el avance de la unidad de números antes del consejo de profesores.");
        solicitud.setSolicitadoPor("Jefa UTP");
        solicitud.setFechaSolicitud(ahora - DIA);
        informeRepository.save(solicitud);
        log.info("Se cargaron entregas e informes de ejemplo (app.datos-demo=true)");
    }

    private Entrega entrega(String email, String nombre, String asignatura, String unidad, String tarea,
                            String respuesta, long fecha, Double nota, String observacion) {
        Entrega e = new Entrega();
        e.setEstudianteEmail(email);
        e.setEstudianteNombre(nombre);
        e.setAsignatura(asignatura);
        e.setUnidadTitulo(unidad);
        e.setTareaTitulo(tarea);
        e.setRespuestaTexto(respuesta);
        e.setFechaEntrega(fecha);
        e.setCalificacion(nota);
        e.setObservacion(observacion);
        e.setEstado(nota == null ? EstadoEntrega.ENTREGADA : EstadoEntrega.CALIFICADA);
        return e;
    }
}
