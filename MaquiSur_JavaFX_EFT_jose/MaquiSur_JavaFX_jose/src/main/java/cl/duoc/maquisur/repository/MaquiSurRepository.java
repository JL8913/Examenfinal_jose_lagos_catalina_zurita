package cl.duoc.maquisur.repository;

import cl.duoc.maquisur.dao.ClienteDAO;
import cl.duoc.maquisur.dao.MaquinariaDAO;
import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.*;

import java.sql.SQLException;
import java.util.List;

public class MaquiSurRepository {
    private static final int MAX_POR_CLIENTE = 3;
    private static final int MAX_EXCAVADORAS = 4;
    private static final int MAX_CARGADORES = 4;
    private static final int MAX_CAMIONES = 5;

    private final MaquinariaDAO maquinariaDAO;
    private final ClienteDAO clienteDAO;

    public MaquiSurRepository(MaquinariaDAO maquinariaDAO, ClienteDAO clienteDAO) {
        this.maquinariaDAO = maquinariaDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Maquinaria> listarMaquinarias() throws SQLException, ValidacionException {
        return maquinariaDAO.listarTodas();
    }

    public void registrarMaquinaria(Maquinaria nueva) throws SQLException, ValidacionException {
        if (maquinariaDAO.buscarPorCodigo(nueva.getCodigo()).isPresent()) {
            throw new ValidacionException("El código debe respetar el formato MAQ-0000 (ejemplo: MAQ-1024) y no debe existir previamente en el sistema.");
        }
        validarReglasNegocio(nueva, false);
        maquinariaDAO.insertar(nueva);
    }

    public void actualizarMaquinaria(Maquinaria editada) throws SQLException, ValidacionException {
        validarReglasNegocio(editada, true);
        maquinariaDAO.actualizar(editada);
    }

    public void eliminarMaquinaria(String codigo) throws SQLException {
        maquinariaDAO.eliminar(codigo);
    }

    private void validarReglasNegocio(Maquinaria m, boolean esEdicion) throws SQLException, ValidacionException {
        List<Maquinaria> todas = maquinariaDAO.listarTodas();

        // Regla R2
        if (m.getCliente() != null) {
            long delCliente = todas.stream()
                    .filter(x -> !esEdicion || !x.getCodigo().equals(m.getCodigo()))
                    .filter(x -> x.getCliente() != null && x.getCliente().getRut().equalsIgnoreCase(m.getCliente().getRut()))
                    .count();
            if (delCliente >= MAX_POR_CLIENTE) {
                throw new ValidacionException("Regla R2: El cliente " + m.getCliente().getNombreRazonSocial() +
                        " ya tiene el máximo de " + MAX_POR_CLIENTE + " máquinas asociadas.");
            }
        }

        // Regla R3
        if (m.getEstado() != EstadoMaquina.EN_MANTENCION) {
            long activas = todas.stream()
                    .filter(x -> !esEdicion || !x.getCodigo().equals(m.getCodigo()))
                    .filter(x -> x.getEstado() != EstadoMaquina.EN_MANTENCION)
                    .filter(x -> x.getClass().equals(m.getClass()))
                    .count();
            if (m instanceof Excavadora && activas >= MAX_EXCAVADORAS) {
                throw new ValidacionException("Regla R3: Máximo de " + MAX_EXCAVADORAS + " excavadoras activas alcanzado.");
            } else if (m instanceof CargadorFrontal && activas >= MAX_CARGADORES) {
                throw new ValidacionException("Regla R3: Máximo de " + MAX_CARGADORES + " cargadores frontales activos alcanzado.");
            } else if (m instanceof CamionTolva && activas >= MAX_CAMIONES) {
                throw new ValidacionException("Regla R3: Máximo de " + MAX_CAMIONES + " camiones tolva activos alcanzado.");
            }
        }
    }

    public List<Cliente> listarClientes() throws SQLException, ValidacionException {
        return clienteDAO.listarTodos();
    }

    public void registrarCliente(Cliente c) throws SQLException, ValidacionException {
        if (clienteDAO.buscarPorRut(c.getRut()).isPresent()) {
            throw new ValidacionException("El RUT ingresado no tiene un formato válido o ya está registrado.");
        }
        clienteDAO.insertar(c);
    }

    public void actualizarCliente(Cliente c) throws SQLException {
        clienteDAO.actualizar(c);
    }

    public void eliminarCliente(String rut) throws SQLException {
        clienteDAO.eliminar(rut);
    }
}
