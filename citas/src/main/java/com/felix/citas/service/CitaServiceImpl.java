package com.felix.citas.service;

import com.felix.citas.dto.CitaRequest;
import com.felix.citas.dto.CitaResponse;
import com.felix.citas.entity.Cita;
import com.felix.citas.enums.EstadoCita;
import com.felix.citas.mapper.CitaMapper;
import com.felix.citas.repository.CitaRepository;
import com.felix.commons.client.MedicoClient;
import com.felix.commons.client.PacienteClient;
import com.felix.commons.dto.medico.MedicoResponse;
import com.felix.commons.dto.paciente.PacienteResponse;
import com.felix.commons.enums.DisponibilidadMedico;
import com.felix.commons.enums.EstadoRegistro;
import com.felix.commons.exceptions.EntidadRelacionadaException;
import com.felix.commons.exceptions.RecursoNoEncontradoException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;

    private final CitaMapper citaMapper;

    private final MedicoClient medicoClient;

    private final PacienteClient pacienteClient;

    @Override
    @Transactional(readOnly= true)
    public List<CitaResponse> listar() {

        log.info("Listando todas las citas activas");

        return citaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(this::crearRespuestaHistorica)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(Long id) {

        Cita cita = obtenerCitaOException(id);

        return crearRespuestaHistorica(cita);
    }

    @Override
    public CitaResponse registrar(CitaRequest request) {

        log.info("Registrando cita activa...");

        PacienteResponse paciente = validarPacienteDisponible(request.idPaciente());

        MedicoResponse medico = validarMedicoDisponible(request.idMedico());

        Cita cita = citaMapper.requestAEntidad(request);

        citaRepository.save(cita);

        medicoClient.actualizarDisponibilidadInterna(
                cita.getIdMedico(),
                DisponibilidadMedico.NO_DISPONIBLE.getCodigo()
        );

        log.info("Cita {} registrado correctamente",  cita.getId());

        return citaMapper.entidadAResponse(
                cita,
                paciente,
                medico
        );
    }

    @Override
    public CitaResponse actualizar(CitaRequest request, Long id) {

        Cita cita = obtenerCitaOException(id);

        log.info("Actualizando cita con id: {}", id );

        PacienteResponse paciente = validarPacienteParaActualizacion(request.idPaciente(), id);

        Long idMedicoAnterior = cita.getIdMedico();

        boolean cambioMedico = !idMedicoAnterior.equals(request.idMedico());

        MedicoResponse medicoNuevo;

        if (cambioMedico) {
            medicoNuevo = validarMedicoDisponible(request.idMedico());
        } else {
            medicoNuevo = obtenerMedicoActivo(request.idMedico());
        }

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas()
        );

        if (cambioMedico) {
            medicoClient.actualizarDisponibilidadInterna(
                    idMedicoAnterior,
                    DisponibilidadMedico.DISPONIBLE.getCodigo());

            medicoClient.actualizarDisponibilidadInterna(
                    request.idMedico(),
                    DisponibilidadMedico.NO_DISPONIBLE.getCodigo());
        }

        return citaMapper.entidadAResponse(
                cita,
                paciente,
                medicoNuevo
        );
    }

    @Override
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita){
        Cita cita = obtenerCitaOException(idCita);

        log.info("Actualizando estado de la cita con id: {}", idCita);

        EstadoCita nuevoEstado = EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita);

        cita.actualizarEstadoCita(nuevoEstado);

        DisponibilidadMedico nuevaDisponibilidad = obtenerDisponibilidadMedico(nuevoEstado);

        medicoClient.actualizarDisponibilidadInterna(cita.getIdMedico(),nuevaDisponibilidad.getCodigo());

        log.info("Estado de la cita {} actualizado a {}", idCita, nuevoEstado);
    }

    @Override
    public void eliminar(Long id) {
        Cita cita = obtenerCitaOException(id);

        log.info("Eliminando cita con id: {}", id);

        EstadoCita estadoAnterior = cita.getEstadoCita();

        cita.eliminar();

        if (estadoAnterior == EstadoCita.PENDIENTE){
            medicoClient.actualizarDisponibilidadInterna(
                    cita.getIdMedico(),
                    DisponibilidadMedico.DISPONIBLE.getCodigo()
            );
        }

        log.info("Cita {} eliminada logicamente", id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean pacienteTieneCitasBloqueantes(Long idPaciente) {
        return citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
                idPaciente,
                EstadoRegistro.ACTIVO,
                ESTADOS_BLOQUEANTES
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean medicoTieneCitasBloqueantes(Long idMedico){
        return citaRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
                idMedico,
                EstadoRegistro.ACTIVO,
                ESTADOS_BLOQUEANTES
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean medicoTieneCitasActivas(Long idMedico){
        return citaRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
                idMedico,
                EstadoRegistro.ACTIVO,
                ESTADO_ACTIVOS
        );
    }

    private Cita obtenerCitaOException(Long id){
        log.info("Obteniendo cita con id {}",id);

        return citaRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(()->
                new RecursoNoEncontradoException("Cita no encontrada con id: " + id));
    }

    private MedicoResponse obtenerMedicoActivo(Long id){
        log.info("Buscando medico activo con id {} en el servicio remoto ", id);

        return medicoClient.obtenerMedicoActivoPorId(id);
    }

    private MedicoResponse obtenerMedicoSinEstado(Long id){
        log.info("Buscando medico sin estado con id {} en el servicio remoto ", id);

        return medicoClient.obtenerMedicoSinEstado(id);
    }

    private static final List<EstadoCita> ESTADO_ACTIVOS =
            List.of(
                    EstadoCita.PENDIENTE,
                    EstadoCita.CONFIRMADA,
                    EstadoCita.EN_CURSO
            );

    private PacienteResponse validarPacienteDisponible(Long idPaciente){

        PacienteResponse paciente = pacienteClient.obtenerPacienteActivoPorId(idPaciente);

        boolean tieneCitaActiva = citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
                idPaciente,
                EstadoRegistro.ACTIVO,
                ESTADO_ACTIVOS
        );

        if(tieneCitaActiva)
            throw new EntidadRelacionadaException("El paciente ya tiene una cita pendiente, confirmada o en curso");


        return paciente;
    }

    private MedicoResponse validarMedicoDisponible(Long idMedico){

        MedicoResponse medico = medicoClient.obtenerMedicoActivoPorId(idMedico);

        Long codigoDisponible = DisponibilidadMedico.DISPONIBLE.getCodigo();

        if (!codigoDisponible.equals(medico.idDisponibilidad()))
            throw new EntidadRelacionadaException("El medico ya tiene una cita activa");

        return medico;
    }

    private CitaResponse crearRespuestaHistorica(Cita cita){
        PacienteResponse paciente = pacienteClient.obtenerPacienteSinValidarEstado(cita.getIdPaciente());

        MedicoResponse medico = medicoClient.obtenerMedicoSinEstado(cita.getIdMedico());

        return citaMapper.entidadAResponse(
                cita,
                paciente,
                medico
        );
    }

    private DisponibilidadMedico obtenerDisponibilidadMedico(EstadoCita estadoCita) {
        return switch (estadoCita) {
            case PENDIENTE, CONFIRMADA ->
                    DisponibilidadMedico.NO_DISPONIBLE;

            case EN_CURSO ->
                    DisponibilidadMedico.EN_CONSULTA;

            case FINALIZADA, CANCELADA ->
                    DisponibilidadMedico.DISPONIBLE;
        };
    }

    private PacienteResponse validarPacienteParaActualizacion(Long idPaciente, Long idCita){

        PacienteResponse paciente = pacienteClient.obtenerPacienteActivoPorId(idPaciente);

        boolean tieneOtraCitaActiva = citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaInAndIdNot(
                idPaciente,
                EstadoRegistro.ACTIVO,
                ESTADO_ACTIVOS,
                idCita
        );

        if(tieneOtraCitaActiva)
            throw new EntidadRelacionadaException("El paciente ya tiene una cita activa, confirmada o en curso");

        return paciente;
    }

    private static final List<EstadoCita> ESTADOS_BLOQUEANTES = List.of(
            EstadoCita.CONFIRMADA,
            EstadoCita.EN_CURSO
    );
}
