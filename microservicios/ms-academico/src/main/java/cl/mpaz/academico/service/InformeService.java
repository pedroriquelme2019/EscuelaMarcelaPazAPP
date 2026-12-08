package cl.mpaz.academico.service;

import cl.mpaz.academico.dto.InformeDto;
import cl.mpaz.academico.dto.RespuestaInformeRequest;
import cl.mpaz.academico.exception.ApiException;
import cl.mpaz.academico.model.Informe;
import cl.mpaz.academico.repository.InformeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Informes pedagógicos: UTP los solicita, el docente los responde. */
@Service
public class InformeService {

    private final InformeRepository informeRepository;

    public InformeService(InformeRepository informeRepository) {
        this.informeRepository = informeRepository;
    }

    @Transactional(readOnly = true)
    public List<InformeDto> listar() {
        return informeRepository.findAllByOrderByFechaSolicitudDesc().stream().map(InformeDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public InformeDto obtener(Long id) {
        return InformeDto.desde(buscar(id));
    }

    @Transactional
    public InformeDto solicitar(InformeDto dto) {
        Informe informe = new Informe();
        informe.setAsignatura(dto.asignatura().trim());
        informe.setIndicaciones(textoONull(dto.indicaciones()));
        informe.setSolicitadoPor(dto.solicitadoPor().trim());
        informe.setFechaSolicitud(dto.fechaSolicitud() != null ? dto.fechaSolicitud() : System.currentTimeMillis());
        if (dto.enviado() && !esVacio(dto.contenido())) {
            // el docente lo respondió sin conexión antes de que la solicitud se subiera
            informe.setContenido(dto.contenido().trim());
            informe.setRespondidoPor(textoONull(dto.respondidoPor()));
            informe.setFechaRespuesta(dto.fechaRespuesta() != null ? dto.fechaRespuesta() : System.currentTimeMillis());
            informe.setEnviado(true);
        }
        return InformeDto.desde(informeRepository.save(informe));
    }

    @Transactional
    public InformeDto responder(Long id, RespuestaInformeRequest request) {
        Informe informe = buscar(id);
        informe.setContenido(request.contenido().trim());
        informe.setRespondidoPor(request.respondidoPor().trim());
        informe.setFechaRespuesta(System.currentTimeMillis());
        informe.setEnviado(true);
        return InformeDto.desde(informeRepository.save(informe));
    }

    /** UTP puede cancelar la solicitud solo mientras el docente no la responda. */
    @Transactional
    public void eliminar(Long id) {
        Informe informe = buscar(id);
        if (informe.isEnviado()) {
            throw new ApiException.Conflicto("No se puede eliminar un informe que ya fue respondido");
        }
        informeRepository.delete(informe);
    }

    private Informe buscar(Long id) {
        return informeRepository.findById(id)
                .orElseThrow(() -> new ApiException.NoEncontrado("No existe el informe con id " + id));
    }

    private static String textoONull(String texto) {
        return esVacio(texto) ? null : texto.trim();
    }

    private static boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
