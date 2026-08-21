package com.felix.citas.service;

import com.felix.citas.dto.CitaRequest;
import com.felix.citas.dto.CitaResponse;
import com.felix.commons.service.CrudServices;

public interface CitaService extends CrudServices<CitaRequest, CitaResponse> {

    void actualizarEstadoCita(Long idCita, Long idEstadoCita);

    boolean pacienteTieneCitasBloqueantes(Long idPaciente);

    boolean medicoTieneCitasBloqueantes(Long idMedico);

    boolean medicoTieneCitasActivas(Long idMedico);
}
