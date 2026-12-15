package cl.cineencasa.controlador;

import cl.cineencasa.modelo.Arriendo;
import cl.cineencasa.modelo.Pelicula;
import cl.cineencasa.modelo.PeliculaFisica;
import cl.cineencasa.modelo.PeliculaOnline;
import cl.cineencasa.repository.PeliculaRepository;
import cl.cineencasa.util.DatosException;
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
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.Year;

public class PrincipalController {

    private static final String FISICA = "Física";
    private static final String ONLINE = "Online";

    @FXML private TableView<Pelicula> tablaPeliculas;
    @FXML private TableColumn<Pelicula, String> colCodigo;
    @FXML private TableColumn<Pelicula, String> colTitulo;
    @FXML private TableColumn<Pelicula, String> colTipo;
    @FXML private TableColumn<Pelicula, String> colGenero;
    @FXML private TableColumn<Pelicula, String> colAnio;
    @FXML private TableColumn<Pelicula, String> colPrecio;

    @FXML private TextField txtBuscar;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtGenero;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtStock;
    @FXML private TextField txtHoras;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbFormato;
    @FXML private ComboBox<String> cmbCalidad;
    @FXML private VBox boxFisica;
    @FXML private VBox boxOnline;
    @FXML private Label lblUltimoArriendo;

