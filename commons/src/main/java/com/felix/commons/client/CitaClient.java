package com.felix.commons.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "citas")
public interface CitaClient {

    @GetMapping("/validacion/paciente/{idPaciente}")
    boolean pacienteTieneCitasBloqueantes(
            @PathVariable("idPaciente") Long idPaciente
    );

    @GetMapping("/validacion/medico/{idMedico}")
    boolean medicoTieneCitasBloqueantes(
            @PathVariable("idMedico") Long idMedico
    );

    @GetMapping("/validacion/medico/{idMedico}/activas")
    boolean medicoTieneCitasActivas(
            @PathVariable("idMedico") Long idMedico
    );
}
