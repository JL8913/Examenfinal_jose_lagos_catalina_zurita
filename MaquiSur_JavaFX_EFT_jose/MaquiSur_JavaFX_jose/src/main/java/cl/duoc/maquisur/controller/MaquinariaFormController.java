package cl.duoc.maquisur.controller;

import cl.duoc.maquisur.exception.ValidacionException;
import cl.duoc.maquisur.model.*;
import cl.duoc.maquisur.repository.MaquiSurRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class MaquinariaFormController {
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo, txtModelo, txtHorasUso, txtPotenciaHp;
    @FXML private ComboBox<EstadoMaquina> cmbEstado;
    @FXML private ComboBox<Cliente> cmbCliente;

    @FXML private VBox boxCargador, boxExcavadora, boxCamion;
    @FXML private TextField txtCapacidadBalde, txtPesoOperativo, txtCapacidadCarga, txtCantidadEjes;
    @FXML private ComboBox<String> cmbTipoNeumatico, cmbTipoTrenRodaje;
    @FXML private CheckBox chkCertExcavadora, chkCertCamion;
    @FXML private Label lblError;

    private MaquiSurRepository repository;
    private Maquinaria editar;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Cargador Frontal", "Excavadora", "Camión Tolva"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoMaquina.values()));
        cmbTipoNeumatico.setItems(FXCollections.observableArrayList("Industrial", "Minero"));
        cmbTipoTrenRodaje.setItems(FXCollections.observableArrayList("Orugas", "Ruedas"));
        cmbTipo.valueProperty().addListener((o, a, b) -> mostrarPanel(b));
        cmbTipo.getSelectionModel().selectFirst();
        cmbEstado.setValue(EstadoMaquina.DISPONIBLE);
    }

    public void setRepository(MaquiSurRepository repo) {
        this.repository = repo;
        try {
            cmbCliente.getItems().clear();
            cmbCliente.getItems().add(null);
            cmbCliente.getItems().addAll(repo.listarClientes());
        } catch (SQLException | ValidacionException e) {
            lblError.setText("Error al cargar clientes: " + e.getMessage());
        }
    }

    public void setMaquinaria(Maquinaria m) {
        this.editar = m;
        if (m == null) return;
        txtCodigo.setText(m.getCodigo());
        txtCodigo.setDisable(true);
        txtModelo.setText(m.getModelo());
        txtHorasUso.setText(String.valueOf(m.getHorasUso()));
        txtPotenciaHp.setText(String.valueOf(m.getPotenciaHp()));
        cmbEstado.setValue(m.getEstado());
        if (m.getCliente() != null) {
            cmbCliente.getItems().stream()
                    .filter(c -> c != null && c.getRut().equals(m.getCliente().getRut()))
                    .findFirst().ifPresent(cmbCliente::setValue);
        }
        if (m instanceof CargadorFrontal cf) {
            cmbTipo.setValue("Cargador Frontal");
            txtCapacidadBalde.setText(String.valueOf(cf.getCapacidadBalde()));
            cmbTipoNeumatico.setValue(cf.getTipoNeumatico());
        } else if (m instanceof Excavadora ex) {
            cmbTipo.setValue("Excavadora");
            txtPesoOperativo.setText(String.valueOf(ex.getPesoOperativo()));
            cmbTipoTrenRodaje.setValue(ex.getTipoTrenRodaje());
            chkCertExcavadora.setSelected(ex.tieneCertificacionVigente());
        } else if (m instanceof CamionTolva ct) {
            cmbTipo.setValue("Camión Tolva");
            txtCapacidadCarga.setText(String.valueOf(ct.getCapacidadCarga()));
            txtCantidadEjes.setText(String.valueOf(ct.getCantidadEjes()));
            chkCertCamion.setSelected(ct.tieneCertificacionVigente());
        }
        cmbTipo.setDisable(true);
    }

    private void mostrarPanel(String tipo) {
        boolean c = "Cargador Frontal".equals(tipo);
        boolean e = "Excavadora".equals(tipo);
        boolean t = "Camión Tolva".equals(tipo);
        boxCargador.setVisible(c); boxCargador.setManaged(c);
        boxExcavadora.setVisible(e); boxExcavadora.setManaged(e);
        boxCamion.setVisible(t); boxCamion.setManaged(t);
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            String tipo = cmbTipo.getValue();
            double horas = toDouble(txtHorasUso.getText(), "Horas de uso acumuladas");
            int hp = toInt(txtPotenciaHp.getText(), "Potencia en HP");
            Maquinaria nueva = switch (tipo) {
                case "Cargador Frontal" -> new CargadorFrontal(
                        txtCodigo.getText(), txtModelo.getText(), horas, hp, cmbEstado.getValue(), cmbCliente.getValue(),
                        toDouble(txtCapacidadBalde.getText(), "Capacidad del balde"), cmbTipoNeumatico.getValue());
                case "Excavadora" -> new Excavadora(
                        txtCodigo.getText(), txtModelo.getText(), horas, hp, cmbEstado.getValue(), cmbCliente.getValue(),
                        toDouble(txtPesoOperativo.getText(), "Peso operativo"), cmbTipoTrenRodaje.getValue(), chkCertExcavadora.isSelected());
                default -> new CamionTolva(
                        txtCodigo.getText(), txtModelo.getText(), horas, hp, cmbEstado.getValue(), cmbCliente.getValue(),
                        toDouble(txtCapacidadCarga.getText(), "Capacidad de carga"),
                        toInt(txtCantidadEjes.getText(), "Cantidad de ejes"), chkCertCamion.isSelected());
            };
            if (editar == null) repository.registrarMaquinaria(nueva);
            else repository.actualizarMaquinaria(nueva);
            guardado = true;
            cerrar();
        } catch (ValidacionException | SQLException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    @FXML private void onCancelar() { cerrar(); }
    public boolean isGuardado() { return guardado; }
    private void cerrar() { ((Stage) txtCodigo.getScene().getWindow()).close(); }

    private double toDouble(String s, String campo) throws ValidacionException {
        if (s == null || s.trim().isEmpty()) throw new ValidacionException("El campo " + campo + " es obligatorio y no puede quedar vacío.");
        try { return Double.parseDouble(s.trim().replace(",", ".")); }
        catch (NumberFormatException e) { throw new ValidacionException("El campo " + campo + " debe ser numérico."); }
    }

    private int toInt(String s, String campo) throws ValidacionException {
        if (s == null || s.trim().isEmpty()) throw new ValidacionException("El campo " + campo + " es obligatorio y no puede quedar vacío.");
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { throw new ValidacionException("El campo " + campo + " debe ser un número entero."); }
    }
}
