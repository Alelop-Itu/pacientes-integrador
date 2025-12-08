package com.alelop.pacientes.dao;

import com.alelop.pacientes.model.Paciente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de Acceso a Datos (DAO) para la entidad Paciente (Cliente).
 * Esta clase implementa todas las operaciones CRUD (Crear, Leer, Actualizar, Desactivar)
 * necesarias para gestionar los pacientes en la base de datos 'optica'.
 */

@PersistenceContext(unitName = "optica-pu") // <-- Usar el nombre definido en persistence.xml
private EntityManager em;

public class PacienteDAO {

    // Definición de las constantes necesarias para la conexión a la base de datos.
    private static final String JDBC_URL = "jdbc:mysql://db-mysql:3306/optica?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "password";

    /**
     * Bloque estático que asegura que el driver JDBC de MySQL se cargue en memoria.
     * Esto es necesario para que el DriverManager pueda establecer la conexión.
     */
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e) {
            throw new RuntimeException("Error al cargar el driver JDBC.", e);
        }
    }

    /**
     * Establece una nueva conexión a la base de datos usando las credenciales definidas.
     * @return Objeto Connection activo.
     * @throws SQLException Si ocurre un error de conexión a la base de datos.
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    /**
     * Calcula la edad del paciente basándose en su fecha de nacimiento y la fecha actual.
     * @param dob La fecha de nacimiento (LocalDate).
     * @return La edad en años como Integer.
     */
    private Integer calculateAge(LocalDate dob) {
        if (dob == null) return null;
        return Period.between(dob, LocalDate.now()).getYears();
    }

    /**
     * Mapea un registro de ResultSet a un objeto Paciente, incluyendo el cálculo de la edad.
     * @param rs El ResultSet que contiene los datos del paciente.
     * @return Un objeto Paciente con todos los atributos asignados.
     * @throws SQLException Si ocurre un error al acceder a los datos del ResultSet.
     */
    private Paciente mapResultSetToPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        // Asigna todos los atributos de cadena y booleanos.
        p.setId(rs.getLong("id_cliente"));
        p.setCedula(rs.getString("cedula"));
        p.setCorreo(rs.getString("correo"));
        p.setDireccion(rs.getString("direccion"));
        p.setActivo(rs.getBoolean("estado"));
        p.setNombre(rs.getString("nombres"));
        p.setApellidos(rs.getString("apellidos"));
        p.setTelefono(rs.getString("telefono"));

        // Maneja la fecha de nacimiento (LocalDate) y calcula la edad.
        Date dbDate = rs.getDate("fecha_nacimiento");
        if (dbDate != null) {
            LocalDate dob = dbDate.toLocalDate();
            p.setFechaNacimiento(dob);
            p.setEdad(calculateAge(dob));
        } else {
            p.setEdad(null);
            p.setFechaNacimiento(null);
        }
        return p;
    }

    /**
     * Recupera todos los pacientes registrados en la base de datos.
     * @return Una lista de objetos Paciente.
     */
    public List<Paciente> findAll() {
        List<Paciente> pacientes = new ArrayList<>();
        final String SQL = "SELECT * FROM clientes";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {
            // Se itera sobre el conjunto de resultados para mapear cada registro.
            while (rs.next()) {
                pacientes.add(mapResultSetToPaciente(rs));
            }
        } catch (SQLException e) {
            // Se imprime la traza de la excepción en caso de error en la consulta.
            e.printStackTrace();
        }
        return pacientes;
    }

    /**
     * Registra un nuevo paciente en la base de datos.
     * Asigna el ID generado por la base de datos al objeto Paciente.
     * @param p El objeto Paciente a guardar.
     * @return El objeto Paciente actualizado con su ID.
     * @throws RuntimeException Si ocurre un error de duplicidad o cualquier otro error SQL.
     */
    public Paciente save(Paciente p) {
        String SQL = "INSERT INTO clientes (nombres, apellidos, correo, direccion, cedula, telefono, fecha_nacimiento, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL, new String[]{"id_cliente"})) {

            // Se establecen los parámetros del PreparedStatement.
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidos());
            ps.setString(3, p.getCorreo());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getCedula());
            ps.setString(6, p.getTelefono());

            // Se maneja la fecha de nacimiento, permitiendo valores nulos.
            if (p.getFechaNacimiento() != null) {
                ps.setDate(7, Date.valueOf(p.getFechaNacimiento()));
            } else {
                ps.setNull(7, java.sql.Types.DATE);
            }
            // El estado inicial siempre se establece como activo.
            ps.setBoolean(8, true);

            // Se ejecuta la inserción.
            if (ps.executeUpdate() == 0) throw new SQLException("La creación del paciente falló.");

            // Se recupera la clave generada (id_cliente).
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    p.setId(generatedKeys.getLong(1));
                    p.setActivo(true);
                }
            }
        } catch (SQLException e) {
            // Se maneja específicamente el error de duplicidad (cédula/correo).
            if (e.getSQLState().startsWith("23")) {
                throw new RuntimeException("Error de duplicidad (cédula o correo ya existen).", e);
            }
            e.printStackTrace();
            throw new RuntimeException("Error en la DB: " + e.getMessage());
        }
        return p;
    }

    /**
     * Busca y recupera un paciente específico utilizando su ID de cliente.
     * @param id El ID del paciente a buscar.
     * @return El objeto Paciente si es encontrado, o null si no existe.
     */
    public Paciente findById(Long id) {
        final String SQL = "SELECT * FROM clientes WHERE id_cliente = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                // Se retorna el paciente si se encuentra un registro.
                if (rs.next()) {
                    return mapResultSetToPaciente(rs);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /**
     * Actualiza los datos no sensibles (nombre, correo, dirección, teléfono, fecha_nacimiento)
     * de un paciente existente.
     * @param p El objeto Paciente con los nuevos datos.
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean update(Paciente p) {
        final String SQL = "UPDATE clientes SET nombres=?, apellidos=?, correo=?, direccion=?, telefono=?, fecha_nacimiento=? WHERE id_cliente=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidos());
            ps.setString(3, p.getCorreo());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getTelefono());

            // Se maneja la fecha de nacimiento, permitiendo valores nulos.
            if (p.getFechaNacimiento() != null) {
                ps.setDate(6, Date.valueOf(p.getFechaNacimiento()));
            } else {
                ps.setNull(6, java.sql.Types.DATE);
            }

            ps.setLong(7, p.getId());
            // Se retorna verdadero si se actualizó al menos una fila.
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /**
     * Modifica el estado lógico (activo/inactivo) de un paciente.
     * @param id El ID del paciente.
     * @param activo El nuevo estado (true para activo, false para inactivo).
     * @return true si el estado fue actualizado exitosamente, false en caso contrario.
     */
    public boolean updateEstado(Long id, boolean activo) {
        final String SQL = "UPDATE clientes SET estado=? WHERE id_cliente=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setBoolean(1, activo);
            ps.setLong(2, id);
            // Se retorna verdadero si se actualizó al menos una fila.
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}