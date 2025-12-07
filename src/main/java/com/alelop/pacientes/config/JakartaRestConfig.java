package com.alelop.pacientes.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("api")
public class JakartaRestConfig extends Application {
    // La aplicación JAX-RS se inicia en /api
}