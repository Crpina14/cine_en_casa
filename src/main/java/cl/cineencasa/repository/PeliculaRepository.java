package cl.cineencasa.repository;

import cl.cineencasa.dao.ArriendoDAO;
import cl.cineencasa.dao.ArriendoDAOImpl;
import cl.cineencasa.dao.PeliculaDAO;
import cl.cineencasa.dao.PeliculaDAOImpl;
import cl.cineencasa.modelo.Arriendo;
import cl.cineencasa.modelo.Pelicula;
import cl.cineencasa.modelo.PeliculaFisica;
import cl.cineencasa.util.DatosException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;


public class PeliculaRepository {
    private static final String SIN_STOCK = "Sin stock disponible";

    private final PeliculaDAO peliculaDAO = new PeliculaDAOImpl();
    private final ArriendoDAO arriendoDAO = new ArriendoDAOImpl();

    public List<Pelicula> listar() {
        try {
            return peliculaDAO.listar();
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public boolean existeCodigo(String codigo) {
        try {
            return peliculaDAO.existeCodigo(codigo);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void agregar(Pelicula pelicula) {
        try {
            if (peliculaDAO.insertar(pelicula) != 1) {
                throw new DatosException("No se pudo agregar la película");
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void actualizar(Pelicula pelicula) {
        try {
            if (peliculaDAO.actualizar(pelicula) == 0) {
                throw new DatosException("La película ya no existe en la base de datos");
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void eliminar(String codigo) {
        try {
            if (peliculaDAO.eliminar(codigo) == 0) {
                throw new DatosException("La película ya no existe en la base de datos");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new DatosException("No se puede eliminar: la película tiene arriendos registrados", e);
            }
            throw error(e);
        }
    }


    public Arriendo registrarArriendo(Pelicula pelicula, String cliente, double descuento) {
        boolean fisica = pelicula instanceof PeliculaFisica;
        if (fisica && ((PeliculaFisica) pelicula).getStock() <= 0) {
            throw new DatosException(SIN_STOCK);
        }
        double total = pelicula.calcularPrecioArriendo(descuento);
        Arriendo arriendo = new Arriendo(pelicula.getCodigo(), cliente, LocalDate.now(), total);
        try {
            arriendoDAO.registrar(arriendo, fisica);
        } catch (SQLException e) {
            if (SIN_STOCK.equals(e.getMessage())) {
                throw new DatosException(SIN_STOCK, e);
            }
            throw error(e);
        }
        return arriendo;
    }

    private DatosException error(SQLException e) {
        return new DatosException("Error de base de datos: " + e.getMessage(), e);
    }
}
