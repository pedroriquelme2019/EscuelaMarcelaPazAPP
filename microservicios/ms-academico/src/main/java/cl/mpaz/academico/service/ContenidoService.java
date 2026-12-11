package cl.mpaz.academico.service;

import cl.mpaz.academico.dto.AsignaturaDto;
import cl.mpaz.academico.dto.UnidadDto;
import cl.mpaz.academico.exception.ApiException;
import cl.mpaz.academico.model.Asignatura;
import cl.mpaz.academico.model.Unidad;
import cl.mpaz.academico.repository.AsignaturaRepository;
import cl.mpaz.academico.repository.UnidadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Asignaturas y unidades. UTP decide qué contenido ven los estudiantes (habilitar / deshabilitar). */
@Service
public class ContenidoService {

    private final AsignaturaRepository asignaturaRepository;
    private final UnidadRepository unidadRepository;

    public ContenidoService(AsignaturaRepository asignaturaRepository, UnidadRepository unidadRepository) {
        this.asignaturaRepository = asignaturaRepository;
        this.unidadRepository = unidadRepository;
    }

    @Transactional(readOnly = true)
    public List<AsignaturaDto> listarAsignaturas() {
        return asignaturaRepository.findAllByOrderByIdAsc().stream().map(AsignaturaDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public AsignaturaDto obtenerAsignatura(Integer id) {
        return AsignaturaDto.desde(buscarAsignatura(id));
    }

    @Transactional
    public AsignaturaDto cambiarEstadoAsignatura(Integer id, boolean habilitada) {
        Asignatura asignatura = buscarAsignatura(id);
        asignatura.setHabilitada(habilitada);
        return AsignaturaDto.desde(asignaturaRepository.save(asignatura));
    }

    @Transactional(readOnly = true)
    public List<UnidadDto> listarUnidades(Integer asignaturaId) {
        List<Unidad> unidades = asignaturaId == null
                ? unidadRepository.findAllByOrderByIdAsc()
                : unidadRepository.findByAsignaturaIdOrderByIdAsc(asignaturaId);
        return unidades.stream().map(UnidadDto::desde).toList();
    }

    @Transactional
    public UnidadDto cambiarEstadoUnidad(Integer id, boolean habilitada) {
        Unidad unidad = unidadRepository.findById(id)
                .orElseThrow(() -> new ApiException.NoEncontrado("No existe la unidad con id " + id));
        unidad.setHabilitada(habilitada);
        return UnidadDto.desde(unidadRepository.save(unidad));
    }

    private Asignatura buscarAsignatura(Integer id) {
        return asignaturaRepository.findById(id)
                .orElseThrow(() -> new ApiException.NoEncontrado("No existe la asignatura con id " + id));
    }
}
