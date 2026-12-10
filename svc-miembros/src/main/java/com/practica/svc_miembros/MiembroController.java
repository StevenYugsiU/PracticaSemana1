package com.practica.svc_miembros;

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
@RequestMapping("/miembros")
public class MiembroController {

	private static final Duration TTL = Duration.ofSeconds(120);
	private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

	private final MiembroRepository miembros;
	private final CacheService cache;

	public MiembroController(MiembroRepository miembros, CacheService cache) {
		this.miembros = miembros;
		this.cache = cache;
	}

	@GetMapping("/{id}")
	public Map<String, Object> obtener(@PathVariable String id) {
		return cache.obtener("miembro:" + id, TTL, Miembro.class, () -> miembros.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Miembro no encontrado")));
	}

	// synchronized: evita que dos registros simultaneos reciban el mismo id
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public synchronized Miembro crear(@Valid @RequestBody MiembroRequest datos) {
		Miembro m = new Miembro();
		m.setId(String.format("M%03d", miembros.count() + 1));
		m.setNombre(datos.nombre());
		m.setEmail(datos.email());
		m.setTipoMiembro(datos.tipoMiembro());
		m.setFechaRegistro(LocalDate.now().format(FECHA));
		m.setPrestamosActivos(0);
		return miembros.save(m);
	}

	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("servicio", "svc-miembros", "estado", "UP");
	}
}
