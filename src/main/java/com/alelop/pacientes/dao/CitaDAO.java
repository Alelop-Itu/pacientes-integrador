package com.alelop.pacientes.dao;

import com.alelop.pacientes.model.Cita;
import java.sql.*;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {
    // CADENA DE CONEXIÓN CORREGIDA: Se añade '&allowPublicKeyRetrieval=true'
    private static final String JDBC_URL = "jdbc:mysql://db-mysql:3306/optica?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "password";

    // Asumiendo que el bloque static y getConnection() están definidos en la versión completa de la clase
    // (Similares a PacienteDAO para obtener la conexión).

    private Cita mapResultSetToCita(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setIdCita(rs.getLong("id_cita"));
        c.setIdCliente(rs.getLong("id_cliente"));
        c.setIdOptometrista(rs.getLong("id_optometrista"));

        Timestamp fechaHora = rs.getTimestamp("fecha_hora");
        if (fechaHora != null) {
            c.setFechaHora(fechaHora.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }

        c.setMotivo(rs.getString("motivo"));
        c.setIdEstado(rs.getLong("id_estado"));

        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        if (fechaCreacion != null) {
            c.setFechaCreacion(fechaCreacion.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        return c;
    }

    // LISTAR TODOS
    public List<Cita> findAll() {
        List<Cita> citas = new ArrayList<>();
        final String SQL = "SELECT * FROM citas";
        // Asumiendo que getConnection() o la conexión directa está implementada
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {
            while (rs.next()) {
                citas.add(mapResultSetToCita(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return citas;
    }

    // CREAR NUEVO
    public Cita save(Cita c) {
        String SQL = "INSERT INTO citas (id_cliente, id_optometrista, fecha_hora, motivo, id_estado) VALUES (?, ?, ?, ?, ?)";
        // Asumiendo que getConnection() o la conexión directa está implementada
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(SQL, new String[]{"id_cita"})) {

            ps.setLong(1, c.getIdCliente());
            // Asigna un valor nulo si no se proporciona Optometrista
            if (c.getIdOptometrista() == null || c.getIdOptometrista() == 0) {
                ps.setNull(2, java.sql.Types.BIGINT);
            } else {
                ps.setLong(2, c.getIdOptometrista());
            }

            // Asignación de la hora de la cita (Timestamp)
            ps.setTimestamp(3, Timestamp.valueOf(c.getFechaHora()));
            ps.setString(4, c.getMotivo());
            ps.setLong(5, c.getIdEstado() != null ? c.getIdEstado() : 1L); // Estado 1 = PROGRAMADA

            if (ps.executeUpdate() == 0) throw new SQLException("La creación de la cita falló.");

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    c.setIdCita(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error al registrar la cita. Verifique IDs de Cliente/Optometrista/Estado: " + e.getMessage());
        }
        return c;
    }
}