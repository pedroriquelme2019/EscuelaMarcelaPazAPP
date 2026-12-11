package cl.mpaz.academico.service;

import cl.mpaz.academico.dto.CalificacionRequest;
import cl.mpaz.academico.dto.EntregaDto;
import cl.mpaz.academico.exception.ApiException;
import cl.mpaz.academico.model.Entrega;
import cl.mpaz.academico.model.EstadoEntrega;
import cl.mpaz.academico.repository.EntregaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Entregas de tareas y sus notas. */
@Service
public class EntregaService {

    private final EntregaRepository entregaRepository;

    public EntregaService(EntregaRepository entregaRepository) {
        this.entregaRepository = entregaRepository;
    }

    /** Con email: solo las de ese estudiante (estudiante o apoderado). Sin email: todas (docente y UTP). */
    @Transactional(readOnly = true)
    public List<EntregaDto> listar(String email) {
        List<Entrega> entregas = esVacio(email)
                ? entregaRepository.findAllByOrderByFechaEntregaDesc()
                : entregaRepository.findByEstudianteEmailOrderByFechaEntregaDesc(normalizarCorreo(email));
        return entregas.stream().map(EntregaDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public EntregaDto obtener(Long id) {
        return EntregaDto.desde(buscar(id));
    }

    /** Regla: una tarea se entrega UNA sola vez. Si ya existe responde 409. */
    @Transactional
    public EntregaDto crear(EntregaDto dto) {
        if (esVacio(dto.respuestaTexto()) && esVacio(dto.nombreArchivo())) {
            throw new ApiException.DatosInvalidos("La entrega debe tener una respuesta escrita o un archivo adjunto");
        }
        String email = normalizarCorreo(dto.estudianteEmail());
        String asignatura = dto.asignatura().trim();
        String unidad = dto.unidadTitulo().trim();
        String tarea = dto.tareaTitulo().trim();
        if (entregaRepository.existsByEstudianteEmailAndAsignaturaAndUnidadTituloAndTareaTitulo(email, asignatura, unidad, tarea)) {
            throw new ApiException.Conflicto("Esta tarea ya estaba entregada, no se puede volver a subir");
        }

        Entrega entrega = new Entrega();
        entrega.setEstudianteEmail(email);
        entrega.setEstudianteNombre(dto.estudianteNombre().trim());
        entrega.setAsignatura(asignatura);
        entrega.setUnidadTitulo(unidad);
        entrega.setTareaTitulo(tarea);
        entrega.setRespuestaTexto(textoONull(dto.respuestaTexto()));
        entrega.setNombreArchivo(textoONull(dto.nombreArchivo()));
        entrega.setFechaEntrega(dto.fechaEntrega() != null ? dto.fechaEntrega() : System.currentTimeMillis());
        if (dto.calificacion() != null) {
            // la nota se puso sin conexión antes de que la entrega llegara al servidor
            entrega.setCalificacion(redondearNota(dto.calificacion()));
            entrega.setObservacion(textoONull(dto.observacion()));
            entrega.setEstado(EstadoEntrega.CALIFICADA);
        } else {
            entrega.setEstado(EstadoEntrega.ENTREGADA);
        }
        return EntregaDto.desde(entregaRepository.save(entrega));
    }

    @Transactional
    public EntregaDto calificar(Long id, CalificacionRequest request) {
        Entrega entrega = buscar(id);
        entrega.setCalificacion(redondearNota(request.calificacion()));
        entrega.setObservacion(textoONull(request.observacion()));
        entrega.setEstado(EstadoEntrega.CALIFICADA);
        return EntregaDto.desde(entregaRepository.save(entrega));
    }

    /** "Devolver" una entrega = borrarla para que el estudiante la pueda enviar de nuevo. */
    @Transactional
    public void eliminar(Long id) {
        entregaRepository.delete(buscar(id));
    }

    private Entrega buscar(Long id) {
        return entregaRepository.findById(id)
                .orElseThrow(() -> new ApiException.NoEncontrado("No existe la entrega con id " + id));
    }

    /** Notas chilenas con un decimal: 6.849 -> 6.8 */
    static double redondearNota(double nota) {
        return Math.round(nota * 10) / 10.0;
    }

    private static String normalizarCorreo(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String textoONull(String texto) {
        return esVacio(texto) ? null : texto.trim();
    }

    private static boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