    private final PeliculaRepository repository = new PeliculaRepository();
    private final ObservableList<Pelicula> datos = FXCollections.observableArrayList();
    private FilteredList<Pelicula> filtradas;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colGenero.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGenero()));
        colAnio.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAnio())));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularPrecioArriendo())));

        cmbTipo.getItems().addAll(FISICA, ONLINE);
        cmbFormato.getItems().addAll(PeliculaFisica.DVD, PeliculaFisica.BLURAY);
        cmbCalidad.getItems().addAll(PeliculaOnline.HD, PeliculaOnline.CUATRO_K);
        cmbFormato.setButtonCell(celdaConTexto("Formato"));
        cmbCalidad.setButtonCell(celdaConTexto("Calidad"));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> mostrarCamposSegunTipo(actual));
        cmbTipo.setValue(FISICA);

        filtradas = new FilteredList<>(datos, p -> true);
        tablaPeliculas.setItems(filtradas);
        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                filtradas.setPredicate(p -> coincide(p, texto)));

        tablaPeliculas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        try {
            recargar();
        } catch (DatosException e) {
            mostrarError(e.getMessage());
        }
    }



    @FXML
    private void onAgregar() {
        try {
            if (txtCodigo.isDisable()) {
                throw new DatosException("Presione Limpiar para agregar una película nueva");
            }
            Pelicula nueva = leerFormulario();
            if (repository.existeCodigo(nueva.getCodigo())) {
                throw new DatosException("El código ya existe");
            }
            repository.agregar(nueva);
            datos.add(nueva);
            limpiar();
            mostrarInfo("Película agregada");
        } catch (DatosException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        try {
            Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                throw new DatosException("Seleccione una película");
            }
            Pelicula editada = leerFormulario();
            repository.actualizar(editada);
            datos.set(datos.indexOf(seleccionada), editada);
            limpiar();
            mostrarInfo("Película actualizada");
        } catch (DatosException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una película");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar \"" + seleccionada.getTitulo() + "\"?", ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            repository.eliminar(seleccionada.getCodigo());
            datos.remove(seleccionada);
            limpiar();
        } catch (DatosException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiar();
    }

    @FXML
    private void onArrendar() {
        Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una película");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/cineencasa/vista/arriendo-view.fxml"));
            Parent raiz = loader.load();
            ArriendoController controlador = loader.getController();
            controlador.setPelicula(seleccionada);

            Stage ventana = new Stage();
            ventana.setTitle("Registrar arriendo");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaPeliculas.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            // La ventana secundaria entrega el arriendo registrado a la principal.
            Arriendo arriendo = controlador.getArriendoRegistrado();
            if (arriendo != null) {
                if (seleccionada instanceof PeliculaFisica fisica) {
                    fisica.setStock(fisica.getStock() - 1);
                }
                lblUltimoArriendo.setText("Último arriendo: " + arriendo.getCliente() + " - "
                        + seleccionada.getTitulo() + " - " + String.format("$%,.0f", arriendo.getTotal()));
                tablaPeliculas.refresh();
            }
            limpiar();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de arriendo");
        }
    }



    private Pelicula leerFormulario() {
        String codigo = txtCodigo.getText().trim();
        String titulo = txtTitulo.getText().trim();
        String genero = txtGenero.getText().trim();
        String anioTxt = txtAnio.getText().trim();
        String precioTxt = txtPrecioBase.getText().trim();
        String tipo = cmbTipo.getValue();

        if (codigo.isEmpty() || titulo.isEmpty() || genero.isEmpty()
                || anioTxt.isEmpty() || precioTxt.isEmpty() || tipo == null) {
            throw new DatosException("Complete todos los campos");
        }

        int anio;
        try {
            anio = Integer.parseInt(anioTxt);
        } catch (NumberFormatException e) {
            throw new DatosException("Año no válido");
        }
        if (anio < 1900 || anio > Year.now().getValue()) {
            throw new DatosException("Año no válido");
        }

        double precio;
        try {
            precio = Double.parseDouble(precioTxt.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new DatosException("Precio no válido");
        }
        if (precio <= 0) {
            throw new DatosException("Precio no válido");
        }

        if (FISICA.equals(tipo)) {
            String stockTxt = txtStock.getText().trim();
            if (cmbFormato.getValue() == null || stockTxt.isEmpty()) {
                throw new DatosException("Complete todos los campos");
            }
            int stock;
            try {
                stock = Integer.parseInt(stockTxt);
            } catch (NumberFormatException e) {
                throw new DatosException("Stock no válido");
            }
            if (stock < 0) {
                throw new DatosException("Stock no válido");
            }
            return new PeliculaFisica(codigo, titulo, genero, anio, precio, cmbFormato.getValue(), stock);
        }

        String horasTxt = txtHoras.getText().trim();
        if (cmbCalidad.getValue() == null || horasTxt.isEmpty()) {
            throw new DatosException("Complete todos los campos");
        }
        int horas;
        try {
            horas = Integer.parseInt(horasTxt);
        } catch (NumberFormatException e) {
            throw new DatosException("Horas no válidas");
        }
        if (horas <= 0) {
            throw new DatosException("Horas no válidas");
        }
        return new PeliculaOnline(codigo, titulo, genero, anio, precio, cmbCalidad.getValue(), horas);
    }



    private void recargar() {
        datos.setAll(repository.listar());
    }

    private boolean coincide(Pelicula p, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String t = texto.trim().toLowerCase();
        return p.getCodigo().toLowerCase().contains(t)
                || p.getTitulo().toLowerCase().contains(t)
                || p.getGenero().toLowerCase().contains(t)
                || p.getTipo().toLowerCase().contains(t);
    }

    private void cargarEnFormulario(Pelicula p) {
        txtCodigo.setText(p.getCodigo());
        txtTitulo.setText(p.getTitulo());
        txtGenero.setText(p.getGenero());
        txtAnio.setText(String.valueOf(p.getAnio()));
        txtPrecioBase.setText(String.valueOf(p.getPrecioBase()));
        cmbTipo.setValue(p.getTipo());
        if (p instanceof PeliculaFisica f) {
            cmbFormato.setValue(f.getFormato());
            txtStock.setText(String.valueOf(f.getStock()));
        } else if (p instanceof PeliculaOnline o) {
            cmbCalidad.setValue(o.getCalidad());
            txtHoras.setText(String.valueOf(o.getHorasAcceso()));
        }
        txtCodigo.setDisable(true);
        cmbTipo.setDisable(true);
    }

    private void limpiar() {
        tablaPeliculas.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtTitulo.clear();
        txtGenero.clear();
        txtAnio.clear();
        txtPrecioBase.clear();
        txtStock.clear();
        txtHoras.clear();
        cmbFormato.setValue(null);
        cmbCalidad.setValue(null);
        cmbTipo.setValue(FISICA);
        txtCodigo.setDisable(false);
        cmbTipo.setDisable(false);
    }

    private void mostrarCamposSegunTipo(String tipo) {
        boolean fisica = FISICA.equals(tipo);
        boxFisica.setVisible(fisica);
        boxFisica.setManaged(fisica);
        boxOnline.setVisible(!fisica);
        boxOnline.setManaged(!fisica);
    }

    private ListCell<String> celdaConTexto(String textoAyuda) {
        return new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean vacio) {
                super.updateItem(item, vacio);
                setText(vacio || item == null ? textoAyuda : item);
            }
        };
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
