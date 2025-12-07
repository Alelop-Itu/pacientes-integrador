package com.alelop.pacientes.resources;

import com.alelop.pacientes.model.Paciente;
import com.alelop.pacientes.dao.PacienteDAO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("pacientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PacienteResource {

    private PacienteDAO pacienteDAO = new PacienteDAO();

    // GET /api/pacientes - Listar todos (Requisito 4.2)
    @GET
    public Response getAllPacientes() {
        List<Paciente> pacientes = pacienteDAO.findAll();
        return Response.ok(pacientes).build();
    }

    // GET /api/pacientes/{id} - Obtener por ID
    @GET
    @Path("{id}")
    public Response getPacienteById(@PathParam("id") Long id) {
        Paciente paciente = pacienteDAO.findById(id);
        if (paciente != null) {
            return Response.ok(paciente).build();
        }
        return Response.status(Response.Status.NOT_FOUND).entity("Paciente no encontrado").build();
    }

    // POST /api/pacientes - Crear nuevo (Requisito 4.2)
    @POST
    public Response createPaciente(Paciente paciente) {
        // Validación básica de cédula
        if (paciente.getCedula() == null || paciente.getCedula().length() != 10) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Cédula inválida.").build();
        }
        try {
            Paciente nuevoPaciente = pacienteDAO.save(paciente);
            return Response.status(Response.Status.CREATED).entity(nuevoPaciente).build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("duplicidad")) {
                return Response.status(Response.Status.CONFLICT).entity("Error: Cédula o correo ya registrados. (Requisito 4.5)").build();
            }
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error al crear el paciente: " + e.getMessage()).build();
        }
    }

    // PUT /api/pacientes/{id} - Actualizar (Requisito 4.2)
    @PUT
    @Path("{id}")
    public Response updatePaciente(@PathParam("id") Long id, Paciente paciente) {
        paciente.setId(id);
        if (pacienteDAO.update(paciente)) {
            return Response.ok(pacienteDAO.findById(id)).build();
        }
        return Response.status(Response.Status.NOT_FOUND).entity("Paciente no encontrado para actualizar").build();
    }

    // PUT /api/pacientes/{id}/estado - Activar/Desactivar (Requisito 4.2)
    @PUT
    @Path("{id}/estado")
    public Response updateEstado(@PathParam("id") Long id, @QueryParam("activo") boolean activo) {
        if (pacienteDAO.updateEstado(id, activo)) {
            return Response.ok("Estado actualizado a " + (activo ? "Activo" : "Inactivo")).build();
        }
        return Response.status(Response.Status.NOT_FOUND).entity("Paciente no encontrado para actualizar estado").build();
    }
}

