package cl.duoc.maquisur.dao;

import cl.duoc.maquisur.conexion.ConexionBD;
import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public void insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (rut, nombre_razon_social, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreRazonSocial());
            ps.setString(3, cliente.getTelefono());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se pudo insertar el cliente.");
            }
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre_razon_social = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreRazonSocial());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró el cliente con RUT: " + cliente.getRut());
            }
        }
    }

    @Override
    public void eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM clientes WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró el cliente con RUT: " + rut);
            }
        }
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws SQLException, ValidacionException {
        String sql = "SELECT rut, nombre_razon_social, telefono FROM clientes WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_razon_social"),
                            rs.getString("telefono")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException, ValidacionException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_razon_social, telefono FROM clientes ORDER BY nombre_razon_social";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_razon_social"),
                        rs.getString("telefono")
                ));
            }
        }
        return lista;
    }
}
