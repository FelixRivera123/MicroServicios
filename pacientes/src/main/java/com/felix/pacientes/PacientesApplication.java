package com.felix.pacientes;

import com.felix.commons.client.CitaClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.felix.pacientes", "com.felix.commons"})
@EnableFeignClients(clients = CitaClient.class)
public class PacientesApplication {

	public static void main(String[] args) {
		SpringApplication.run(PacientesApplication.class, args);
	}
}
