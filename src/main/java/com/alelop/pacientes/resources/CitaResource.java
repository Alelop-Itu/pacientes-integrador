package com.alelop.pacientes.resources;

import com.alelop.pacientes.dao.CitaDAO;
import com.alelop.pacientes.model.Cita;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("citas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CitaResource {

    private CitaDAO citaDAO = new CitaDAO();

    // GET /api/citas - Listar todas las citas
    @GET
    public Response getAllCitas() {
        List<Cita> citas = citaDAO.findAll();
        return Response.ok(citas).build();
    }

    // POST /api/citas - Registrar una nueva cita
    @POST
    public Response createCita(Cita cita) {
        // Validación mínima
        if (cita.getIdCliente() == null || cita.getFechaHora() == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("ID de Cliente y Fecha/Hora son obligatorios.").build();
        }
        try {
            Cita nuevaCita = citaDAO.save(cita);
            return Response.status(Response.Status.CREATED).entity(nuevaCita).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Error al registrar la cita: " + e.getMessage()).build();
        }
    }

    // ... (Se agregarían métodos PUT, GET/{id} aquí)
}
