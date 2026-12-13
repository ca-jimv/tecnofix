package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.App;
import cl.duoc.tecnofix.dao.MySQLDispositivoDAO;
import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.Dispositivo;
import cl.duoc.tecnofix.model.ValidacionException;
import cl.duoc.tecnofix.repository.DispositivoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private final DispositivoRepository repository = new DispositivoRepository(new MySQLDispositivoDAO());

    private final ObservableList<Dispositivo> masterData = FXCollections.observableArrayList();
    private FilteredList<Dispositivo> filteredData;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<Dispositivo> tablaDispositivos;
    @FXML private TableColumn<Dispositivo, String> colCodigo;
    @FXML private TableColumn<Dispositivo, String> colTipo;
    @FXML private TableColumn<Dispositivo, String> colEquipo;
    @FXML private TableColumn<Dispositivo, String> colCliente;
    @FXML private TableColumn<Dispositivo, String> colEstado;
    @FXML private TableColumn<Dispositivo, String> colCosto;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltros();
        recargarDatos();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoDispositivo()));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo() + " (" + c.getValue().getAnioFabricacion() + ")"));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getRut() + " - " + c.getValue().getCliente().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", c.getValue().calcularCostoReparacion())));

        tablaDispositivos.setPlaceholder(new Label("No hay órdenes de servicio registradas."));
    }

    private void configurarFiltros() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Notebook", "Smartphone"));
        cbFiltroTipo.setValue("Todos");

        filteredData = new FilteredList<>(masterData, p -> true);
        tablaDispositivos.setItems(filteredData);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();

        filteredData.setPredicate(d -> {
            boolean coincideTipo = (tipoSeleccionado == null || "Todos".equals(tipoSeleccionado))
                    || d.getTipoDispositivo().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || d.getCodigoOrden().toLowerCase().contains(texto)
                    || d.getCliente().getRut().toLowerCase().contains(texto)
                    || d.getCliente().getNombreCompleto().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
        actualizarIndicadores();
    }

    public void recargarDatos() {
        try {
            masterData.setAll(repository.listarTodos());
            aplicarFiltro();
        } catch (PersistenciaException e) {
            mostrarError("Error de conexión BD: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int cantidad = filteredData.size();
        double suma = filteredData.stream().mapToDouble(Dispositivo::calcularCostoReparacion).sum();
        lblResumen.setText(String.format(Locale.forLanguageTag("es-CL"),
                "Órdenes visibles: %d  |  Total estimado: $%,.0f", cantidad, suma));
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un dispositivo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onAvanzarEstado() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un dispositivo de la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstado(seleccionado);
            recargarDatos();
            mostrarExito("Orden " + seleccionado.getCodigoOrden() + " actualizada a: " + seleccionado.getEstado().getEtiqueta());
        } catch (PersistenciaException | ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un dispositivo de la tabla para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("Eliminar orden " + seleccionado.getCodigoOrden());
        confirm.setContentText("¿Está seguro de eliminar el equipo " + seleccionado.getMarca() + " " + seleccionado.getModelo() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                repository.eliminarDispositivo(seleccionado.getCodigoOrden());
                recargarDatos();
                mostrarExito("Orden " + seleccionado.getCodigoOrden() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    private void onVerDetalle() {
        Dispositivo seleccionado = tablaDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un dispositivo para ver su resumen diagnóstico.");
            return;
        }
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Resumen de Orden — DiagnosticoGenerable");
        info.setHeaderText("Orden " + seleccionado.getCodigoOrden());
        info.setContentText(seleccionado.generarResumenOrden());
        info.showAndWait();
    }

    private void abrirFormulario(Dispositivo dispositivoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, dispositivoEditar);

            Stage modal = new Stage();
            modal.setTitle(dispositivoEditar == null ? "Registrar Nuevo Dispositivo" : "Editar Dispositivo " + dispositivoEditar.getCodigoOrden());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                recargarDatos();
                mostrarExito(dispositivoEditar == null ? "Dispositivo registrado correctamente." : "Cambios guardados correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarExito(String msg) {
        lblMensaje.getStyleClass().removeAll("msg-error");
        if (!lblMensaje.getStyleClass().contains("msg-ok")) lblMensaje.getStyleClass().add("msg-ok");
        lblMensaje.setText(msg);
    }

    private void mostrarError(String msg) {
        lblMensaje.getStyleClass().removeAll("msg-ok");
        if (!lblMensaje.getStyleClass().contains("msg-error")) lblMensaje.getStyleClass().add("msg-error");
        lblMensaje.setText(msg);
    }
}
