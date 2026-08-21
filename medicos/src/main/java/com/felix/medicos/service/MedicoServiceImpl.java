package com.felix.medicos.service;

import com.felix.commons.client.CitaClient;
import com.felix.commons.dto.medico.MedicoRequest;
import com.felix.commons.dto.medico.MedicoResponse;
import com.felix.commons.enums.DisponibilidadMedico;
import com.felix.commons.enums.EspecialidadMedico;
import com.felix.commons.enums.EstadoRegistro;
import com.felix.commons.exceptions.EntidadRelacionadaException;
import com.felix.commons.exceptions.RecursoNoEncontradoException;
import com.felix.medicos.entity.Medico;
import com.felix.medicos.mapper.MedicoMapper;
import com.felix.medicos.repository.MedicoRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final MedicoMapper medicoMapper;
    private final CitaClient citaClient;

    @Override
    public List<MedicoResponse> listar() {
        log.info("Listando todos los medicos activos");

        return medicoRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(medicoMapper::entidadAResponse).toList();
    }

    @Override
    public MedicoResponse obtenerPorId(Long id) {
        return medicoMapper.entidadAResponse(obtenerMedicoActivoOException(id));
    }

    @Override
    public MedicoResponse obtenerMedicoPorIdSinEstado(Long id) {
        log.info("Buscando medico sin estado con id: {}", id);
        return medicoMapper.entidadAResponse(medicoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException(
                "Medico sin estado no encontrado con id: "+ id)));
    }

    @Override
    public MedicoResponse registrar(MedicoRequest request) {
        log.info("Registrando nuevo medico {}", request.nombre());

        validarDatosUnicos(request);

        Medico medico = medicoMapper.requestAEntidad(request);
        medico.actualizarEspecialidad(EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad()));

        medicoRepository.save(medico);

        log.info("Nuevo medico registrado: {}", request.nombre());

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public MedicoResponse actualizar(MedicoRequest request, Long id) {

        Medico medico = obtenerMedicoActivoOException(id);

        validarSinCitasBloqueantes(id);

        log.info("Actualizando medico {}", id);

        validarCambiosUnicos(request,id);

        medico.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.email(),
                request.telefono(),
                request.cedulaProfesional(),
                EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad())
        );

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {

        Medico medico = obtenerMedicoActivoOException(idMedico);

        validarCambioManualDisponibilidad(idMedico);

        log.info("Actualizando disponibilidad del medico con id {}", idMedico);

        DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico.obtenerDisponibilidadPorCodigo(idDisponibilidad);

        DisponibilidadMedico disponibilidadAnterior = medico.getDisponibilidad();

        medico.actualizarDisponibilidad(nuevaDisponibilidad);

        medicoRepository.save(medico);

        log.info("Disponibilidad del medico con id {} cambio de {} a {}", idMedico, disponibilidadAnterior, nuevaDisponibilidad);
    }

    @Override
    public void actualizarDisponibilidadInterna(Long idMedico, Long idDisponibilidad) {
        Medico medico = obtenerMedicoActivoOException(idMedico);

        DisponibilidadMedico disponibilidad = DisponibilidadMedico.obtenerDisponibilidadPorCodigo(idDisponibilidad);

        medico.actualizarDisponibilidad(disponibilidad);

        medicoRepository.save(medico);

        log.info("La disponibilidad del medico {} se actulizo a {}", idMedico, disponibilidad);
    }

    @Override
    public void eliminar(Long id) {
        Medico medico = obtenerMedicoActivoOException(id);

        validarSinCitasBloqueantes(id);

        log.info("Eliminando medico con id {}", id);

        medico.eliminar();

        medicoRepository.save(medico);

        log.info("Médico con id {} marcado como eliminado", id);
    }



    private Medico obtenerMedicoActivoOException(Long id) {
        log.info("Buscando medico activo con id {}", id);
        return medicoRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Medico activo no encontrado con id: " + id));
    }

    private void validarDatosUnicos(MedicoRequest request) {
        log.info("Validando email unico...");

        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                request.email().trim(), EstadoRegistro.ACTIVO))
            throw new EntidadRelacionadaException("Ya existe un medico activo registrado con el email: "  + request.email());

        log.info("Validando telefono...");

        if (medicoRepository.existsByTelefonoAndEstadoRegistro(
                request.telefono().trim(), EstadoRegistro.ACTIVO))
            throw new EntidadRelacionadaException("Ya existe un medico activo registrado con el telefono: "  + request.telefono());

        log.info("Validando cedula...");

        if (medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistro(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO))
            throw new EntidadRelacionadaException("Ya existe un medico activo registrado con la cedula profesional: "  + request.cedulaProfesional());
    }

    private void validarCambiosUnicos(MedicoRequest request, Long id) {
        log.info("Validando cambio en email unico...");

        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                request.email().trim(), EstadoRegistro.ACTIVO, id))
            throw new EntidadRelacionadaException("Ya existe un medico activo registrado con el email: "  + request.email());

        log.info("Validando telefono...");

        if (medicoRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                request.telefono().trim(), EstadoRegistro.ACTIVO, id))
            throw new EntidadRelacionadaException("Ya existe un medico activo registrado con el telefono: "  + request.telefono());

        log.info("Validando cedula...");

        if (medicoRepository.existsByCedulaProfesionalIgnoreCaseAndEstadoRegistroAndIdNot(
                request.cedulaProfesional().trim(), EstadoRegistro.ACTIVO, id))
            throw new EntidadRelacionadaException("Ya existe un medico activo registrado con la cedula profesional: "  + request.cedulaProfesional());
    }

    private void validarSinCitasBloqueantes(Long idMedico){
        if (citaClient.medicoTieneCitasBloqueantes(idMedico))
            throw new EntidadRelacionadaException(
                    "El medico tiene una cita confirmada o en cursp"
            );
    }

    private void validarCambioManualDisponibilidad(Long idMedico){
        if (citaClient.medicoTieneCitasActivas(idMedico))
            throw new EntidadRelacionadaException(
                    "No se puede cambiar manualmente la disponibilidad porque el medico tiene una cita activa"
            );
    }
}
