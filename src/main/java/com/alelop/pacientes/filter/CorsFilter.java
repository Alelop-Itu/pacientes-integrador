package com.alelop.pacientes.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de filtro JAX-RS que se encarga de añadir las cabeceras necesarias
 * para habilitar el Intercambio de Recursos de Origen Cruzado (CORS) en la API REST.
 * Esto permite que clientes de diferentes dominios (como un frontend de Vue) puedan acceder a los recursos.
 */
@Provider
public class CorsFilter implements ContainerResponseFilter {

    /**
     * Intercepta la respuesta saliente y añade las cabeceras de control de acceso.
     * @param requestContext Contexto de la solicitud.
     * @param responseContext Contexto de la respuesta.
     * @throws IOException Si ocurre un error de I/O.
     */
    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {

        // --- 1. Definir el origen permitido ---
        // Se añade la cabecera Access-Control-Allow-Origin para permitir el acceso desde cualquier dominio
        // durante la fase de desarrollo ("*").
        responseContext.getHeaders().add(
                "Access-Control-Allow-Origin", "*"
        );

        // --- 2. Definir los métodos HTTP permitidos ---
        // Se permite el uso de los métodos estándar (GET, POST, PUT, DELETE) y OPTIONS,
        // el cual es requerido para las solicitudes pre-flight de CORS.
        responseContext.getHeaders().add(
                "Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS"
        );

        // --- 3. Definir los headers permitidos ---
        // Se permite que el cliente incluya cabeceras comunes en la solicitud, como Content-Type (para JSON)
        // y Authorization (para futuras implementaciones de seguridad JWT).
        responseContext.getHeaders().add(
                "Access-Control-Allow-Headers", "Content-Type, Accept, Authorization"
        );

        // --- 4. Configuración adicional para OPTIONS (Pre-flight) ---
        // Se establece la duración máxima (en segundos) durante la cual el navegador
        // puede almacenar en caché la respuesta de la solicitud pre-flight sin enviar otra.
        responseContext.getHeaders().add(
                "Access-Control-Max-Age", "1209600"
        );

        // Se mantiene comentado el control de credenciales, ya que se requiere un origen específico
        // y no el comodín "*" si se habilita.
        // responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");
    }
}