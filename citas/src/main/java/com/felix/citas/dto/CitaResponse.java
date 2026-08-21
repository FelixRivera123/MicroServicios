package com.felix.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.felix.commons.dto.medico.DatosMedico;
import com.felix.commons.dto.paciente.DatosPaciente;

import java.time.LocalDateTime;

public record CitaResponse(

        Long id,
        DatosPaciente paciente,
        DatosMedico medico,
        @JsonFormat(shape = JsonFormat.Shape.STRING,
                    pattern = "dd/MM/yyyy HH:mm")
        LocalDateTime fechaCita,
        String sintomas,
        String estadoCita
) {
}
