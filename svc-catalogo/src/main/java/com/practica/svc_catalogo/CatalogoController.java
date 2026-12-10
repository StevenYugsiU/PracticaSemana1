package com.practica.svc_catalogo;

import java.time.Duration;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CatalogoController {

	private static final Duration TTL = Duration.ofSeconds(60);

	private final LibroRepository libros;
	private final CacheService cache;

	public CatalogoController(LibroRepository libros, CacheService cache) {
		this.libros = libros;
		this.cache = cache;
	}

	@GetMapping("/libros/{isbn}")
	public Map<String, Object> obtener(@PathVariable String isbn) {
		return cache.obtener("libro:" + isbn, TTL, Libro.class, () -> libros.findById(isbn)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado")));
	}

	@PostMapping("/libros")
	@ResponseStatus(HttpStatus.CREATED)
	public Libro crear(@Valid @RequestBody Libro libro) {
		if (libros.existsById(libro.getIsbn())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN ya existe");
		}
		if (libro.getCopiasTotales() == null) {
			libro.setCopiasTotales(1);
		}
		if (libro.getCopiasDisponibles() == null) {
			libro.setCopiasDisponibles(libro.getCopiasTotales());
		}
		if (libro.getCopiasDisponibles() > libro.getCopiasTotales()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "copiasDisponibles supera copiasTotales");
		}
		libro.setDisponible(libro.getCopiasDisponibles() > 0);
		return libros.save(libro);
	}

	@GetMapping("/catalogo/health")
	public Map<String, String> health() {
		return Map.of("servicio", "svc-catalogo", "estado", "UP");
	}
}
