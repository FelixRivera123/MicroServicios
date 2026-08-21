package com.felix.citas.repository;

import com.felix.citas.entity.Cita;
import com.felix.citas.enums.EstadoCita;
import com.felix.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Cita> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);

    boolean existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(Long idPaciente, EstadoRegistro estadoRegistro, List<EstadoCita> estados);

    boolean existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(Long idMedico,  EstadoRegistro estadoRegistro, List<EstadoCita> estados);

    boolean existsByIdPacienteAndEstadoRegistroAndEstadoCitaInAndIdNot(
            Long idPaciente,
            EstadoRegistro estadoRegistro,
            List<EstadoCita> estados,
            Long idCita);

}
