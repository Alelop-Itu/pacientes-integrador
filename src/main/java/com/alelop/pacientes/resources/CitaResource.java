package com.alelop.pacientes.resources;

import com.alelop.pacientes.dao.CitaDAO;
import com.alelop.pacientes.model.Cita;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de recurso (Resource) JAX-RS para la entidad Cita.
 * Actúa como controlador REST, manejando las solicitudes HTTP y comunicándose con la capa DAO.
 * La ruta base para este recurso es "/api/citas".
 */
@Path("citas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CitaResource {

    // Se instancia la clase DAO para acceder a las operaciones de base de datos.
    private CitaDAO citaDAO = new CitaDAO();

    /**
     * Endpoint para listar todas las citas.
     * Mapeado a GET /api/citas.
     * @return Respuesta HTTP (200 OK) que contiene la lista de citas en formato JSON.
     */
    @GET
    public Response getAllCitas() {
        // Se llama al método findAll del DAO para obtener todas las citas.
        List<Cita> citas = citaDAO.findAll();
        // Se construye la respuesta con el código 200 y la lista de citas.
        return Response.ok(citas).build();
    }

    /**
     * Endpoint para registrar una nueva cita.
     * Mapeado a POST /api/citas.
     * @param cita El objeto Cita enviado en el cuerpo de la solicitud (JSON).
     * @return Respuesta HTTP (201 Created) con la cita registrada o (400 Bad Request) si hay un error.
     */
    @POST
    public Response createCita(Cita cita) {
        // Se realiza una validación mínima de los campos obligatorios.
        if (cita.getIdCliente() == null || cita.getFechaHora() == null) {
            // Se retorna un código 400 si faltan datos esenciales.
            return Response.status(Response.Status.BAD_REQUEST).entity("ID de Cliente y Fecha/Hora son obligatorios.").build();
        }
        try {
            // Se llama al método save del DAO para persistir la cita.
            Cita nuevaCita = citaDAO.save(cita);
            // Se retorna un código 201 (Created) con el objeto de cita recién creado.
            return Response.status(Response.Status.CREATED).entity(nuevaCita).build();
        } catch (RuntimeException e) {
            // Se captura cualquier excepción de la capa DAO (ej. error de clave foránea)
            // y se retorna un código 400.
            return Response.status(Response.Status.BAD_REQUEST).entity("Error al registrar la cita: " + e.getMessage()).build();
        }
    }

    // ... (Se agregarían métodos PUT, GET/{id} aquí)
}