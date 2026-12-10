package com.practica.svc_catalogo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
public class Libro {
	@Id
	@NotBlank
	private String isbn;
	@NotBlank
	private String titulo;
	@NotBlank
	private String autor;
	private String genero;
	private Integer anioPublicacion;
	private Boolean disponible;
	@Min(0)
	private Integer copiasTotales;
	@Min(0)
	private Integer copiasDisponibles;
}
