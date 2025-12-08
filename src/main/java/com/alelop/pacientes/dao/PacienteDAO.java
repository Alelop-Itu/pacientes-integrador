package com.alelop.pacientes.dao;

import com.alelop.pacientes.model.Paciente;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    // CADENA DE CONEXIÓN CORREGIDA: Se añade '&allowPublicKeyRetrieval=true'
    private static final String JDBC_URL = "jdbc:mysql://db-mysql:3306/optica?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "password";

    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { throw new RuntimeException("Error al cargar el driver JDBC.", e); }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private Integer calculateAge(LocalDate dob) {
        if (dob == null) return null;
        return Period.between(dob, LocalDate.now()).getYears();
    }

    private Paciente mapResultSetToPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setId(rs.getLong("id_cliente"));
        p.setCedula(rs.getString("cedula"));
        p.setCorreo(rs.getString("correo"));
        p.setDireccion(rs.getString("direccion"));
        p.setActivo(rs.getBoolean("estado"));
        p.setNombre(rs.getString("nombres"));
        p.setApellidos(rs.getString("apellidos"));
        p.setTelefono(rs.getString("telefono"));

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

    // LISTAR TODOS
    public List<Paciente> findAll() {
        List<Paciente> pacientes = new ArrayList<>();
        final String SQL = "SELECT * FROM clientes";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {
            while (rs.next()) {
                pacientes.add(mapResultSetToPaciente(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return pacientes;
    }

    // CREAR NUEVO
    public Paciente save(Paciente p) {
        String SQL = "INSERT INTO clientes (nombres, apellidos, correo, direccion, cedula, telefono, fecha_nacimiento, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL, new String[]{"id_cliente"})) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidos());
            ps.setString(3, p.getCorreo());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getCedula());
            ps.setString(6, p.getTelefono());

            if (p.getFechaNacimiento() != null) {
                ps.setDate(7, Date.valueOf(p.getFechaNacimiento()));
            } else {
                ps.setNull(7, java.sql.Types.DATE);
            }
            ps.setBoolean(8, true);

            if (ps.executeUpdate() == 0) throw new SQLException("La creación del paciente falló.");

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    p.setId(generatedKeys.getLong(1));
                    p.setActivo(true);
                }
            }
        } catch (SQLException e) {
            if (e.getSQLState().startsWith("23")) {
                throw new RuntimeException("Error de duplicidad (cédula o correo ya existen).", e);
            }
            e.printStackTrace();
            throw new RuntimeException("Error en la DB: " + e.getMessage());
        }
        return p;
    }

    // BUSCAR POR ID
    public Paciente findById(Long id) {
        final String SQL = "SELECT * FROM clientes WHERE id_cliente = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPaciente(rs);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ACTUALIZAR
    public boolean update(Paciente p) {
        final String SQL = "UPDATE clientes SET nombres=?, apellidos=?, correo=?, direccion=?, telefono=?, fecha_nacimiento=? WHERE id_cliente=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidos());
            ps.setString(3, p.getCorreo());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getTelefono());

            if (p.getFechaNacimiento() != null) {
                ps.setDate(6, Date.valueOf(p.getFechaNacimiento()));
            } else {
                ps.setNull(6, java.sql.Types.DATE);
            }

            ps.setLong(7, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ACTIVAR / DESACTIVAR
    public boolean updateEstado(Long id, boolean activo) {
        final String SQL = "UPDATE clientes SET estado=? WHERE id_cliente=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setBoolean(1, activo);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}