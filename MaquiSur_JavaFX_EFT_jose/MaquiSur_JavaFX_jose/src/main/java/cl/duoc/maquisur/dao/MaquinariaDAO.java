package cl.duoc.maquisur.dao;

import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.Maquinaria;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MaquinariaDAO {
    void insertar(Maquinaria maquinaria) throws SQLException;
    void actualizar(Maquinaria maquinaria) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    Optional<Maquinaria> buscarPorCodigo(String codigo) throws SQLException, ValidacionException;
    List<Maquinaria> listarTodas() throws SQLException, ValidacionException;
}
