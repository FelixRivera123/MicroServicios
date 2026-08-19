package com.felix.citas.dto;

import com.felix.commons.dto.medico.DatosMedico;
import com.felix.commons.dto.paciente.DatosPaciente;

import java.time.LocalDateTime;

public record CitaResponse(

        Long id,
        DatosPaciente paciente,
        DatosMedico medico,
        LocalDateTime fechaCita,
        String sintomas,
        String estadoCita
) {
}
