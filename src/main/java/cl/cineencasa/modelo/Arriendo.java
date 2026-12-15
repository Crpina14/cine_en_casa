package cl.cineencasa.modelo;

import java.time.LocalDate;

public class Arriendo {
    private int id;
    private String codigoPelicula;
    private String cliente;
    private LocalDate fecha;
    private double total;

    public Arriendo(String codigoPelicula, String cliente, LocalDate fecha, double total) {
        this.codigoPelicula = codigoPelicula;
        this.cliente = cliente;
        this.fecha = fecha;
        this.total = total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigoPelicula() { return codigoPelicula; }
    public String getCliente() { return cliente; }
    public LocalDate getFecha() { return fecha; }
    public double getTotal() { return total; }
}
