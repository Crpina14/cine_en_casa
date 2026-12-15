package cl.cineencasa.modelo;

public abstract class Pelicula {
    private String codigo;
    private String titulo;
    private String genero;
    private int anio;
    private double precioBase;

    public Pelicula(String codigo, String titulo, String genero, int anio, double precioBase) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.genero = genero;
        this.anio = anio;
        this.precioBase = precioBase;
    }


    public abstract double calcularPrecioArriendo();


    public double calcularPrecioArriendo(double descuentoPorcentaje) {
        return calcularPrecioArriendo() * (1 - descuentoPorcentaje / 100.0);
    }

    public abstract String getTipo();

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }
}
