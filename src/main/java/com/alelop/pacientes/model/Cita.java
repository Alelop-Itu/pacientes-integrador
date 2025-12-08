package com.alelop.pacientes.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de modelo (POJO) que representa la entidad Cita.
 * Contiene los atributos que mapean las columnas de la tabla 'citas' en la base de datos.
 * Implementa Serializable para permitir su transferencia entre capas y servicios.
 */
public class Cita implements Serializable {

    // Atributos de la entidad Cita.
    private Long idCita; // Clave primaria
    private Long idCliente; // Clave foránea a la tabla clientes
    private Long idOptometrista; // Clave foránea a la tabla optometristas (puede ser nula)

    private LocalDateTime fechaHora; // Fecha y hora programada para la cita
    private String motivo; // Breve descripción del motivo de la consulta
    private Long idEstado; // Clave foránea al catálogo de estados de cita
    private LocalDateTime fechaCreacion; // Fecha en que se registró la cita en el sistema

    /**
     * Constructor por defecto.
     */
    public Cita() {}

    // --- Getters y Setters ---

    // Métodos de acceso para la clave primaria de la cita.
    public Long getIdCita() { return idCita; }
    public void setIdCita(Long idCita) { this.idCita = idCita; }

    // Métodos de acceso para la clave foránea del cliente.
    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }

    // Métodos de acceso para la clave foránea del optometrista.
    public Long getIdOptometrista() { return idOptometrista; }
    public void setIdOptometrista(Long idOptometrista) { this.idOptometrista = idOptometrista; }

    // Métodos de acceso para la fecha y hora de la cita.
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    // Métodos de acceso para el motivo de la cita.
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    // Métodos de acceso para el estado de la cita.
    public Long getIdEstado() { return idEstado; }
    public void setIdEstado(Long idEstado) { this.idEstado = idEstado; }

    // Métodos de acceso para la fecha de creación del registro.
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}