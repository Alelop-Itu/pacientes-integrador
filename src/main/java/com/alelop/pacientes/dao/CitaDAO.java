package com.alelop.pacientes.dao;

import com.alelop.pacientes.model.Cita;
import java.sql.*;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * @Autor: Alejandra López
 * @Fecha: Diciembre 08, 2025
 * Clase de Acceso a Datos (DAO) para la entidad Cita.
 * Esta clase maneja las operaciones CRUD básicas con la tabla 'citas' en la base de datos.
 * Se utiliza Jakarta Persistence (JDBC) para interactuar directamente con MySQL.
 */
public class CitaDAO {
    // Definición de las constantes necesarias para la conexión a la base de datos.
    private static final String JDBC_URL = "jdbc:mysql://db-mysql:3306/optica?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "password";

    /**
     * Mapea un registro de ResultSet a un objeto Cita.
     * Convierte los objetos Timestamp de SQL a objetos LocalDateTime de Java.
     * @param rs El ResultSet que contiene los datos de la cita.
     * @return Un objeto Cita con los datos del registro.
     * @throws SQLException Si ocurre un error al acceder a los datos del ResultSet.
     */
    private Cita mapResultSetToCita(ResultSet rs) throws SQLException {
        // Crea una nueva instancia de Cita.
        Cita c = new Cita();
        // Asigna las claves primarias y foráneas de la cita.
        c.setIdCita(rs.getLong("id_cita"));
        c.setIdCliente(rs.getLong("id_cliente"));
        c.setIdOptometrista(rs.getLong("id_optometrista"));

        // Obtiene la fecha y hora de la cita y la convierte a LocalDateTime.
        Timestamp fechaHora = rs.getTimestamp("fecha_hora");
        if (fechaHora != null) {
            c.setFechaHora(fechaHora.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }

        // Asigna el motivo y el estado de la cita.
        c.setMotivo(rs.getString("motivo"));
        c.setIdEstado(rs.getLong("id_estado"));

        // Obtiene la fecha de creación y la convierte a LocalDateTime.
        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        if (fechaCreacion != null) {
            c.setFechaCreacion(fechaCreacion.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        return c;
    }

    /**
     * Recupera todas las citas registradas en la base de datos.
     * @return Una lista de objetos Cita. Retorna una lista vacía si no hay citas.
     */
    public List<Cita> findAll() {
        // Se inicializa una lista para almacenar los resultados.
        List<Cita> citas = new ArrayList<>();
        final String SQL = "SELECT * FROM citas";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {
            // Se itera sobre el conjunto de resultados para mapear cada registro a un objeto Cita.
            while (rs.next()) {
                citas.add(mapResultSetToCita(rs));
            }
        } catch (SQLException e) {
            // Se imprime la traza de la excepción en caso de error en la consulta.
            e.printStackTrace();
        }
        return citas;
    }

    /**
     * Registra una nueva cita en la base de datos.
     * Asigna el ID generado por la base de datos al objeto Cita.
     * @param c El objeto Cita a guardar.
     * @return El objeto Cita actualizado con su ID generado.
     * @throws RuntimeException Si falla la inserción o la obtención de la clave generada.
     */
    public Cita save(Cita c) {
        String SQL = "INSERT INTO citas (id_cliente, id_optometrista, fecha_hora, motivo, id_estado) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(SQL, new String[]{"id_cita"})) {

            // Se establecen los parámetros del PreparedStatement.
            ps.setLong(1, c.getIdCliente());

            // Se maneja el ID de Optometrista permitiendo valores nulos.
            if (c.getIdOptometrista() == null || c.getIdOptometrista() == 0) {
                ps.setNull(2, java.sql.Types.BIGINT);
            } else {
                ps.setLong(2, c.getIdOptometrista());
            }

            // Se convierte y asigna el LocalDateTime de Java a Timestamp de SQL.
            ps.setTimestamp(3, Timestamp.valueOf(c.getFechaHora()));
            ps.setString(4, c.getMotivo());
            // Se asigna el estado predeterminado (1) si no se especifica uno.
            ps.setLong(5, c.getIdEstado() != null ? c.getIdEstado() : 1L);

            // Se ejecuta la inserción.
            if (ps.executeUpdate() == 0) {
                // Se lanza una excepción si la fila no fue afectada.
                throw new SQLException("La creación de la cita falló.");
            }

            // Se recupera la clave generada (id_cita).
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    // Se asigna el ID generado al objeto Cita.
                    c.setIdCita(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException e) {
            // Se imprime la traza de la excepción y se encapsula en una RuntimeException.
            e.printStackTrace();
            throw new RuntimeException("Error al registrar la cita. Verifique IDs de Cliente/Optometrista/Estado: " + e.getMessage());
        }
        return c;
    }
}