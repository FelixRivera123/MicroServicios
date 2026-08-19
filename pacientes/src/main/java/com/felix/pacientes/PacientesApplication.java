package com.felix.pacientes;

import com.felix.commons.dto.paciente.PacienteRequest;
import com.felix.commons.dto.paciente.PacienteResponse;
import com.felix.commons.service.CrudServices;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.felix.pacientes", "com.felix.commons"})
public class PacientesApplication {

	public static void main(String[] args) {
		SpringApplication.run(PacientesApplication.class, args);
	}

    public static interface PacienteService extends CrudServices<PacienteRequest, PacienteResponse> {
        PacienteResponse obtenerSinValidarEstado(Long id);
    }
}
