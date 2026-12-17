package cl.duoc.riffestudio.controller;

import cl.duoc.riffestudio.config.ConfiguracionVariantes;
import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.exception.ValidacionException;
import cl.duoc.riffestudio.model.EstadoSesion;
import cl.duoc.riffestudio.model.SesionEstudio;
import cl.duoc.riffestudio.model.TipoSesion;
import cl.duoc.riffestudio.repository.ClienteProductorRepository;
import cl.duoc.riffestudio.repository.SesionEstudioRepository;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {
    private static final String OPCION_TODOS = "Todos";
    private static final NumberFormat CLP_FORMAT = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML private BorderPane rootPane;
    @FXML private TextField txtBuscar;
    @FXML private Label lblFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<SesionFilaVM> tblSesiones;
    @FXML private TableColumn<SesionFilaVM, String> colCodigo;
    @FXML private TableColumn<SesionFilaVM, String> colTitulo;
    @FXML private TableColumn<SesionFilaVM, String> colTipo;
    @FXML private TableColumn<SesionFilaVM, String> colCliente;
    @FXML private TableColumn<SesionFilaVM, String> colEstado;
    @FXML private TableColumn<SesionFilaVM, String> colCosto;
    @FXML private HBox panelIndicadores;
    @FXML private Label lblTotalSesiones;
    @FXML private Label lblSumaCostos;
    @FXML private Label lblMensajeEstado;

    private SesionEstudioRepository sesionRepository;
    private ClienteProductorRepository clienteRepository;
    private ConfiguracionVariantes variantes;

    private final ObservableList<SesionFilaVM> datosObservables = FXCollections.observableArrayList();
    private FilteredList<SesionFilaVM> listaFiltrada;

    public void inicializarDependencias(
            SesionEstudioRepository sesionRepository,
            ClienteProductorRepository clienteRepository,
            ConfiguracionVariantes variantes
    ) {
        this.sesionRepository = sesionRepository;
        this.clienteRepository = clienteRepository;
        this.variantes = (variantes != null) ? variantes : new ConfiguracionVariantes();
        aplicarConfiguracionInterfaz();
        cargarDatosDesdeRepositorio();
    }

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoTexto()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClienteTexto()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstadoTexto()));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCostoTexto()));

        cmbFiltroTipo.getItems().setAll(
                OPCION_TODOS,
                TipoSesion.GRABACION.name(),
                TipoSesion.MEZCLA.name(),
                TipoSesion.POSTPRODUCCION.name()
        );
        cmbFiltroTipo.setValue(OPCION_TODOS);

        listaFiltrada = new FilteredList<>(datosObservables, s -> true);
        tblSesiones.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> actualizarPredicadoFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPredicadoFiltro());

        configurarEstilosFilaPorEstado();
    }

    private void aplicarConfiguracionInterfaz() {
        if (variantes.isInterfazTemaEstudioI1() && !rootPane.getStyleClass().contains("main-studio-tema")) {
            rootPane.getStyleClass().add("main-studio-tema");
        }
        boolean mostrarFiltroTipo = variantes.isInterfazFiltroPorTipoI3();
        lblFiltroTipo.setVisible(mostrarFiltroTipo);
        lblFiltroTipo.setManaged(mostrarFiltroTipo);
        cmbFiltroTipo.setVisible(mostrarFiltroTipo);
        cmbFiltroTipo.setManaged(mostrarFiltroTipo);

        boolean mostrarIndicadores = variantes.isInterfazIndicadoresPermanentesI4();
        panelIndicadores.setVisible(mostrarIndicadores);
        panelIndicadores.setManaged(mostrarIndicadores);
    }

    private void configurarEstilosFilaPorEstado() {
        tblSesiones.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(SesionFilaVM item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(
                        "fila-estado-agendada",
                        "fila-estado-en-proceso",
                        "fila-estado-revision",
                        "fila-estado-entregada"
                );
                if (!empty && item != null && variantes != null && variantes.isInterfazEstiloPorEstadoI2()) {
                    getStyleClass().add(claseCssEstado(item.getEstado()));
                }
            }
        });
    }

    private String claseCssEstado(EstadoSesion estado) {
        return switch (estado) {
            case AGENDADA -> "fila-estado-agendada";
            case EN_PROCESO -> "fila-estado-en-proceso";
            case REVISION -> "fila-estado-revision";
            case ENTREGADA -> "fila-estado-entregada";
        };
    }

    private void actualizarPredicadoFiltro() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = (cmbFiltroTipo.getValue() == null) ? OPCION_TODOS : cmbFiltroTipo.getValue();
        boolean filtroTipoActivo = variantes != null && variantes.isInterfazFiltroPorTipoI3()
                && !OPCION_TODOS.equals(tipoSeleccionado);

        listaFiltrada.setPredicate(fila -> {
            if (filtroTipoActivo && !fila.getTipoSesion().name().equals(tipoSeleccionado)) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            return fila.getCodigo().toLowerCase().contains(texto)
                    || fila.getClienteTexto().toLowerCase().contains(texto)
                    || fila.getRutCliente().toLowerCase().contains(texto)
                    || fila.getTitulo().toLowerCase().contains(texto);
        });
        actualizarIndicadores();
    }

    private void cargarDatosDesdeRepositorio() {
        if (sesionRepository == null) return;
        try {
            List<SesionEstudio> sesiones = sesionRepository.listarSesiones();
            datosObservables.clear();
            for (SesionEstudio s : sesiones) {
                double costoEfectivo = sesionRepository.calcularCostoEfectivo(s, sesiones);
                datosObservables.add(new SesionFilaVM(s, costoEfectivo));
            }
            actualizarPredicadoFiltro();
            actualizarIndicadores();
            lblMensajeEstado.setText("Sesiones cargadas correctamente desde MySQL (" + sesiones.size() + " registros).");
        } catch (PersistenciaException e) {
            datosObservables.clear();
            actualizarIndicadores();
            lblMensajeEstado.setText("Error de persistencia: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int total = listaFiltrada.size();
        double suma = listaFiltrada.stream().mapToDouble(SesionFilaVM::getCostoCalculado).sum();
        lblTotalSesiones.setText("Total sesiones: " + total);
        lblSumaCostos.setText("Suma costos estimados: " + CLP_FORMAT.format(Math.round(suma)));
    }

    @FXML
    private void onNuevaSesion() {
        abrirFormularioSesion(null);
    }

    @FXML
    private void onEditarSesion() {
        SesionFilaVM seleccionada = tblSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensajeEstado.setText("Seleccione una sesión en la tabla para editar.");
            return;
        }
        abrirFormularioSesion(seleccionada.getSesion());
    }

    @FXML
    private void onEliminarSesion() {
        SesionFilaVM seleccionada = tblSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensajeEstado.setText("Seleccione una sesión en la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar sesión " + seleccionada.getCodigo());
        confirmacion.setContentText("¿Está seguro de eliminar el proyecto \"" + seleccionada.getTitulo() + "\"?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                sesionRepository.eliminarSesion(seleccionada.getCodigo());
                cargarDatosDesdeRepositorio();
                lblMensajeEstado.setText("Sesión " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (PersistenciaException | ValidacionException e) {
                lblMensajeEstado.setText(e.getMessage());
            }
        }
    }

    @FXML
    private void onRecargar() {
        cargarDatosDesdeRepositorio();
    }

    private void abrirFormularioSesion(SesionEstudio sesionAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/riffestudio/view/SesionFormView.fxml"));
            Parent root = loader.load();

            SesionFormController formController = loader.getController();
            formController.configurarFormulario(sesionRepository, clienteRepository, sesionAEditar, () -> {
                cargarDatosDesdeRepositorio();
                lblMensajeEstado.setText(sesionAEditar == null
                        ? "Sesión registrada correctamente en MySQL."
                        : "Sesión " + sesionAEditar.getCodigo() + " actualizada correctamente.");
            });

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(rootPane.getScene().getWindow());
            modal.setTitle(sesionAEditar == null ? "Nueva Sesión — Riff & Estudio" : "Editar Sesión — " + sesionAEditar.getCodigo());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/riffestudio/css/form-studio.css").toExternalForm());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();
        } catch (IOException e) {
            lblMensajeEstado.setText("No fue posible abrir el formulario de sesión: " + e.getMessage());
        }
    }
}
