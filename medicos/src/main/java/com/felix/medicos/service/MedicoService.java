package com.felix.medicos.service;

import com.felix.commons.dto.medico.MedicoRequest;
import com.felix.commons.dto.medico.MedicoResponse;
import com.felix.commons.service.CrudServices;

public interface MedicoService extends CrudServices <MedicoRequest, MedicoResponse> {

    MedicoResponse obtenerMedicoPorIdSinEstado(Long id);

    void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);

    void actualizarDisponibilidadInterna(Long idMedico, Long idDisponibilidad);
}
