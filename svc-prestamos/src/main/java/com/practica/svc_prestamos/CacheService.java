package com.practica.svc_prestamos;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import tools.jackson.databind.json.JsonMapper;

@Service
public class CacheService {

	private final StringRedisTemplate redis;
	private final JsonMapper json;

	public CacheService(StringRedisTemplate redis, JsonMapper json) {
		this.redis = redis;
		this.json = json;
	}

	public <T> Map<String, Object> obtener(String clave, Duration ttl, Class<T> tipo, Supplier<T> baseDatos) {
		long inicio = System.nanoTime();
		String fuente = "CACHE Redis";
		T dato;
		String guardado = redis.opsForValue().get(clave);
		if (guardado != null) {
			dato = json.readValue(guardado, tipo);
		} else {
			fuente = "BASE DE DATOS";
			simularLatencia();
			dato = baseDatos.get();
			redis.opsForValue().set(clave, json.writeValueAsString(dato), ttl);
		}
		Map<String, Object> respuesta = new LinkedHashMap<>();
		respuesta.put("fuente", fuente);
		respuesta.put("tiempoMs", (System.nanoTime() - inicio) / 1_000_000);
		respuesta.put("data", dato);
		return respuesta;
	}

	public void invalidar(String clave) {
		redis.delete(clave);
	}

	// Simula una consulta lenta (~80ms) para notar la diferencia con la cache
	private void simularLatencia() {
		try {
			Thread.sleep(80);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
