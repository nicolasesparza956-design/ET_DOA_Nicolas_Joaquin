package cl.duoc.ecolat.controller;

import cl.duoc.ecolat.dao.EconomistaJefeDAO;
import cl.duoc.ecolat.dao.EconomistaJefeDAOImpl;
import cl.duoc.ecolat.dao.PersistenciaException;
import cl.duoc.ecolat.dao.ReporteDAO;
import cl.duoc.ecolat.dao.ReporteDAOImpl;
import cl.duoc.ecolat.modelo.CorredorBioceanico;
import cl.duoc.ecolat.modelo.EconomistaJefe;
import cl.duoc.ecolat.modelo.EstadoReporte;
import cl.duoc.ecolat.modelo.ExportacionCommodities;
import cl.duoc.ecolat.modelo.IndicadorInflacionario;
import cl.duoc.ecolat.modelo.RegimenCambiario;
import cl.duoc.ecolat.modelo.ReporteIndicador;
import cl.duoc.ecolat.modelo.VolatilidadPrecio;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class MainController {

    private final ReporteDAO reporteDAO = new ReporteDAOImpl();
    private final EconomistaJefeDAO economistaDAO = new EconomistaJefeDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigoPais;
    @FXML private TextField txtSector;
    @FXML private TextField txtAnioFiscal;
    @FXML private TextField txtVolumen;
    @FXML private TextField txtCodigoBitacora;
    @FXML private ComboBox<EstadoReporte> cbEstado;
    @FXML private ComboBox<EconomistaJefe> cbEconomista;

    
    @FXML private TextField txtTonelaje;
    @FXML private ComboBox<VolatilidadPrecio> cbVolatilidad;

   
    @FXML private TextField txtVariacion;
    @FXML private ComboBox<RegimenCambiario> cbRegimen;

    
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtAduanas;

    
    @FXML private TextField txtDocumentoEconomista;
    @FXML private TextField txtNombreEconomista;
    @FXML private TextField txtTelefonoEconomista;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<ReporteIndicador> tabla;
    @FXML private TableColumn<ReporteIndicador, String> colBitacora;
    @FXML private TableColumn<ReporteIndicador, String> colTipo;
    @FXML private TableColumn<ReporteIndicador, String> colPais;
    @FXML private TableColumn<ReporteIndicador, String> colSector;
    @FXML private TableColumn<ReporteIndicador, Integer> colAnio;
    @FXML private TableColumn<ReporteIndicador, Double> colVolumen;
    @FXML private TableColumn<ReporteIndicador, String> colEstado;
    @FXML private TableColumn<ReporteIndicador, String> colFondo;

    @FXML private Label lblMensaje;

    
    private ReporteIndicador reporteEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                ExportacionCommodities.TIPO, IndicadorInflacionario.TIPO, CorredorBioceanico.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbVolatilidad.setItems(FXCollections.observableArrayList(VolatilidadPrecio.values()));
        cbRegimen.setItems(FXCollections.observableArrayList(RegimenCambiario.values()));

        colBitacora.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoBitacora()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colPais.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoPais()));
        colSector.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSector()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFiscal()));
        colVolumen.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVolumenComercial()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colFondo.setCellValueFactory(c ->
                new SimpleStringProperty(formatearFondo(c.getValue().calcularFondoEstimado())));
        tabla.setPlaceholder(new Label("No hay reportes para mostrar."));

        limpiarFormulario();
        cargarEconomistas();
        cargarTabla();
    }

    

    @FXML
    private void onRegistrar() {
        ReporteIndicador reporte;
        try {
            reporte = crearReporteDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (reporteEnEdicion == null) {
                reporteDAO.insertar(reporte);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(reporte) + " registrado correctamente.");
            } else {
                reporte.setId(reporteEnEdicion.getId());
                reporteDAO.actualizar(reporte);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(reporte) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        ReporteIndicador seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un reporte de la tabla para editar.");
            return;
        }
        reporteEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigoPais.setText(seleccionado.getCodigoPais());
        txtSector.setText(seleccionado.getSector());
        txtAnioFiscal.setText(String.valueOf(seleccionado.getAnioFiscal()));
        txtVolumen.setText(String.valueOf(seleccionado.getVolumenComercial()));
        txtCodigoBitacora.setText(seleccionado.getCodigoBitacora());
        cbEconomista.setValue(seleccionado.getEconomistaJefe());

        List<EstadoReporte> permitidos = new ArrayList<>();
        permitidos.add(seleccionado.getEstado());
        if (seleccionado.getEstado().siguiente() != null) {
            permitidos.add(seleccionado.getEstado().siguiente());
        }
        cbEstado.setItems(FXCollections.observableArrayList(permitidos));
        cbEstado.setValue(seleccionado.getEstado());
        cbEstado.setDisable(false);

        if (seleccionado instanceof ExportacionCommodities commodities) {
            txtTonelaje.setText(String.valueOf(commodities.getTonelaje()));
            cbVolatilidad.setValue(commodities.getVolatilidad());
        } else if (seleccionado instanceof IndicadorInflacionario inflacion) {
            txtVariacion.setText(String.valueOf(inflacion.getVariacionInteranual()));
            cbRegimen.setValue(inflacion.getRegimenCambiario());
        } else if (seleccionado instanceof CorredorBioceanico corredor) {
            txtCapacidad.setText(String.valueOf(corredor.getCapacidadCarga()));
            txtAduanas.setText(String.valueOf(corredor.getAduanasConectadas()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtSector.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        ReporteIndicador seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un reporte de la tabla para eliminar.");
            return;
        }
        try {
            reporteDAO.eliminar(seleccionado.getId());
            if (reporteEnEdicion != null && reporteEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onRegistrarEconomista() {
        EconomistaJefe economista;
        try {
            economista = new EconomistaJefe(txtDocumentoEconomista.getText(),
                    txtNombreEconomista.getText(), txtTelefonoEconomista.getText());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            economistaDAO.insertar(economista);
            cargarEconomistas();
            cbEconomista.setValue(economista);
            txtDocumentoEconomista.clear();
            txtNombreEconomista.clear();
            txtTelefonoEconomista.clear();
            mostrarExito(economista.getNombreCompleto() + " registrado como economista jefe.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    
    
    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(reporteDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    
    private void cargarEconomistas() {
        try {
            cbEconomista.setItems(FXCollections.observableArrayList(economistaDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            cbEconomista.getItems().clear();
            mostrarError("Error al leer los economistas: " + e.getMessage());
        }
    }

    private ReporteIndicador crearReporteDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de reporte.");
        }
        EconomistaJefe economista = cbEconomista.getValue();
        if (economista == null) {
            throw new IllegalArgumentException("Selecciona el economista jefe.");
        }
        String pais = txtCodigoPais.getText();
        String sector = txtSector.getText();
        int anio = leerEntero(txtAnioFiscal.getText(), "El año fiscal debe ser un número entero.");
        double volumen = leerDecimal(txtVolumen.getText(), "El volumen comercial debe ser un número.");
        String bitacora = txtCodigoBitacora.getText();
        EstadoReporte estado = cbEstado.getValue();

        ReporteIndicador reporte;
        if (ExportacionCommodities.TIPO.equals(tipo)) {
            double tonelaje = leerDecimal(txtTonelaje.getText(), "El tonelaje debe ser un número.");
            reporte = new ExportacionCommodities(pais, sector, anio, volumen, bitacora, estado,
                    tonelaje, cbVolatilidad.getValue());
        } else if (IndicadorInflacionario.TIPO.equals(tipo)) {
            double variacion = leerDecimal(txtVariacion.getText(),
                    "La variación interanual debe ser un número.");
            reporte = new IndicadorInflacionario(pais, sector, anio, volumen, bitacora, estado,
                    variacion, cbRegimen.getValue());
        } else {
            double capacidad = leerDecimal(txtCapacidad.getText(),
                    "La capacidad de carga debe ser un número.");
            int aduanas = leerEntero(txtAduanas.getText(),
                    "Las aduanas conectadas deben ser un número entero.");
            reporte = new CorredorBioceanico(pais, sector, anio, volumen, bitacora, estado,
                    capacidad, aduanas);
        }
        reporte.setEconomistaJefe(economista);
        return reporte;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esCommodities = ExportacionCommodities.TIPO.equals(cbTipo.getValue());
        boolean esInflacion = IndicadorInflacionario.TIPO.equals(cbTipo.getValue());
        boolean esCorredor = CorredorBioceanico.TIPO.equals(cbTipo.getValue());
        txtTonelaje.setDisable(!esCommodities);
        cbVolatilidad.setDisable(!esCommodities);
        txtVariacion.setDisable(!esInflacion);
        cbRegimen.setDisable(!esInflacion);
        txtCapacidad.setDisable(!esCorredor);
        txtAduanas.setDisable(!esCorredor);
    }

    private void limpiarFormulario() {
        reporteEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigoPais.clear();
        txtSector.clear();
        txtAnioFiscal.clear();
        txtVolumen.clear();
        txtCodigoBitacora.clear();
        cbEconomista.setValue(null);
        cbEstado.setItems(FXCollections.observableArrayList(EstadoReporte.values()));
        cbEstado.setValue(EstadoReporte.RECOPILADO);
        cbEstado.setDisable(true);
        txtTonelaje.clear();
        cbVolatilidad.setValue(null);
        txtVariacion.clear();
        cbRegimen.setValue(null);
        txtCapacidad.clear();
        txtAduanas.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(ReporteIndicador reporte) {
        return reporte.getCodigoBitacora() + " (" + reporte.getTipo() + ")";
    }

    private String formatearFondo(double fondo) {
        return String.format(LOCALE_CL, "US$ %,.0f", fondo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
