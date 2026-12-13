package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.*;
import cl.duoc.tecnofix.repository.DispositivoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private CheckBox chkClienteNuevo;
    @FXML private ComboBox<Cliente> cbClientes;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<EstadoOrden> cbEstado;

    // Notebook
    @FXML private TextField txtRam;
    @FXML private ComboBox<String> cbAlmacenamientoNb;

    // Smartphone
    @FXML private TextField txtAlmacenamientoSp;
    @FXML private ComboBox<String> cbSistemaOp;

    @FXML private Label lblErrorForm;

    private DispositivoRepository repository;
    private Dispositivo dispositivoEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Notebook", "Smartphone"));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cbEstado.setValue(EstadoOrden.INGRESADO);
        cbEstado.setDisable(true);

        cbAlmacenamientoNb.setItems(FXCollections.observableArrayList(Notebook.TIPOS_ALMACENAMIENTO));
        cbSistemaOp.setItems(FXCollections.observableArrayList(Smartphone.SISTEMAS_OPERATIVOS));

        cbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));
        chkClienteNuevo.selectedProperty().addListener((obs, oldVal, isNuevo) -> actualizarModoCliente(isNuevo));
        cbClientes.valueProperty().addListener((obs, oldVal, cli) -> {
            if (cli != null && !chkClienteNuevo.isSelected()) {
                txtRutCliente.setText(cli.getRut());
                txtNombreCliente.setText(cli.getNombreCompleto());
                txtTelefonoCliente.setText(cli.getTelefono());
            }
        });

        actualizarCamposPorTipo(null);
        actualizarModoCliente(false);
    }

    public void inicializarDatos(DispositivoRepository repository, Dispositivo dispositivoEdicion) {
        this.repository = repository;
        this.dispositivoEdicion = dispositivoEdicion;

        try {
            cbClientes.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        } catch (PersistenciaException e) {
            lblErrorForm.setText("Error al cargar clientes: " + e.getMessage());
        }

        if (dispositivoEdicion != null) {
            cargarModoEdicion(dispositivoEdicion);
        }
    }

    private void cargarModoEdicion(Dispositivo d) {
        chkClienteNuevo.setSelected(false);
        chkClienteNuevo.setDisable(true);
        cbClientes.setDisable(true);
        cbClientes.setValue(d.getCliente());
        txtRutCliente.setText(d.getCliente().getRut());
        txtRutCliente.setDisable(true);
        txtNombreCliente.setText(d.getCliente().getNombreCompleto());
        txtNombreCliente.setDisable(false);
        txtTelefonoCliente.setText(d.getCliente().getTelefono());
        txtTelefonoCliente.setDisable(false);

        cbTipo.setValue(d.getTipoDispositivo());
        cbTipo.setDisable(true);
        txtCodigo.setText(d.getCodigoOrden());
        txtCodigo.setDisable(true); // RF4: Identificador no editable
        txtMarca.setText(d.getMarca());
        txtModelo.setText(d.getModelo());
        txtAnio.setText(String.valueOf(d.getAnioFabricacion()));
        cbEstado.setValue(d.getEstado());
        cbEstado.setDisable(false);

        if (d instanceof Notebook nb) {
            txtRam.setText(String.valueOf(nb.getMemoriaRamGb()));
            cbAlmacenamientoNb.setValue(nb.getTipoAlmacenamiento());
        } else if (d instanceof Smartphone sp) {
            txtAlmacenamientoSp.setText(String.valueOf(sp.getAlmacenamientoGb()));
            cbSistemaOp.setValue(sp.getSistemaOperativo());
        }
    }

    private void actualizarModoCliente(boolean esNuevo) {
        cbClientes.setDisable(esNuevo);
        txtRutCliente.setDisable(!esNuevo);
        txtNombreCliente.setDisable(!esNuevo);
        txtTelefonoCliente.setDisable(!esNuevo);
        if (esNuevo) {
            cbClientes.getSelectionModel().clearSelection();
            txtRutCliente.clear();
            txtNombreCliente.clear();
            txtTelefonoCliente.clear();
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esNb = "Notebook".equals(tipo);
        boolean esSp = "Smartphone".equals(tipo);

        txtRam.setDisable(!esNb);
        cbAlmacenamientoNb.setDisable(!esNb);

        txtAlmacenamientoSp.setDisable(!esSp);
        cbSistemaOp.setDisable(!esSp);
    }

    @FXML
    private void onGuardar() {
        lblErrorForm.setText("");
        try {
            Cliente cliente;
            boolean esClienteNuevo = chkClienteNuevo.isSelected();
            if (dispositivoEdicion != null || esClienteNuevo) {
                cliente = new Cliente(txtRutCliente.getText(), txtNombreCliente.getText(), txtTelefonoCliente.getText());
            } else {
                cliente = cbClientes.getValue();
                if (cliente == null) {
                    throw new ValidacionException("Seleccione un cliente existente o marque 'Registrar cliente nuevo'.");
                }
            }

            String tipo = cbTipo.getValue();
            if (tipo == null) {
                throw new ValidacionException("Debe seleccionar el tipo de dispositivo.");
            }

            String codigo = txtCodigo.getText();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            int anio = parsearEntero(txtAnio.getText(), "Año de fabricación");
            EstadoOrden estado = cbEstado.getValue();

            Dispositivo dispositivo = switch (tipo) {
                case "Notebook" -> new Notebook(codigo, marca, modelo, anio, estado, cliente,
                        parsearEntero(txtRam.getText(), "Memoria RAM (GB)"),
                        cbAlmacenamientoNb.getValue());
                case "Smartphone" -> new Smartphone(codigo, marca, modelo, anio, estado, cliente,
                        parsearEntero(txtAlmacenamientoSp.getText(), "Almacenamiento (GB)"),
                        cbSistemaOp.getValue());
                default -> throw new ValidacionException("Tipo de dispositivo no válido.");
            };

            if (dispositivoEdicion == null) {
                repository.registrarDispositivo(dispositivo, esClienteNuevo);
            } else {
                repository.actualizarDispositivo(dispositivo);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException | PersistenciaException e) {
            lblErrorForm.setText(e.getMessage());
        }
    }

    private int parsearEntero(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un número entero válido.");
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}
