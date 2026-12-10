package com.practica.svc_prestamos;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Prestamo {
	@Id
	private String id;
	private String isbn;
	private String miembroId;
	private String fechaPrestamo;
	private String fechaDevolucionEstimada;
	private String fechaDevolucionReal;
	private String estado;
}
