package cl.duoc.maquisur.controller;

import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.Cliente;
import cl.duoc.maquisur.repository.MaquiSurRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class ClienteController {
    @FXML private TextField txtRut, txtNombre, txtTelefono;
    @FXML private Label lblError;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut, colNombre, colTelefono;

    private MaquiSurRepository repository;
    private final ObservableList<Cliente> lista = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreRazonSocial()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));
        tblClientes.setItems(lista);
        tblClientes.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> {
            if (s != null) {
                txtRut.setText(s.getRut());
                txtNombre.setText(s.getNombreRazonSocial());
                txtTelefono.setText(s.getTelefono());
            }
        });
    }

    public void setRepository(MaquiSurRepository repo) {
        this.repository = repo;
        cargar();
    }

    private void cargar() {
        try { lista.setAll(repository.listarClientes()); }
        catch (SQLException | ValidacionException e) { lblError.setText(e.getMessage()); }
    }

    @FXML private void onAgregar() {
        lblError.setText("");
        try {
            repository.registrarCliente(new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText()));
            limpiar(); cargar();
        } catch (ValidacionException | SQLException e) { lblError.setText(e.getMessage()); }
    }

    @FXML private void onActualizar() {
        lblError.setText("");
        try {
            repository.actualizarCliente(new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText()));
            limpiar(); cargar();
        } catch (ValidacionException | SQLException e) { lblError.setText(e.getMessage()); }
    }

    @FXML private void onEliminar() {
        lblError.setText("");
        Cliente s = tblClientes.getSelectionModel().getSelectedItem();
        if (s == null) { lblError.setText("Selecciona un cliente."); return; }
        try { repository.eliminarCliente(s.getRut()); limpiar(); cargar(); }
        catch (SQLException e) { lblError.setText("No se puede eliminar (puede tener máquinas asociadas): " + e.getMessage()); }
    }

    @FXML private void limpiar() {
        txtRut.clear(); txtNombre.clear(); txtTelefono.clear();
        tblClientes.getSelectionModel().clearSelection();
    }
}
