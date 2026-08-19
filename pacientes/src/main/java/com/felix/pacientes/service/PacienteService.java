package com.felix.pacientes.service;

import com.felix.commons.dto.paciente.PacienteRequest;
import com.felix.commons.dto.paciente.PacienteResponse;
import com.felix.commons.service.CrudServices;

public interface PacienteService extends CrudServices<PacienteRequest, PacienteResponse> {
    PacienteResponse obtenerSinValidarEstado(Long id);
}
