package com.practica.svc_prestamos;

import jakarta.validation.constraints.NotBlank;

public record PrestamoRequest(@NotBlank String isbn, @NotBlank String miembroId) {
}
