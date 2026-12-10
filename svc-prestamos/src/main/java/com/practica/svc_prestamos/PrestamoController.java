package com.practica.svc_prestamos;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/prestamos")
public class PrestamoController {

	private static final Duration TTL = Duration.ofSeconds(60);
	private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);
	private static final int DIAS_PRESTAMO = 14;

	private final PrestamoRepository prestamos;
	private final CacheService cache;

	public PrestamoController(PrestamoRepository prestamos, CacheService cache) {
		this.prestamos = prestamos;
		this.cache = cache;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Prestamo crear(@Valid @RequestBody PrestamoRequest datos) {
		LocalDate hoy = LocalDate.now();
		Prestamo p = new Prestamo();
		p.setId("PRE-" + System.currentTimeMillis());
		p.setIsbn(datos.isbn());
		p.setMiembroId(datos.miembroId());
		p.setFechaPrestamo(hoy.format(FECHA));
		p.setFechaDevolucionEstimada(hoy.plusDays(DIAS_PRESTAMO).format(FECHA));
		p.setEstado("ACTIVO");
		return prestamos.save(p);
	}

	@GetMapping("/{id}")
	public Map<String, Object> obtener(@PathVariable String id) {
		return cache.obtener("prestamo:" + id, TTL, Prestamo.class, () -> actualizarEstado(buscar(id)));
	}

	@PutMapping("/{id}/devolver")
	public Prestamo devolver(@PathVariable String id) {
		Prestamo p = buscar(id);
		if ("DEVUELTO".equals(p.getEstado())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "El prestamo ya fue devuelto");
		}
		p.setFechaDevolucionReal(LocalDate.now().format(FECHA));
		p.setEstado("DEVUELTO");
		prestamos.save(p);
		cache.invalidar("prestamo:" + id);
		return p;
	}

	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("servicio", "svc-prestamos", "estado", "UP");
	}

	private Prestamo buscar(String id) {
		return prestamos.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestamo no encontrado"));
	}

	private Prestamo actualizarEstado(Prestamo p) {
		if ("ACTIVO".equals(p.getEstado())
				&& LocalDate.now().isAfter(LocalDate.parse(p.getFechaDevolucionEstimada(), FECHA))) {
			p.setEstado("ATRASADO");
			prestamos.save(p);
		}
		return p;
	}
}
