package cl.duoc.maquisur.controller;

import cl.duoc.maquisur.dao.ClienteDAOImpl;
import cl.duoc.maquisur.dao.MaquinariaDAOImpl;
import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.*;
import cl.duoc.maquisur.repository.MaquiSurRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private TableView<Maquinaria> tblMaquinarias;
    @FXML private TableColumn<Maquinaria, String> colCodigo;
    @FXML private TableColumn<Maquinaria, String> colTipo;
    @FXML private TableColumn<Maquinaria, String> colModelo;
    @FXML private TableColumn<Maquinaria, String> colHoras;
    @FXML private TableColumn<Maquinaria, String> colPotencia;
    @FXML private TableColumn<Maquinaria, String> colDetalle;
    @FXML private TableColumn<Maquinaria, String> colCosto;
    @FXML private TableColumn<Maquinaria, String> colEstado;
    @FXML private TableColumn<Maquinaria, String> colCertificacion;
    @FXML private TableColumn<Maquinaria, String> colCliente;

    @FXML private Label lblResumenTotal;
    @FXML private Label lblResumenExcavadoras;
    @FXML private Label lblResumenCargadores;
    @FXML private Label lblResumenCamiones;

    private final MaquiSurRepository repository = new MaquiSurRepository(new MaquinariaDAOImpl(), new ClienteDAOImpl());
    private final ObservableList<Maquinaria> lista = FXCollections.observableArrayList();
    private FilteredList<Maquinaria> filtrada;
    private final NumberFormat monedaCL = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colModelo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModelo()));
        colHoras.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f hrs", d.getValue().getHorasUso())));
        colPotencia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPotenciaHp() + " HP"));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleEspecifico()));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(monedaCL.format(d.getValue().calcularCostoServicio())));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getDescripcion()));
        colCertificacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCertificacionTexto()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClienteNombre()));

        filtrada = new FilteredList<>(lista, p -> true);
        txtBuscar.textProperty().addListener((obs, o, n) -> {
            String f = n == null ? "" : n.trim().toLowerCase();
            filtrada.setPredicate(m -> f.isEmpty()
                    || m.getCodigo().toLowerCase().contains(f)
                    || m.getModelo().toLowerCase().contains(f)
                    || m.getTipo().toLowerCase().contains(f)
                    || m.getEstado().getDescripcion().toLowerCase().contains(f)
                    || m.getClienteNombre().toLowerCase().contains(f));
        });
        tblMaquinarias.setItems(filtrada);
        cargarDatos();
    }

    public void cargarDatos() {
        try {
            lista.setAll(repository.listarMaquinarias());
            long exc = lista.stream().filter(m -> m instanceof Excavadora && m.getEstado() != EstadoMaquina.EN_MANTENCION).count();
            long car = lista.stream().filter(m -> m instanceof CargadorFrontal && m.getEstado() != EstadoMaquina.EN_MANTENCION).count();
            long cam = lista.stream().filter(m -> m instanceof CamionTolva && m.getEstado() != EstadoMaquina.EN_MANTENCION).count();
            lblResumenTotal.setText("Total Flota: " + lista.size());
            lblResumenExcavadoras.setText("Excavadoras: " + exc + "/4");
            lblResumenCargadores.setText("Cargadores: " + car + "/4");
            lblResumenCamiones.setText("Camiones: " + cam + "/5");
        } catch (SQLException e) {
             alerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                     "No se pudo conectar a MySQL. Asegúrate de tener el servicio iniciado y haber ejecutado " +
                             "el script SQL.\n" + e.getMessage());
        } catch (ValidacionException e) {
            alerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        }
    }

    @FXML private void onNuevaMaquinaria() { abrirFormulario(null); }

    @FXML private void onEditarMaquinaria() {
        Maquinaria sel = tblMaquinarias.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.INFORMATION, "Aviso", "Selecciona una maquinaria para editar."); return; }
        abrirFormulario(sel);
    }

    @FXML private void onEliminarMaquinaria() {
        Maquinaria sel = tblMaquinarias.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.INFORMATION, "Aviso", "Selecciona una maquinaria para eliminar."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar " + sel.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            try {
                repository.eliminarMaquinaria(sel.getCodigo());
                cargarDatos();
            } catch (SQLException e) {
                alerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML private void onAprobarCertificacion() {
        Maquinaria sel = tblMaquinarias.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.INFORMATION, "Aviso", "Selecciona una maquinaria."); return; }
        if (sel instanceof Certificable c) {
            c.aprobarCertificacion();
            try {
                repository.actualizarMaquinaria(sel);
                cargarDatos();
                alerta(Alert.AlertType.INFORMATION, "OK", "Certificación aprobada para " + sel.getCodigo());
            } catch (SQLException | ValidacionException e) {
                alerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        } else {
            alerta(Alert.AlertType.INFORMATION, "No aplica", "Solo Excavadoras y Camiones Tolva son certificables.");
        }
    }

    @FXML private void onGestionarClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/maquisur/view/cliente-view.fxml"));
            Parent root = loader.load();
            ClienteController ctrl = loader.getController();
            ctrl.setRepository(repository);
            Stage stage = new Stage();
            stage.setTitle("Gestión de Clientes — MaquiSur");
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root, 680, 480);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/maquisur/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();
            cargarDatos();
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void abrirFormulario(Maquinaria m) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/maquisur/view/maquinaria-form.fxml"));
            Parent root = loader.load();
            MaquinariaFormController ctrl = loader.getController();
            ctrl.setRepository(repository);
            ctrl.setMaquinaria(m);
            Stage stage = new Stage();
            stage.setTitle(m == null ? "Registrar Maquinaria" : "Editar " + m.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root, 520, 560);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/maquisur/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();
            if (ctrl.isGuardado()) cargarDatos();
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void alerta(Alert.AlertType t, String titulo, String msg) {
        Alert a = new Alert(t);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
