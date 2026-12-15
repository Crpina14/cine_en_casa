package cl.cineencasa.controlador;

import cl.cineencasa.modelo.Arriendo;
import cl.cineencasa.modelo.Pelicula;
import cl.cineencasa.modelo.PeliculaFisica;
import cl.cineencasa.modelo.PeliculaOnline;
import cl.cineencasa.repository.PeliculaRepository;
import cl.cineencasa.util.DatosException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;


public class ArriendoController {

    @FXML private Label lblTitulo;
    @FXML private Label lblTipo;
    @FXML private Label lblDetalle;
    @FXML private Label lblFecha;
    @FXML private Label lblTotal;
    @FXML private TextField txtCliente;
    @FXML private TextField txtDescuento;

    private final PeliculaRepository repository = new PeliculaRepository();
    private Pelicula pelicula;
    private Arriendo arriendoRegistrado;

    @FXML
    private void initialize() {
        txtDescuento.textProperty().addListener((obs, anterior, texto) -> actualizarTotal());
    }


    public Arriendo getArriendoRegistrado() {
        return arriendoRegistrado;
    }

    public void setPelicula(Pelicula pelicula) {
        this.pelicula = pelicula;
        lblTitulo.setText(pelicula.getTitulo());
        lblTipo.setText(pelicula.getTipo());
        if (pelicula instanceof PeliculaFisica f) {
            lblDetalle.setText("Formato " + f.getFormato() + " · Stock disponible: " + f.getStock());
        } else if (pelicula instanceof PeliculaOnline o) {
            lblDetalle.setText("Calidad " + o.getCalidad() + " · Acceso por " + o.getHorasAcceso() + " horas");
        }
        lblFecha.setText(LocalDate.now().toString());
        actualizarTotal();
    }

    private void actualizarTotal() {
        if (pelicula == null) {
            return;
        }
        try {
            lblTotal.setText(String.format("$%,.0f", pelicula.calcularPrecioArriendo(leerDescuento())));
        } catch (DatosException e) {
            lblTotal.setText(String.format("$%,.0f", pelicula.calcularPrecioArriendo()));
        }
    }

    private double leerDescuento() {
        String texto = txtDescuento.getText().trim();
        if (texto.isEmpty()) {
            return 0;
        }
        double descuento;
        try {
            descuento = Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new DatosException("Descuento no válido");
        }
        if (descuento < 0 || descuento > 100) {
            throw new DatosException("Descuento no válido");
        }
        return descuento;
    }

    @FXML
    private void onConfirmar() {
        String cliente = txtCliente.getText().trim();
        if (cliente.isEmpty()) {
            mostrar(Alert.AlertType.ERROR, "Ingrese el nombre del cliente");
            return;
        }
        try {
            arriendoRegistrado = repository.registrarArriendo(pelicula, cliente, leerDescuento());
            mostrar(Alert.AlertType.INFORMATION,
                    "Arriendo registrado. Total a pagar: " + String.format("$%,.0f", arriendoRegistrado.getTotal()));
            cerrar();
        } catch (DatosException e) {
            mostrar(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCliente.getScene().getWindow()).close();
    }

    private void mostrar(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
