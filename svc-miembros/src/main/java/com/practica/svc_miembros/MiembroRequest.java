package com.practica.svc_miembros;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record MiembroRequest(
		@NotBlank String nombre,
		@NotBlank @Email String email,
		@NotNull @Pattern(regexp = "ESTUDIANTE|DOCENTE|EXTERNO") String tipoMiembro) {
}
