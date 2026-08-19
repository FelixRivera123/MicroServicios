package com.felix.commons.dto.medico;

import jakarta.validation.constraints.*;

public record MedicoRequest(

        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe tener entre 1 y 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido paterno es requerido")
        @Size (min = 1, max = 50, message = "El apellido Paterno debe tener entre 1  y 50 caracteres")
        String apellidoPaterno,

        @NotBlank(message = "El apellido materno es requerido")
        @Size (min = 1, max = 50, message = "El apellido Materno debe tener entre 1  y 50 caracteres")
        String apellidoMaterno,

        @NotNull(message = "La edad es requerida")
        @Min(value = 18, message = "La edad minima es de 18 años")
        @Max(value = 100, message = "La edad maxima es de 100 años")
        Short edad,

        @NotBlank(message = "El email es requerido")
        @Size(min = 1, max = 100, message = "El email debe tener entre 1y 100 caracteres")
        @Email(message = "El email debe tener un formato valido (ejemplo@dominio.com,)")
        String email,

        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe tener exactamente 10 dígitos")
        String telefono,

        @NotBlank(message = "La cedula es requerida")
        @Size(min = 12, max = 12, message = "La cedula profesional debe contar con 12 caracteres")
        String cedulaProfesional,

        @NotNull(message = "El id de la especialidad es requerida")
        @Positive(message = "El id de la especialidad debe der positivo")
        Long idEspecialidad
) {
}
