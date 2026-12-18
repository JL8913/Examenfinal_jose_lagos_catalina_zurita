package cl.duoc.maquisur.dao;

import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    void insertar(Cliente cliente) throws SQLException;
    void actualizar(Cliente cliente) throws SQLException;
    void eliminar(String rut) throws SQLException;
    Optional<Cliente> buscarPorRut(String rut) throws SQLException, ValidacionException;
    List<Cliente> listarTodos() throws SQLException, ValidacionException;
}
