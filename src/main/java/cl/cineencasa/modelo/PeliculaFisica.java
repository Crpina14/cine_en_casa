package cl.cineencasa.modelo;

public class PeliculaFisica extends Pelicula {
    public static final String BLURAY = "Blu-ray";
    public static final String DVD = "DVD";
    private static final double RECARGO_BLURAY = 500;

    private String formato;
    private int stock;

    public PeliculaFisica(String codigo, String titulo, String genero, int anio,
                          double precioBase, String formato, int stock) {
        super(codigo, titulo, genero, anio, precioBase);
        this.formato = formato;
        this.stock = stock;
    }

    @Override
    public double calcularPrecioArriendo() {
        double precio = getPrecioBase();
        if (BLURAY.equalsIgnoreCase(formato)) {
            precio += RECARGO_BLURAY;
        }
        return precio;
    }

    @Override
    public String getTipo() { return "Física"; }

    public String getFormato() { return formato; }
    public void setFormato(String formato) { this.formato = formato; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}
