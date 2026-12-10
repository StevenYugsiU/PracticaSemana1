package com.practica.svc_miembros;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Miembro {
	@Id
	private String id;
	private String nombre;
	private String email;
	private String tipoMiembro;
	private String fechaRegistro;
	private Integer prestamosActivos;
}
