package cl.duoc.riffestudio.controller;

import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.exception.ValidacionException;
import cl.duoc.riffestudio.model.ClienteProductor;
import cl.duoc.riffestudio.model.EstadoSesion;
import cl.duoc.riffestudio.model.FormatoEntrega;
import cl.duoc.riffestudio.model.GrabacionPista;
import cl.duoc.riffestudio.model.MezclaMasterizacion;
import cl.duoc.riffestudio.model.PostproduccionAudio;
import cl.duoc.riffestudio.model.SesionEstudio;
import cl.duoc.riffestudio.model.TipoPostproduccion;
import cl.duoc.riffestudio.model.TipoSesion;
import cl.duoc.riffestudio.repository.ClienteProductorRepository;
import cl.duoc.riffestudio.repository.SesionEstudioRepository;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class SesionFormController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<TipoSesion> cmbTipoSesion;
    @FXML private TextField txtTituloProyecto;
    @FXML private TextField txtHorasEstimadas;
    @FXML private TextField txtTarifaBaseHora;
    @FXML private ComboBox<EstadoSesion> cmbEstado;

    @FXML private ComboBox<ClienteProductor> cmbClienteExistente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    @FXML private GridPane panelGrabacion;
    @FXML private TextField txtCantidadCanales;
    @FXML private CheckBox chkBateriaAcustica;

    @FXML private GridPane panelMezcla;
    @FXML private TextField txtCantidadPistas;
    @FXML private ComboBox<FormatoEntrega> cmbFormatoEntrega;

    @FXML private GridPane panelPostproduccion;
    @FXML private TextField txtDuracionMinutos;
    @FXML private ComboBox<TipoPostproduccion> cmbTipoPostproduccion;

    @FXML private Label lblErrorFormulario;
    @FXML private Button btnGuardar;

    private SesionEstudioRepository sesionRepository;
    private ClienteProductorRepository clienteRepository;
    private SesionEstudio sesionEdicion;
    private Runnable onGuardadoExitoso;

    @FXML
    public void initialize() {
        cmbTipoSesion.getItems().setAll(TipoSesion.values());
        cmbEstado.getItems().setAll(EstadoSesion.values());
        cmbFormatoEntrega.getItems().setAll(FormatoEntrega.values());
        cmbTipoPostproduccion.getItems().setAll(TipoPostproduccion.values());

        cmbTipoSesion.valueProperty().addListener((obs, oldVal, nuevoTipo) -> actualizarCamposPorTipo(nuevoTipo));

        cmbClienteExistente.valueProperty().addListener((obs, oldVal, seleccionado) -> {
            if (seleccionado != null) {
                txtRutCliente.setText(seleccionado.getRut());
                txtNombreCliente.setText(seleccionado.getNombreContacto());
                txtTelefonoCliente.setText(seleccionado.getTelefono());
            }
        });

        actualizarCamposPorTipo(null);
    }

    public void configurarFormulario(
            SesionEstudioRepository sesionRepository,
            ClienteProductorRepository clienteRepository,
            SesionEstudio sesionEdicion,
            Runnable onGuardadoExitoso
    ) {
        this.sesionRepository = sesionRepository;
        this.clienteRepository = clienteRepository;
        this.sesionEdicion = sesionEdicion;
        this.onGuardadoExitoso = onGuardadoExitoso;

        cargarClientesEnCombo();

        if (sesionEdicion == null) {
            lblTituloFormulario.setText("Registrar Sesión de Estudio");
            txtCodigo.setDisable(false);
            cmbTipoSesion.setDisable(false);
            cmbEstado.setValue(EstadoSesion.AGENDADA);
            cmbEstado.setDisable(true);
            cmbTipoSesion.setValue(TipoSesion.GRABACION);
        } else {
            lblTituloFormulario.setText("Editar Sesión — " + sesionEdicion.getCodigo());
            txtCodigo.setText(sesionEdicion.getCodigo());
            txtCodigo.setDisable(true);

            cmbTipoSesion.setValue(sesionEdicion.getTipoSesion());
            cmbTipoSesion.setDisable(true);

            txtTituloProyecto.setText(sesionEdicion.getTituloProyecto());
            txtHorasEstimadas.setText(String.valueOf(sesionEdicion.getHorasEstimadas()));
            txtTarifaBaseHora.setText(String.valueOf(sesionEdicion.getTarifaBaseHora()));
            cmbEstado.setValue(sesionEdicion.getEstado());
            cmbEstado.setDisable(false);

            ClienteProductor cliente = sesionEdicion.getClienteProductor();
            txtRutCliente.setText(cliente.getRut());
            txtNombreCliente.setText(cliente.getNombreContacto());
            txtTelefonoCliente.setText(cliente.getTelefono());

            if (sesionEdicion instanceof GrabacionPista g) {
                txtCantidadCanales.setText(String.valueOf(g.getCantidadCanales()));
                chkBateriaAcustica.setSelected(g.isRequiereBateriaAcustica());
            } else if (sesionEdicion instanceof MezclaMasterizacion m) {
                txtCantidadPistas.setText(String.valueOf(m.getCantidadPistas()));
                cmbFormatoEntrega.setValue(m.getFormatoEntrega());
            } else if (sesionEdicion instanceof PostproduccionAudio p) {
                txtDuracionMinutos.setText(String.valueOf(p.getDuracionMinutos()));
                cmbTipoPostproduccion.setValue(p.getTipoProyecto());
            }
            actualizarCamposPorTipo(sesionEdicion.getTipoSesion());
        }
    }

    private void cargarClientesEnCombo() {
        try {
            List<ClienteProductor> clientes = clienteRepository.listarClientes();
            cmbClienteExistente.getItems().setAll(clientes);
        } catch (PersistenciaException e) {
            lblErrorFormulario.setText("Aviso al cargar clientes: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo(TipoSesion tipo) {
        boolean esGrabacion = tipo == TipoSesion.GRABACION;
        boolean esMezcla = tipo == TipoSesion.MEZCLA;
        boolean esPost = tipo == TipoSesion.POSTPRODUCCION;

        panelGrabacion.setDisable(!esGrabacion);
        panelMezcla.setDisable(!esMezcla);
        panelPostproduccion.setDisable(!esPost);
    }

    @FXML
    private void onGuardar() {
        lblErrorFormulario.setText("");
        try {
            String codigo = txtCodigo.getText();
            String titulo = txtTituloProyecto.getText();
            int horas = parsearEntero(txtHorasEstimadas.getText(), "horas estimadas");
            double tarifa = parsearDecimal(txtTarifaBaseHora.getText(), "tarifa base por hora");
            EstadoSesion estado = cmbEstado.getValue();
            TipoSesion tipo = cmbTipoSesion.getValue();

            if (tipo == null) {
                throw new ValidacionException("Debe seleccionar un tipo de sesión.");
            }

            ClienteProductor cliente = new ClienteProductor(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText()
            );
            ClienteProductor clientePersistido = clienteRepository.obtenerOInsertarCliente(cliente);

            SesionEstudio sesionConstruida = construirSesionPorTipo(
                    tipo, codigo, titulo, horas, tarifa, estado, clientePersistido
            );

            if (sesionEdicion == null) {
                sesionRepository.registrarSesion(sesionConstruida);
            } else {
                sesionRepository.actualizarSesion(sesionConstruida);
            }

            if (onGuardadoExitoso != null) {
                onGuardadoExitoso.run();
            }
            cerrarVentana();
        } catch (ValidacionException | PersistenciaException e) {
            lblErrorFormulario.setText(e.getMessage());
        }
    }

    private SesionEstudio construirSesionPorTipo(
            TipoSesion tipo,
            String codigo,
            String titulo,
            int horas,
            double tarifa,
            EstadoSesion estado,
            ClienteProductor cliente
    ) throws ValidacionException {
        return switch (tipo) {
            case GRABACION -> new GrabacionPista(
                    codigo, titulo, horas, tarifa, estado, cliente,
                    parsearEntero(txtCantidadCanales.getText(), "cantidad de canales"),
                    chkBateriaAcustica.isSelected()
            );
            case MEZCLA -> new MezclaMasterizacion(
                    codigo, titulo, horas, tarifa, estado, cliente,
                    parsearEntero(txtCantidadPistas.getText(), "cantidad de pistas"),
                    cmbFormatoEntrega.getValue()
            );
            case POSTPRODUCCION -> new PostproduccionAudio(
                    codigo, titulo, horas, tarifa, estado, cliente,
                    parsearEntero(txtDuracionMinutos.getText(), "duración en minutos"),
                    cmbTipoPostproduccion.getValue()
            );
        };
    }

    private int parsearEntero(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + campo + " debe ser un número entero válido.");
        }
    }

    private double parsearDecimal(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + campo + " debe ser un valor numérico válido.");
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }
}
