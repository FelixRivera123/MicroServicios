package com.felix.medicos.controller;

import com.felix.commons.controller.CommonController;
import com.felix.commons.dto.medico.MedicoRequest;
import com.felix.commons.dto.medico.MedicoResponse;
import com.felix.medicos.service.MedicoService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class MedicoController extends CommonController<MedicoRequest, MedicoResponse, MedicoService> {

    public MedicoController(MedicoService service) {
        super(service);
    }

    @GetMapping("/id-medico/{id}")
    public ResponseEntity<MedicoResponse> obtenerMedicoPorIdSinEstado(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id
    ){
        return ResponseEntity.ok(service.obtenerMedicoPorIdSinEstado(id));
    }

    @PutMapping("/{idMedico}/disponibilidad/{idDisponibilidad}")
    public ResponseEntity<Void> actualizarDisponibilidadMedico(
            @PathVariable @Positive(message = "El idMedico debe ser positivo") Long idMedico,
            @PathVariable @Positive(message = "El idDisponibilidad debe ser positivo") Long idDisponibilidad
    ){
        service.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{idMedico}/disponibilidad-interna/{idDisponibilidad}")
    public ResponseEntity<Void> actualizarDisponibilidadInterna(
            @PathVariable("idMedico") @Positive(message = "El idMedico debe ser positivo") Long idMedico,
            @PathVariable("idDisponibilidad") @Positive(message = "El idDisponibilidad debe ser positivo") Long idDisponibilidad){
        service.actualizarDisponibilidadInterna(idMedico, idDisponibilidad);
        return ResponseEntity.noContent().build();
    }

}
