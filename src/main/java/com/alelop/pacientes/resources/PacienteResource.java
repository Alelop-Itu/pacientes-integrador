package com.alelop.pacientes.resources;

import com.alelop.pacientes.model.Paciente;
import com.alelop.pacientes.dao.PacienteDAO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de recurso (Resource) JAX-RS para la entidad Paciente (Cliente).
 * Actúa como controlador REST, manejando las solicitudes HTTP para el CRUD de pacientes.
 * La ruta base para este recurso es "/api/pacientes".
 */
@Path("pacientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PacienteResource {

    // Se instancia la clase DAO para acceder a las operaciones de base de datos.
    private PacienteDAO pacienteDAO = new PacienteDAO();

    /**
     * Endpoint para listar todos los pacientes.
     * Mapeado a GET /api/pacientes.
     * @return Respuesta HTTP (200 OK) que contiene la lista de pacientes en formato JSON.
     */
    @GET
    public Response getAllPacientes() {
        // Se llama al método findAll del DAO para obtener la lista de pacientes.
        List<Paciente> pacientes = pacienteDAO.findAll();
        // Se construye la respuesta con el código 200 y la lista de pacientes.
        return Response.ok(pacientes).build();
    }

    /**
     * Endpoint para obtener un paciente por su clave primaria (ID).
     * Mapeado a GET /api/pacientes/{id}.
     * @param id El ID del paciente.
     * @return Respuesta HTTP (200 OK) con el paciente o (404 Not Found) si no existe.
     */
    @GET
    @Path("{id}")
    public Response getPacienteById(@PathParam("id") Long id) {
        // Se busca el paciente por ID.
        Paciente paciente = pacienteDAO.findById(id);
        if (paciente != null) {
            // Se retorna el paciente si es encontrado.
            return Response.ok(paciente).build();
        }
        // Se retorna un código 404 si el paciente no se encuentra.
        return Response.status(Response.Status.NOT_FOUND).entity("Paciente no encontrado").build();
    }

    /**
     * Endpoint para crear un nuevo paciente.
     * Mapeado a POST /api/pacientes.
     * @param paciente El objeto Paciente enviado en el cuerpo de la solicitud (JSON).
     * @return Respuesta HTTP (201 Created) si es exitoso o códigos de error (400, 409, 500).
     */
    @POST
    public Response createPaciente(Paciente paciente) {
        // Se realiza una validación básica de la cédula antes de intentar guardar.
        if (paciente.getCedula() == null || paciente.getCedula().length() != 10) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Cédula inválida.").build();
        }
        try {
            // Se llama al método save del DAO para persistir el paciente.
            Paciente nuevoPaciente = pacienteDAO.save(paciente);
            // Se retorna un código 201 (Created) con el nuevo objeto.
            return Response.status(Response.Status.CREATED).entity(nuevoPaciente).build();
        } catch (RuntimeException e) {
            String errorMessage = e.getMessage(); // Obtiene el mensaje del DAO (duplicidad, etc.)

            if (errorMessage.contains("duplicidad")) {
                // Devolver JSON de error para el 409 Conflict
                String jsonError = "{\"error\": \"Cédula o correo ya registrados. (Requisito 4.5)\"}";
                return Response.status(Response.Status.CONFLICT)
                        .entity(jsonError)
                        .type(MediaType.APPLICATION_JSON) // ¡CRÍTICO! Asegura que sea JSON
                        .build();
            }
            // Devolver JSON de error para el 500 Internal Server Error
            String jsonInternalError = "{\"error\": \"Error interno al crear el paciente: " + errorMessage + "\"}";
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(jsonInternalError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    /**
     * Endpoint para actualizar los datos de un paciente.
     * Mapeado a PUT /api/pacientes/{id}.
     * @param id El ID del paciente a actualizar.
     * @param paciente El objeto Paciente con los datos nuevos.
     * @return Respuesta HTTP (200 OK) con el paciente actualizado o (404 Not Found).
     */
    @PUT
    @Path("{id}")
    public Response updatePaciente(@PathParam("id") Long id, Paciente paciente) {
        // Se asegura que el ID del path se use en el objeto a actualizar.
        paciente.setId(id);
        // Se llama al método update del DAO.
        if (pacienteDAO.update(paciente)) {
            // Se retorna el paciente actualizado si la operación fue exitosa.
            return Response.ok(pacienteDAO.findById(id)).build();
        }
        // Se retorna un código 404 si el ID no corresponde a un paciente existente.
        return Response.status(Response.Status.NOT_FOUND).entity("Paciente no encontrado para actualizar").build();
    }

    /**
     * Endpoint para activar o desactivar el estado lógico de un paciente.
     * Mapeado a PUT /api/pacientes/{id}/estado?activo=true|false.
     * @param id El ID del paciente.
     * @param activo El nuevo estado lógico (true o false).
     * @return Respuesta HTTP (200 OK) con el estado de la operación o (404 Not Found).
     */
    @PUT
    @Path("{id}/estado")
    public Response updateEstado(@PathParam("id") Long id, @QueryParam("activo") boolean activo) {
        // Se llama al método updateEstado del DAO.
        if (pacienteDAO.updateEstado(id, activo)) {
            // Se retorna un código 200 con el mensaje de confirmación.
            return Response.ok("Estado actualizado a " + (activo ? "Activo" : "Inactivo")).build();
        }
        // Se retorna un código 404 si el paciente no existe.
        return Response.status(Response.Status.NOT_FOUND).entity("Paciente no encontrado para actualizar estado").build();
    }
}