package com.alelop.pacientes.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;

/**
 * Filtro que añade los headers de CORS a todas las respuestas de la API.
 */
@Provider
public class CorsFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {

        // --- 1. Definir el origen permitido ---
        // En desarrollo se usa "*" (cualquier origen).
        // En producción, se debería usar la URL específica del frontend (ej: http://tumiaplicacion.com)
        responseContext.getHeaders().add(
                "Access-Control-Allow-Origin", "*"
        );

        // --- 2. Definir los métodos HTTP permitidos ---
        // Deben incluir OPTIONS (el navegador lo usa para la pre-flight request)
        responseContext.getHeaders().add(
                "Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS"
        );

        // --- 3. Definir los headers permitidos ---
        // Esto permite que el frontend envíe datos en formato JSON
        responseContext.getHeaders().add(
                "Access-Control-Allow-Headers", "Content-Type, Accept, Authorization"
        );

        // --- 4. Configuración adicional para OPTIONS (Pre-flight) ---
        // Indica cuánto tiempo el navegador puede cachear esta respuesta pre-flight (en segundos)
        responseContext.getHeaders().add(
                "Access-Control-Max-Age", "1209600"
        );

        // Si usas credenciales (cookies, auth headers), debes usar "true" y NO "*" en el Origin.
        // responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");
    }
}