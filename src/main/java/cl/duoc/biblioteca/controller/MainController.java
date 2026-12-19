package cl.duoc.biblioteca.controller;

import cl.duoc.biblioteca.dao.PersistenciaException;
import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.model.MaterialBibliografico;
import cl.duoc.biblioteca.model.Revista;
import cl.duoc.biblioteca.repository.MaterialRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controlador principal de la vista del catálogo (main-view.fxml).
 * Gestiona los eventos de la interfaz, las validaciones del formulario,
 * los mensajes al usuario y la comunicación con MaterialRepository.
 */
public class MainController {

    private MaterialRepository repository;
    private ObservableList<MaterialBibliografico> datos = FXCollections.observableArrayList();

    private MaterialBibliografico seleccionado;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltro;

    @FXML private TableView<MaterialBibliografico> tabla;
    @FXML private TableColumn<MaterialBibliografico, String> colCodigo;
    @FXML private TableColumn<MaterialBibliografico, String> colTitulo;
    @FXML private TableColumn<MaterialBibliografico, String> colTipo;
    @FXML private TableColumn<MaterialBibliografico, String> colResultado;
    @FXML private Label lblTotal;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private HBox boxPaginas;
    @FXML private TextField txtPaginas;
    @FXML private HBox boxEdicion;
    @FXML private TextField txtEdicion;

    @FXML private Button btnEliminar;
    @FXML private VBox boxConfirmar;
    @FXML private Label lblConfirmar;
    @FXML private Label lblMensaje;

    public MainController(MaterialRepository repository) {
        this.repository = repository;
    }

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Libro", "Revista"));
        cbFiltro.setItems(FXCollections.observableArrayList("Todos", "Libro", "Revista"));
        cbFiltro.setValue("Todos");

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().obtenerResultado()));
        tabla.setItems(datos);

        // cuando cambia el tipo muestro los campos que corresponden
        cbTipo.valueProperty().addListener((obs, viejo, nuevo) -> mostrarCampos());

        // filtra cada vez que se escribe algo, sin apretar ningun boton
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> filtrar());
        cbFiltro.valueProperty().addListener((obs, viejo, nuevo) -> filtrar());

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, viejo, nuevo) -> {
            if (nuevo != null) {
                cargarFormulario(nuevo);
            }
        });

        limpiar();
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            repository.cargarTodos();
            filtrar();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void filtrar() {
        String texto = txtBuscar.getText();
        String tipo = cbFiltro.getValue();
        if (tipo == null || tipo.equals("Todos")) {
            datos.setAll(repository.buscar(texto));
        } else {
            datos.setAll(repository.buscar(texto, tipo));
        }
        lblTotal.setText("Mostrando " + datos.size() + " | " + repository.resumen());
    }

    @FXML
    private void nuevo() {
        limpiar();
        txtCodigo.requestFocus();
    }

    @FXML
    private void guardar() {
        if (txtCodigo.getText().trim().isEmpty() || txtTitulo.getText().trim().isEmpty()) {
            mostrarError("Debe ingresar el codigo y el titulo");
            return;
        }
        if (cbTipo.getValue() == null) {
            mostrarError("Debe seleccionar el tipo");
            return;
        }

        try {
            MaterialBibliografico material;
            if (cbTipo.getValue().equals("Libro")) {
                int paginas = Integer.parseInt(txtPaginas.getText().trim());
                material = new Libro(txtCodigo.getText(), txtTitulo.getText(), paginas);
            } else {
                int edicion = Integer.parseInt(txtEdicion.getText().trim());
                material = new Revista(txtCodigo.getText(), txtTitulo.getText(), edicion);
            }

            if (seleccionado != null) {
                material.setId(seleccionado.getId());
            }

            repository.guardar(material);
            filtrar();
            limpiar();
            mostrarOk("Material guardado correctamente");

        } catch (NumberFormatException e) {
            mostrarError("Las paginas o la edicion deben ser un numero entero");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        limpiar();
        lblMensaje.setText("");
    }

    @FXML
    private void eliminar() {
        if (seleccionado == null) {
            mostrarError("Seleccione un material de la tabla");
            return;
        }
        lblConfirmar.setText("¿Está seguro que quiere eliminar " + seleccionado.getCodigo() + " - " + seleccionado.getTitulo() + "?");
        boxConfirmar.setVisible(true);
        boxConfirmar.setManaged(true);
    }

    @FXML
    private void confirmarEliminar() {
        try {
            repository.eliminar(seleccionado);
            filtrar();
            limpiar();
            mostrarOk("Material eliminado");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void cancelarEliminar() {
        boxConfirmar.setVisible(false);
        boxConfirmar.setManaged(false);
    }

    private void cargarFormulario(MaterialBibliografico m) {
        seleccionado = m;
        txtCodigo.setText(m.getCodigo());
        txtTitulo.setText(m.getTitulo());
        cbTipo.setValue(m.getTipo());
        txtPaginas.clear();
        txtEdicion.clear();
        if (m instanceof Libro) {
            txtPaginas.setText(String.valueOf(((Libro) m).getPaginas()));
        } else if (m instanceof Revista) {
            txtEdicion.setText(String.valueOf(((Revista) m).getNumeroEdicion()));
        }
        btnEliminar.setDisable(false);
        cancelarEliminar();
    }

    private void mostrarCampos() {
        String tipo = cbTipo.getValue();
        boolean esLibro = "Libro".equals(tipo);
        boolean esRevista = "Revista".equals(tipo);
        boxPaginas.setVisible(esLibro);
        boxPaginas.setManaged(esLibro);
        boxEdicion.setVisible(esRevista);
        boxEdicion.setManaged(esRevista);
    }

    private void limpiar() {
        seleccionado = null;
        txtCodigo.clear();
        txtTitulo.clear();
        cbTipo.setValue(null);
        txtPaginas.clear();
        txtEdicion.clear();
        tabla.getSelectionModel().clearSelection();
        btnEliminar.setDisable(true);
        cancelarEliminar();
        mostrarCampos();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: red;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarOk(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: green;");
        lblMensaje.setText(mensaje);
    }
}
