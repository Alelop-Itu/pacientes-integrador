package com.alelop.pacientes.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de modelo (POJO) que representa la entidad Paciente (Cliente).
 * Contiene los atributos que mapean las columnas de la tabla 'clientes' en la base de datos,
 * además de campos calculados como la edad.
 * Implementa Serializable para permitir su transferencia entre capas.
 */
public class Paciente implements Serializable {

    // Atributos principales de la entidad Paciente/Cliente.
    private Long id; // Clave primaria
    private String nombres; // Nombres
    private Integer edad; // Campo calculado (no se almacena en DB)
    private String correo; // Correo electrónico
    private String direccion; // Dirección de residencia
    private String cedula; // Número de identificación (cédula)
    private Boolean activo; // Estado lógico (activo/inactivo)

    // CAMPOS ADICIONALES DE LA TABLA CLIENTES
    private String apellidos; // Apellidos
    private String telefono; // Número de teléfono
    private LocalDate fechaNacimiento; // Fecha de nacimiento

    /**
     * Constructor por defecto.
     */
    public Paciente() {
    }

    // --- Getters y Setters ---

    // Métodos de acceso para la clave primaria.
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    // Métodos de acceso para el nombre.
    public String getNombre() { return nombres; }
    public void setNombre(String nombre) { this.nombres = nombre; }

    // Métodos de acceso para los apellidos.
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    // Métodos de acceso para el correo electrónico.
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    // Métodos de acceso para la edad (campo calculado).
    public Integer getEdad() { return edad; }
    public void setEdad(Integer edad) { this.edad = edad; }

    // Métodos de acceso para la dirección.
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    // Métodos de acceso para la cédula.
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }

    // Métodos de acceso para el estado lógico (activo).
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    // Métodos de acceso para el teléfono.
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    // Métodos de acceso para la fecha de nacimiento.
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
}