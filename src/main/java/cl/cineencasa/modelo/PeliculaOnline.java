package cl.cineencasa.modelo;

public class PeliculaOnline extends Pelicula {
    public static final String HD = "HD";
    public static final String CUATRO_K = "4K";
    private static final double RECARGO_4K = 800;
    private static final double RECARGO_ACCESO_EXTENDIDO = 500;
    private static final int LIMITE_HORAS = 48;

    private String calidad;
    private int horasAcceso;

    public PeliculaOnline(String codigo, String titulo, String genero, int anio,
                          double precioBase, String calidad, int horasAcceso) {
        super(codigo, titulo, genero, anio, precioBase);
        this.calidad = calidad;
        this.horasAcceso = horasAcceso;
    }

    @Override
    public double calcularPrecioArriendo() {
        double precio = getPrecioBase();
        if (CUATRO_K.equalsIgnoreCase(calidad)) {
            precio += RECARGO_4K;
        }
        if (horasAcceso > LIMITE_HORAS) {
            precio += RECARGO_ACCESO_EXTENDIDO;
        }
        return precio;
    }

    @Override
    public String getTipo() { return "Online"; }

    public String getCalidad() { return calidad; }
    public void setCalidad(String calidad) { this.calidad = calidad; }
    public int getHorasAcceso() { return horasAcceso; }
    public void setHorasAcceso(int horasAcceso) { this.horasAcceso = horasAcceso; }
}
