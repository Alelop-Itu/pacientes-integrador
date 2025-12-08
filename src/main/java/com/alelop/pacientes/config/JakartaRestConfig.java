package com.alelop.pacientes.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de configuración inicial para la aplicación JAX-RS (API REST).
 * Se utiliza para definir la ruta base (contexto) de todos los endpoints REST.
 */
@ApplicationPath("api")
public class JakartaRestConfig extends Application {
    // La anotación @ApplicationPath("api") configura la aplicación para que todos los
    // recursos JAX-RS sean accesibles a través de la ruta base '/api'.
    // Por ejemplo: http://localhost:8080/nombre-del-war/api/...
    // La clase extiende Application para que el servidor de aplicaciones (WildFly) detecte
    // y despliegue correctamente la aplicación REST.
}
