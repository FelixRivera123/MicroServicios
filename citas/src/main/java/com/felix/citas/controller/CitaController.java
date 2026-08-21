package com.felix.citas.controller;

import com.felix.citas.dto.CitaRequest;
import com.felix.citas.dto.CitaResponse;
import com.felix.citas.service.CitaService;
import com.felix.commons.controller.CommonController;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class CitaController extends CommonController<CitaRequest, CitaResponse, CitaService> {
    public CitaController(CitaService service) {
        super(service);
    }

    //Feing No puede ocupar patch tiene que ser un put
    @PatchMapping("/{idCita}/estado/{idEstado}")
    public ResponseEntity<Void> actualizarEstadoCita(
            @PathVariable @Positive(message = "El idCita debe ser positivo") Long idCita,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado){
        service.actualizarEstadoCita(idCita, idEstado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/validacion/paciente/{idPaciente}")
    public ResponseEntity<Boolean> pacienteTieneCitasBloqueantes(
            @PathVariable("idPaciente")
            @Positive(message = "El idPaciente debe ser positivo")
            Long idPaciente){
        return ResponseEntity.ok(service.pacienteTieneCitasBloqueantes(idPaciente));
    }

    @GetMapping("/validacion/medico/{idMedico}")
    public ResponseEntity<Boolean> medicoTieneCitasBloqueantes(
            @PathVariable("idMedico")
            @Positive(message = "El idMedico debe ser positivo")
            Long idMedico){
        return ResponseEntity.ok(service.medicoTieneCitasBloqueantes(idMedico));
    }

    @GetMapping("/validacion/medico/{idMedico}/activas")
    public ResponseEntity<Boolean> medicoTieneCitasActivas(
            @PathVariable("idMedico")
            @Positive(message = "El idMedico debe ser positivo")
            Long idMedico){

        return ResponseEntity.ok(service.medicoTieneCitasActivas(idMedico));
    }



}
