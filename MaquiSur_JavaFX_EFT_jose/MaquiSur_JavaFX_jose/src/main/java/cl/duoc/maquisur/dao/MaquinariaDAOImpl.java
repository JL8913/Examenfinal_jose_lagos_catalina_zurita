package cl.duoc.maquisur.dao;

import cl.duoc.maquisur.conexion.ConexionBD;
import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaquinariaDAOImpl implements MaquinariaDAO {

    @Override
    public void insertar(Maquinaria m) throws SQLException {
        String sql = "INSERT INTO maquinarias (codigo, tipo, modelo, horas_uso, potencia_hp, estado, cliente_rut, " +
                "capacidad_balde, tipo_neumatico, peso_operativo, tipo_tren_rodaje, capacidad_carga, cantidad_ejes, certificacion_vigente) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, obtenerTipoBD(m));
            ps.setString(3, m.getModelo());
            ps.setDouble(4, m.getHorasUso());
            ps.setInt(5, m.getPotenciaHp());
            ps.setString(6, m.getEstado().name());
            if (m.getCliente() != null) {
                ps.setString(7, m.getCliente().getRut());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            cargarEspecificos(ps, m, 8);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se pudo insertar la maquinaria.");
            }
        }
    }

    @Override
    public void actualizar(Maquinaria m) throws SQLException {
        String sql = "UPDATE maquinarias SET tipo=?, modelo=?, horas_uso=?, potencia_hp=?, estado=?, cliente_rut=?, " +
                "capacidad_balde=?, tipo_neumatico=?, peso_operativo=?, tipo_tren_rodaje=?, " +
                "capacidad_carga=?, cantidad_ejes=?, certificacion_vigente=? WHERE codigo=?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, obtenerTipoBD(m));
            ps.setString(2, m.getModelo());
            ps.setDouble(3, m.getHorasUso());
            ps.setInt(4, m.getPotenciaHp());
            ps.setString(5, m.getEstado().name());
            if (m.getCliente() != null) {
                ps.setString(6, m.getCliente().getRut());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            cargarEspecificos(ps, m, 7);
            ps.setString(14, m.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la maquinaria con código: " + m.getCodigo());
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM maquinarias WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró la maquinaria con código: " + codigo);
            }
        }
    }

    @Override
    public Optional<Maquinaria> buscarPorCodigo(String codigo) throws SQLException, ValidacionException {
        String sql = "SELECT m.*, c.nombre_razon_social, c.telefono FROM maquinarias m " +
                "LEFT JOIN clientes c ON m.cliente_rut = c.rut WHERE m.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Maquinaria> listarTodas() throws SQLException, ValidacionException {
        List<Maquinaria> lista = new ArrayList<>();
        String sql = "SELECT m.*, c.nombre_razon_social, c.telefono FROM maquinarias m " +
                "LEFT JOIN clientes c ON m.cliente_rut = c.rut ORDER BY m.codigo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private void cargarEspecificos(PreparedStatement ps, Maquinaria m, int i) throws SQLException {
        ps.setNull(i, Types.DOUBLE);
        ps.setNull(i + 1, Types.VARCHAR);
        ps.setNull(i + 2, Types.DOUBLE);
        ps.setNull(i + 3, Types.VARCHAR);
        ps.setNull(i + 4, Types.DOUBLE);
        ps.setNull(i + 5, Types.INTEGER);
        ps.setBoolean(i + 6, false);

        if (m instanceof CargadorFrontal cf) {
            ps.setDouble(i, cf.getCapacidadBalde());
            ps.setString(i + 1, cf.getTipoNeumatico());
        } else if (m instanceof Excavadora ex) {
            ps.setDouble(i + 2, ex.getPesoOperativo());
            ps.setString(i + 3, ex.getTipoTrenRodaje());
            ps.setBoolean(i + 6, ex.tieneCertificacionVigente());
        } else if (m instanceof CamionTolva ct) {
            ps.setDouble(i + 4, ct.getCapacidadCarga());
            ps.setInt(i + 5, ct.getCantidadEjes());
            ps.setBoolean(i + 6, ct.tieneCertificacionVigente());
        }
    }

    private String obtenerTipoBD(Maquinaria m) {
        if (m instanceof CargadorFrontal) return "CARGADOR_FRONTAL";
        if (m instanceof Excavadora) return "EXCAVADORA";
        return "CAMION_TOLVA";
    }

    private Maquinaria mapear(ResultSet rs) throws SQLException, ValidacionException {
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String modelo = rs.getString("modelo");
        double horas = rs.getDouble("horas_uso");
        int potencia = rs.getInt("potencia_hp");
        EstadoMaquina estado = EstadoMaquina.fromDescripcion(rs.getString("estado"));

        Cliente cliente = null;
        String rut = rs.getString("cliente_rut");
        if (rut != null) {
            cliente = new Cliente(rut, rs.getString("nombre_razon_social"), rs.getString("telefono"));
        }

        return switch (tipo) {
            case "CARGADOR_FRONTAL" -> new CargadorFrontal(
                    codigo, modelo, horas, potencia, estado, cliente,
                    rs.getDouble("capacidad_balde"), rs.getString("tipo_neumatico")
            );
            case "EXCAVADORA" -> new Excavadora(
                    codigo, modelo, horas, potencia, estado, cliente,
                    rs.getDouble("peso_operativo"), rs.getString("tipo_tren_rodaje"),
                    rs.getBoolean("certificacion_vigente")
            );
            case "CAMION_TOLVA" -> new CamionTolva(
                    codigo, modelo, horas, potencia, estado, cliente,
                    rs.getDouble("capacidad_carga"), rs.getInt("cantidad_ejes"),
                    rs.getBoolean("certificacion_vigente")
            );
            default -> throw new ValidacionException("Tipo desconocido en BD: " + tipo);
        };
    }
}
